package com.felipeserver.nous.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.NousTheme
import com.felipeserver.nous.designsystem.patterns.NousSettingsSwitch
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ComponentTest {
    @get:Rule val compose = createComposeRule()
    @Test fun buttonAndSwitchSemantics() {
        compose.setContent {
            NousTheme(reduceTransparency = true) {
                var checked by remember { mutableStateOf(false) }
                Column {
                    NousButton({ checked = true }) { Text("Enable") }
                    NousButton({}, enabled = false) { Text("Disabled") }
                    NousSettingsSwitch("Option", null, checked, { checked = it })
                }
            }
        }
        compose.onNodeWithText("Disabled").assertIsNotEnabled()
        compose.onNodeWithText("Enable").performClick()
        compose.onNodeWithText("Option").assertIsOn().performClick().assertIsOff()
    }
}
