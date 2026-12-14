package com.felipeserver.nous.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.felipeserver.nous.designsystem.foundation.NousTheme
import com.felipeserver.nous.designsystem.spatial.SpatialTactileSwitch
import com.felipeserver.nous.designsystem.spatial.LocalSpatialSwitchHaptic
import com.felipeserver.nous.designsystem.motion.NousHaptic
import com.felipeserver.nous.designsystem.motion.LocalNousAcceptedHapticStudy
import com.felipeserver.nous.designsystem.motion.NousPulseGate
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Count the real switch dispatch requests; keep the Android View and ripple intact. Not physical actuator evidence. */
@RunWith(AndroidJUnit4::class)
class SwitchHapticContractTest {
    @get:Rule val compose = createComposeRule()

    @Test fun reconciledIntentRejectsVetoAndConfirmsEachAcceptedToggle() {
        val pulses = mutableListOf<NousHaptic>()
        var allow by mutableStateOf(false)
        var enabled by mutableStateOf(true)
        var checked by mutableStateOf(false)
        compose.setContent {
            NousTheme(reduceTransparency = true) {
                CompositionLocalProvider(LocalNousAcceptedHapticStudy provides true,
                    LocalSpatialSwitchHaptic provides { pulses.add(it); Unit }) {
                    SpatialTactileSwitch("Ativo", null, checked, { if (allow) checked = it },
                        Modifier.testTag("accepted"), enabled = enabled)
                }
            }
        }
        val node = compose.onNodeWithTag("accepted")
        node.performClick().assertIsOff()
        compose.runOnIdle { check(pulses.isEmpty()); allow = true }
        node.performClick().assertIsOn()
        compose.runOnIdle { check(pulses.size == 1) }
        node.performClick().assertIsOff()
        compose.runOnIdle { check(pulses.size == 2); enabled = false }
        node.assertIsNotEnabled().performTouchInput { click(center) }
        compose.runOnIdle { check(pulses.size == 2) }
    }

    @Test fun exactlyOnePulsePerValidChangeAndNoneOnCancelOrDisabled() {
        val pulses = mutableListOf<NousHaptic>()
        var changes = 0
        compose.setContent {
            NousTheme(reduceTransparency = true) {
                var checked by remember { mutableStateOf(false) }
                CompositionLocalProvider(LocalSpatialSwitchHaptic provides { pulses.add(it); Unit }) {
                    Column {
                        SpatialTactileSwitch("Ativo", null, checked, { changes++; checked = it }, Modifier.testTag("active"))
                        SpatialTactileSwitch("Indisponível", null, true, { error("Disabled switch changed") },
                            Modifier.testTag("disabled"), enabled = false)
                    }
                }
            }
        }
        val node = compose.onNodeWithTag("active").assertIsOff()
        node.performTouchInput { click(center) }.assertIsOn()
        compose.runOnIdle {
            check(changes == 1)
            check(pulses == listOf(NousHaptic.Selection))
        }
        node.performTouchInput { down(center); cancel() }.assertIsOn()
        compose.onNodeWithTag("disabled").assertIsNotEnabled().performTouchInput { click(center) }
        compose.runOnIdle { check(changes == 1 && pulses.size == 1) }
        node.performClick().assertIsOff()
        compose.runOnIdle { check(changes == 2 && pulses.size == 2) }
    }
}
