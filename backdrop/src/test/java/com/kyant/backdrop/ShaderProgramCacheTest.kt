package com.kyant.backdrop

import org.junit.Assert.*
import org.junit.Test

class ShaderProgramCacheTest {
    @Test fun exactProgramHitsWithoutRecreating() {
        val cache = ShaderProgramCache<Any>(2)
        val first = cache.obtain("lens", "source A") { Any() }
        assertSame(first, cache.obtain("lens", "source A") { error("cache miss") })
    }

    @Test fun sameNameDifferentSourceNeverAliases() {
        val cache = ShaderProgramCache<Any>(2)
        val first = cache.obtain("lens", "source A") { Any() }
        val second = cache.obtain("lens", "source B") { Any() }
        assertNotSame(first, second)
        assertSame(first, cache.obtain("lens", "source A") { error("cache miss") })
    }

    @Test fun leastRecentlyUsedProgramIsEvicted() {
        val cache = ShaderProgramCache<Any>(2)
        val first = cache.obtain("a", "A") { Any() }
        val second = cache.obtain("b", "B") { Any() }
        cache.obtain("a", "A") { error("cache miss") }
        cache.obtain("c", "C") { Any() }
        assertSame(first, cache.obtain("a", "A") { error("cache miss") })
        assertNotSame(second, cache.obtain("b", "B") { Any() })
    }

    @Test fun failedCompilationDoesNotEvictExistingEntry() {
        val cache = ShaderProgramCache<Any>(1)
        val first = cache.obtain("a", "A") { Any() }
        try {
            cache.obtain("b", "B") { error("compile failure") }
            fail("Expected failure")
        } catch (e: IllegalStateException) {
            assertEquals("compile failure", e.message)
        }
        assertSame(first, cache.obtain("a", "A") { error("cache miss") })
    }
}
