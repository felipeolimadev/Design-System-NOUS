package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.felipeserver.nous.designsystem.foundation.NousLightPalette
import com.felipeserver.nous.designsystem.foundation.NousDarkPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.math.abs
import kotlin.math.roundToInt

/** Real Sample rendering, actual device density, RTL and palette pigment.
 * The tags exist only on sample specimens, not on the production primitives. */
@RunWith(AndroidJUnit4::class)
class LibraryDividerTest {
    @get:Rule val ui = createAndroidComposeRule<LibraryActivity>()

    private val density get() = ui.activity.resources.displayMetrics.density
    private val requestedDensity get() = InstrumentationRegistry.getArguments().getString("dividerDensity")
    private val out get() = File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir,
        if (requestedDensity == "1.0") "divider-review-1x" else "divider-review").apply { mkdirs() }

    private fun verifyNode(tag: String, vertical: Boolean = false): SemanticsNodeInteraction {
        val item = ui.onNodeWithTag(tag).assertIsDisplayed()
        val node = item.fetchSemanticsNode()
        assertEquals("One dp rounded to device pixels", density.roundToInt(),
            if (vertical) node.size.width else node.size.height)
        item.assert(!hasClickAction()).assert(!SemanticsMatcher.keyIsDefined(SemanticsProperties.Focused))
        item.assert(!SemanticsMatcher.keyIsDefined(SemanticsProperties.ContentDescription))
        return item
    }
    private fun verifyHorizontal(dark: Boolean, rtl: Boolean) {
        val expected = (if (dark) NousDarkPalette else NousLightPalette).border.toArgb()
        val inset = (24 * density).roundToInt()
        for ((tag, start, end) in listOf(Triple("divider-full",0,0),
            Triple("divider-start",inset,0), Triple("divider-inner",inset,inset))) {
            val item = verifyNode(tag)
            val bitmap = item.captureToImage().asAndroidBitmap()
            try {
                val colored = (0 until bitmap.width).filter { x ->
                    bitmap.getPixel(x, bitmap.height / 2) == expected
                }
                val left = if (rtl) end else start
                val right = if (rtl) start else end
                assertTrue("$tag must contain real theme pigment", colored.isNotEmpty())
                assertTrue("$tag left inset expected=$left actual=${colored.first()}",
                    abs(colored.first() - left) <= 1)
                assertTrue("$tag right inset expected=$right actual=${bitmap.width-1-colored.last()}",
                    abs(bitmap.width-1-colored.last()-right) <= 1)
                assertTrue("$tag continuous line", colored.last()-colored.first()+1 == colored.size)
            } finally { bitmap.recycle() }
        }
    }
    private fun verifyVertical(dark: Boolean) {
        val item = verifyNode("divider-vertical", true)
        val expected = (if (dark) NousDarkPalette else NousLightPalette).border.toArgb()
        assertEquals((48*density).roundToInt(), item.fetchSemanticsNode().size.height)
        val bitmap = item.captureToImage().asAndroidBitmap()
        try {
            assertEquals(expected, bitmap.getPixel(bitmap.width/2, bitmap.height/2))
        } finally { bitmap.recycle() }
    }
    private fun settings(theme: String, rtl: Boolean? = null) {
        ui.onNodeWithTag("library-settings").performClick()
        ui.onNodeWithText(theme, substring = false).performScrollTo().performClick()
        if (rtl != null) {
            ui.onNode(hasAnyAncestor(hasTestTag("library-direction")) and hasClickAction())
                .performScrollTo().performClick()
            ui.onNodeWithText(if (rtl) "RTL" else "LTR", substring = false).performClick()
        }
        ui.onNodeWithText("Concluir", substring = false).performClick()
        ui.waitForIdle()
    }
    private fun capture(name: String) {
        ui.waitForIdle()
        val bitmap = ui.onNodeWithTag("sample-library-root").captureToImage().asAndroidBitmap()
        try { File(out, "$name.png").outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) } }
        finally { bitmap.recycle() }
    }
    private fun orientation(current: String, next: String) {
        val variant = hasAnyAncestor(hasTestTag("library-variant"))
        val inline = ui.onAllNodes(hasText(next, substring = false) and hasClickAction() and variant)
        if (inline.fetchSemanticsNodes().size == 1) inline[0].performScrollTo().performClick()
        else {
            ui.onNode(hasText(current, substring = false) and hasClickAction()).performScrollTo().performClick()
            ui.onNode(hasText(next, substring = false) and hasClickAction() and hasAnyAncestor(isPopup())).performClick()
        }
    }

    @Test fun dividerPixelGeometryDirectionThemesAndReset() {
        requestedDensity?.let { assertEquals("Actual display density", it.toFloat(), density, .001f) }
        settings("Claro", false)
        ui.onNode(hasSetTextAction()).performTextReplacement("NousDivider")
        ui.onNodeWithTag("library-entry-G25").assertIsDisplayed().performClick()
        verifyHorizontal(false, false)
        capture("light-horizontal-ltr")
        settings("Escuro")
        verifyHorizontal(true, false)
        capture("dark-horizontal-ltr")
        settings("Escuro", true)
        verifyHorizontal(true, true)
        capture("dark-horizontal-rtl")
        settings("Claro")
        verifyHorizontal(false, true)
        capture("light-horizontal-rtl")
        orientation("Horizontal", "Vertical")
        verifyVertical(false)
        capture("light-vertical")
        settings("Escuro")
        verifyVertical(true)
        capture("dark-vertical")
        orientation("Vertical", "Horizontal")
        verifyHorizontal(true, true)
        File(out, "density.txt").writeText("density=$density\n")
    }
}
