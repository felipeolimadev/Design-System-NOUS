package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Opens actual application-owned modal windows from the continuous catalogue.
 * Inline specimens are not evidence of popup behavior. */
@RunWith(AndroidJUnit4::class)
class CatalogueOverlayTest {
    @get:Rule val ui = createAndroidComposeRule<ContinuousCatalogueActivity>()
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()

    private fun show(id: String) {
        ui.onNodeWithTag("recording-catalogue").performScrollToKey(id)
        ui.onNodeWithTag("figma-master-" + id).assertIsDisplayed()
    }

    private fun row(id: String, matcher: SemanticsMatcher) =
        ui.onNode(matcher and hasAnyAncestor(hasTestTag("figma-master-" + id)))

    private fun windowChild(window: SemanticsMatcher, matcher: SemanticsMatcher) =
        ui.onNode(matcher and hasAnyAncestor(window))

    private fun awaitWindow(window: SemanticsMatcher) {
        ui.waitUntil(5000) { ui.onAllNodes(window).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun awaitClosed(window: SemanticsMatcher) {
        ui.waitUntil(5000) { ui.onAllNodes(window).fetchSemanticsNodes().isEmpty() }
    }

    private fun capture(window: SemanticsMatcher, name: String) {
        ui.waitForIdle()
        instrumentation.waitForIdleSync()
        SystemClock.sleep(450)
        val bitmap = ui.onNode(window).assertIsDisplayed().captureToImage().asAndroidBitmap()
        val directory = File(instrumentation.targetContext.filesDir, "catalogue-review")
        check(directory.isDirectory || directory.mkdirs())
        File(directory, "$name.png").outputStream().use {
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    private fun captureDisplay(name: String) {
        ui.waitForIdle()
        instrumentation.waitForIdleSync()
        SystemClock.sleep(450)
        val bitmap = checkNotNull(instrumentation.uiAutomation.takeScreenshot())
        val directory = File(instrumentation.targetContext.filesDir, "catalogue-review")
        check(directory.isDirectory || directory.mkdirs())
        try {
            File(directory, "$name.png").outputStream().use {
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        } finally { bitmap.recycle() }
    }

    private fun exerciseDetents(ids: Ids) {
        val dialog = isDialog()
        val expand = SemanticsMatcher.keyIsDefined(SemanticsActions.Expand) and hasAnyAncestor(dialog)
        val collapse = SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse) and hasAnyAncestor(dialog)
        fun awaitAction(matcher: SemanticsMatcher) {
            ui.waitUntil(5000) { ui.onAllNodes(matcher, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        }
        show(ids.partial)
        row(ids.partial, hasText("Abrir painel") and hasClickAction()).performClick()
        awaitWindow(dialog)
        awaitAction(expand)
        captureDisplay(ids.theme + "-overlay-detent-partial")
        ui.onAllNodes(expand, useUnmergedTree = true).onFirst().performSemanticsAction(SemanticsActions.Expand)
        awaitAction(collapse)
        captureDisplay(ids.theme + "-overlay-detent-expanded")
        ui.onAllNodes(collapse, useUnmergedTree = true).onFirst().performSemanticsAction(SemanticsActions.Collapse)
        awaitAction(expand)
        windowChild(dialog, hasText("Primeira opção") and hasClickAction()).performClick()
        awaitClosed(dialog)

        show(ids.expanded)
        row(ids.expanded, hasText("Abrir painel") and hasClickAction()).performClick()
        awaitWindow(dialog)
        awaitAction(collapse)
        // Opening preference must not disable the native collapse action.
        ui.onAllNodes(collapse, useUnmergedTree = true).onFirst().performSemanticsAction(SemanticsActions.Collapse)
        awaitAction(expand)
        windowChild(dialog, hasText("Primeira opção") and hasClickAction()).performClick()
        awaitClosed(dialog)
    }

    private data class Ids(val theme: String, val select: String, val dialog: String,
        val permission: String, val menu: String, val sheet: String, val actionSheet: String,
        val partial: String, val expanded: String)

    private fun exercise(ids: Ids) {
        val dialog = isDialog()
        val popup = isPopup()
        val prefix = ids.theme + "-overlay-"

        show(ids.select)
        row(ids.select, hasText("Escolher") and hasClickAction()).performClick()
        awaitWindow(popup)
        val choice = windowChild(popup, hasText("Dois") and hasClickAction())
        choice.assertIsDisplayed()
        capture(popup, prefix + "select")
        choice.performClick()
        awaitClosed(popup)
        row(ids.select, hasText("Dois") and hasClickAction()).assertExists()

        show(ids.dialog)
        row(ids.dialog, hasText("Abrir diálogo") and hasClickAction()).performClick()
        awaitWindow(dialog)
        windowChild(dialog, hasText("Esta ação atualizará a preferência selecionada.")).assertIsDisplayed()
        capture(dialog, prefix + "dialog")
        windowChild(dialog, hasText("Cancelar") and hasClickAction()).performClick()
        awaitClosed(dialog)
        row(ids.dialog, hasText("Abrir diálogo") and hasClickAction()).performClick()
        awaitWindow(dialog)
        windowChild(dialog, hasText("Confirmar") and hasClickAction()).performClick()
        awaitClosed(dialog)

        show(ids.permission)
        row(ids.permission, hasText("Continuar") and hasClickAction()).performClick()
        awaitWindow(dialog)
        windowChild(dialog, hasText("Permitir acesso para continuar.")).assertIsDisplayed()
        capture(dialog, prefix + "permission-rationale")
        // This is an app-owned explanation, never an OS permission request.
        windowChild(dialog, hasText("Cancelar") and hasClickAction()).performClick()
        awaitClosed(dialog)

        show(ids.menu)
        row(ids.menu, hasContentDescription("Abrir menu") and hasClickAction()).performClick()
        awaitWindow(popup)
        val item = windowChild(popup, hasText("Dois") and hasClickAction())
        item.assertIsDisplayed()
        capture(popup, prefix + "menu")
        item.performClick()
        awaitClosed(popup)
        ui.onNodeWithText("second").assertExists()

        show(ids.sheet)
        row(ids.sheet, hasText("Abrir sheet") and hasClickAction()).performClick()
        awaitWindow(dialog)
        val close = windowChild(dialog, hasText("Fechar") and hasClickAction())
        close.assertIsDisplayed()
        capture(dialog, prefix + "sheet")
        close.performClick()
        awaitClosed(dialog)

        show(ids.actionSheet)
        row(ids.actionSheet, hasText("Abrir painel") and hasClickAction()).performClick()
        awaitWindow(dialog)
        val confirm = windowChild(dialog, hasText("Confirmar") and hasClickAction())
        confirm.assertIsDisplayed()
        windowChild(dialog, hasText("Padrão")).assertIsSelected()
        capture(dialog, prefix + "action-sheet")
        windowChild(dialog, hasText("Alternativo") and hasClickAction()).performClick().assertIsSelected()
        confirm.performClick()
        awaitClosed(dialog)
        ui.onNodeWithText("Confirmado: Alternativo").assertExists()
        exerciseDetents(ids)
    }

    @Test fun lightOverlays() = exercise(Ids("light", "10:1380", "10:1685",
        "10:2457", "10:3400", "10:3466", "10:4922", "10:4754", "10:4784"))

    @Test fun darkOverlays() = exercise(Ids("dark", "10:1388", "10:1694",
        "10:2467", "10:3414", "10:3479", "10:4937", "10:4769", "10:4808"))
}
