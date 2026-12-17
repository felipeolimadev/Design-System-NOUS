package com.nous.catalog

import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogBackActionTest {
    @Test fun activeSearchConsumesBackBeforeNavigation() {
        var closed = 0
        var navigated = 0
        handleCatalogBack(true, { closed++ }, { navigated++ })
        assertEquals(1, closed)
        assertEquals(0, navigated)
    }

    @Test fun inactiveSearchDelegatesBackToNavigation() {
        var closed = 0
        var navigated = 0
        handleCatalogBack(false, { closed++ }, { navigated++ })
        assertEquals(0, closed)
        assertEquals(1, navigated)
    }
}
