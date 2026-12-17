package com.nous.designsystem.performance

/** Offline report builder: retain every raw callback, identify repeated deliveries only by
 * actual HWUI frame identity, and exclude unidentified callbacks from metric denominators.
 * Contradictory deadlines remain visible rather than being hidden.
 */
internal object FrameReport {
    const val COLUMNS = 16
    const val HEADER = "elapsed_ns,total_ns,layout_ns,draw_ns,sync_ns,gpu_ns,deadline_ns,first_draw,vsync_id,intended_vsync_ns,vsync_ns,unknown_delay_ns,input_ns,animation_ns,command_issue_ns,swap_ns"

    data class Result(
        val canonical: List<LongArray>,
        val duplicates: Int,
        val conflicts: Int,
        val missingIdentity: Int,
        val deadlineConflicts: Int,
        val deadlineEligible: Int,
        val missedDeadlines: Int,
        val ambiguousDeadlines: Int,
        val metricFrames: Int,
        val unidentifiedCallbacksExcluded: Int,
        val p50Ms: Double?,
        val p90Ms: Double?,
        val p95Ms: Double?,
        val p99Ms: Double?,
        val gpuP50Ms: Double?,
    )

    private data class Key(val id: Long, val intended: Long, val actual: Long)
    private data class Group(
        val row: LongArray,
        var conflicting: Boolean = false,
        var deadlineConflict: Boolean = false,
        val identityMissing: Boolean = false,
    )

    private data class CanonicalGroups(val groups: List<Group>, val duplicates: Int, val conflicts: Int, val missingIdentity: Int)

    private fun canonicalize(raw: LongArray): CanonicalGroups {
        require(raw.size % COLUMNS == 0)
        val groups = LinkedHashMap<Key, Group>()
        val unkeyed = ArrayList<Group>()
        var duplicates = 0
        var conflicts = 0
        for (offset in raw.indices step COLUMNS) {
            val row = raw.copyOfRange(offset, offset + COLUMNS)
            val id = row[8]
            val intended = row[9]
            val actual = row[10]
            val key = when {
                id > 0 -> Key(id, 0, 0)
                actual > 0 -> Key(0, intended, actual)
                intended > 0 -> Key(0, intended, 0)
                else -> null
            }
            if (key == null) {
                // Preserve the callback for raw/canonical inspection, but it cannot
                // safely contribute to frame percentiles or deadline denominators.
                unkeyed.add(Group(row, identityMissing = true))
                continue
            }
            val group = groups[key]
            if (group == null) groups[key] = Group(row)
            else {
                duplicates++
                // A repeated identity can carry a different deadline on some OEMs.
                // Preserve first delivery; never count conflicting deadlines as valid jank.
                if (group.row[6] != row[6]) group.deadlineConflict = true
                if ((1..7).any { it != 6 && group.row[it] != row[it] } ||
                    (9 until COLUMNS).any { group.row[it] != row[it] }) {
                    group.conflicting = true
                    conflicts++
                }
            }
        }
        return CanonicalGroups((groups.values + unkeyed).sortedBy { it.row[0] }, duplicates, conflicts, unkeyed.size)
    }

    fun analyze(raw: LongArray): Result {
        val grouped = canonicalize(raw)
        val all = grouped.groups
        // Canonical rows with no usable identity remain available for inspection, but
        // repeated delivery cannot be ruled out. Keep them out of every metric denominator.
        val eligibleRows = all.filter { !it.conflicting && it.row[1] >= 0 && it.row[7] == 0L }
        val metricRows = eligibleRows.filter { !it.identityMissing }
        val eligible = metricRows.filter { !it.deadlineConflict && it.row[6] > 0 }
        val times = metricRows.map { it.row[1] }.sorted()
        val gpuTimes = metricRows.map { it.row[5] }.filter { it >= 0 }.sorted()
        fun percentile(values: List<Long>, p: Double): Double? = if (values.isEmpty()) null
            else values[(kotlin.math.ceil(values.size * p).toInt() - 1).coerceAtLeast(0)] / 1e6
        return Result(
            canonical = all.map { it.row },
            duplicates = grouped.duplicates,
            conflicts = grouped.conflicts,
            missingIdentity = grouped.missingIdentity,
            deadlineConflicts = all.count { it.deadlineConflict },
            deadlineEligible = eligible.size,
            missedDeadlines = eligible.count { it.row[1] >= it.row[6] },
            ambiguousDeadlines = eligibleRows.count { it.identityMissing || it.deadlineConflict || it.row[6] <= 0 },
            metricFrames = metricRows.size,
            unidentifiedCallbacksExcluded = eligibleRows.count { it.identityMissing },
            p50Ms = percentile(times, .5), p90Ms = percentile(times, .9), p95Ms = percentile(times, .95), p99Ms = percentile(times, .99),
            gpuP50Ms = percentile(gpuTimes, .5),
        )
    }

    /**
     * Separate phase distributions and deadline signals, never a reconstruction
     * of the critical path. HWUI stages can overlap; they must not be summed.
     * A phase duration at/above deadline is evidence of budget pressure,
     * not proof that a thread is the bottleneck.
     */
    internal fun analyzePhases(raw: LongArray): PhaseReport {
        val eligibleRows = canonicalize(raw).groups.filter {
            !it.conflicting && it.row[1] >= 0 && it.row[7] == 0L
        }
        val valid = eligibleRows.filter { !it.identityMissing }
        val phases = linkedMapOf(
            "total" to 1, "layout_measure" to 2, "draw" to 3,
            "sync" to 4, "gpu" to 5, "unknown_delay" to 11,
            "input" to 12, "animation" to 13, "command_issue" to 14, "swap_buffers" to 15,
        )
        val late = valid.filter { !it.deadlineConflict && it.row[6] > 0 && it.row[1] >= it.row[6] }
        return PhaseReport(
            validFrames = eligibleRows.size,
            metricFrames = valid.size,
            unidentifiedCallbacksExcluded = eligibleRows.count { it.identityMissing },
            missedDeadlineFrames = late.size,
            phases = phases.mapValues { (_, column) ->
                val values = valid.map { it.row[column] }.filter { it >= 0 }.sorted()
                fun percentile(p: Double): Double? = values.takeIf { it.isNotEmpty() }?.let {
                    it[(kotlin.math.ceil(it.size * p).toInt() - 1).coerceAtLeast(0)] / 1e6
                }
                val measurableLate = late.filter { it.row[column] >= 0 }
                PhaseDistribution(
                    samples = values.size,
                    p50Ms = percentile(.5), p90Ms = percentile(.9),
                    p95Ms = percentile(.95), p99Ms = percentile(.99),
                    lateFramesWithPhase = measurableLate.size,
                    lateFramesPhaseAtOrAboveDeadline = measurableLate.count { it.row[column] >= it.row[6] },
                )
            },
        )
    }

    internal data class PhaseReport(
        val validFrames: Int,
        val metricFrames: Int,
        val unidentifiedCallbacksExcluded: Int,
        val missedDeadlineFrames: Int,
        val phases: Map<String, PhaseDistribution>,
    )

    internal data class PhaseDistribution(
        val samples: Int,
        val p50Ms: Double?, val p90Ms: Double?, val p95Ms: Double?, val p99Ms: Double?,
        val lateFramesWithPhase: Int,
        val lateFramesPhaseAtOrAboveDeadline: Int,
    )
}
