package com.felipeserver.nous.spatial.sample

import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.core.view.ViewCompat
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

    private fun capture(name: String) {
        ui.waitForIdle()
        val bitmap = ui.onNodeWithTag("sample-library-root").captureToImage().asAndroidBitmap()
        val directory = File(instrumentation.targetContext.filesDir, "adaptive-review")
        check(directory.isDirectory || directory.mkdirs())
        File(directory, "$name.png").outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }

    @Test fun searchSwitchAndNavigationAtRealConfiguration() {
        val label = requireNotNull(args.getString("matrix"))
        val expectedWidth = requireNotNull(args.getString("width")).toInt()
        val expectedScale = requireNotNull(args.getString("font")).toFloat()
        val landscape = args.getString("landscape") == "true"
        val rail = args.getString("rail") == "true"
        val split = args.getString("split") == "true"
        val config = ui.activity.resources.configuration
        assertEquals(expectedScale, config.fontScale, .02f)
        assertEquals(if (landscape) Configuration.ORIENTATION_LANDSCAPE else Configuration.ORIENTATION_PORTRAIT, config.orientation)
        assertTrue("Expected display width near $expectedWidth, got ${config.screenWidthDp}",
            kotlin.math.abs(config.screenWidthDp - expectedWidth) <= 48)
        val nav = if (rail) "library-navigation-rail" else "library-navigation-bottom"
        ui.onNodeWithTag(nav).assertIsDisplayed()
        ui.onNodeWithTag(if (rail) "library-navigation-bottom" else "library-navigation-rail").assertDoesNotExist()
        for (id in listOf("library", "examples", "lab")) target("library-nav-" + id)

        ui.onNodeWithTag("library-settings").performClick()
        ui.onNodeWithText("Claro", substring = false).performScrollTo().performClick()
        if (args.getString("rtl") == "true") {
            ui.onNodeWith(hasAnyAncestor(hasTestTag("library-direction")) and hasClickAction())
                .performScrollTo().performClick()
            ui.onNodeWithText("RTL", substring = false).performClick()
        }
        ui.onNodeWithText("Concluir", substring = false).performClick()
        ui.waitForIdle()
        if (args.getString("rtl") == "true" && rail) {
            val navBounds = ui.onNodeWithTag(nav).fetchSemanticsNode().boundsInRoot
            val listBounds = ui.onNodeWithTag("library-list").fetchSemanticsNode().boundsInRoot
            assertTrue("RTL rail should be to the right of content", navBounds.left >= listBounds.right - 1)
        }
        capture("$label-light-list")
        ui.onNode(hasSetTextAction()).performTextReplacement("chave")
        // Text replacement can leave IME open on some builds. Back dismisses
        // only that window before the destination is exercised.
        var ime = false
        instrumentation.runOnMainSync {
            ime = ViewCompat.getRootWindowInsets(ui.activity.window.decorView)
                ?.isVisible(WindowInsetsCompat.Type.ime()) == true
        }
        if (ime) instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
        ui.waitForIdle()
        ui.onNodeWithTag("library-list").performScrollToKey("G32")
        ui.onNodeWithTag("library-entry-G32").assertIsDisplayed().performClick()
        if (split) ui.onNodeWithTag("library-split").assertIsDisplayed()
        else ui.onNodeWithTag("library-split").assertDoesNotExist()
        val toggle = ui.onNodeWithTag("library-switch")
        toggle.performScrollTo().assertIsOff()
        target("library-switch")
        toggle.performClick().assertIsOn()
        capture("$label-light-detail")
        ui.activityRule.scenario.recreate()
        ui.onNodeWithTag("library-switch").assertIsOn()
        ui.onNodeWithTag("library-settings").performClick()
        ui.onNodeWithText("Escuro", substring = false).performScrollTo().performClick()
        ui.onNodeWithText("Concluir", substring = false).performClick()
        ui.onNodeWithTag("library-switch").performScrollTo().assertIsOn()
        capture("$label-dark-detail")
        ui.onNodeWithText("Voltar", substring = false).performClick()
        ui.onNode(hasSetTextAction()).assertTextContains("chave")
        ui.onNodeWithTag("library-list").performScrollToKey("G32")
        ui.onNodeWithTag("library-entry-G32").assertIsDisplayed()
        capture("$label-dark-list")
        val directory = File(instrumentation.targetContext.filesDir, "adaptive-review")
        File(directory, "$label.txt").writeText("widthDp=${config.screenWidthDp}\nheightDp=${config.screenHeightDp}\nfontScale=${config.fontScale}\norientation=${config.orientation}\nrail=$rail\nsplit=$split\n")
    }
}
