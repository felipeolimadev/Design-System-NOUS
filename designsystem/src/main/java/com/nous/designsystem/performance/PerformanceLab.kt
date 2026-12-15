package com.nous.designsystem.performance

import android.app.Activity
import android.os.*
import android.view.FrameMetrics
import android.view.Window
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.kyant.backdrop.GlassDiagnostics
import com.kyant.backdrop.GlassExperiments
import org.json.JSONObject
import java.io.File
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** One activity/window, foreground sessions only. All data stays local until explicit export. */
class PerformanceLab(private val activity: Activity) {
    var recording by mutableStateOf(false)
        private set
    var ready by mutableStateOf(false)
        private set
    var traceStatus by mutableStateOf("Não solicitado")
        private set
    var experiments by mutableStateOf(GlassExperiments())
        private set
    private val main = Handler(Looper.getMainLooper())
    private var worker: HandlerThread? = null
    private var listener: Window.OnFrameMetricsAvailableListener? = null
    private var cancellation: CancellationSignal? = null
    private var trace: File? = null
    @Volatile private var generation = 0
    @Volatile private var acceptingFrames = false
    private var startNs = 0L
    private var durationMs = 0L
    private var refreshHz = 60f
    private var context = JSONObject()
    private var engine = emptyMap<String, Long>()
    private val lock = Any()
    // Bounded primitive arrays: 30k frames, no row allocation on frame callback.
    private val columns = 8
    private val frames by lazy { LongArray(30_000 * columns) }
    private var count = 0
    private var dropped = 0L
    private var memory = ArrayList<LongArray>()
    private val autoStop = Runnable { stop() }

    fun configure(value: GlassExperiments) {
        if (recording) return
        experiments = value
        GlassDiagnostics.configure(value)
    }

    fun start(systemTrace: Boolean, profile: String, opaque: Boolean, theme: String) {
        if (recording || traceStatus == "Processando trace") return
        generation++
        val session = generation
        trace = null
        ready = false
        traceStatus = "Não solicitado"
        synchronized(lock) { count = 0; dropped = 0; memory.clear() }
        refreshHz = activity.window.decorView.display?.refreshRate ?: 60f
        context = JSONObject().put("profile",profile).put("opaque",opaque).put("theme",theme)
            .put("recorded_stage",experiments.recordedStage).put("effect_cache",experiments.effectCache)
            .put("selective_invalidation",experiments.selectiveInvalidation)
        startNs = SystemClock.elapsedRealtimeNanos()
        val thread = HandlerThread("NOUS-Performance").apply { start() }
        worker = thread
        val handler = Handler(thread.looper)
        recording = true
        acceptingFrames = true
        GlassDiagnostics.start()
        val callback = Window.OnFrameMetricsAvailableListener { _, metrics, lost ->
            synchronized(lock) {
                if (!acceptingFrames || generation != session) return@OnFrameMetricsAvailableListener
                dropped += lost
                if (count < 30_000) {
                    val i = count++ * columns
                    frames[i] = SystemClock.elapsedRealtimeNanos() - startNs
                    frames[i+1] = metrics.getMetric(FrameMetrics.TOTAL_DURATION)
                    frames[i+2] = metrics.getMetric(FrameMetrics.LAYOUT_MEASURE_DURATION)
                    frames[i+3] = metrics.getMetric(FrameMetrics.DRAW_DURATION)
                    frames[i+4] = metrics.getMetric(FrameMetrics.SYNC_DURATION)
                    frames[i+5] = if (Build.VERSION.SDK_INT >= 31) metrics.getMetric(FrameMetrics.GPU_DURATION) else -1
                    frames[i+6] = if (Build.VERSION.SDK_INT >= 31) metrics.getMetric(FrameMetrics.DEADLINE) else -1
                    frames[i+7] = metrics.getMetric(FrameMetrics.FIRST_DRAW_FRAME)
                } else dropped++
            }
        }
        listener = callback
        activity.window.addOnFrameMetricsAvailableListener(callback, handler)
        handler.post(object : Runnable {
            override fun run() {
                val sample = Debug.MemoryInfo()
                Debug.getMemoryInfo(sample)
                val thermal = activity.getSystemService(PowerManager::class.java)?.currentThermalStatus ?: -1
                synchronized(lock) {
                    if (!acceptingFrames || generation != session) return
                    memory.add(longArrayOf((SystemClock.elapsedRealtimeNanos()-startNs)/1_000_000,
                        sample.totalPss.toLong(), Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory(),
                        Debug.getRuntimeStat("art.gc.gc-count")?.toLongOrNull() ?: -1,thermal.toLong()))
                }
                handler.postDelayed(this, 2000)
            }
        })
        if (systemTrace && Build.VERSION.SDK_INT >= 35) {
            traceStatus = "Gravando trace"
            val signal = CancellationSignal()
            cancellation = signal
            try {
                val manager = activity.getSystemService(ProfilingManager::class.java)
                if (manager == null) traceStatus = "API indisponível"
                else manager.requestProfiling(ProfilingManager.PROFILING_TYPE_SYSTEM_TRACE,
                    null, "nous-performance", signal, activity.mainExecutor) { result ->
                    if (session == generation) {
                        trace = result.resultFilePath?.let(::File)?.takeIf { it.isFile }
                        traceStatus = if (trace != null) "Trace disponível" else "Trace indisponível: código " + result.errorCode
                    }
                }
            } catch (_: Exception) { traceStatus = "Solicitação de trace recusada" }
        } else if (systemTrace) traceStatus = "Requer Android 15"
        main.postDelayed(autoStop, 60_000)
    }

