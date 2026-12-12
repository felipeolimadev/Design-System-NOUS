package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.felipeserver.nous.designsystem.spatial.SpatialGeometry
import org.junit.Assert.assertEquals
import androidx.compose.ui.unit.dp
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
            ui.onNodeWithText("Concluir").assertIsDisplayed().assertHeightIsAtLeast(48.dp).performClick()
            ui.waitUntil(5000) { ui.onAllNodesWithTag(target).fetchSemanticsNodes().isNotEmpty() }
            ui.onNodeWithText("Interfaces que respiram.").performScrollTo()
        }
        ui.onNodeWithTag(target).assertExists()
    }

    private fun capture(name: String, specimenTag: String? = null) {
        ui.waitForIdle()
        instrumentation.waitForIdleSync()
        // Compose semantics can settle before the compositor presents the next frame.
        SystemClock.sleep(450)
        ui.waitForIdle()
        ui.onNodeWithTag("spatial-theme-$theme").assertExists()
        // Capture the actual application-owned Compose surface, including the
        // modal body/footer in its own window, rather than an Android system
        // overlay. Modal captures are explicitly cropped to the sheet, not
        // full-device evidence of system-bar spacing.
        val modal = name == "14-preferences" || name == "10-lens-controls" || name == "task-orbit-sheet"
        val node = ui.onNodeWithTag(specimenTag ?: if (modal) "spatial-action-sheet-body" else "spatial-theme-$theme")
        node.assertIsDisplayed()
        val image = node.captureToImage().asAndroidBitmap()
        val dir = File(instrumentation.targetContext.filesDir, "spatial-review").apply { mkdirs() }
        File(dir, "$theme-$name.png").outputStream().use {
            check(image.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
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
        ui.onNodeWithContentDescription("Coleção").performClick().assertIsSelected()
        ui.onNodeWithContentDescription("Início").performClick().assertIsSelected()
        choose("NOUS Hub", "Seus modelos.")
        capture("02-hub")
        ui.onNode(hasSetTextAction()).performTextInput("teste local")
        ui.onNodeWithText("Ir").performClick()
        ui.onNodeWithText("Comando demonstrado: teste local").assertExists()
        try {
            ui.onNodeWithText("Gemma").performScrollTo().assertIsDisplayed().performClick()
            // Distinguish the selection callback from the contextual surface.
            ui.onNodeWithText("Selecionado: Gemma", substring = false).assertExists()
            ui.onNodeWithText("Selecionado", substring = false).assertIsDisplayed()
            ui.onNodeWithContentDescription("Limpar seleção").assertIsDisplayed()
        } catch (failure: AssertionError) {
            val dir = File(instrumentation.targetContext.filesDir, "spatial-diagnostics").apply { mkdirs() }
            val semantics = runCatching {
                ui.onRoot(useUnmergedTree = true).printToString(maxDepth = 16)
            }.getOrElse { "Semantics unavailable: ${it.message}" }
            File(dir, "$theme-hub-selection.txt").writeText(
                "${failure.message}\n\n$semantics")
            val captureResult = runCatching {
                val bitmap = ui.onNodeWithTag("spatial-theme-$theme").captureToImage().asAndroidBitmap()
                try {
                    File(dir, "$theme-hub-selection.png").outputStream().use {
                        check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
                    }
                } finally { bitmap.recycle() }
            }
            throw AssertionError("Hub selection failed. Diagnostic capture: ${captureResult.exceptionOrNull()?.message ?: "saved"}\n$semantics", failure)
        }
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
        ui.onNodeWithText("Selecionado: Gemma").assertDoesNotExist()
        ui.onNodeWithContentDescription("Capturar amostra").assertIsDisplayed()
        capture("09-lens")
        ui.onNodeWithText("Sensibilidade ISO").performScrollTo().performClick()
        ui.onNodeWithText("Sensibilidade.").assertExists()
        ui.onNodeWithText("Mais").performScrollTo().performClick()
        check(ui.onAllNodesWithText("110").fetchSemanticsNodes().isNotEmpty())
        ui.onNodeWithText("Concluir ajuste").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        capture("10-lens-controls")
        ui.onNodeWithText("Concluir ajuste").performClick()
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
        ui.onNodeWithTag("spatial-material-lab").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Frost · vidro fosco").assertIsDisplayed()
        ui.onNodeWithText("Optical · vidro claro").assertIsDisplayed()
        capture("13-materials")
        ui.onNodeWithText("Tema, direção e acessibilidade").performScrollTo().performClick()
        ui.onNodeWithText("Preferências.").assertExists()
        ui.onNodeWithText("Concluir").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        capture("14-preferences")
        ui.onNodeWithText("Reduzir transparência").performScrollTo().assertIsOff().performClick()
        ui.onNodeWithText("Reduzir transparência").assertIsOn()
        ui.onNodeWithText("Reduzir movimento").performScrollTo().assertIsOff().performClick()
        ui.onNodeWithText("Reduzir movimento").assertIsOn()
        ui.onNodeWithText("Concluir").assertIsDisplayed().assertHeightIsAtLeast(48.dp).performClick()
        ui.waitUntil(5000) { ui.onAllNodesWithText("Preferências.").fetchSemanticsNodes().isEmpty() }
        ui.onNodeWithTag("spatial-material-lab").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Frost · vidro fosco").assertIsDisplayed()
        ui.onNodeWithText("Optical · vidro claro").assertIsDisplayed()
        capture("15-materials-reduced")
    }

    /** Equivalent content: vary only the art direction within each product. */
    @Test fun directionStudies() {
        data class Fixture(val label: String, val title: String, val key: String, val initial: String)
        val fixtures = listOf(
            Fixture("Componentes", "Interfaces que respiram.", "gallery", "Editorial"),
            Fixture("NOUS Hub", "Seus modelos.", "hub", "Editorial"),
            Fixture("Orbit", "Descubra.", "orbit", "Spatial"),
            Fixture("Folio", "Ideias reunidas.", "folio", "Editorial"),
            Fixture("Lens", "Precisão.", "lens", "Tactile")
        )
        for (fixture in fixtures) {
            if (fixture.key != "gallery") choose(fixture.label, fixture.title)
            var current = fixture.initial
            for (direction in listOf("Editorial", "Spatial", "Tactile")) {
                if (direction != current) {
                    ui.onNodeWithContentDescription("Mais ações").assertIsDisplayed().performClick()
                    ui.onNodeWithText("Preferências", substring = false).performClick()
                    ui.onNodeWithText("Preferências.").assertExists()
                    ui.onNodeWithText(current, substring = false).performScrollTo().performClick()
                    ui.onNodeWithText(direction, substring = false).performClick()
                    ui.onNodeWithText("Concluir").assertIsDisplayed().performClick()
                    ui.waitUntil(5000) { ui.onAllNodesWithText("Preferências.").fetchSemanticsNodes().isEmpty() }
                    current = direction
                }
                ui.onNodeWithTag("spatial-direction-$direction").assertExists()
                ui.onNodeWithText(fixture.title).assertIsDisplayed()
                capture("study-${direction.lowercase(java.util.Locale.ROOT)}-${fixture.key}")
            }
        }
    }

    // Non-uniform Outline.Rounded can construct a native android.graphics.Path.
    // Verify the real shape on Android instead of the mockable JVM android.jar.
    private fun verifyEditorialOutlineMirroring() {
        val density = Density(1f)
        val shape = SpatialGeometry.editorial
        val ltr = (shape.createOutline(Size(120f, 100f), LayoutDirection.Ltr, density) as Outline.Rounded).roundRect
        val rtl = (shape.createOutline(Size(120f, 100f), LayoutDirection.Rtl, density) as Outline.Rounded).roundRect
        assertEquals(shape.topStart.toPx(Size(120f, 100f), density), ltr.topLeftCornerRadius.x, .001f)
        assertEquals(shape.topEnd.toPx(Size(120f, 100f), density), ltr.topRightCornerRadius.x, .001f)
        assertEquals(ltr.topLeftCornerRadius.x, rtl.topRightCornerRadius.x, .001f)
        assertEquals(ltr.topRightCornerRadius.x, rtl.topLeftCornerRadius.x, .001f)
        assertEquals(ltr.bottomLeftCornerRadius.x, rtl.bottomRightCornerRadius.x, .001f)
        assertEquals(ltr.bottomRightCornerRadius.x, rtl.bottomLeftCornerRadius.x, .001f)
    }

    /** One factor at a time, in the same gallery/profile/viewport. */
    @Test fun isolatedArtFactors() {
        verifyEditorialOutlineMirroring()
        GeometryOutlineChecks.verify()
        data class Axis(val key: String, val label: String, val variants: List<String>)
        val axes = listOf(
            Axis("material", "Materiais", listOf("A · Porcelain", "B · Frost", "C · Optical")),
            Axis("geometry", "Geometria", listOf("A · Conteúdo", "B · Painel", "C · Assimétrica", "D · Superelipse contínua")),
            Axis("typography", "Tipografia", listOf("A · Editorial mista", "B · Manrope normal", "C · Manrope semibold", "D · Source Serif óptica")),
            Axis("density", "Densidade", listOf("A · Espaço 8", "B · Espaço 12", "C · Espaço 20")),
            Axis("interaction", "Interação", listOf("A · Imediata", "B · Contínua", "C · Tátil")),
            Axis("states", "Estados", listOf("A · Padrão", "B · Erro", "C · Desabilitado"))
        )
        ui.onNodeWithText("Abrir laboratório P0").performScrollTo().performClick()
        var currentAxis = axes.first().label
        for (axis in axes) {
            if (currentAxis != axis.label) {
                ui.onNodeWithText(currentAxis).performScrollTo().performClick()
                ui.onNodeWithText(axis.label).performClick()
                currentAxis = axis.label
            }
            var current = axis.variants.first()
            axis.variants.forEachIndexed { i, variant ->
                if (variant != current) {
                    ui.onNodeWithText(current).performScrollTo().performClick()
                    ui.onNodeWithText(variant).performClick()
                    current = variant
                }
                val tag = "p0-factor-${axis.key}-$i"
                ui.onNodeWithTag(tag).performScrollTo().assertIsDisplayed()
                if (axis.key == "interaction") {
                    if (i > 0) ui.onNodeWithTag("p0-living-choice-saved").assertIsSelected()
                    ui.onNodeWithTag("p0-living-choice-all").assertHeightIsAtLeast(48.dp)
                        .performClick().assertIsSelected()
                    ui.onNodeWithTag("p0-living-choice-saved").assertHeightIsAtLeast(48.dp)
                        .performClick().assertIsSelected()
                    ui.onNodeWithTag("p0-living-choice-all").assertIsNotSelected()
                    // A press cancelled before release cannot commit a new choice.
                    ui.onNodeWithTag("p0-living-choice-all").performTouchInput {
                        down(center)
                        advanceEventTime(120)
                        cancel()
                    }
                    ui.onNodeWithTag("p0-living-choice-saved").assertIsSelected()
                    ui.onNodeWithTag("p0-living-choice-all").assertIsNotSelected()
                }
                if (axis.key == "states") {
                    val field = ui.onNodeWithTag("p0-state-field")
                    val action = ui.onNodeWithTag("p0-state-action")
                    action.assertHeightIsAtLeast(48.dp)
                    field.assertTextContains("Amostra", substring = true)
                    if (i == 2) {
                        field.assertIsNotEnabled()
                        action.assertIsNotEnabled()
                    } else {
                        field.assertIsEnabled()
                        if (i == 1) {
                            action.assertIsNotEnabled()
                            ui.onNodeWithText("Revise o valor informado.").assertExists()
                        } else {
                            action.assertIsEnabled()
                        }
                    }
                }
                if (axis.key == "typography") {
                    val roles = listOf("displayLarge", "displayMedium", "displaySmall", "headlineLarge",
                        "headlineMedium", "headlineSmall", "titleLarge", "titleMedium", "titleSmall",
                        "bodyLarge", "bodyMedium", "bodySmall", "labelLarge", "labelMedium", "labelSmall", "numerals")
                    roles.forEach { role ->
                        val node = ui.onNodeWithTag("p0-type-role-$role")
                        node.performScrollTo().assertIsDisplayed()
                        val semantics = node.fetchSemanticsNode()
                        val bounds = semantics.boundsInRoot
                        check(bounds.height + 1f >= semantics.size.height) { "Typography role clipped vertically: $role / $bounds" }
                        check(bounds.width + 1f >= semantics.size.width) { "Typography role clipped horizontally: $role / $bounds" }
                    }
                    ui.onNodeWithTag(tag).performScrollTo().assertIsDisplayed()
                }
                if (axis.key == "geometry") {
                    ui.onNodeWithTag("p0-geometry-inner").performScrollTo().assertIsDisplayed()
                }
                capture("factor-${axis.key}-$i", tag)
            }
        }
        // Focus and IME are exercised only after all screenshots. This avoids
        // the keyboard occluding or changing the dimensions of later specimens.
        ui.onNodeWithText("C · Desabilitado").performScrollTo().performClick()
        ui.onNodeWithText("A · Padrão").performClick()
        val action = ui.onNodeWithTag("p0-state-action")
        action.performScrollTo().assertIsEnabled().performClick()
        ui.onNodeWithTag("p0-state-count").assertTextEquals("Confirmações: 1")
        val field = ui.onNodeWithTag("p0-state-field")
        field.performScrollTo().performClick().assertIsFocused()
        field.performTextReplacement("Amostra editada")
        field.assertTextContains("Amostra editada", substring = true)
    }

    @Test fun taskCompositions() {
        ui.onNodeWithText("Tema, direção e acessibilidade").performScrollTo().performClick()
        ui.onNodeWithText("Composição por tarefa (P0)").performScrollTo().assertIsOff().performClick()
        ui.onNodeWithText("Concluir").assertIsDisplayed().performClick()
        ui.waitUntil(5000) { ui.onAllNodesWithText("Preferências.").fetchSemanticsNodes().isEmpty() }
        fun chooseTask(label: String, title: String) {
            ui.onNodeWithContentDescription("Escolher demonstração").assertIsDisplayed().performClick()
            ui.onNodeWithText(label).assertExists().performClick()
            ui.waitUntil(5000) { ui.onAllNodesWithText("Explore.").fetchSemanticsNodes().isEmpty() }
            ui.onNodeWithText(title).assertIsDisplayed()
        }
        fun primary() = ui.onNodeWithTag("p0-primary").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        chooseTask("NOUS Hub", "Seus modelos.")
        primary()
        capture("task-hub")
        primary().performClick()
        ui.onNodeWithText("Selecionado").assertExists()
        ui.onNodeWithContentDescription("Limpar seleção").performClick()
        chooseTask("Orbit", "Abra um link.")
        primary().assertIsNotEnabled()
        capture("task-orbit")
        ui.onNode(hasSetTextAction()).performTextInput("https://example.org")
        ui.onNodeWithTag("p0-primary").performScrollTo().assertIsEnabled().performClick()
        ui.onNodeWithText("Encaminhar link").assertIsDisplayed()
        ui.onNodeWithTag("study-choice-browser").performScrollTo().performClick().assertIsSelected()
        ui.onNodeWithTag("study-choice-full").performScrollTo().performClick().assertIsSelected()
        ui.onNodeWithTag("p0-route-confirm").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        capture("task-orbit-sheet")
        ui.onNodeWithTag("p0-route-confirm").performClick()
        ui.waitUntil(5000) { ui.onAllNodesWithText("Encaminhar link").fetchSemanticsNodes().isEmpty() }
        ui.onNodeWithText("Encaminhamento simulado · Navegador padrão · Tela cheia").performScrollTo().assertExists()
        capture("task-orbit-result")
        chooseTask("Folio", "Ideias reunidas.")
        primary()
        capture("task-folio")
        ui.onNodeWithTag("study-choice-notes").performScrollTo().performClick().assertIsSelected()
        ui.onNodeWithText("Design para a calma").assertDoesNotExist()
        ui.onNodeWithText("Notas sobre a luz").assertExists()
        ui.onNodeWithTag("p0-primary").performScrollTo().performClick()
        ui.onNodeWithText("A arte de prestar atenção.").assertIsDisplayed()
        capture("task-folio-reader")
        ui.onNodeWithText("Voltar à biblioteca").performClick()
        ui.onNodeWithTag("study-choice-notes").performScrollTo().assertIsSelected()
        ui.onNodeWithText("Design para a calma").assertDoesNotExist()
        ui.onNodeWithText("Notas sobre a luz").assertExists()
        chooseTask("Lens", "Precisão.")
        primary()
        capture("task-lens")
        primary().performClick()
        ui.onNodeWithText("Captura simulada · ISO 100").performScrollTo().assertExists()
    }

    /** Change only visual policy while actual caller-owned state is in use. */
    @Test fun directionPreservesTaskState() {
        ui.onNodeWithText("Tema, direção e acessibilidade").performScrollTo().performClick()
        ui.onNodeWithText("Composição por tarefa (P0)").performScrollTo().assertIsOff().performClick()
        ui.onNodeWithText("Concluir").assertIsDisplayed().performClick()
        ui.waitUntil(5000) { ui.onAllNodesWithText("Preferências.").fetchSemanticsNodes().isEmpty() }
        fun chooseTask(label: String, title: String) {
            ui.onNodeWithContentDescription("Escolher demonstração").assertIsDisplayed().performClick()
            ui.onNodeWithText(label).assertExists().performClick()
            ui.waitUntil(5000) { ui.onAllNodesWithText("Explore.").fetchSemanticsNodes().isEmpty() }
            ui.onNodeWithText(title).assertIsDisplayed()
        }
        fun changeDirection(from: String, to: String) {
            ui.onNodeWithContentDescription("Preferências").assertIsDisplayed().performClick()
            ui.onNodeWithText(from, substring = false).performScrollTo().performClick()
            ui.onNodeWithText(to, substring = false).performClick()
            ui.onNodeWithText("Concluir").assertIsDisplayed().performClick()
            ui.waitUntil(5000) { ui.onAllNodesWithText("Preferências.").fetchSemanticsNodes().isEmpty() }
            ui.onNodeWithTag("spatial-direction-$to").assertExists()
        }
        chooseTask("NOUS Hub", "Seus modelos.")
        ui.onNode(hasSetTextAction()).performTextInput("modelo local")
        changeDirection("Editorial", "Tactile")
        ui.onNodeWithText("modelo local").assertExists()
        ui.onNodeWithText("Seus modelos.").assertExists()
        chooseTask("Orbit", "Abra um link.")
        ui.onNode(hasSetTextAction()).performTextInput("https://example.org")
        ui.onNodeWithTag("p0-primary").performScrollTo().performClick()
        ui.onNodeWithTag("study-choice-browser").performScrollTo().performClick()
        ui.onNodeWithTag("study-choice-full").performScrollTo().performClick()
        ui.onNodeWithTag("p0-route-confirm").performClick()
        ui.waitUntil(5000) { ui.onAllNodesWithText("Encaminhar link").fetchSemanticsNodes().isEmpty() }
        changeDirection("Spatial", "Editorial")
        ui.onNodeWithText("Encaminhamento simulado · Navegador padrão · Tela cheia").assertExists()
        ui.onNodeWithTag("p0-primary").performScrollTo().performClick()
        ui.onNodeWithTag("study-choice-browser").assertIsSelected()
        ui.onNodeWithTag("study-choice-full").assertIsSelected()
        ui.onNodeWithTag("p0-route-confirm").performClick()
        ui.waitUntil(5000) { ui.onAllNodesWithText("Encaminhar link").fetchSemanticsNodes().isEmpty() }
        chooseTask("Folio", "Ideias reunidas.")
        ui.onNodeWithTag("study-choice-unread").performScrollTo().performClick().assertIsSelected()
        ui.onNodeWithTag("p0-primary").performScrollTo().performClick()
        changeDirection("Editorial", "Spatial")
        ui.onNodeWithText("A arte de prestar atenção.").assertIsDisplayed()
        ui.onNodeWithText("Voltar à biblioteca").performClick()
        ui.onNodeWithTag("study-choice-unread").performScrollTo().assertIsSelected()
        ui.onNodeWithText("Notas sobre a luz").assertDoesNotExist()
        chooseTask("Lens", "Precisão.")
        ui.onNodeWithText("ISO 100 · Ajustar").performClick()
        ui.onNodeWithText("Mais").performScrollTo().performClick()
        ui.onNodeWithText("Concluir ajuste").performClick()
        ui.waitUntil(5000) { ui.onAllNodesWithText("Sensibilidade.").fetchSemanticsNodes().isEmpty() }
        changeDirection("Tactile", "Spatial")
        ui.onNodeWithText("ISO 110 · Ajustar").assertIsDisplayed()
        ui.onNodeWithTag("p0-primary").performClick()
        ui.onNodeWithText("Captura simulada · ISO 110").performScrollTo().assertExists()
    }

}
