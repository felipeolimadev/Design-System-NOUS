package com.nous.designsystem.performance

import org.junit.Assert.*
import org.junit.Test

class FrameReportTest {
    private fun row(id: Long, time: Long, deadline: Long, intended: Long = id * 100, actual: Long = intended): LongArray =
        longArrayOf(1, time, 2, 3, 4, 5, deadline, 0, id, intended, actual, 0, 0, 0, 0, 0)

    @Test fun sameIdentityDifferentDeadlinesDoesNotInventJank() {
        val result = FrameReport.analyze(row(1, 25_000_000, 16_000_000) + row(1, 25_000_000, 80_000_000))
        assertEquals(1, result.canonical.size)
        assertEquals(1, result.duplicates)
        assertEquals(1, result.deadlineConflicts)
        assertEquals(0, result.deadlineEligible)
        assertEquals(1, result.ambiguousDeadlines)
        assertEquals(25.0, result.p50Ms!!, .001)
    }

    @Test fun identicalTimingsAreDistinctWithDifferentFrameIds() {
        val result = FrameReport.analyze(row(1, 20_000_000, 16_000_000) + row(2, 20_000_000, 16_000_000))
        assertEquals(2, result.canonical.size)
        assertEquals(2, result.missedDeadlines)
    }

    @Test fun oldApiUsesTimestampsAndKeepsUnidentifiedCallbacks() {
        val a = row(-1, 10_000_000, -1, 100, 200)
        val missing = row(-1, 10_000_000, -1, -1, -1)
        val result = FrameReport.analyze(a + a + missing + missing)
        assertEquals(3, result.canonical.size)
        assertEquals(1, result.duplicates)
        assertEquals(2, result.missingIdentity)
        assertEquals(1, result.metricFrames)
        assertEquals(2, result.unidentifiedCallbacksExcluded)
        assertEquals(0, result.deadlineEligible)
    }

    @Test fun unidentifiedCallbacksStayInspectableButDoNotAffectFrameMetrics() {
        val identified = row(1, 20_000_000, 16_000_000).apply { this[5] = 5_000_000 }
        val unidentifiedLate = row(-1, 40_000_000, 16_000_000, -1, -1).apply { this[5] = 40_000_000 }
        val unidentifiedSlower = row(-1, 60_000_000, 16_000_000, -1, -1).apply { this[5] = 60_000_000 }
        val raw = identified + unidentifiedLate + unidentifiedSlower

        val result = FrameReport.analyze(raw)
        assertEquals(3, result.canonical.size)
        assertEquals(2, result.missingIdentity)
        assertEquals(1, result.metricFrames)
        assertEquals(2, result.unidentifiedCallbacksExcluded)
        assertEquals(20.0, result.p50Ms!!, .001)
        assertEquals(5.0, result.gpuP50Ms!!, .001)
        assertEquals(1, result.deadlineEligible)
        assertEquals(1, result.missedDeadlines)
        assertEquals(2, result.ambiguousDeadlines)

        val phases = FrameReport.analyzePhases(raw)
        assertEquals(3, phases.validFrames)
        assertEquals(1, phases.metricFrames)
        assertEquals(2, phases.unidentifiedCallbacksExcluded)
        assertEquals(1, phases.missedDeadlineFrames)
        assertEquals(1, phases.phases.getValue("total").samples)
        assertEquals(20.0, phases.phases.getValue("total").p50Ms!!, .001)
        assertEquals(1, phases.phases.getValue("gpu").samples)
        assertEquals(5.0, phases.phases.getValue("gpu").p50Ms!!, .001)
    }

    @Test fun p90UsesCanonicalValidFrames() {
        val raw = (1L..10L).map { row(it, it * 1_000_000L, 16_000_000L) }.reduce { a, b -> a + b }
        val result = FrameReport.analyze(raw + row(10, 10_000_000L, 16_000_000L))
        assertEquals(10, result.canonical.size)
        assertEquals(1, result.duplicates)
        assertEquals(9.0, result.p90Ms!!, .001)
        assertEquals(10.0, result.p95Ms!!, .001)
    }

    @Test fun inconsistentTimingForSameIdentityIsExcluded() {
        val result = FrameReport.analyze(row(1, 12_000_000, 16_000_000) + row(1, 20_000_000, 16_000_000))
        assertEquals(1, result.conflicts)
        assertNull(result.p50Ms)
        assertEquals(0, result.deadlineEligible)
    }

    @Test fun phaseReportDeduplicatesAndExcludesUnknownOrConflictingSamples() {
        val a = row(1, 20_000_000, 16_000_000).apply { this[5] = 18_000_000 }
        val b = row(2, 12_000_000, 16_000_000).apply { this[5] = -1 }
        val c = row(3, 20_000_000, 16_000_000).apply { this[5] = 4_000_000 }
        val conflicting = c.copyOf().apply { this[5] = 5_000_000 }
        val first = row(4, 30_000_000, 16_000_000).apply { this[7] = 1; this[5] = 20_000_000 }
        val result = FrameReport.analyzePhases(a + a + b + c + conflicting + first)
        val gpu = result.phases.getValue("gpu")
        assertEquals(2, result.validFrames)
        assertEquals(1, result.missedDeadlineFrames)
        assertEquals(1, gpu.samples)
        assertEquals(18.0, gpu.p99Ms!!, .001)
        assertEquals(1, gpu.lateFramesWithPhase)
        assertEquals(1, gpu.lateFramesPhaseAtOrAboveDeadline)
    }

    @Test fun deadlineConflictRetainsPhaseDistributionButNotLateEvidence() {
        val a = row(1, 20_000_000, 16_000_000).apply { this[5] = 18_000_000 }
        val b = a.copyOf().apply { this[6] = 40_000_000 }
        val result = FrameReport.analyzePhases(a + b)
        assertEquals(1, result.phases.getValue("gpu").samples)
        assertEquals(0, result.missedDeadlineFrames)
        assertEquals(0, result.phases.getValue("gpu").lateFramesWithPhase)
    }

    @Test fun unavailablePhaseHasNullPercentiles() {
        val result = FrameReport.analyzePhases(row(1, 20_000_000, 16_000_000).apply { this[5] = -1 })
        val gpu = result.phases.getValue("gpu")
        assertEquals(0, gpu.samples)
        assertNull(gpu.p50Ms)
        assertNull(gpu.p99Ms)
        assertEquals(0, gpu.lateFramesWithPhase)
        assertEquals(1, result.missedDeadlineFrames)
    }
}
