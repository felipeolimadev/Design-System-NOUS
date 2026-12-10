package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.ui.graphics.asAndroidBitmap
import org.junit.Before
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Exercises the real sample Activity, not a duplicate composable fixture. */
@RunWith(AndroidJUnit4::class)
class SpatialJourneyTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val theme get() = InstrumentationRegistry.getArguments().getString("theme") ?: "unknown"

    @Before fun selectTheme() {
        val target = "spatial-theme-$theme"
        if (ui.onAllNodesWithTag(target).fetchSemanticsNodes().isEmpty()) {
            ui.onNodeWithText("Tema, direção e acessibilidade").performScrollTo().performClick()
            ui.onNodeWithText("Tema escuro").performScrollTo().performClick()
            ui.onNodeWithText("Concluir").performScrollTo().performClick()
            ui.waitUntil(5000) { ui.onAllNodesWithTag(target).fetchSemanticsNodes().isNotEmpty() }
            ui.onNodeWithText("Interfaces que respiram.").performScrollTo()
        }
        ui.onNodeWithTag(target).assertExists()
    }

    private fun capture(name: String) {
        ui.waitForIdle()
        instrumentation.waitForIdleSync()
        // Compose semantics can settle before the compositor presents the next frame.
        SystemClock.sleep(450)
        ui.waitForIdle()
        ui.onNodeWithTag("spatial-theme-$theme").assertExists()
        // Capture the actual Compose window, not a stale system compositor frame.
        // The preferences sheet is a separate window, so capture the device for that one.
        val separateWindow = name == "14-preferences" || name == "10-lens-controls"
        val image = if (separateWindow)
            requireNotNull(instrumentation.uiAutomation.takeScreenshot())
        else ui.onNodeWithTag("spatial-theme-$theme").captureToImage().asAndroidBitmap()
        try {
            val dir = File(instrumentation.targetContext.filesDir, "spatial-review").apply { mkdirs() }
            File(dir, "$theme-$name.png").outputStream().use {
                check(image.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        } finally { if (separateWindow) image.recycle() }
    }

    private fun choose(label: String, title: String) {
        ui.onNodeWithContentDescription("Trocar demonstração").assertIsDisplayed().performClick()
        ui.onNodeWithText("Explore.").assertExists()
        ui.onNodeWithText(label).assertExists().performClick()
        ui.waitUntil(5000) { ui.onAllNodesWithText("Explore.").fetchSemanticsNodes().isEmpty() }
        ui.onNodeWithText(title).assertIsDisplayed()
        ui.waitForIdle()
    }

    @Test fun productJourneys() {
        ui.onNodeWithText("Interfaces que respiram.").assertIsDisplayed()
        capture("01-gallery")
        choose("NOUS Hub", "Seus modelos.")
        capture("02-hub")
        ui.onNode(hasSetTextAction()).performTextInput("teste local")
        ui.onNodeWithText("Ir").performClick()
        ui.onNodeWithText("Comando demonstrado: teste local").assertExists()
        ui.onNodeWithText("Gemma").performScrollTo().performClick()
        ui.onNodeWithText("Selecionado").assertExists()
        capture("03-hub-context")
        ui.onNodeWithContentDescription("Limpar seleção").performClick()
        ui.onNodeWithText("Selecionado").assertDoesNotExist()
        choose("Orbit", "Descubra.")
        capture("04-orbit")
        ui.onNodeWithText("Abrir artigo de exemplo").performScrollTo().performClick()
        ui.onNodeWithText("Arquitetura do cotidiano.").assertExists()
        capture("05-orbit-content")
        ui.onNodeWithText("Voltar para explorar").performScrollTo().performClick()
        ui.onNodeWithText("Descubra.").assertExists()
        choose("Folio", "Ideias reunidas.")
        capture("06-folio")
        ui.onNodeWithText("Ler").performScrollTo().performClick()
        ui.onNodeWithText("A arte de prestar atenção.").assertExists()
        capture("07-folio-reader")
        ui.onNodeWithText("Demonstrar seleção de texto").performScrollTo().performClick()
        ui.onNodeWithText("Selecionado").assertExists()
        capture("08-folio-context")
        ui.onNodeWithContentDescription("Limpar seleção").performClick()
        choose("Lens", "Precisão.")
        capture("09-lens")
        ui.onNodeWithText("Sensibilidade ISO").performScrollTo().performClick()
        ui.onNodeWithText("Sensibilidade.").assertExists()
        ui.onNodeWithText("Mais").performScrollTo().performClick()
        check(ui.onAllNodesWithText("110").fetchSemanticsNodes().isNotEmpty())
        capture("10-lens-controls")
        ui.onNodeWithText("Concluir ajuste").performScrollTo().performClick()
        ui.waitUntil(5000) { ui.onAllNodesWithText("Sensibilidade.").fetchSemanticsNodes().isEmpty() }
        ui.onNodeWithContentDescription("Capturar amostra").performScrollTo().performClick()
        ui.onNodeWithText("Captura simulada · ISO 110").assertExists()
        capture("11-lens-captured")
    }

    @Test fun interactiveComponents() {
        ui.onNodeWithText("Criar").performScrollTo().performClick()
        ui.onNodeWithText("Nova coleção").performScrollTo().assertIsDisplayed()
        capture("12-morph-menu")
        ui.onNodeWithText("Nova coleção").performClick()
        ui.onNodeWithText("Nova coleção").assertExists()
        ui.onNodeWithText("Frost · vidro fosco").performScrollTo().assertIsDisplayed()
        capture("13-materials")
        ui.onNodeWithText("Tema, direção e acessibilidade").performScrollTo().performClick()
        ui.onNodeWithText("Preferências.").assertExists()
        capture("14-preferences")
        ui.onNodeWithText("Reduzir transparência").performScrollTo().performClick()
        ui.onNodeWithText("Reduzir movimento").performScrollTo().performClick()
        ui.onNodeWithText("Concluir").performScrollTo().performClick()
        ui.onNodeWithText("Frost · vidro fosco").performScrollTo().assertIsDisplayed()
        capture("15-materials-reduced")
    }
}
