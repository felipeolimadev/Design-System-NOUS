package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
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
class LibrarySliderTest {
    @get:Rule val ui = createAndroidComposeRule<LibraryActivity>()
    private val progress = SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo) and
        hasAnyAncestor(hasTestTag("library-specimen"))
    private val action = SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress)

    private fun values() = ui.onAllNodes(progress).fetchSemanticsNodes()
        .map { it.config[SemanticsProperties.ProgressBarRangeInfo].current }.sorted()
    // Compose interpolates normalized Float fractions. Keep the endpoint count
    // exact and tolerate only numerical noise (< 0.001% of the 100-unit range).
    private fun assertValues(vararg expected: Float) {
        val actual = values()
        assertEquals("Endpoint count", expected.size, actual.size)
        expected.forEachIndexed { index, value ->
            assertEquals("Endpoint $index", value, actual[index], .0005f)
        }
    }
    private fun assertPrecisionContract() {
        val node = ui.onNode(progress).fetchSemanticsNode().config
        assertEquals("120", node[SemanticsProperties.StateDescription])
        val info = node[SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(0f, info.range.start, .0005f)
        assertEquals(200f, info.range.endInclusive, .0005f)
        assertEquals(9, info.steps)
        ui.onNodeWithTag("library-slider-reading").assertTextContains("Valor atual: 120")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.HideFromAccessibility))
    }
    private fun set(value: Float) {
        ui.onNode(progress and action).performSemanticsAction(SemanticsActions.SetProgress) { check(it(value)) }
        ui.waitForIdle()
    }
    private fun theme(label: String) {
        ui.onNodeWithTag("library-settings").performClick()
        ui.onNodeWithText(label, substring = false).performScrollTo().performClick()
        ui.onNodeWithText("Concluir", substring = false).performClick()
    }
    private fun select(current: String, next: String) {
        ui.onNode(hasText(current) and hasClickAction()).performScrollTo().performClick()
        ui.onNode(hasText(next) and hasClickAction() and hasAnyAncestor(isPopup())).performClick()
        ui.waitForIdle()
    }
    private fun selectVariant(current: String, next: String) {
        val variant = hasAnyAncestor(hasTestTag("library-variant"))
        val inline = ui.onAllNodes(hasText(next, substring = false) and variant and hasClickAction())
        if (inline.fetchSemanticsNodes().size == 1) inline[0].performScrollTo().performClick()
        else select(current, next)
        ui.waitForIdle()
    }

    private fun capture(name: String, scrollToSpecimen: Boolean = true) {
        if (scrollToSpecimen) ui.onNodeWithTag("library-specimen").performScrollTo()
        ui.waitForIdle()
        SystemClock.sleep(450)
        val bitmap = ui.onNodeWithTag("sample-library-root").captureToImage().asAndroidBitmap()
        val dir = File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir, "slider-review").apply { mkdirs() }
        try { File(dir, "$name.png").outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) } }
        finally { bitmap.recycle() }
    }

    @Test fun realSlidersRangeStepsAndSavedState() {
        theme("Claro")
        ui.onNode(hasSetTextAction()).performTextReplacement("G30")
        ui.onNodeWithTag("library-entry-G30").assertIsDisplayed().performClick()
        assertValues(40f)
        set(60f)
        assertValues(60f)
        capture("light-slider")
        selectVariant("Simples", "Precisão")
        assertValues(40f)
        select("0–100", "0–200")
        select("Contínuo", "10 intervalos")
        set(120f)
        assertValues(120f)
        assertPrecisionContract()
        capture("light-precision")
        theme("Escuro")
        ui.activityRule.scenario.recreate()
        assertValues(120f)
        assertPrecisionContract()
        capture("dark-precision")
        selectVariant("Precisão", "Intervalo")
        assertValues(25f, 75f)
        val lower = ui.onAllNodes(progress).fetchSemanticsNodes().minBy {
            it.config[SemanticsProperties.ProgressBarRangeInfo].current
        }.config[SemanticsProperties.ProgressBarRangeInfo]
        ui.onNode(progress and SemanticsMatcher.expectValue(SemanticsProperties.ProgressBarRangeInfo, lower) and action)
            .performSemanticsAction(SemanticsActions.SetProgress) { check(it(50f)) }
        assertValues(50f,75f)
        capture("dark-range")
        ui.onNode(hasText("Habilitado") and hasClickAction()).performScrollTo().performClick()
        ui.onAllNodes(progress).assertCountEquals(2)
        ui.onAllNodes(progress)[0].assertIsNotEnabled()
        ui.onAllNodes(progress)[1].assertIsNotEnabled()
        theme("Claro")
        capture("light-range-disabled")
        ui.onNodeWithText("Restaurar", substring = false).performScrollTo().performClick()
        assertValues(25f, 75f)
        ui.onAllNodes(progress)[0].assertIsEnabled()
        ui.onAllNodes(progress)[1].assertIsEnabled()
        theme("Escuro")
        capture("dark-range-reset")
        selectVariant("Intervalo", "Precisão")
        assertValues(120f)
        assertPrecisionContract()
        selectVariant("Precisão", "Simples")
        assertValues(60f)

        ui.onNodeWithTag("library-settings").performClick()
        select("Escala", "200%")
        ui.onNodeWithText("Concluir", substring = false).assertIsDisplayed().performClick()
        val detail = ui.onNodeWithTag("library-detail-G30")
        val toolbar = ui.onNodeWithTag("library-toolbar-title")
        fun scrollTitle(amount: Float) {
            detail.performSemanticsAction(SemanticsActions.ScrollBy) { check(it(0f, amount)) }
            ui.waitForIdle()
        }
        scrollTitle(-2000f)
        toolbar.assertTextContains("Componentes")
        ui.onAllNodes(hasText("Controles deslizantes", substring = false)).assertCountEquals(1)
        scrollTitle(2000f)
        toolbar.assertIsDisplayed().assertTextContains("Controles deslizantes")
        ui.onAllNodes(hasText("Controles deslizantes", substring = false)).assertCountEquals(1)
        capture("dark-title-condensed", scrollToSpecimen = false)
        scrollTitle(-2000f)
        toolbar.assertTextContains("Componentes")
        ui.onAllNodes(hasText("Controles deslizantes", substring = false)).assertCountEquals(1)
    }
}
