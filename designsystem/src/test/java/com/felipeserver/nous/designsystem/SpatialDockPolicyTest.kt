package com.felipeserver.nous.designsystem

import com.felipeserver.nous.designsystem.spatial.SpatialDockPolicy
import org.junit.Assert.*
import org.junit.Test

class SpatialDockPolicyTest {
    private val ids = listOf("home", "library", "search", "saved", "settings", "more")

    @Test fun overflowRetainsSelectedDestination() {
        assertEquals(listOf("home", "library", "settings"), SpatialDockPolicy.visible(ids, "settings", 4, false))
        assertEquals(listOf("settings"), SpatialDockPolicy.visible(ids, "settings", 2, false))
        assertEquals(listOf("settings"), SpatialDockPolicy.visible(ids, "settings", 4, true))
    }

    @Test fun narrowAndMissingSelectionDoNotLoseRoutes() {
        assertTrue(SpatialDockPolicy.visible(ids, "home", 1, false).isEmpty())
        assertEquals(listOf("home"), SpatialDockPolicy.visible(ids, "unknown", 4, true))
        assertEquals(listOf("home"), SpatialDockPolicy.visible(listOf("home"), "home", 1, true))
        assertTrue(SpatialDockPolicy.visible(emptyList(), "home", 4, false).isEmpty())
    }

    @Test fun partitionIsStableAndFitsSlotBudget() {
        for (size in 0..ids.size)
            for (slots in 1..8)
                for (compact in listOf(false, true))
                    for (selection in ids + "unknown") {
                        val source = ids.take(size)
                        val visible = SpatialDockPolicy.visible(source, selection, slots, compact)
                        val rest = source.filter { it !in visible }
                        assertEquals(visible, source.filter { it in visible })
                        assertEquals(source.toSet(), (visible + rest).toSet())
                        assertTrue(visible.size + (if (rest.isEmpty()) 0 else 1) <= minOf(4, slots))
                        if (slots >= 2 && selection in source) assertTrue(selection in visible)
                    }
    }
}
