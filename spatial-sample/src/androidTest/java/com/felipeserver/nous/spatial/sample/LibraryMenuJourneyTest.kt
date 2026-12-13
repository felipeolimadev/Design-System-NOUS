package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
import android.os.SystemClock
import android.view.KeyEvent
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Exercise the actual G27 popup attached to the trailing edge of the detail.
 * Use display screenshots, not the cropped Compose root, to include the window. */
@RunWith(AndroidJUnit4::class)
class LibraryMenuJourneyTest {
    @get:Rule val ui = createAndroidComposeRule<LibraryActivity>()
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()

    private fun theme(label: String) {
        ui.onNodeWithTag("library-settings").performClick()
        ui.onNodeWithText(label, substring = false).performScrollTo().performClick()
        ui.onNodeWithText("Concluir", substring = false).performClick()
        ui.waitForIdle()
    }

    private fun capture(name: String) {
        ui.waitForIdle()
        instrumentation.waitForIdleSync()
        SystemClock.sleep(450)
        val bitmap = checkNotNull(instrumentation.uiAutomation.takeScreenshot())
        val dir = File(instrumentation.targetContext.filesDir, "menu-journey-review").apply { mkdirs() }
        try {
            File(dir, "$name.png").outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
        } finally { bitmap.recycle() }
    }

    private fun anchor(): SemanticsNodeInteraction {
        val anchor = ui.onNodeWithTag("library-edge-menu-anchor").performScrollTo().assertIsDisplayed()
        val bounds = anchor.fetchSemanticsNode().boundsInRoot
        val root = ui.onNodeWithTag("sample-library-root").fetchSemanticsNode().boundsInRoot
        val density = ui.activity.resources.displayMetrics.density
        assertTrue("Menu trigger must stay near trailing edge", root.right - bounds.right <= 48 * density + 1)
        return anchor
    }

    private fun assertOpen() {
        val density = ui.activity.resources.displayMetrics.density
        ui.waitUntil(5000) { ui.onAllNodes(isPopup()).fetchSemanticsNodes().isNotEmpty() }
        for (label in listOf("Marcar para ler", "Copiar referência", "Arquivar")) {
            val item = ui.onNode(hasText(label) and hasClickAction() and hasAnyAncestor(isPopup())).assertIsDisplayed()
            val node = item.fetchSemanticsNode()
            assertTrue("$label clipped", node.boundsInRoot.height + 1 >= node.size.height)
            assertTrue("$label clipped", node.boundsInRoot.width + 1 >= node.size.width)
            assertTrue("$label target height", node.boundsInRoot.height + 1 >= 48 * density)
        }
    }

    private fun closed() {
        ui.waitUntil(5000) { ui.onAllNodes(isPopup()).fetchSemanticsNodes().isEmpty() }
        ui.onNodeWithTag("library-detail-G27").assertExists()
    }

    private fun verifyNativeKeyboardDismissal() {
        val decor = ui.activity.window.decorView
        ui.waitUntil(5_000) { ui.runOnIdle { decor.hasWindowFocus() } }
        val touch = ui.runOnIdle { decor.isInTouchMode }
        try {
            instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_TAB)
            ui.waitUntil(5_000) { ui.runOnIdle { !decor.isInTouchMode } }
            val trigger = anchor()
            trigger.performSemanticsAction(SemanticsActions.RequestFocus) { check(it()) }
            trigger.assertIsFocused()
            instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_ENTER)
            assertOpen()
            ui.waitUntil(5_000) { ui.runOnIdle { !decor.hasWindowFocus() } }
            val first = ui.onNode(hasText("Marcar para ler") and hasClickAction() and hasAnyAncestor(isPopup()))
            first.performSemanticsAction(SemanticsActions.RequestFocus) { check(it()) }
            first.assertIsFocused()
            instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_ESCAPE)
            closed()
            ui.waitUntil(5_000) { ui.runOnIdle { decor.hasWindowFocus() } }
            trigger.assertIsFocused()
            ui.onNodeWithTag("library-menu-feedback").assertTextContains("Última ação: Copiar referência")
        } finally {
            instrumentation.setInTouchMode(touch)
        }
    }

    @Test fun edgeMenuSelectionBackAndSearchReturn() {
        theme("Claro")
        ui.onNode(hasSetTextAction()).performTextReplacement("G27")
        ui.onNodeWithTag("library-entry-G27").assertIsDisplayed().performClick()
        anchor().performClick()
        assertOpen()
        capture("light-menu-open")
        ui.onNode(hasText("Copiar referência") and hasClickAction() and hasAnyAncestor(isPopup())).performClick()
        closed()
        ui.onNodeWithTag("library-menu-feedback").assertTextContains("Última ação: Copiar referência")
        capture("light-menu-selected")
        theme("Escuro")
        ui.onNodeWithTag("library-menu-feedback").assertTextContains("Última ação: Copiar referência")
        anchor().performClick()
        assertOpen()
        capture("dark-menu-open")
        instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
        closed()
        ui.onNodeWithTag("library-menu-feedback").assertTextContains("Última ação: Copiar referência")
        capture("dark-menu-closed")
        verifyNativeKeyboardDismissal()
        ui.onNodeWithText("Restaurar", substring = false).performScrollTo().performClick()
        ui.onNodeWithTag("library-menu-feedback").assertTextContains("Nenhuma ação selecionada")
        ui.onNodeWithText("Voltar", substring = false).performClick()
        ui.onNode(hasSetTextAction()).assertTextContains("G27")
        ui.onNodeWithTag("library-entry-G27").assertIsDisplayed()
    }
}
