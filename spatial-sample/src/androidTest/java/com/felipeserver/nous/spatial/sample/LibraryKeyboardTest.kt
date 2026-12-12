package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
import android.os.SystemClock
import android.view.KeyEvent
import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Real hardware-key activation and focus return. RequestFocus only establishes
 * the starting item; subsequent navigation uses actual Android key events.
 * This is not a substitute for a human TalkBack review. */
@RunWith(AndroidJUnit4::class)
class LibraryKeyboardTest {
    @get:Rule val ui = createAndroidComposeRule<LibraryActivity>()
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private var originalTouchMode: Boolean? = null

    @After fun restoreInputMode() {
        originalTouchMode?.let { instrumentation.setInTouchMode(it) }
    }

    private fun key(code: Int) {
        instrumentation.sendKeyDownUpSync(code)
        instrumentation.waitForIdleSync()
        ui.waitForIdle()
    }

    private fun capture(name: String) {
        ui.waitForIdle()
        SystemClock.sleep(450)
        val image = checkNotNull(instrumentation.uiAutomation.takeScreenshot())
        val dir = File(instrumentation.targetContext.filesDir, "library-keyboard-review").apply { mkdirs() }
        try {
            File(dir, "$name.png").outputStream().use { check(image.compress(Bitmap.CompressFormat.PNG, 100, it)) }
        } finally { image.recycle() }
    }

    @Test fun keyboardEntersTogglesAndReturnsFocus() {
        ui.onNodeWithTag("library-settings").performClick()
        ui.onNodeWithText("Claro", substring = false).performScrollTo().performClick()
        ui.onNodeWithText("Concluir", substring = false).performClick()
        ui.onNode(hasSetTextAction()).performTextReplacement("chave")
        val row = ui.onNodeWithTag("library-entry-G32")
        ui.onNodeWithTag("library-list").performScrollToKey("G32")
        originalTouchMode = ui.runOnIdle { ui.activity.window.decorView.isInTouchMode }
        key(KeyEvent.KEYCODE_TAB)
        ui.waitUntil(5_000) { !ui.runOnIdle { ui.activity.window.decorView.isInTouchMode } }
        row.performSemanticsAction(SemanticsActions.RequestFocus) { request ->
            assertTrue("Row accepts real keyboard focus", request())
        }
        row.assertIsFocused()
        capture("light-row-focused")
        key(KeyEvent.KEYCODE_ENTER)
        ui.onNodeWithTag("library-detail-G32").assertExists()
        val toggle = ui.onNodeWithTag("library-switch")
        var found = false
        for (i in 0..12) {
            if (ui.onAllNodes(hasTestTag("library-switch") and isFocused()).fetchSemanticsNodes().size == 1) {
                found = true
                break
            }
            key(KeyEvent.KEYCODE_TAB)
        }
        assertTrue("Tab must reach the actual interruptor", found)
        toggle.assertIsFocused().assertIsOff()
        key(KeyEvent.KEYCODE_SPACE)
        toggle.assertIsFocused().assertIsOn()
        capture("light-switch-focused-on")
        key(KeyEvent.KEYCODE_BACK)
        ui.onNode(hasSetTextAction()).assertTextContains("chave")
        ui.waitUntil(5_000) {
            ui.onAllNodes(hasTestTag("library-entry-G32") and isFocused()).fetchSemanticsNodes().size == 1
        }
        row.assertIsFocused()
        capture("light-row-returned")
        key(KeyEvent.KEYCODE_ENTER)
        toggle.assertIsOn()
    }
}
