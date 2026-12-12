package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
import android.os.SystemClock
import android.view.KeyEvent
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class LibraryJourneyTest {
    @get:Rule val ui = createAndroidComposeRule<LibraryActivity>()

    private fun theme(label: String) {
        ui.onNodeWithTag("library-settings").performClick()
        ui.onNodeWithText(label, substring = false).performClick()
        ui.onNodeWithText("Concluir", substring = false).performClick()
        ui.waitForIdle()
    }

    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()

    // The Compose rule is attached to LibraryActivity. When the recorder is a
    // separate foreground Activity, assert the real lifecycle and accessibility
    // tree using instrumentation rather than querying an inactive Compose root.
    private fun awaitNative(label: String, condition: () -> Boolean) {
        val deadline = SystemClock.uptimeMillis() + 15_000
        while (SystemClock.uptimeMillis() < deadline) {
            instrumentation.waitForIdleSync()
            if (condition()) return
            SystemClock.sleep(100)
        }
        throw AssertionError(label)
    }

    private fun resumed(type: Class<*>): Boolean {
        var found = false
        instrumentation.runOnMainSync {
            found = ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED)
                .any { type.isInstance(it) && it.hasWindowFocus() }
        }
        return found
    }

    private fun imeVisible(): Boolean {
        var visible = false
        val decor = ui.activity.window.decorView
        instrumentation.runOnMainSync {
            visible = ViewCompat.getRootWindowInsets(decor)
                ?.isVisible(WindowInsetsCompat.Type.ime()) == true
        }
        return visible
    }

    private fun awaitImeClosed() {
        awaitNative("Keyboard must be dismissed before capturing a detail") { !imeVisible() }
        ui.waitForIdle()
    }

    private fun recorderVisible(): Boolean {
        if (!resumed(ContinuousCatalogueActivity::class.java)) return false
        val root = instrumentation.uiAutomation.rootInActiveWindow ?: return false
        return root.packageName?.toString() == instrumentation.targetContext.packageName &&
            root.findAccessibilityNodeInfosByText("NOUS / CATÁLOGO").any { it.isVisibleToUser }
    }

    private fun capture(name: String) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val bitmap = ui.onNodeWithTag("sample-library-root").captureToImage().asAndroidBitmap()
        val directory = File(context.filesDir, "library-review")
        check(directory.isDirectory || directory.mkdirs())
        File(directory, "$name.png").outputStream().use {
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun searchToggleThemeRecreateAndReturn() {
        assertEquals("chave selecao", librarySearchKey("CHAVE seleção"))
        theme("Claro")
        awaitImeClosed()
        val fullHeight = ui.onNodeWithTag("sample-library-root").fetchSemanticsNode().size.height
        capture("light-library")
        ui.onNode(hasSetTextAction()).performTextInput("chave")
        ui.onNodeWithTag("library-entry-G32").assertIsDisplayed().performClick()
        ui.onNodeWithTag("library-switch").assertIsOff().performClick().assertIsOn()
        ui.onNodeWithText("Estado atual: ligado").assertExists()
        awaitImeClosed()
        ui.waitUntil(10_000) { ui.onNodeWithTag("sample-library-root").fetchSemanticsNode().size.height == fullHeight }
        capture("light-switch")
        theme("Escuro")
        ui.onNodeWithTag("library-switch").assertIsOn()
        awaitImeClosed()
        assertEquals(fullHeight, ui.onNodeWithTag("sample-library-root").fetchSemanticsNode().size.height)
        capture("dark-switch")
        ui.activityRule.scenario.recreate()
        ui.onNodeWithTag("library-switch").assertIsOn()
        ui.onNodeWithText("Voltar", substring = false).performClick()
        ui.onNode(hasSetTextAction()).assertTextContains("chave")
        ui.onNodeWithTag("library-entry-G32").assertIsDisplayed()
        ui.onNode(hasSetTextAction()).performTextClearance()
        if (imeVisible()) instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
        awaitImeClosed()
        ui.waitUntil(10_000) { ui.onNodeWithTag("sample-library-root").fetchSemanticsNode().size.height == fullHeight }
        capture("dark-library")
        ui.onNodeWithText("Laboratório", substring = false).performClick()
        ui.onNodeWithTag("library-recorder").assertIsDisplayed().performClick()
        awaitNative("Recorder must be the focused Activity with its real catalogue title") { recorderVisible() }
        assertTrue(resumed(ContinuousCatalogueActivity::class.java))
        instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
        awaitNative("Back must return to the existing LibraryActivity") { resumed(LibraryActivity::class.java) }
        ui.onNodeWithTag("library-recorder").assertIsDisplayed()
    }
}
