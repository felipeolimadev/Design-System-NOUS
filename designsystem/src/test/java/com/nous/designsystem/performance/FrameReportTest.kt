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
        assertEquals(0, result.deadlineEligible)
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
}
