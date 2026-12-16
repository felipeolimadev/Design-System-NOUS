package com.nous.probe

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.OpticalResolution
import com.kyant.backdrop.captureExtent
import com.kyant.backdrop.logicalSpreadMultiplier
import com.nous.designsystem.ui.foundation.*
import com.nous.designsystem.ui.glass.*
import kotlin.test.*

/** Tests run in Kotlin/Wasm, against original Android source files. */
class FoundationProbeTest {
    @Test fun scopedSpacingContract() {
        val legacy = NousSpacing()
        assertEquals(18.dp, legacy.rowHorizontal)
        assertEquals(14.dp, legacy.fieldVertical)
        val compact = legacy.copy(rowMinHeight = 48.dp)
        val spacious = legacy.copy(rowMinHeight = 60.dp)
        assertNull(legacy.rowMinHeight)
        assertEquals(48.dp, compact.rowMinHeight)
        assertEquals(60.dp, spacious.rowMinHeight)
        assertFailsWith<IllegalArgumentException> { NousSpacing(rowMinHeight = 47.dp) }
    }

    @Test fun paletteResolutionContract() {
        val color = Color(0xFF416548)
        assertEquals(color, selectionAccent(color, Color.Black))
        assertEquals(Color.Black, selectionAccent(null, Color.Black))
        assertEquals(color, resolveFeedbackColor(null, null, color, Color.Black))
        assertEquals(Color.White, resolveFeedbackColor(Color.White, Color.Black, color, Color.Gray))
        assertFailsWith<IllegalArgumentException> { NousSelectionColors(toggle = Color.Transparent) }
    }

    @Test fun actionInkPrecedence() {
        assertEquals(Color.White, textActionInk(true, true, Color.Black, Color.Gray))
        assertEquals(Color.Black, textActionInk(false, true, Color.Black, Color.Gray))
        assertEquals(Color.Gray, textActionInk(true, false, Color.Black, Color.Gray))
        assertEquals(Color.Gray, textActionInk(false, false, Color.Black, Color.Gray))
    }

    @Test fun interactionContracts() {
        assertEquals(.70f, keyboardSliderTarget(.65f, 0f..1f, true)!!, .00001f)
        assertFalse(horizontalSliderIncrease(true, false))
        assertNull(keyboardSliderTarget(1f, 0f..1f, true))
        val moving = advanceToggleFraction(1f, -6.5742188f, 55f, true)
        val released = advanceToggleFraction(moving, -74.42578f, 55f, true)
        assertFalse(resolveToggleRelease(true, true, released))
        val key = ToggleKeyboardActivation()
        key.down(1L); key.down(1L)
        assertTrue(key.up(1L))
        assertFalse(key.up(1L))
        key.down(1L); key.cancel()
        assertFalse(key.up(1L))
    }

    @Test fun opticalTargetContractNotRendering() {
        assertEquals(IntSize(51, 50), OpticalResolution.Half.captureExtent(IntSize(101, 100)))
        assertEquals(IntSize(1, 1), OpticalResolution.Quarter.captureExtent(IntSize(1, 1)))
        assertEquals(16f, logicalSpreadMultiplier(.25f))
    }
}
