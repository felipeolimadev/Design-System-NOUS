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

@RunWith(AndroidJUnit4::class)
class LibraryLegacyLoadingTest {
    @get:Rule val ui = createAndroidComposeRule<LibraryActivity>()

    private fun open(id: String) {
        ui.onNode(hasSetTextAction()).performTextReplacement(id)
        ui.onNodeWithTag("library-list").performScrollToKey(id)
        ui.onNodeWithTag("library-entry-" + id).assertIsDisplayed().performClick()
    }
    private fun back() = ui.onNodeWithText("Voltar", substring = false).performClick()

    private fun capture(name: String) {
        ui.waitForIdle()
        SystemClock.sleep(450)
        val bitmap = ui.onNodeWithTag("sample-library-root").captureToImage().asAndroidBitmap()
        val dir = File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir, "legacy-loading-review").apply { mkdirs() }
        try { File(dir, "$name.png").outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) } }
        finally { bitmap.recycle() }
    }

    private fun awaitLegacy() {
        ui.waitUntil(15_000) {
            ui.onAllNodesWithTag("library-legacy-ready").fetchSemanticsNodes().size == 1
        }
        ui.onNodeWithTag("library-legacy-error").assertDoesNotExist()
        ui.onNodeWithTag("library-legacy-loading").assertDoesNotExist()
    }

    @Test fun liveMissingAndLegacyRoutesRemainDistinct() {
        open("G32")
        ui.onNodeWithTag("library-switch").assertIsDisplayed()
        ui.onNodeWithTag("library-legacy-ready").assertDoesNotExist()
        ui.onNodeWithTag("library-legacy-loading").assertDoesNotExist()
        back()
        open("G03")
        ui.onNodeWithText("Componente em preparação. Nenhuma demonstração disponível.").assertExists()
        ui.onNodeWithTag("library-legacy-loading").assertDoesNotExist()
        back()
        open("G02")
        awaitLegacy()
        capture("legacy-system")
        ui.onNodeWithTag("library-settings").performClick()
        ui.onNodeWithText("Escuro", substring = false).performScrollTo().performClick()
        ui.onNodeWithText("Concluir", substring = false).performClick()
        awaitLegacy()
        capture("legacy-dark")
        back()
        open("G32")
        ui.onNodeWithTag("library-switch").assertIsDisplayed()
        ui.onNodeWithTag("library-legacy-ready").assertDoesNotExist()
        ui.onNodeWithTag("library-legacy-loading").assertDoesNotExist()
    }
}
