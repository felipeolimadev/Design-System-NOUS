package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Tests the opt-in review catalogue, separate from the app launcher.
 * Forced Pressed/Focused fixtures are visual references, not actual focus/input evidence. */
@RunWith(AndroidJUnit4::class)
class ContinuousCatalogueTest {
    @get:Rule val ui = createAndroidComposeRule<ContinuousCatalogueActivity>()
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()

    private fun show(id: String): SemanticsNodeInteraction {
        ui.onNodeWithTag("recording-catalogue").performScrollToKey(id)
        return ui.onNodeWithTag("figma-master-" + id).assertIsDisplayed()
    }

    private fun inRow(id: String, matcher: SemanticsMatcher): SemanticsNodeInteraction =
        ui.onNode(matcher and hasAnyAncestor(hasTestTag("figma-master-" + id)))

    private fun capture(id: String, name: String) {
        ui.waitForIdle()
        instrumentation.waitForIdleSync()
        SystemClock.sleep(450)
        val bitmap = ui.onNodeWithTag("figma-master-" + id).assertIsDisplayed()
            .captureToImage().asAndroidBitmap()
        val directory = File(instrumentation.targetContext.filesDir, "catalogue-review")
        check(directory.isDirectory || directory.mkdirs())
        File(directory, "$name.png").outputStream().use {
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    private data class ThemeIds(
        val theme: String, val button: String, val pressed: String, val focused: String,
        val disabledButton: String, val off: String, val on: String, val disabledSwitch: String,
        val error: String, val collapsed: String, val expanded: String,
        val passwordHidden: String, val passwordVisible: String, val passwordDisabled: String
    )

    private fun exercisePassword(ids: ThemeIds) {
        val editable = SemanticsMatcher.keyIsDefined(SemanticsProperties.EditableText)
        fun input(id: String) = ui.onNode(editable and hasAnyAncestor(hasTestTag("figma-master-" + id)),
            useUnmergedTree = true)
        fun action(id: String, label: String) = inRow(id, hasText(label) and hasClickAction())

        // The platform Password flag may differ for initial/revealed fields.
        // Inspect the actual laid-out text, not a flag, label or unrelated pixels.
        fun assertRendered(id: String, revealed: Boolean) {
            val layouts = mutableListOf<TextLayoutResult>()
            input(id).performSemanticsAction(SemanticsActions.GetTextLayoutResult) { get ->
                assertTrue("Text layout available", get(layouts))
            }
            assertTrue("Text layout returned", layouts.isNotEmpty())
            val rendered = layouts.first().layoutInput.text.text
            if (revealed) {
                assertEquals("Revealed fixture", "exemplo", rendered)
            } else {
                assertEquals("Masked fixture length", "exemplo".length, rendered.length)
                assertTrue("Masked fixture glyphs", rendered.all { it == '\u2022' })
            }
        }

        show(ids.passwordHidden)
        assertRendered(ids.passwordHidden, false)
        action(ids.passwordHidden, "Mostrar").assertIsEnabled()
        capture(ids.passwordHidden, ids.theme + "-password-hidden")
        action(ids.passwordHidden, "Mostrar").performClick()
        assertRendered(ids.passwordHidden, true)
        action(ids.passwordHidden, "Ocultar").performClick()
        assertRendered(ids.passwordHidden, false)

        show(ids.passwordVisible)
        assertRendered(ids.passwordVisible, true)
        action(ids.passwordVisible, "Ocultar").assertIsEnabled()
        capture(ids.passwordVisible, ids.theme + "-password-visible")
        action(ids.passwordVisible, "Ocultar").performClick()
        assertRendered(ids.passwordVisible, false)
        action(ids.passwordVisible, "Mostrar").performClick()
        assertRendered(ids.passwordVisible, true)

        show(ids.passwordDisabled)
        action(ids.passwordDisabled, "Mostrar").assertIsNotEnabled()
        input(ids.passwordDisabled).assertIsNotEnabled()
        assertRendered(ids.passwordDisabled, false)
        capture(ids.passwordDisabled, ids.theme + "-password-disabled")
    }

    private fun exercise(ids: ThemeIds) {
        val theme = ids.theme
        show(ids.button)
        val button = inRow(ids.button, hasText("Continuar") and hasClickAction())
        button.assertIsEnabled()
        capture(ids.button, "$theme-button-default")
        button.performClick()
        inRow(ids.button, hasText("Continuar")).assertExists()
        // The callback feedback lives outside the specimen tag in the same list item.
        ui.onNodeWithText("Ação executada").assertExists()

        show(ids.pressed)
        capture(ids.pressed, "$theme-button-pressed-reference")
        show(ids.focused)
        capture(ids.focused, "$theme-button-focused-reference")
        show(ids.disabledButton)
        inRow(ids.disabledButton, hasText("Continuar") and hasClickAction()).assertIsNotEnabled()
        capture(ids.disabledButton, "$theme-button-disabled")

        // Canonical master IDs: capture all affected input families without
        // pretending a reference-only Focused specimen is actual focus.
        val inputIds = if (theme == "light")
            listOf("10:1786", "10:1826", "10:1880", "10:1896")
        else listOf("10:1793", "10:1833", "10:1888", "10:1906")
        val editable = SemanticsMatcher.keyIsDefined(SemanticsProperties.EditableText)
        for ((index, name) in listOf("field-default", "field-disabled", "search-empty", "search-filled").withIndex()) {
            val id = inputIds[index]
            show(id)
            val input = ui.onNode(editable and hasAnyAncestor(hasTestTag("figma-master-" + id)), useUnmergedTree = true)
            if (index == 1) input.assertIsNotEnabled() else input.assertIsEnabled()
            capture(id, "$theme-$name")
        }
        show(ids.error)
        inRow(ids.error, hasText("Texto inválido")).assertExists()
        inRow(ids.error, hasText("Confira o valor")).assertExists()
        capture(ids.error, "$theme-field-error")

        show(ids.off)
        val toggle = inRow(ids.off, hasClickAction())
        toggle.assertIsEnabled().assertIsOff()
        capture(ids.off, "$theme-switch-off")
        toggle.performClick().assertIsOn()
        toggle.performClick().assertIsOff()
        show(ids.on)
        inRow(ids.on, hasClickAction()).assertIsOn()
        capture(ids.on, "$theme-switch-on")
        show(ids.disabledSwitch)
        inRow(ids.disabledSwitch, hasClickAction()).assertIsNotEnabled()
        capture(ids.disabledSwitch, "$theme-switch-disabled")

        show(ids.collapsed)
        inRow(ids.collapsed, hasText("Conteúdo expandido")).assertDoesNotExist()
        capture(ids.collapsed, "$theme-card-collapsed")
        inRow(ids.collapsed, hasText("Detalhes") and hasClickAction()).performClick()
        inRow(ids.collapsed, hasText("Conteúdo expandido")).assertExists()
        show(ids.expanded)
        inRow(ids.expanded, hasText("Conteúdo expandido")).assertExists()
        capture(ids.expanded, "$theme-card-expanded")
        exercisePassword(ids)
    }

    @Test fun lightStates() = exercise(ThemeIds("light", "10:127", "10:133", "10:139",
        "10:145", "10:1964", "10:1972", "10:1980", "10:1812", "10:3205", "10:3217", "10:1586", "10:1602", "10:1618"))

    @Test fun darkStates() = exercise(ThemeIds("dark", "10:130", "10:136", "10:142",
        "10:148", "10:1968", "10:1976", "10:1984", "10:1819", "10:3211", "10:3225", "10:1594", "10:1610", "10:1627"))
}
