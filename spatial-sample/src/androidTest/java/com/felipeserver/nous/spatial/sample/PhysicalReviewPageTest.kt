package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
import android.view.Choreographer
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PhysicalReviewPageTest {
    @get:Rule val ui = createAndroidComposeRule<LibraryActivity>()

    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()

    private fun capture(name: String) {
        ui.waitForIdle()
        val barrier = CountDownLatch(1)
        instrumentation.runOnMainSync {
            val clock = Choreographer.getInstance()
            clock.postFrameCallback { clock.postFrameCallback { clock.postFrameCallback { barrier.countDown() } } }
        }
        check(barrier.await(5, TimeUnit.SECONDS))
        instrumentation.waitForIdleSync()
        val image = checkNotNull(instrumentation.uiAutomation.takeScreenshot())
        val dir = File(instrumentation.targetContext.filesDir, "physical-review")
        check(dir.isDirectory || dir.mkdirs())
        try {
            File(dir, "$name.png").outputStream().use {
                check(image.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        } finally { image.recycle() }
    }

    private fun theme(label: String) {
        ui.onNodeWithTag("library-settings").performClick()
        ui.onNodeWithText(label, substring = false).performScrollTo().performClick()
        ui.onNodeWithText("Concluir", substring = false).performClick()
    }

    private fun instrument(tag: String): SemanticsNodeInteraction {
        val node = ui.onNodeWithTag(tag).performScrollTo()
        node.assertExists()
        val progress = SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress)
        return ui.onNode(progress and (hasTestTag(tag) or hasAnyAncestor(hasTestTag(tag))), useUnmergedTree = true)
    }

    private fun setValue(tag: String, value: Float) {
        val node = instrument(tag)
        node.performSemanticsAction(SemanticsActions.SetProgress) { set -> check(set(value)) }
        val info = node.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
        check(kotlin.math.abs(info.current - value) < .011f) { "$tag: expected $value, got ${info.current}" }
    }

    @Test fun physicalMatrixTwoThemesAndBothVariants() {
        ui.onNodeWithTag("library-nav-lab").performClick()
        ui.onNodeWithTag("lab-entry-physical").performScrollTo().performClick()
        for ((theme, title) in listOf("light" to "Claro", "dark" to "Escuro")) {
            theme(title)
            for ((variant, label) in listOf("A" to "Padrão", "B" to "Novo")) {
                ui.onNodeWithText(label, substring = false).performScrollTo().performClick()
                ui.onNodeWithTag("physical-reset").performScrollTo().performClick()
                val prefix = "$theme-$variant"
                ui.onNodeWithTag("physical-button").performScrollTo().assertIsEnabled().performClick()
                ui.onNodeWithTag("physical-clicks").assertTextEquals("Ações aceitas: 1")
                capture("$prefix-button")
                ui.onNodeWithTag("physical-switch").performScrollTo().assertIsOff().performClick().assertIsOn()
                capture("$prefix-switch")
                setValue("physical-slider", .75f)
                capture("$prefix-slider")
                setValue("physical-dial", .75f)
                capture("$prefix-dial")
                ui.onNodeWithTag("physical-menu").performScrollTo().performClick()
                val item = ui.onNode(hasText("Salvar nota") and hasClickAction() and hasAnyAncestor(isPopup()))
                item.assertIsDisplayed()
                capture("$prefix-menu")
                item.performClick()
                ui.onNodeWithTag("physical-menu-result").assertTextEquals("Última ação: Salvar nota")
                ui.onNodeWithTag("physical-enable").performScrollTo().performClick()
                ui.onNodeWithTag("physical-button").assertIsNotEnabled()
                ui.onNodeWithTag("physical-switch").assertIsNotEnabled().assertIsOn()
                ui.onNodeWithTag("physical-menu").assertIsNotEnabled()
                ui.onNodeWithTag("physical-dial").assertDoesNotExist()
                ui.onNodeWithTag("physical-reset").performScrollTo().performClick()
                ui.onNodeWithTag("physical-clicks").assertTextEquals("Ações aceitas: 0")
                ui.onNodeWithTag("physical-switch").assertIsOff()
                check(instrument("physical-slider").fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current == .5f)
                check(instrument("physical-dial").fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current == .5f)
            }
        }
        ui.onNodeWithText("Voltar", substring = false).performClick()
        ui.onNodeWithTag("lab-index").assertIsDisplayed()
        ui.onNodeWithTag("library-nav-library").performClick()
        ui.onNodeWithTag("library-list").assertIsDisplayed()
    }

    @Test fun candidatePageSupportsRealActionsAndBaselineComparison() {
        ui.onNodeWithText("Laboratório", substring = false).performClick()
        ui.onNodeWithTag("lab-entry-physical").performScrollTo().performClick()
        ui.onNodeWithTag("physical-variant").assertTextEquals("Candidatos experimentais ativos")
        ui.onNodeWithTag("physical-button").performScrollTo().performClick()
        ui.onNodeWithTag("physical-clicks").assertTextEquals("Ações aceitas: 1")
        ui.onNodeWithTag("physical-switch").performScrollTo().assertIsOff().performClick().assertIsOn()
        ui.onNodeWithTag("physical-menu").performScrollTo().performClick()
        ui.onNode(hasText("Salvar nota") and hasClickAction() and hasAnyAncestor(isPopup())).performClick()
        ui.onNodeWithTag("physical-menu-result").assertTextEquals("Última ação: Salvar nota")
        ui.onNodeWithText("Padrão", substring = false).performScrollTo().performClick()
        ui.onNodeWithTag("physical-variant").assertTextEquals("Implementações padrão ativas")
        ui.onNodeWithTag("physical-switch").performScrollTo().assertIsOn()
        ui.onNodeWithTag("physical-reset").performScrollTo().performClick()
        ui.onNodeWithTag("physical-switch").performScrollTo().assertIsOff()
    }
}
