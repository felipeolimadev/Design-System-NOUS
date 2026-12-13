package com.felipeserver.nous.designsystem

import android.view.KeyEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.SemanticsActions
import com.felipeserver.nous.designsystem.spatial.SpatialPrecisionSlider
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.activity.ComponentActivity
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.iconography.NousSymbols
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AdvancedComponentTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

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

    @Test fun menuReachesLastActionFromEachCornerInBothDirections() {
        val corners = listOf(Alignment.TopStart, Alignment.TopEnd, Alignment.BottomStart, Alignment.BottomEnd)
        var corner by mutableStateOf(corners.first())
        var direction by mutableStateOf(LayoutDirection.Ltr)
        var actions = 0
        compose.setContent {
            NousTheme(reduceTransparency = true) {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    var open by remember { mutableStateOf(false) }
                    Box(Modifier.fillMaxSize().safeDrawingPadding().padding(8.dp)) {
                        Box(Modifier.align(corner)) {
                            NousButton({ open = true }, Modifier.testTag("corner-menu")) { Text("Ações") }
                            NousDropdownMenu(open, { open = false }) {
                                for (index in 1..20) {
                                    DropdownMenuItem(text = { Text("Opção $index") }, onClick = {
                                        check(index == 20)
                                        actions++
                                        open = false
                                    })
                                }
                            }
                        }
                    }
                }
            }
        }
        val last = compose.onNode(hasText("Opção 20") and hasAnyAncestor(isPopup()) and hasClickAction())
        for (layoutDirection in listOf(LayoutDirection.Ltr, LayoutDirection.Rtl)) {
            for (anchor in corners) {
                compose.runOnIdle {
                    direction = layoutDirection
                    corner = anchor
                }
                compose.onNodeWithTag("corner-menu").assertIsDisplayed().performClick()
                last.performScrollTo().assertIsDisplayed().assertHeightIsAtLeast(48.dp)
                val node = last.fetchSemanticsNode()
                check(node.boundsInRoot.height + 1f >= node.size.height &&
                    node.boundsInRoot.width + 1f >= node.size.width) {
                    "Last option clipped at $anchor in $layoutDirection"
                }
                last.performClick()
                last.assertDoesNotExist()
            }
        }
        compose.runOnIdle { check(actions == corners.size * 2) }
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

    private var originalTouchMode: Boolean? = null
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()

    @After fun restoreInputMode() {
        originalTouchMode?.let { instrumentation.setInTouchMode(it) }
    }

    @Test fun expandableCardKeyboardRtlAndLongTitle() {
        val title = "Detalhes da configuração de sincronização automática"
        var changes = 0
        compose.setContent {
            NousProductTheme(NousProductProfile.Editorial, reduceTransparency = true) {
                val density = LocalDensity.current
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl,
                    LocalDensity provides Density(density.density, 1.3f)) {
                    var expanded by remember { mutableStateOf(false) }
                    NousExpandableCard(title, expanded, { changes++; expanded = it },
                        Modifier.width(280.dp)) {
                        Text("Conteúdo", Modifier.testTag("expanded-body"))
                    }
                }
            }
        }
        val heading = compose.onNode(hasText(title) and hasClickAction())
            .assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        val text = compose.onNodeWithText(title, useUnmergedTree = true)
        val layouts = mutableListOf<TextLayoutResult>()
        text.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { get ->
            check(get(layouts))
        }
        check(layouts.single().lineCount > 1)
        // Only the header is actionable; the chevron is decorative.
        compose.onAllNodes(hasClickAction(), useUnmergedTree = true).assertCountEquals(1)
        originalTouchMode = compose.prepareKeyboardWindow(instrumentation)
        heading.performSemanticsAction(SemanticsActions.RequestFocus) { request -> check(request()) }
        heading.assertIsFocused()
        compose.awaitKeyboardMode()
        instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_ENTER)
        compose.waitForIdle()
        compose.runOnIdle {
            check(changes == 1) {
                "Native Enter callback count=$changes; windowFocus=${compose.activity.window.decorView.hasWindowFocus()}; touchMode=${compose.activity.window.decorView.isInTouchMode}"
            }
        }
        val body = compose.onNodeWithTag("expanded-body").assertIsDisplayed()
        val titleBounds = text.fetchSemanticsNode().boundsInRoot
        val bodyBounds = body.fetchSemanticsNode().boundsInRoot
        check(kotlin.math.abs(titleBounds.right - bodyBounds.right) <= 1.5f) {
            "RTL title and body must share the leading edge"
        }
        heading.assertIsFocused()
        compose.runOnIdle { check(changes == 1) }
        heading.performSemanticsAction(SemanticsActions.Collapse)
        body.assertDoesNotExist()
        heading.assertIsFocused()
        compose.runOnIdle { check(changes == 2) }
    }

    @Test fun precisionValueMatchesAnnouncementAcrossOverloads() {
        var changes = 0
        compose.setContent {
            NousTheme(reduceTransparency = true) {
                var iso by remember { mutableFloatStateOf(100f) }
                Column {
                    // Source compatibility: the original overload omits enabled.
                    SpatialPrecisionSlider(iso, { changes++; iso = it }, "ISO",
                        range = 100f..800f, display = { it.toInt().toString() + " ISO" })
                    SpatialPrecisionSlider(200f, { error("Disabled precision changed") },
                        "ISO indisponível", enabled = false, range = 100f..800f,
                        display = { it.toInt().toString() + " ISO" })
                }
            }
        }
        fun announced(value: String) =
            SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, value)
        val slider = compose.onNodeWithContentDescription("ISO")
        slider.assertIsDisplayed().assert(announced("100 ISO"))
        compose.onNodeWithText("100 ISO").assertIsDisplayed()
        slider.performSemanticsAction(SemanticsActions.SetProgress) { set -> check(set(400f)) }
        slider.assert(announced("400 ISO"))
        compose.onNodeWithText("400 ISO").assertIsDisplayed()
        compose.runOnIdle { check(changes == 1) }
        val disabled = compose.onNodeWithContentDescription("ISO indisponível")
            .assertIsDisplayed().assertIsNotEnabled().assert(announced("200 ISO"))
        disabled.performTouchInput { swipeRight() }
        disabled.assert(announced("200 ISO"))
        compose.onNodeWithText("200 ISO").assertIsDisplayed()
        compose.runOnIdle { check(changes == 1) }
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
