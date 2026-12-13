package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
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

    private fun assertPrecisionReading(value: String) {
        ui.onAllNodesWithText(value, substring = false, useUnmergedTree = true).assertCountEquals(1)
        ui.onNode(hasText(value) and hasAnyAncestor(hasTestTag("scene-precision-dial")),
            useUnmergedTree = true).assertExists()
    }

    @Test fun neutralScenesAndTheme() {
        theme("Claro")
        ui.onNodeWithText("Exemplos", substring = false).performClick()
        capture("light-index")
        open("reading")
        ui.onNodeWithTag("scene-reading-scale").performClick()
        ui.onNodeWithTag("scene-reading-save").performScrollTo().performClick()
        ui.onNodeWithTag("scene-reading-save").assertTextContains("Desfazer marcação")
        capture("light-reading")
        theme("Escuro")
        ui.onNodeWithTag("scene-reading-save").assertTextContains("Desfazer marcação")
        capture("dark-reading")
        back()
        capture("dark-index")
        open("choice")
        val apply = ui.onNodeWithTag("scene-choice-apply")
        val quiet = ui.onNodeWithTag("scene-choice-quiet")
        val balanced = ui.onNodeWithTag("scene-choice-balanced")
        quiet.performClick().assertIsSelected()
        balanced.assertTextContains("Em uso").assertIsNotSelected()
        apply.performScrollTo().assertIsEnabled().performClick()
        quiet.assertTextContains("Em uso")
        ui.onNodeWithTag("scene-choice-undo").performScrollTo().performClick()
        balanced.assertIsSelected().assertTextContains("Em uso")
        quiet.performScrollTo().performClick()
        apply.performScrollTo().performClick()
        capture("dark-choice")
        theme("Claro")
        capture("light-choice")
        back()
        open("precision")
        val increase = ui.onNodeWithText("Aumentar 5 pontos", substring = false)
        val slider = ui.onNode(hasAnyAncestor(hasTestTag("scene-precision-slider")) and
            SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress), useUnmergedTree = true)
        increase.performClick()
        assertPrecisionReading("55 %")
        capture("light-precision")
        val dial = ui.onNode(hasAnyAncestor(hasTestTag("scene-precision-dial")) and
            SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress), useUnmergedTree = true)
        dial.performTouchInput {
            swipe(Offset(width * .30f, height * .35f), Offset(width * .78f, centerY))
        }
        assertPrecisionReading("85 %")
        dial.performTouchInput {
            swipe(Offset(width * .95f, height * .93f), Offset(width * .80f, height * .98f))
        }
        assertPrecisionReading("85 %")
        theme("Escuro")
        slider.performScrollTo().performSemanticsAction(SemanticsActions.SetProgress) { check(it(95f)) }
        assertPrecisionReading("95 %")
        increase.performScrollTo().performClick().assertIsNotEnabled()
        assertPrecisionReading("100 %")
        capture("dark-precision")
        ui.onNodeWithTag("scene-precision-reset").performScrollTo().performClick().assertIsNotEnabled()
        assertPrecisionReading("50 %")
        back()
        open("reading")
        ui.onNodeWithTag("scene-reading-save").assertTextContains("Desfazer marcação")
            .performScrollTo().performClick().assertTextContains("Marcar para ler")
    }
}
