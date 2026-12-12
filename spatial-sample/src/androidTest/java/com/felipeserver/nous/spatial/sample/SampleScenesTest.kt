package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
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
class SampleScenesTest {
    @get:Rule val ui = createAndroidComposeRule<LibraryActivity>()

    private fun theme(label: String) {
        ui.onNodeWithTag("library-settings").performClick()
        ui.onNodeWithText(label, substring = false).performClick()
        ui.onNodeWithText("Concluir", substring = false).performClick()
        ui.waitForIdle()
    }

    private fun capture(name: String) {
        ui.waitForIdle()
        val bitmap = ui.onNodeWithTag("sample-library-root").captureToImage().asAndroidBitmap()
        val directory = File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir, "scene-review")
        check(directory.isDirectory || directory.mkdirs())
        File(directory, "$name.png").outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }

    private fun open(id: String) {
        ui.onNodeWithTag("scene-entry-" + id).assertIsDisplayed().performClick()
        ui.onNodeWithTag("scene-" + id).assertIsDisplayed()
    }

    private fun back() = ui.onNodeWithText("Voltar", substring = false).performClick()

    @Test fun neutralScenesAndTheme() {
        theme("Claro")
        ui.onNodeWithText("Exemplos", substring = false).performClick()
        capture("light-index")
        open("reading")
        ui.onNodeWithTag("scene-reading-scale").performClick()
        ui.onNodeWithTag("scene-reading-save").performScrollTo().performClick()
        ui.onNodeWithText("Página marcada").assertExists()
        capture("light-reading")
        theme("Escuro")
        ui.onNodeWithText("Página marcada").assertExists()
        capture("dark-reading")
        back()
        capture("dark-index")
        open("choice")
        ui.onNodeWithTag("scene-choice-quiet").performClick()
        ui.onNodeWithTag("scene-choice-apply").performScrollTo().assertIsEnabled().performClick()
        ui.onNodeWithText("Modo aplicado: Silencioso").assertExists()
        capture("dark-choice")
        theme("Claro")
        capture("light-choice")
        back()
        open("precision")
        ui.onNodeWithText("Aumentar", substring = false).performClick()
        ui.onNode(hasText("55 %") and hasAnyAncestor(hasTestTag("scene-precision-value")), useUnmergedTree = true).assertExists()
        capture("light-precision")
        theme("Escuro")
        capture("dark-precision")
        ui.onNodeWithTag("scene-precision-reset").performScrollTo().performClick()
        ui.onNode(hasText("50 %") and hasAnyAncestor(hasTestTag("scene-precision-value")), useUnmergedTree = true).assertExists()
        back()
        open("reading")
        ui.onNodeWithText("Página marcada").assertExists()
    }
}
