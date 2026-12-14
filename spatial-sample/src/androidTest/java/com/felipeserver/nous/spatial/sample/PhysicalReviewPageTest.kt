package com.felipeserver.nous.spatial.sample

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PhysicalReviewPageTest {
    @get:Rule val ui = createAndroidComposeRule<LibraryActivity>()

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
