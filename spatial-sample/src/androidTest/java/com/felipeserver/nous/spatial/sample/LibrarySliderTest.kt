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
    private fun capture(name: String) {
        ui.onNodeWithTag("library-specimen").performScrollTo()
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
        assertEquals(listOf(40f), values())
        set(60f)
        assertEquals(listOf(60f), values())
        capture("light-slider")
        select("0–100", "0–200")
        select("NousSlider", "SpatialPrecisionSlider")
        select("Contínuo", "10 intervalos")
        set(120f)
        assertEquals(listOf(120f), values())
        capture("light-precision")
        theme("Escuro")
        ui.activityRule.scenario.recreate()
        assertEquals(listOf(120f), values())
        capture("dark-precision")
        select("SpatialPrecisionSlider", "NousRangeSlider")
        assertEquals(listOf(25f, 75f), values())
        val lower = ui.onAllNodes(progress).fetchSemanticsNodes().minBy {
            it.config[SemanticsProperties.ProgressBarRangeInfo].current
        }.config[SemanticsProperties.ProgressBarRangeInfo]
        ui.onNode(progress and SemanticsMatcher.expectValue(SemanticsProperties.ProgressBarRangeInfo, lower) and action)
            .performSemanticsAction(SemanticsActions.SetProgress) { check(it(50f)) }
        assertEquals(listOf(50f,75f), values())
        capture("dark-range")
        ui.onNode(hasText("Habilitado") and hasClickAction()).performScrollTo().performClick()
        ui.onAllNodes(progress).assertCountEquals(2)
        ui.onAllNodes(progress)[0].assertIsNotEnabled()
        ui.onAllNodes(progress)[1].assertIsNotEnabled()
        theme("Claro")
        capture("light-range-disabled")
        ui.onNodeWithText("Restaurar", substring = false).performScrollTo().performClick()
        assertEquals(listOf(40f), values())
        ui.onNode(progress).assertIsEnabled()
        theme("Escuro")
        capture("dark-slider-reset")
    }
}
