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
class LibraryLiveOnlyTest {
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
        val dir = File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir, "live-only-review").apply { mkdirs() }
        try { File(dir, "$name.png").outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) } }
        finally { bitmap.recycle() }
    }

    @Test fun onlyLiveEditorsAppearInBothThemes() {
        for (id in listOf("G02", "G03")) {
            ui.onNode(hasSetTextAction()).performTextReplacement(id)
            ui.onNodeWithText("Nenhum componente encontrado").assertExists()
            ui.onNodeWithTag("library-entry-" + id).assertDoesNotExist()
        }
        ui.onNode(hasSetTextAction()).performTextReplacement("  spatialtactileswitch  ")
        ui.onNodeWithTag("library-entry-G32").assertIsDisplayed().assertTextContains("Interruptores")
        ui.onNodeWithText("SpatialTactileSwitch", ignoreCase = true).assertDoesNotExist()
        open("G32")
        ui.onNodeWithTag("library-switch").assertIsDisplayed()
        capture("live-system")
        ui.onNodeWithTag("library-settings").performClick()
        ui.onNodeWithText("Escuro", substring = false).performScrollTo().performClick()
        ui.onNodeWithText("Concluir", substring = false).performClick()
        ui.onNodeWithTag("library-switch").assertIsDisplayed()
        capture("live-dark")
        back()
        for (id in listOf("G25", "G27", "G30")) {
            open(id)
            ui.onNodeWithTag("library-specimen").assertIsDisplayed()
            ui.onNodeWithTag("library-legacy-ready").assertDoesNotExist()
            back()
        }
    }
}
