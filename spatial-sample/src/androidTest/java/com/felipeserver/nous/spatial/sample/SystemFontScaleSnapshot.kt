package com.felipeserver.nous.spatial.sample

import android.util.Log
import android.os.SystemClock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

/** Observe the actual Android configuration and persisted setting together.
 * Recreating before delivery may reapply the old Configuration. Never
 * silently accept a different scale or repeat a failed test. */
internal fun awaitSystemFontScale(
    expected: Float,
    shell: (String) -> String,
    settle: () -> Unit,
    actualScale: () -> Float,
    allowAbsent: Boolean = false
) {
    val deadline = SystemClock.uptimeMillis() + 20_000
    var stableSince = 0L
    var actual = Float.NaN
    var stored = ""
    while (SystemClock.uptimeMillis() < deadline) {
        settle()
        actual = actualScale()
        stored = shell("settings get system font_scale").trim()
        val numeric = stored.toFloatOrNull()
        val storedOk = (numeric != null && kotlin.math.abs(numeric - expected) <= .02f) ||
            (allowAbsent && stored == "null")
        if (storedOk && kotlin.math.abs(actual - expected) <= .02f) {
            if (stableSince == 0L) stableSince = SystemClock.uptimeMillis()
            if (SystemClock.uptimeMillis() - stableSince >= 600) return
        } else stableSince = 0L
        SystemClock.sleep(100)
    }
    throw AssertionError("System font scale did not stabilize: expected=$expected actual=$actual stored=$stored")
}

/**
 * Emulator font-scale settings can be materialized by the Android framework
 * when a configuration is reapplied. Restore the original effective scale
 * before trying to remove a key that did not exist at test entry.
 */
internal class SystemFontScaleSnapshot private constructor(
    private val storedValue: String?,
    private val effectiveScale: Float
) {
    companion object {
        private fun stored(shell: (String) -> String): String? =
            shell("settings list system").lineSequence()
                .map { it.trim() }
                .firstOrNull { it.startsWith("font_scale=") }
                ?.substringAfter("font_scale=")

        fun record(shell: (String) -> String, effectiveScale: Float): SystemFontScaleSnapshot {
            require(effectiveScale.isFinite() && effectiveScale > 0f)
            val value = stored(shell)
            if (value != null) {
                val parsed = value.toFloatOrNull()
                check(parsed != null && parsed.isFinite() && parsed > 0f) {
                    "Invalid stored font_scale: $value"
                }
                assertEquals("Initial stored and effective scale differ", parsed, effectiveScale, 0.02f)
            }
            return SystemFontScaleSnapshot(value, effectiveScale)
        }
    }

    fun restore(shell: (String) -> String, settle: () -> Unit, recreate: () -> Unit, actualScale: () -> Float) {
        // Deleting directly after a 200% test can leave the active Android
        // configuration enlarged. First restore the known original scale.
        shell("settings put system font_scale ${storedValue ?: effectiveScale.toString()}")
        awaitSystemFontScale(effectiveScale, shell, settle, actualScale)
        recreate()
        awaitSystemFontScale(effectiveScale, shell, settle, actualScale)
        assertEquals("Effective font scale was not restored", effectiveScale, actualScale(), 0.02f)

        if (storedValue != null) {
            assertEquals("Original explicit font_scale was not restored", storedValue, stored(shell))
            return
        }

        shell("settings delete system font_scale")
        awaitSystemFontScale(effectiveScale, shell, settle, actualScale, allowAbsent = true)
        recreate()
        awaitSystemFontScale(effectiveScale, shell, settle, actualScale, allowAbsent = true)
        assertEquals("Effective scale changed after removing font_scale", effectiveScale, actualScale(), 0.02f)
        val finalValue = stored(shell)
        if (finalValue != null) {
            // An absent key may be recreated by the OS with the effective
            // default. Accept only the same numeric value, never a leaked test scale.
            val parsed = finalValue.toFloatOrNull()
            assertTrue("Unexpected materialized font_scale: $finalValue",
                parsed != null && parsed.isFinite() && parsed > 0f &&
                    kotlin.math.abs(parsed - effectiveScale) <= 0.0001f)
            Log.i("NousFontScale", "Original font_scale absent; restored effective scale $effectiveScale; framework materialized $finalValue")
            println("NOUS_FONT_SCALE_RESTORE absent-to-explicit original=$effectiveScale final=$finalValue")
        } else {
            println("NOUS_FONT_SCALE_RESTORE absent-to-absent original=$effectiveScale")
        }
    }
}
