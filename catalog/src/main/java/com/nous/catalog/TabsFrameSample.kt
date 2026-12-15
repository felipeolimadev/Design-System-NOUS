package com.nous.catalog

import com.nous.designsystem.performance.PerformanceLab
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream
import kotlin.math.roundToLong

/** Reuse the production schema-2 canonicalizer instead of counting Choreographer ticks. */
internal data class TabsFrameSample(
    val engine: JSONObject,
    val summary: JSONObject,
    val phases: JSONObject,
) {
    val frameLine: String get() =
        "Frames: ${phases.getLong("valid_frames")} | Raw: ${summary.getLong("raw_callbacks")} | Duplicate: ${summary.getLong("duplicate_callbacks")} | Lost: ${summary.getLong("dropped_callbacks")}"
    val identityLine: String get() =
        "Missing: ${summary.getLong("frames_without_identity")} | Conflicts: ${summary.getLong("conflicting_callbacks")} | Canonical: ${summary.getLong("frames")}"
    val timingLine: String get() =
        "P95 us: ${microseconds("p95_ms")} | GPU p50 us: ${microseconds("gpu_p50_ms")} | Late: ${summary.getLong("missed_deadlines")} | Eligible: ${summary.getLong("deadline_eligible_frames")}"

    private fun microseconds(key: String): Long =
        if (summary.isNull(key)) -1 else (summary.getDouble(key) * 1000).roundToLong()

    companion object {
        /** Call after stop, on IO. Retain only the three schema records needed by the lab. */
        fun read(lab: PerformanceLab): TabsFrameSample {
            val output = ByteArrayOutputStream()
            lab.export(output)
            val entries = HashMap<String, JSONObject>()
            ZipInputStream(ByteArrayInputStream(output.toByteArray())).use { zip ->
                while (true) {
                    val entry = zip.nextEntry ?: break
                    if (entry.name in setOf("glass-engine.json", "summary.json", "frame-phases.json")) {
                        entries[entry.name] = JSONObject(zip.readBytes().decodeToString())
                    }
                    zip.closeEntry()
                }
            }
            val summary = entries.getValue("summary.json")
            check(summary.getInt("schema") == 2)
            return TabsFrameSample(entries.getValue("glass-engine.json"), summary, entries.getValue("frame-phases.json"))
        }
    }
}
