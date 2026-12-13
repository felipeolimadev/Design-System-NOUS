package com.felipeserver.nous.spatial.sample

import android.content.res.Configuration
import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Real emulator display overrides are applied before Activity launch by the
 * host runner. The measured layout, not a simulated width, is exercised. */
@RunWith(AndroidJUnit4::class)
class LibraryAdaptiveTest {
    @get:Rule val ui = createAndroidComposeRule<LibraryActivity>()
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val args get() = InstrumentationRegistry.getArguments()

    private fun target(tag: String) {
        val node = ui.onNodeWithTag(tag).assertIsDisplayed().fetchSemanticsNode()
        val density = ui.activity.resources.displayMetrics.density
        val bounds = node.boundsInRoot
        assertTrue("$tag width", bounds.width + 1 >= 48 * density)
        assertTrue("$tag height", bounds.height + 1 >= 48 * density)
        assertTrue("$tag clipped horizontally", bounds.width + 1 >= node.size.width)
        assertTrue("$tag clipped vertically", bounds.height + 1 >= node.size.height)
    }

    private fun imeVisible(): Boolean {
        var visible = false
        instrumentation.runOnMainSync {
            visible = ViewCompat.getRootWindowInsets(ui.activity.window.decorView)
                ?.isVisible(WindowInsetsCompat.Type.ime()) == true
        }
        return visible
    }

    private fun awaitFullHeight(expected: Int) {
        val deadline = SystemClock.uptimeMillis() + 15_000
        var stableSince = 0L
        while (SystemClock.uptimeMillis() < deadline) {
            ui.waitForIdle()
            val height = ui.onNodeWithTag("sample-library-root").fetchSemanticsNode().size.height
            if (!imeVisible() && height == expected) {
                if (stableSince == 0L) stableSince = SystemClock.uptimeMillis()
                if (SystemClock.uptimeMillis() - stableSince >= 600) return
            } else stableSince = 0L
            SystemClock.sleep(100)
        }
        val actual = ui.onNodeWithTag("sample-library-root").fetchSemanticsNode().size.height
        throw AssertionError("IME/layout did not settle: expected=$expected actual=$actual imeVisible=${imeVisible()}")
    }

    private fun capture(name: String, expectedHeight: Int? = null): Int {
        val directory = File(instrumentation.targetContext.filesDir, "adaptive-review")
        check(directory.isDirectory || directory.mkdirs())
        val deadline = SystemClock.uptimeMillis() + 15_000
        do {
            ui.waitForIdle()
            val bitmap = ui.onNodeWithTag("sample-library-root").captureToImage().asAndroidBitmap()
            if (!imeVisible() && (expectedHeight == null || bitmap.height == expectedHeight)) {
                File(directory, "$name.png").outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
                val height = bitmap.height
                bitmap.recycle()
                return height
            }
            bitmap.recycle()
            SystemClock.sleep(200)
        } while (SystemClock.uptimeMillis() < deadline)
        throw AssertionError("Could not capture full-height $name")
    }

