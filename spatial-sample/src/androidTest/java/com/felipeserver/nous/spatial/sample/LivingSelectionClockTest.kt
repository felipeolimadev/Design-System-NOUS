package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
import android.os.SystemClock
import android.view.ViewConfiguration
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.math.roundToInt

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
        val option = choice("read").assertIsNotSelected().assertIsDisplayed()
        val untouched = option.captureToImage().asAndroidBitmap()
        File(directory, "variant-$variant-$label-option.png").outputStream().use {
            check(untouched.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
        untouched.recycle()
        if (variant == 0 && label in listOf("before", "early", "settled", "cancelled-selected")) {
            captureDisplayOption(option, label, directory)
        }
        File(directory, "variant-$variant-$label.txt").writeText(
            (ui.mainClock.currentTime - start).toString())
    }

    private fun captureDisplayOption(option: SemanticsNodeInteraction, label: String, directory: File) {
        val bounds = option.fetchSemanticsNode().boundsInWindow
        val text = ui.onNode(hasText("Lidos", substring = false) and
            hasAnyAncestor(hasTestTag("p0-living-choice-read")), useUnmergedTree = true)
        val node = text.fetchSemanticsNode()
        val layouts = mutableListOf<TextLayoutResult>()
        text.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { read -> check(read(layouts)) }
        val layout = layouts.single()
        val glyphs = layout.layoutInput.text.indices.map(layout::getBoundingBox)
        File(directory, "variant-0-$label-label-layout.txt").writeText(
            "window=${node.boundsInWindow}\nsize=${layout.size}\nbaseline=${layout.firstBaseline}\nglyphs=$glyphs\n")
        val origin = ui.runOnIdle {
            val window = IntArray(2).also(ui.activity.window.decorView::getLocationInWindow)
            val display = IntArray(2).also(ui.activity.window.decorView::getLocationOnScreen)
            Pair(display[0] - window[0], display[1] - window[1])
        }
        val screen = checkNotNull(InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot())
        try {
            val x = bounds.left.roundToInt() + origin.first
            val y = bounds.top.roundToInt() + origin.second
            val width = bounds.right.roundToInt() + origin.first - x
            val height = bounds.bottom.roundToInt() + origin.second - y
            val crop = Bitmap.createBitmap(screen, x, y, width, height)
            try {
                File(directory, "variant-0-$label-display-option.png").outputStream().use {
                    check(crop.compress(Bitmap.CompressFormat.PNG, 100, it))
                }
                File(directory, "variant-0-$label-display-option.txt").writeText("$x,$y,$width,$height")
            } finally {
                if (crop !== screen) crop.recycle()
            }
        } finally { screen.recycle() }
    }

    private fun holdChoice(id: String) {
        choice(id).performTouchInput { down(center) }
        // Native clickable inside a scroll container waits through the tap
        // timeout before emitting Press; the Compose clock then drives paint.
        SystemClock.sleep(ViewConfiguration.getTapTimeout().toLong() + 40L)
        ui.mainClock.advanceTimeBy(160)
    }

    private fun verifyImmediateContact(directory: File) {
        val start = ui.mainClock.currentTime
        val all = choice("all").assertIsSelected()
        val rest = all.captureToImage().asAndroidBitmap()
        holdChoice("all")
        val pressed = all.captureToImage().asAndroidBitmap()
        capture(0, "pressed-selected", start, directory)
        all.performTouchInput { cancel() }
        ui.mainClock.advanceTimeBy(192)
        val restored = all.assertIsSelected().captureToImage().asAndroidBitmap()
        try {
            check(rest.width == pressed.width && rest.height == pressed.height)
            val margin = (ui.activity.resources.displayMetrics.density * 2).toInt()
            var interiorChanges = 0
            var marginChanges = 0
            for (y in 0 until rest.height) for (x in 0 until rest.width) {
                if (rest.getPixel(x, y) == pressed.getPixel(x, y)) continue
                if (x < margin || x >= rest.width - margin || y < margin || y >= rest.height - margin) marginChanges++
                else interiorChanges++
            }
            check(interiorChanges > 0 && marginChanges == 0) {
                "Immediate contact changed $interiorChanges inner pixels and $marginChanges margin pixels"
            }
            check(rest.sameAs(restored)) { "Immediate variant retained a pixel change after cancellation" }
        } finally {
            rest.recycle()
            pressed.recycle()
            restored.recycle()
        }
        capture(0, "cancelled-selected", start, directory)
    }

    private fun verifyInterruptedSelection(variant: Int, directory: File) {
        // Real touch down/cancel, then reverse an in-flight semantic selection.
        // Keep the original clock captures intact; interruption has its own phases.
        val start = ui.mainClock.currentTime
        choice("all").assertIsSelected()
        holdChoice("all")
        choice("all").assertIsSelected()
        capture(variant, "pressed-selected", start, directory)
        choice("all").performTouchInput { cancel() }
        ui.mainClock.advanceTimeBy(512)
        choice("all").assertIsSelected()
        capture(variant, "cancelled-selected", start, directory)
        holdChoice("saved")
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
                choice("all").performClick()
                ui.mainClock.advanceTimeBy(512)
                if (variant == 0) verifyImmediateContact(directory)
                else verifyInterruptedSelection(variant, directory)
                ui.mainClock.autoAdvance = true
                ui.waitForIdle()
            }
        } finally {
            ui.mainClock.autoAdvance = true
        }
    }
}
