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

@RunWith(AndroidJUnit4::class)
class IconographyReviewTest {
    @get:Rule val ui = createAndroidComposeRule<IconographyReviewActivity>()

    private fun capture(tag: String, name: String, directory: File) {
        val node = ui.onNodeWithTag(tag, useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        val semantics = node.fetchSemanticsNode()
        val bounds = semantics.boundsInRoot
        check(bounds.width + 1f >= semantics.size.width && bounds.height + 1f >= semantics.size.height) {
            "Clipped icon specimen: $tag"
        }
        val bitmap = node.captureToImage().asAndroidBitmap()
        File(directory, "$name.png").outputStream().use {
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
        bitmap.recycle()
    }

    @Test fun originalGlyphSizesAndDirection() {
        val dir = File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir,
            "iconography-review").apply { mkdirs() }
        for (dark in listOf(false,true)) {
            val theme = if (dark) "dark" else "light"
            ui.runOnIdle { ui.activity.darkTheme = dark; ui.activity.rtl = false }
            for (group in listOf("navigation","commands","instrument")) {
                capture("icon-board-$group", "$theme-board-$group", dir)
            }
            for (glyph in listOf("Home","Search","Bookmark","Link","Add","Close","Check","More","Lens","Orbit","Adjust")) {
                for (size in listOf(16,20,24,32)) {
                    ui.onNodeWithTag("glyph-$glyph-$size", useUnmergedTree = true)
                        .performScrollTo().assertIsDisplayed().assertWidthIsEqualTo(size.dp)
                        .assertHeightIsEqualTo(size.dp)
                }
            }
            for (rtl in listOf(false,true)) {
                ui.runOnIdle { ui.activity.rtl = rtl }
                val direction = if (rtl) "rtl" else "ltr"
                for (glyph in listOf("back","search")) {
                    capture("glyph-$glyph", "$theme-$direction-$glyph", dir)
                }
            }
            val unsaved = ui.onNodeWithTag("icon-choice-unsaved")
            val saved = ui.onNodeWithTag("icon-choice-saved")
            unsaved.performScrollTo().assertHeightIsAtLeast(48.dp).performClick().assertIsSelected()
            saved.assertIsNotSelected()
            capture("icon-selection","$theme-unselected",dir)
            saved.assertHeightIsAtLeast(48.dp).performClick().assertIsSelected()
            unsaved.assertIsNotSelected()
            capture("icon-selection","$theme-selected",dir)
        }
    }
}
