package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
import android.os.SystemClock
import android.view.KeyEvent
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Real keyboard-focus semantics; preview-state forcing is deliberately avoided. */
@RunWith(AndroidJUnit4::class)
class CatalogueFocusTest {
    @get:Rule val ui = createAndroidComposeRule<ContinuousCatalogueActivity>()
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private var originalTouchMode: Boolean? = null

    @After fun restoreInputMode() {
        originalTouchMode?.let { instrumentation.setInTouchMode(it) }
    }

    private fun enterKeyboardMode() {
        originalTouchMode = ui.runOnIdle { ui.activity.window.decorView.isInTouchMode }
        // A clickable can refuse focus while Android/Compose is in touch mode.
        // Send a real hardware key to switch the platform input mode first.
        instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_TAB)
        instrumentation.waitForIdleSync()
        ui.waitUntil(5_000) { !ui.runOnIdle { ui.activity.window.decorView.isInTouchMode } }
    }

    private fun requestKeyboardFocus(node: SemanticsNodeInteraction) {
        node.performScrollTo().assertIsDisplayed().assertIsEnabled()
        node.performSemanticsAction(SemanticsActions.RequestFocus) { request ->
            assertTrue("Native focus request accepted", request())
        }
        ui.waitForIdle()
        node.assertIsFocused()
    }

    private fun show(id: String) {
        ui.onNodeWithTag("recording-catalogue").performScrollToKey(id)
        ui.onNodeWithTag("figma-master-" + id).assertIsDisplayed()
    }

    private fun inRow(id: String, matcher: SemanticsMatcher) =
        ui.onNode(matcher and hasAnyAncestor(hasTestTag("figma-master-" + id)))

    private fun capture(id: String, name: String) {
        ui.waitForIdle()
        instrumentation.waitForIdleSync()
        SystemClock.sleep(450)
        val bitmap = ui.onNodeWithTag("figma-master-" + id).assertIsDisplayed()
            .captureToImage().asAndroidBitmap()
        val directory = File(instrumentation.targetContext.filesDir, "catalogue-review")
        check(directory.isDirectory || directory.mkdirs())
        File(directory, "$name.png").outputStream().use {
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
        bitmap.recycle()
    }

    private fun verifyTheme(theme: String, buttonId: String, fieldId: String) {
        show(buttonId)
        val button = inRow(buttonId, hasText("Continuar") and hasClickAction() and SemanticsMatcher.keyIsDefined(SemanticsActions.RequestFocus))
        enterKeyboardMode()
        requestKeyboardFocus(button)
        capture(buttonId, "$theme-button-focused-actual")

        show(fieldId)
        val field = inRow(fieldId, hasSetTextAction() and SemanticsMatcher.keyIsDefined(SemanticsActions.RequestFocus))
        requestKeyboardFocus(field)
        capture(fieldId, "$theme-field-focused-actual")
    }

    @Test fun lightFocus() = verifyTheme("light", "10:127", "10:1786")
    @Test fun darkFocus() = verifyTheme("dark", "10:130", "10:1793")
}
