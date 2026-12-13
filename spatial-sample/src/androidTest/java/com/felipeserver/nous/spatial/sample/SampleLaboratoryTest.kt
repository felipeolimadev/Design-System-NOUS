package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
import android.os.Build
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
class SampleLaboratoryTest {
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
        val dir = File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir, "lab-review")
        check(dir.isDirectory || dir.mkdirs())
        File(dir, "$name.png").outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }

    private fun open(id: String) {
        ui.onNodeWithTag("lab-entry-" + id).performScrollTo().performClick()
        ui.onNodeWithTag("lab-" + id).assertIsDisplayed()
    }
    private fun choose(field: String, value: String) {
        ui.onNode(hasText(field, substring = false) and hasClickAction()).performScrollTo().performClick()
        ui.onNode(hasText(value, substring = false) and hasClickAction() and hasAnyAncestor(isPopup()))
            .performClick()
    }

    private fun captureGlass(theme: String, finish: String, match: String) {
        val specimen = ui.onNodeWithTag("figma-material-$match").performScrollTo().assertIsDisplayed()
        val available = Build.VERSION.SDK_INT >= 33 &&
            ui.runOnIdle { ui.activity.window.decorView.isHardwareAccelerated }
        ui.onNodeWithText(if (available) "Haze com fonte no fundo" else "Pigmento opaco",
            substring = false).assertExists()
        val bitmap = specimen.captureToImage().asAndroidBitmap()
        val directory = File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir, "lab-review")
        try {
            File(directory, "$theme-$finish.png").outputStream().use {
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        } finally { bitmap.recycle() }
    }

    private fun back() = ui.onNodeWithText("Voltar", substring = false).performClick()

    @Test fun labRoutesAndCanonicalSpecimens() {
        theme("Claro")
        ui.onNodeWithText("Laboratório", substring = false).performClick()
        capture("light-index")
        open("materials")
        ui.onNodeWithTag("figma-material-10:4018").assertExists()
        capture("light-materials")
        theme("Escuro")
        ui.onNodeWithTag("figma-material-10:4027").assertExists()
        capture("dark-materials")
        ui.onNode(hasText("Fundo") and hasClickAction()).assertDoesNotExist()
        ui.onNode(hasText("Qualidade") and hasClickAction()).assertDoesNotExist()
        val conditions = ui.onNode(hasText("Condições da amostra") and hasClickAction())
        conditions.performScrollTo().performClick()
        choose("Fundo", "Claro")
        choose("Fundo", "Texto rolável")
        choose("Material", "Vidro difuso")
        ui.onNodeWithText("Detalhes técnicos").performScrollTo().performClick()
        captureGlass("dark", "frost-full", "10:4063")
        theme("Claro")
        captureGlass("light", "frost-full", "10:4054")
        choose("Material", "Vidro óptico")
        captureGlass("light", "optical-full", "10:4072")
        theme("Escuro")
        captureGlass("dark", "optical-full", "10:4081")
        choose("Qualidade", "Mínima")
        ui.onNodeWithText("Pigmento opaco").assertExists()
        choose("Material", "Vidro difuso")
        ui.onNodeWithTag("figma-material-10:4063").assertExists()
        ui.onNodeWithText("Pigmento opaco").assertExists()
        ui.onNode(hasText("Fundo") and hasClickAction()).assertTextContains("Texto rolável")
        conditions.performScrollTo().performClick()
        ui.onNode(hasText("Qualidade") and hasClickAction()).assertDoesNotExist()
        ui.onNodeWithText("Pigmento opaco").assertExists()
        back()
        capture("dark-index")
        open("motion")
        ui.onNodeWithTag("p0-factor-interaction-0").assertExists()
        capture("dark-motion")
        theme("Claro")
        capture("light-motion")
        back()
        open("accessibility")
        ui.onNodeWithTag("lab-accessibility-switch").assertIsOff().performClick().assertIsOn()
        ui.onNodeWithTag("lab-accessibility-disable").performClick()
        ui.onNodeWithTag("lab-accessibility-switch").assertIsNotEnabled().assertIsOn()
        capture("light-accessibility")
        theme("Escuro")
        capture("dark-accessibility")
        back()
        open("accessibility")
        ui.onNodeWithTag("lab-accessibility-switch").assertIsNotEnabled().assertIsOn()
    }
}