    fun stop() {
        if (!recording) return
        acceptingFrames = false
        recording = false
        main.removeCallbacks(autoStop)
        durationMs = (SystemClock.elapsedRealtimeNanos()-startNs)/1_000_000
        listener?.let { activity.window.removeOnFrameMetricsAvailableListener(it) }
        listener = null
        worker?.quitSafely()
        worker = null
        engine = GlassDiagnostics.stop()
        if (traceStatus == "Gravando trace") {
            traceStatus = "Processando trace"
            val session = generation
            main.postDelayed({ if (generation == session && traceStatus == "Processando trace") traceStatus = "Trace sem retorno; exporte métricas" }, 30_000)
        }
        cancellation?.cancel()
        cancellation = null
        ready = true
    }

    fun close() { stop(); generation++; GlassDiagnostics.configure(GlassExperiments()) }

    /** Call on IO dispatcher after stop. Never include article data, account IDs or logcat. */
    fun export(stream: OutputStream) {
        check(!recording && ready)
        val data: LongArray
        val samples: List<LongArray>
        val lost: Long
        synchronized(lock) { data = frames.copyOf(count*columns); samples = memory.toList(); lost = dropped }
        val times = data.indices.filter { it % columns == 1 && data[it] >= 0 && data[it+6] == 0L }.map { data[it] }.sorted()
        fun percentile(p: Double): Double? = times.takeIf { it.isNotEmpty() }?.let { it[((it.size-1)*p).toInt()]/1e6 }
        val total = data.size/columns
        val missed = (0 until total).count { i ->
            val j=i*columns
            data[j+7] == 0L && data[j+1] >= 0 && data[j+1] >= (data[j+6].takeIf { it > 0 } ?: (1e9/refreshHz).toLong())
        }
        ZipOutputStream(stream).use { zip ->
            fun entry(name: String, body: String) {
                zip.putNextEntry(ZipEntry(name)); zip.write(body.toByteArray()); zip.closeEntry()
            }
            entry("frames.csv",buildString {
                appendLine("elapsed_ns,total_ns,layout_ns,draw_ns,sync_ns,gpu_ns,deadline_ns,first_draw")
                for (i in 0 until total) appendLine((0 until columns).joinToString(",") { data[i*columns+it].toString() })
            })
            entry("memory.csv",buildString {
                appendLine("elapsed_ms,pss_kib,java_heap_bytes,gc_count,thermal_status")
                samples.forEach { appendLine(it.joinToString(",")) }
            })
            entry("glass-engine.json", JSONObject(engine).toString(2))
            entry("device.json", JSONObject().put("model",Build.MODEL).put("manufacturer",Build.MANUFACTURER)
                .put("sdk",Build.VERSION.SDK_INT).put("os",Build.VERSION.RELEASE)
                .put("refresh_hz",refreshHz.toDouble()).put("app_version",activity.packageManager.getPackageInfo(activity.packageName,0).versionName).toString(2))
            entry("summary.json", context.put("duration_ms",durationMs).put("frames",total).put("dropped_callbacks",lost)
                .put("missed_deadlines",missed).put("p50_ms",percentile(.5)).put("p95_ms",percentile(.95))
                .put("p99_ms",percentile(.99)).put("trace_status",traceStatus).toString(2))
            trace?.takeIf { it.isFile }?.let { file ->
                zip.putNextEntry(ZipEntry("session.perfetto-trace"))
                file.inputStream().use { it.copyTo(zip) }; zip.closeEntry()
            }
        }
    }
}
