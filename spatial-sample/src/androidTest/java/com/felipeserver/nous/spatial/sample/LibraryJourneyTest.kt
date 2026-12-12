package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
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
        capture("light-library")
        ui.onNode(hasSetTextAction()).performTextInput("chave")
        ui.onNodeWithTag("library-entry-G32").assertIsDisplayed().performClick()
        ui.onNodeWithTag("library-switch").assertIsOff().performClick().assertIsOn()
        ui.onNodeWithText("Estado atual: ligado").assertExists()
        capture("light-switch")
        theme("Escuro")
        ui.onNodeWithTag("library-switch").assertIsOn()
        capture("dark-switch")
        ui.activityRule.scenario.recreate()
        ui.onNodeWithTag("library-switch").assertIsOn()
        ui.onNodeWithText("Voltar", substring = false).performClick()
        ui.onNode(hasSetTextAction()).assertTextContains("chave")
        ui.onNodeWithTag("library-entry-G32").assertIsDisplayed()
        ui.onNode(hasSetTextAction()).performTextClearance()
        capture("dark-library")
        ui.onNodeWithText("Laboratório", substring = false).performClick()
        ui.onNodeWithTag("library-recorder").assertIsDisplayed().performClick()
        ui.onNodeWithTag("recording-catalogue").assertIsDisplayed()
        InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
        ui.onNodeWithTag("library-recorder").assertIsDisplayed()
    }
}
