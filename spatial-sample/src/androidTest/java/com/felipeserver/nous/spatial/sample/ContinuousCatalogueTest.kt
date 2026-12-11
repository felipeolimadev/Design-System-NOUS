package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Tests the real launcher, not the historical MainActivity gallery.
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
        val password = SemanticsMatcher.keyIsDefined(SemanticsProperties.Password)
        fun masked(id: String) = ui.onNode(password and hasAnyAncestor(hasTestTag("figma-master-" + id)),
            useUnmergedTree = true)
        fun action(id: String, label: String) = inRow(id, hasText(label) and hasClickAction())

        // Password semantics intentionally remains present while revealed: this preserves
        // the sensitive autofill/accessibility classification independently of visual masking.
        show(ids.passwordHidden)
        masked(ids.passwordHidden).assertExists()
        action(ids.passwordHidden, "Mostrar").assertIsEnabled()
        capture(ids.passwordHidden, ids.theme + "-password-hidden")
        val hiddenPixels = masked(ids.passwordHidden).captureToImage().asAndroidBitmap()
        action(ids.passwordHidden, "Mostrar").performClick()
        masked(ids.passwordHidden).assertExists()
        action(ids.passwordHidden, "Ocultar").assertExists()
        action(ids.passwordHidden, "Ocultar").performClick()
        masked(ids.passwordHidden).assertExists()
        action(ids.passwordHidden, "Mostrar").assertExists()

        show(ids.passwordVisible)
        masked(ids.passwordVisible).assertExists()
        action(ids.passwordVisible, "Ocultar").assertIsEnabled()
        capture(ids.passwordVisible, ids.theme + "-password-visible")
        val visiblePixels = masked(ids.passwordVisible).captureToImage().asAndroidBitmap()
        assertEquals("Password input dimensions", hiddenPixels.width, visiblePixels.width)
        assertEquals("Password input dimensions", hiddenPixels.height, visiblePixels.height)
        var changedInputPixels = 0
        // Exclude the trailing visibility action; compare the actual text-entry region.
        for (y in 0 until hiddenPixels.height) for (x in 0 until (hiddenPixels.width * .65f).toInt()) {
            if (hiddenPixels.getPixel(x, y) != visiblePixels.getPixel(x, y)) changedInputPixels++
        }
        hiddenPixels.recycle()
        visiblePixels.recycle()
        assertTrue("Hidden and revealed password text must render differently", changedInputPixels > 8)
        action(ids.passwordVisible, "Ocultar").performClick()
        masked(ids.passwordVisible).assertExists()
        action(ids.passwordVisible, "Mostrar").assertExists()
        action(ids.passwordVisible, "Mostrar").performClick()
        masked(ids.passwordVisible).assertExists()
        action(ids.passwordVisible, "Ocultar").assertExists()

        show(ids.passwordDisabled)
        action(ids.passwordDisabled, "Mostrar").assertIsNotEnabled()
        masked(ids.passwordDisabled).assertExists()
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
