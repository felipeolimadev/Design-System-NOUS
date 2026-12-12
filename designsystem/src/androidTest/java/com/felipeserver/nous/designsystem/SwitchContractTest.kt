package com.felipeserver.nous.designsystem

import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.ui.semantics.SemanticsActions
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.felipeserver.nous.designsystem.components.NousSwitch
import com.felipeserver.nous.designsystem.foundation.NousTheme
import com.felipeserver.nous.designsystem.patterns.NousSettingsSwitch
import com.felipeserver.nous.designsystem.spatial.SpatialTactileSwitch
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Baseline contract shared by M02's three public presentations. */
@RunWith(AndroidJUnit4::class)
class SwitchContractTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun lightLtrContract() = verifyContract(dark = false, rtl = false, fontScale = 1f, reduced = false)
    @Test fun darkRtlLargeTextReducedMotionContract() = verifyContract(dark = true, rtl = true, fontScale = 2f, reduced = true)

    private var originalTouchMode: Boolean? = null
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()

    @After fun restoreInputMode() {
        originalTouchMode?.let { instrumentation.setInTouchMode(it) }
    }

    @Test fun keyboardSpaceTogglesEachPresentationOnce() {
        val ids = listOf("standalone", "settings", "tactile")
        val changes = IntArray(ids.size)
        compose.setContent {
            NousTheme(reduceTransparency = true) {
                val values = remember { mutableStateListOf(false, false, false) }
                Column {
                    ids.forEachIndexed { i, id ->
                        val change: (Boolean) -> Unit = { changes[i]++; values[i] = it }
                        val tag = Modifier.testTag(id)
                        when (id) {
                            "standalone" -> NousSwitch(values[i], change, tag)
                            "settings" -> NousSettingsSwitch("Preferência", "Descrição", values[i], change, tag)
                            "tactile" -> SpatialTactileSwitch("Preferência", "Descrição", values[i], change, tag)
                        }
                    }
                }
            }
        }
        originalTouchMode = compose.runOnIdle { compose.activity.window.decorView.isInTouchMode }
        instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_TAB)
        instrumentation.waitForIdleSync()
        ids.forEachIndexed { i, id ->
            val node = compose.onNodeWithTag(id).assertIsDisplayed().assertIsOff()
            node.performSemanticsAction(SemanticsActions.RequestFocus) { request -> check(request()) }
            node.assertIsFocused()
            // A semantics node can own Compose focus before its activity can receive real keys.
            compose.waitUntil(5_000) {
                compose.runOnIdle { compose.activity.window.decorView.hasWindowFocus() }
            }
            instrumentation.waitForIdleSync()
            instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_SPACE)
            compose.waitForIdle()
            node.assertIsOn().assertIsFocused()
            compose.runOnIdle { check(changes[i] == 1) }
            instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_SPACE)
            compose.waitForIdle()
            node.assertIsOff().assertIsFocused()
            compose.runOnIdle { check(changes[i] == 2) }
        }
    }

    private fun verifyContract(dark: Boolean, rtl: Boolean, fontScale: Float, reduced: Boolean) {
        val ids = listOf("standalone", "settings", "tactile")
        val changes = IntArray(ids.size)
        val disabledChanges = IntArray(ids.size)
        val role = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch)
        compose.setContent {
            NousTheme(darkTheme = dark, reduceTransparency = true, reduceMotion = reduced) {
                val density = LocalDensity.current
                CompositionLocalProvider(
                    LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
                    LocalDensity provides Density(density.density, fontScale),
                ) {
                    val values = remember { mutableStateListOf(false, false, false) }
                    Column(Modifier.widthIn(max = 320.dp).fillMaxWidth().verticalScroll(rememberScrollState())) {
                        ids.forEachIndexed { i, id ->
                            val update: (Boolean) -> Unit = { changes[i]++; values[i] = it }
                            val disabledUpdate: (Boolean) -> Unit = { disabledChanges[i]++ }
                            val enabledTag = Modifier.testTag(id)
                            val offTag = Modifier.testTag("$id-disabled-off")
                            val onTag = Modifier.testTag("$id-disabled-on")
                            when (id) {
                                "standalone" -> {
                                    NousSwitch(values[i], update, enabledTag)
                                    NousSwitch(false, disabledUpdate, offTag, enabled = false)
                                    NousSwitch(true, disabledUpdate, onTag, enabled = false)
                                }
                                "settings" -> {
                                    NousSettingsSwitch("Sincronização automática", "Descrição da preferência", values[i], update, enabledTag)
                                    NousSettingsSwitch("Indisponível", null, false, disabledUpdate, offTag, enabled = false)
                                    NousSettingsSwitch("Indisponível", null, true, disabledUpdate, onTag, enabled = false)
                                }
                                "tactile" -> {
                                    SpatialTactileSwitch("Sincronização automática", "Descrição da preferência", values[i], update, enabledTag)
                                    SpatialTactileSwitch("Indisponível", null, false, disabledUpdate, offTag, enabled = false)
                                    SpatialTactileSwitch("Indisponível", null, true, disabledUpdate, onTag, enabled = false)
                                }
                            }
                        }
                    }
                }
            }
        }
        // All nine controls expose exactly one switch role; no nested track action.
        compose.onAllNodes(role, useUnmergedTree = true).assertCountEquals(9)
        ids.forEachIndexed { i, id ->
            val node = compose.onNodeWithTag(id).performScrollTo().assertIsDisplayed()
                .assert(role).assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp).assertIsOff()
            if (id != "standalone") {
                node.assert(hasText("Sincronização automática"))
                    .assert(hasText("Descrição da preferência"))
            }
            // Activate via the logical leading area (label for rows).
            node.performTouchInput {
                click(if (id == "standalone") center else Offset(width * (if (rtl) .85f else .15f), center.y))
            }.assertIsOn()
            compose.runOnIdle { check(changes[i] == 1) }
            // Activate the logical trailing area (track for rows), not a second target.
            node.performTouchInput {
                click(if (id == "standalone") center else Offset(width * (if (rtl) .10f else .90f), center.y))
            }.assertIsOff()
            compose.runOnIdle { check(changes[i] == 2) }
            node.performTouchInput { down(center); cancel() }.assertIsOff()
            compose.runOnIdle { check(changes[i] == 2) }
            val off = compose.onNodeWithTag("$id-disabled-off").performScrollTo().assertIsNotEnabled().assertIsOff()
            off.performTouchInput { click(center) }.assertIsOff()
            val on = compose.onNodeWithTag("$id-disabled-on").performScrollTo().assertIsNotEnabled().assertIsOn()
            on.performTouchInput { click(center) }.assertIsOn()
            compose.runOnIdle { check(disabledChanges[i] == 0) }
        }
    }
}
