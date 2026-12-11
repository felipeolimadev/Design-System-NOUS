package com.felipeserver.nous.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.SemanticsActions
import com.felipeserver.nous.designsystem.spatial.SpatialPrecisionSlider
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.iconography.NousSymbols
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AdvancedComponentTest {
    @get:Rule val compose = createComposeRule()

    @Test fun segmentedSelectionAndExpand() {
        compose.setContent {
            NousProductTheme(NousProductProfile.Editorial, reduceTransparency = true) {
                var id by remember { mutableStateOf("a") }
                var open by remember { mutableStateOf(false) }
                Column {
                    NousSegmentedControl(listOf("a" to "Alpha", "b" to "Beta"), id, { id = it })
                    NousExpandableCard("Details", open, { open = it }) { Text("Expanded body") }
                }
            }
        }
        compose.onNodeWithText("Beta").performClick().assertIsSelected()
        compose.onNodeWithText("Expanded body").assertDoesNotExist()
        compose.onNodeWithText("Details").performClick()
        compose.onNodeWithText("Expanded body").assertExists()
        compose.onNodeWithText("Details").performSemanticsAction(SemanticsActions.Collapse)
        compose.onNodeWithText("Expanded body").assertDoesNotExist()
        compose.onNodeWithText("Details").performSemanticsAction(SemanticsActions.Expand)
        compose.onNodeWithText("Expanded body").assertExists()
        compose.onNodeWithText("Alpha").assertIsNotSelected()
        compose.onNodeWithText("Beta").assertIsSelected()
    }

    @Test fun disabledPrecisionIsOwnedByCaller() {
        compose.setContent {
            NousTheme(reduceTransparency = true) {
                SpatialPrecisionSlider(.5f, { error("Disabled slider changed") }, "ISO", enabled = false)
            }
        }
        compose.onNodeWithContentDescription("ISO").assertIsNotEnabled().performTouchInput {
            swipeRight()
        }
        compose.waitForIdle()
    }

    @Test fun stableActionsAndDisabledLoading() {
        var actual = ""
        compose.setContent {
            NousTheme(reduceTransparency = true) {
                Column {
                    NousActionToolbar(listOf(NousAction("save", "Save", NousSymbols.Bookmark)), { actual = it }, "More")
                    NousActionButton("Working", {}, loading = true)
                }
            }
        }
        compose.onNodeWithContentDescription("Save").performClick()
        compose.runOnIdle { check(actual == "save") }
        compose.onNodeWithText("Working").assertIsNotEnabled()
    }
}
