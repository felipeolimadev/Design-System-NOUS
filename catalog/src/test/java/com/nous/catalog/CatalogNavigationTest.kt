package com.nous.catalog

import org.junit.Assert.*
import org.junit.Test

class CatalogNavigationTest {
    @Test fun stableUniqueIdsAndCompleteFamilies() {
        val all = catalogFamilies + catalogSpecimens
        assertEquals(all.size, all.map { it.id }.toSet().size)
        assertEquals((0..4).toList(), catalogFamilies.map { it.page })
        assertTrue(catalogSpecimens.all { item -> catalogFamilies.any { it.page == item.page } })
        assertEquals(listOf(5, 7, 3), (0..2).map { g -> catalogSpecimens.count { it.group == g } })
        assertEquals(17, catalogSpecimens.count { it.page in 0..2 })
    }
    @Test fun refinementMarksAreEvidenceBasedAndNeverInheritedByFamily() {
        assertEquals(17, catalogRefinementEvidence.size)
        assertTrue(catalogRefinementEvidence.keys.all { id -> catalogSpecimens.any { it.id == id } })
        assertTrue(catalogRefinementEvidence.values.all { it > 0L })
        assertTrue(catalogRefined("buttons"))
        assertTrue(catalogRefined("rows"))
        assertTrue(catalogRefined("empty"))
        assertTrue(catalogRefined("mascot"))
        assertEquals(49956463717L, catalogRefinementEvidence["rows"])
        assertEquals(49956463717L, catalogRefinementEvidence["empty"])
        assertEquals(49956463717L, catalogRefinementEvidence["mascot"])
        assertFalse(catalogRefined("motion-feedback"))
        assertTrue(catalogFamilies.none { catalogRefined(it.id) })
    }
    @Test fun aliasesAndApiNames() {
        assertEquals("selection", catalogSearch("GlassSlider").single().id)
        assertTrue(catalogSearch("seleção").any { it.id == "selection" })
        assertEquals(catalogSearch("SELEÇÃO"), catalogSearch("selecao"))
        assertEquals("motion-feedback", catalogSearch("distortion wave").single().id)
        assertEquals("motion-feedback", catalogSearch("NOUSACTIVITYBEAM").single().id)
        assertEquals("note", catalogSearch("notecard").single().id)
    }
    @Test fun blankUnknownAndMultiWordQueries() {
        assertTrue(catalogSearch("   ").isEmpty())
        assertTrue(catalogSearch("no-such-component").isEmpty())
        assertTrue(catalogSearch("laboratories optical").all { it.page == 4 })
        assertTrue(catalogSearch("laboratories optical").isNotEmpty())
    }
}
