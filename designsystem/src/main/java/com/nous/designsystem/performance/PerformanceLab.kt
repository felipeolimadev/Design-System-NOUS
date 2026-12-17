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
    private val columns = FrameReport.COLUMNS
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
                    frames[i+8] = if (Build.VERSION.SDK_INT >= 36) metrics.getMetric(FrameMetrics.FRAME_TIMELINE_VSYNC_ID) else -1
                    frames[i+9] = metrics.getMetric(FrameMetrics.INTENDED_VSYNC_TIMESTAMP)
                    frames[i+10] = metrics.getMetric(FrameMetrics.VSYNC_TIMESTAMP)
                    frames[i+11] = metrics.getMetric(FrameMetrics.UNKNOWN_DELAY_DURATION)
                    frames[i+12] = metrics.getMetric(FrameMetrics.INPUT_HANDLING_DURATION)
                    frames[i+13] = metrics.getMetric(FrameMetrics.ANIMATION_DURATION)
                    frames[i+14] = metrics.getMetric(FrameMetrics.COMMAND_ISSUE_DURATION)
                    frames[i+15] = metrics.getMetric(FrameMetrics.SWAP_BUFFERS_DURATION)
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
        val report = FrameReport.analyze(data)
        ZipOutputStream(stream).use { zip ->
            fun entry(name: String, body: String) {
                zip.putNextEntry(ZipEntry(name)); zip.write(body.toByteArray()); zip.closeEntry()
            }
            entry("frame-callbacks.csv",buildString {
                appendLine(FrameReport.HEADER)
                for (i in 0 until data.size / columns) appendLine((0 until columns).joinToString(",") { data[i*columns+it].toString() })
            })
            entry("frames.csv",buildString {
                appendLine(FrameReport.HEADER)
                report.canonical.forEach { appendLine(it.joinToString(",")) }
            })
            entry("memory.csv",buildString {
                appendLine("elapsed_ms,pss_kib,java_heap_bytes,gc_count,thermal_status")
                samples.forEach { appendLine(it.joinToString(",")) }
            })
            entry("glass-engine.json", JSONObject(engine).toString(2))
            val phaseReport = FrameReport.analyzePhases(data)
            val phaseJson = JSONObject()
            phaseReport.phases.forEach { (name, phase) ->
                phaseJson.put(name, JSONObject()
                    .put("samples", phase.samples)
                    .put("p50_ms", phase.p50Ms ?: JSONObject.NULL)
                    .put("p90_ms", phase.p90Ms ?: JSONObject.NULL)
                    .put("p95_ms", phase.p95Ms ?: JSONObject.NULL)
                    .put("p99_ms", phase.p99Ms ?: JSONObject.NULL)
                    .put("late_frames_with_phase", phase.lateFramesWithPhase)
                    .put("late_frames_phase_at_or_above_deadline", phase.lateFramesPhaseAtOrAboveDeadline))
            }
            entry("frame-phases.json", JSONObject()
                .put("valid_frames", phaseReport.validFrames)
                .put("metric_frames", phaseReport.metricFrames)
                .put("unidentified_callbacks_excluded", phaseReport.unidentifiedCallbacksExcluded)
                .put("missed_deadline_frames", phaseReport.missedDeadlineFrames)
                .put("phases", phaseJson).toString(2))
            entry("device.json", JSONObject().put("model",Build.MODEL).put("manufacturer",Build.MANUFACTURER)
                .put("sdk",Build.VERSION.SDK_INT).put("os",Build.VERSION.RELEASE)
                .put("refresh_hz",refreshHz.toDouble()).put("app_version",activity.packageManager.getPackageInfo(activity.packageName,0).versionName).toString(2))
            entry("summary.json", context.put("schema",2).put("duration_ms",durationMs)
                .put("frames",report.canonical.size).put("metric_frames",report.metricFrames)
                .put("unidentified_callbacks_excluded",report.unidentifiedCallbacksExcluded)
                .put("raw_callbacks",data.size / columns)
                .put("duplicate_callbacks",report.duplicates).put("conflicting_callbacks",report.conflicts)
                .put("frames_without_identity",report.missingIdentity).put("dropped_callbacks",lost)
                .put("deadline_conflicts",report.deadlineConflicts).put("deadline_eligible_frames",report.deadlineEligible)
                .put("ambiguous_deadline_frames",report.ambiguousDeadlines).put("missed_deadlines",report.missedDeadlines)
                .put("p50_ms",report.p50Ms ?: JSONObject.NULL).put("p90_ms",report.p90Ms ?: JSONObject.NULL).put("p95_ms",report.p95Ms ?: JSONObject.NULL)
                .put("p99_ms",report.p99Ms ?: JSONObject.NULL).put("gpu_p50_ms",report.gpuP50Ms ?: JSONObject.NULL)
                .put("trace_status",traceStatus).toString(2))
            trace?.takeIf { it.isFile }?.let { file ->
                zip.putNextEntry(ZipEntry("session.perfetto-trace"))
                file.inputStream().use { it.copyTo(zip) }; zip.closeEntry()
            }
        }
    }
}
