package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Logical Compose-clock samples of the existing neutral selection fixture.
 * Not real-time input latency, device FPS or GPU performance evidence. */
@RunWith(AndroidJUnit4::class)
class LivingSelectionClockTest {
    @get:Rule val ui = createAndroidComposeRule<LivingSelectionReviewActivity>()
    private fun choice(id: String) = ui.onNodeWithTag("p0-living-choice-$id")

    private fun assertCenteredLabels() {
        for ((id, text) in listOf("all" to "Todos", "read" to "Lidos", "saved" to "Salvos")) {
            val cell = choice(id).fetchSemanticsNode().boundsInRoot
            val label = ui.onNode(hasText(text, substring = false) and
                hasAnyAncestor(hasTestTag("p0-living-choice-$id")), useUnmergedTree = true)
                .assertIsDisplayed().fetchSemanticsNode().boundsInRoot
            check(kotlin.math.abs(cell.center.x - label.center.x) <= 1.5f) {
                "Label $id is not centered: cell=$cell label=$label"
            }
        }
    }

    private fun capture(variant: Int, label: String, start: Long, directory: File) {
        assertCenteredLabels()
        val node = ui.onNodeWithTag("p0-factor-interaction-$variant").assertIsDisplayed()
        val bitmap = node.captureToImage().asAndroidBitmap()
        File(directory, "variant-$variant-$label.png").outputStream().use {
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
        bitmap.recycle()
        // Capture the actual untouched option, not an estimated strip that also includes text.
        val untouched = choice("read").assertIsNotSelected().assertIsDisplayed()
            .captureToImage().asAndroidBitmap()
        File(directory, "variant-$variant-$label-option.png").outputStream().use {
            check(untouched.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
        untouched.recycle()
        File(directory, "variant-$variant-$label.txt").writeText(
            (ui.mainClock.currentTime - start).toString())
    }

    private fun verifyInterruptedSelection(variant: Int, directory: File) {
        // Real touch down/cancel, then reverse an in-flight semantic selection.
        // Keep the original clock captures intact; interruption has its own phases.
        val start = ui.mainClock.currentTime
        choice("all").assertIsSelected()
        choice("all").performTouchInput { down(center) }
        ui.mainClock.advanceTimeBy(160)
        choice("all").assertIsSelected()
        capture(variant, "pressed-selected", start, directory)
        choice("all").performTouchInput { cancel() }
        ui.mainClock.advanceTimeBy(512)
        choice("all").assertIsSelected()
        capture(variant, "cancelled-selected", start, directory)
        choice("saved").performTouchInput { down(center) }
        ui.mainClock.advanceTimeBy(160)
        choice("all").assertIsSelected()
        choice("saved").assertIsNotSelected()
        capture(variant, "pressed-unselected", start, directory)
        choice("saved").performTouchInput { cancel() }
        ui.mainClock.advanceTimeBy(512)
        choice("all").assertIsSelected()
        choice("saved").assertIsNotSelected()
        capture(variant, "cancelled-unselected", start, directory)
        choice("saved").performClick()
        ui.mainClock.advanceTimeBy(32)
        choice("saved").assertIsSelected()
        capture(variant, "forward", start, directory)
        choice("all").performClick()
        ui.mainClock.advanceTimeBy(32)
        choice("all").assertIsSelected()
        choice("saved").assertIsNotSelected()
        capture(variant, "reversing", start, directory)
        ui.mainClock.advanceTimeBy(512)
        choice("all").assertIsSelected()
        choice("saved").assertIsNotSelected()
        capture(variant, "reversed-settled", start, directory)
    }

    @Test fun compareSelectionAtControlledClockOffsets() {
        val directory = File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir,
            "clock-motion").apply { mkdirs() }
        val variants = listOf("A · Imediata", "B · Contínua", "C · Tátil")
        try {
            for (variant in variants.indices) {
                if (variant > 0) {
                    ui.onNodeWithText(variants[variant-1]).performScrollTo().performClick()
                    ui.onNodeWithText(variants[variant]).performClick()
                }
                ui.onNodeWithTag("p0-factor-interaction-$variant").performScrollTo().assertIsDisplayed()
                choice("all").assertHeightIsAtLeast(48.dp).performClick().assertIsSelected()
                choice("saved").assertIsNotSelected()
                ui.waitForIdle()
                ui.mainClock.autoAdvance = false
                val start = ui.mainClock.currentTime
                capture(variant, "before", start, directory)
                // Repeat at the same logical clock tick to detect capture instability.
                capture(variant, "before-repeat", start, directory)
                // Semantics click isolates indicator transition from pointer ripple.
                choice("saved").performClick()
                ui.mainClock.advanceTimeBy(32)
                choice("saved").assertIsSelected()
                choice("all").assertIsNotSelected()
                capture(variant, "early", start, directory)
                ui.mainClock.advanceTimeBy(80)
                capture(variant, "middle", start, directory)
                ui.mainClock.advanceTimeBy(400)
                choice("saved").assertIsSelected()
                capture(variant, "settled", start, directory)
                if (variant != 0) {
                    choice("all").performClick()
                    ui.mainClock.advanceTimeBy(512)
                    verifyInterruptedSelection(variant, directory)
                }
                ui.mainClock.autoAdvance = true
                ui.waitForIdle()
            }
        } finally {
            ui.mainClock.autoAdvance = true
        }
    }
}
