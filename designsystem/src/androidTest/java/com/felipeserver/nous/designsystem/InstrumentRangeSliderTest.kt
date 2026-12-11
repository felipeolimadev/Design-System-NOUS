package com.felipeserver.nous.designsystem

import androidx.compose.runtime.*
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.felipeserver.nous.designsystem.components.NousRangeSlider
import com.felipeserver.nous.designsystem.foundation.NousTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class InstrumentRangeSliderTest {
    @get:Rule val compose = createComposeRule()
    private val progress = SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)

    private fun endpoints(): List<Float> = compose.onAllNodes(progress).fetchSemanticsNodes()
        .map { it.config[SemanticsProperties.ProgressBarRangeInfo].current }.sorted()

    @Test fun controlledIntervalCanMoveBeyondPreviousEndpoints() {
        var range by mutableStateOf(2f..4f)
        compose.setContent {
            NousTheme(reduceTransparency = true) {
                NousRangeSlider(range, { range = it }, valueRange = 0f..10f)
            }
        }
        check(endpoints() == listOf(2f,4f))
        compose.runOnIdle { range = 7f..9f }
        compose.waitForIdle()
        check(endpoints() == listOf(7f,9f))
        compose.runOnIdle { range = 1f..3f }
        compose.waitForIdle()
        check(endpoints() == listOf(1f,3f))
        val lower = SemanticsMatcher.expectValue(SemanticsProperties.ProgressBarRangeInfo,
            compose.onAllNodes(progress).fetchSemanticsNodes().minBy {
                it.config[SemanticsProperties.ProgressBarRangeInfo].current
            }.config[SemanticsProperties.ProgressBarRangeInfo])
        compose.onNode(lower and SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress))
            .performSemanticsAction(SemanticsActions.SetProgress) { it(2f) }
        compose.runOnIdle { check(range.start == 2f && range.endInclusive == 3f) }
    }

    @Test fun disabledEndpointsExposeDisabledSemantics() {
        compose.setContent {
            NousTheme(reduceTransparency = true) {
                NousRangeSlider(.2f.. .8f, {}, enabled = false)
            }
        }
        compose.onAllNodes(progress).assertCountEquals(2)
        compose.onAllNodes(progress)[0].assertIsNotEnabled()
        compose.onAllNodes(progress)[1].assertIsNotEnabled()
    }
}
