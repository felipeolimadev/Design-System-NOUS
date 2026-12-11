package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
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

    private data class Ids(val theme: String, val select: String, val dialog: String,
        val permission: String, val menu: String, val sheet: String, val actionSheet: String)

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
    }

    @Test fun lightOverlays() = exercise(Ids("light", "10:1380", "10:1685",
        "10:2457", "10:3400", "10:3466", "10:4922"))

    @Test fun darkOverlays() = exercise(Ids("dark", "10:1388", "10:1694",
        "10:2467", "10:3414", "10:3479", "10:4937"))
}