    @Test fun searchSwitchAndNavigationAtRealConfiguration() {
        val label = requireNotNull(args.getString("matrix"))
        val expectedWidth = requireNotNull(args.getString("width")).toInt()
        val expectedScale = requireNotNull(args.getString("font")).toFloat()
        val landscape = args.getString("landscape") == "true"
        val rail = args.getString("rail") == "true"
        val split = args.getString("split") == "true"
        val expectedOrientation = if (landscape) Configuration.ORIENTATION_LANDSCAPE else Configuration.ORIENTATION_PORTRAIT
        // The activity may receive configuration asynchronously after launch.
        ui.waitUntil(15_000) {
            val current = ui.activity.resources.configuration
            current.orientation == expectedOrientation &&
                kotlin.math.abs(current.screenWidthDp - expectedWidth) <= 48 &&
                kotlin.math.abs(current.fontScale - expectedScale) <= .02f
        }
        val config = Configuration(ui.activity.resources.configuration)
        assertEquals(expectedScale, config.fontScale, .02f)
        assertEquals(if (landscape) Configuration.ORIENTATION_LANDSCAPE else Configuration.ORIENTATION_PORTRAIT, config.orientation)
        assertTrue("Expected display width near $expectedWidth, got ${config.screenWidthDp}",
            kotlin.math.abs(config.screenWidthDp - expectedWidth) <= 48)
        val nav = if (rail) "library-navigation-rail" else "library-navigation-bottom"
        ui.onNodeWithTag(nav).assertIsDisplayed()
        ui.onNodeWithTag(if (rail) "library-navigation-bottom" else "library-navigation-rail").assertDoesNotExist()
        fun verifyNavigationLabels() {
            val horizontalScroll = SemanticsMatcher.keyIsDefined(SemanticsProperties.HorizontalScrollAxisRange)
            val navigationScrolls = ui.onAllNodes(hasTestTag(nav) and horizontalScroll, useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
            for ((id, label) in listOf("library" to "Biblioteca", "examples" to "Exemplos", "lab" to "Laboratório")) {
                val tag = "library-nav-" + id
                if (navigationScrolls) ui.onNodeWithTag(tag).performScrollTo()
                target(tag)
                val text = ui.onNode(hasText(label) and hasAnyAncestor(hasTestTag(tag)), useUnmergedTree = true)
                val layouts = mutableListOf<TextLayoutResult>()
                text.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { read -> check(read(layouts)) }
                val layout = layouts.single()
                val node = text.assertIsDisplayed().fetchSemanticsNode()
                val visible = node.boundsInRoot.width
                val glyphs = label.indices.map(layout::getBoundingBox)
                // Center-aligned glyphs include the paragraph offset. The
                // Compose node reports the visual width after that offset.
                val glyphWidth = glyphs.maxOf { it.right } - glyphs.minOf { it.left }
                check(layout.lineCount == 1 && layout.getLineEnd(0, visibleEnd = true) == label.length &&
                    glyphWidth <= visible + 1f && node.size.width <= visible + 1f) {
                    "Clipped destination $id: visible=$visible layout=${layout.size} lines=${layout.lineCount} glyphs=$glyphs"
                }
            }
            if (navigationScrolls) ui.onNodeWithTag("library-nav-library").performScrollTo()
        }
        verifyNavigationLabels()

        ui.onNodeWithTag("library-settings").performClick()
        ui.onNodeWithText("Claro", substring = false).performScrollTo().performClick()
        if (args.getString("rtl") == "true") {
            ui.onNode(hasAnyAncestor(hasTestTag("library-direction")) and hasClickAction())
                .performScrollTo().performClick()
            ui.onNodeWithText("RTL", substring = false).performClick()
        }
        ui.onNodeWithText("Concluir", substring = false).performClick()
        ui.waitForIdle()
        if (args.getString("rtl") == "true") verifyNavigationLabels()
        if (args.getString("rtl") == "true" && rail) {
            val navBounds = ui.onNodeWithTag(nav).fetchSemanticsNode().boundsInRoot
            val listBounds = ui.onNodeWithTag("library-list").fetchSemanticsNode().boundsInRoot
            assertTrue("RTL rail should be to the right of content", navBounds.left >= listBounds.right - 1)
        }
        val fullHeight = ui.onNodeWithTag("sample-library-root").fetchSemanticsNode().size.height
        awaitFullHeight(fullHeight)
        val fullBitmapHeight = capture("$label-light-list")
        ui.onNode(hasSetTextAction()).performTextReplacement("chave")
        ui.onNode(hasSetTextAction()).assertTextContains("chave")
        // Explicitly dismiss the platform IME through its window controller.
        // This is the matrix's layout setup, not a claim about native Back.
        // LibraryJourneyTest and RecorderJourneyTest retain native interaction.
        instrumentation.runOnMainSync {
            WindowCompat.getInsetsController(ui.activity.window, ui.activity.window.decorView)
                .hide(WindowInsetsCompat.Type.ime())
        }
        awaitFullHeight(fullHeight)
        ui.onNodeWithTag("library-list").performScrollToKey("G32")
        ui.waitForIdle()
        ui.onNodeWithTag("library-entry-G32").assertIsDisplayed().performClick()
        if (split) ui.onNodeWithTag("library-split").assertIsDisplayed()
        else ui.onNodeWithTag("library-split").assertDoesNotExist()
        val toggle = ui.onNodeWithTag("library-switch")
        toggle.performScrollTo().assertIsOff()
        target("library-switch")
        toggle.performClick().assertIsOn()
        capture("$label-light-detail", fullBitmapHeight)
        ui.activityRule.scenario.recreate()
        ui.onNodeWithTag("library-switch").assertIsOn()
        ui.onNodeWithTag("library-settings").performClick()
        ui.onNodeWithText("Escuro", substring = false).performScrollTo().performClick()
        ui.onNodeWithText("Concluir", substring = false).performClick()
        ui.onNodeWithTag("library-switch").performScrollTo().assertIsOn()
        capture("$label-dark-detail", fullBitmapHeight)
        ui.onNodeWithText("Voltar", substring = false).performClick()
        ui.onNode(hasSetTextAction()).assertTextContains("chave")
        ui.onNodeWithTag("library-list").performScrollToKey("G32")
        ui.onNodeWithTag("library-entry-G32").assertIsDisplayed()
        capture("$label-dark-list", fullBitmapHeight)
        val directory = File(instrumentation.targetContext.filesDir, "adaptive-review")
        File(directory, "$label.txt").writeText("widthDp=${config.screenWidthDp}\nheightDp=${config.screenHeightDp}\nfontScale=${config.fontScale}\norientation=${config.orientation}\nrail=$rail\nsplit=$split\n")
    }
}
