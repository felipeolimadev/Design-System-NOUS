package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Real system font scale, not a Compose-only density multiplier. */
@RunWith(AndroidJUnit4::class)
class EditorialTypographyScaleTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val theme get() = InstrumentationRegistry.getArguments().getString("theme") ?: "unknown"
    private var originalFontScale: String? = null
    private var originalFontScaleStored = false

    private fun shell(command: String): String {
        val descriptor = instrumentation.uiAutomation.executeShellCommand(command)
        return ParcelFileDescriptor.AutoCloseInputStream(descriptor).bufferedReader().use { it.readText() }
    }

    @Before fun rememberOriginalScaleAndSelectTheme() {
        val original = shell("settings get system font_scale").trim()
        check(original == "null" || original.toFloatOrNull()?.let { it.isFinite() && it > 0f } == true) {
            "Unexpected original font scale: $original"
        }
        originalFontScale = original
        originalFontScaleStored = fontScaleIsStored()
        val target = "spatial-theme-$theme"
        if (ui.onAllNodesWithTag(target).fetchSemanticsNodes().isEmpty()) {
            ui.onNodeWithText("Tema, direção e acessibilidade").performScrollTo().performClick()
            ui.onNodeWithText("Tema escuro").performScrollTo().performClick()
            ui.onNodeWithText("Concluir").assertIsDisplayed().performClick()
            ui.waitUntil(5000) { ui.onAllNodesWithTag(target).fetchSemanticsNodes().isNotEmpty() }
            ui.onNodeWithText("Interfaces que respiram.").performScrollTo()
        }
        ui.onNodeWithTag(target).assertExists()
    }

    private fun fontScaleIsStored(): Boolean =
        shell("settings list system").lineSequence().any { it.startsWith("font_scale=") }

    @After fun restoreSystemFontScale() {
        val original = originalFontScale ?: return
        if (!originalFontScaleStored) shell("settings delete system font_scale")
        else {
            check(original != "null") { "Stored font_scale had no readable value" }
            shell("settings put system font_scale $original")
        }
        ui.activityRule.scenario.recreate()
        ui.waitForIdle()
        if (originalFontScaleStored) assertEquals(original, shell("settings get system font_scale").trim())
        else assertTrue("font_scale key should remain absent", !fontScaleIsStored())
    }

    private fun setSystemFontScale(scale: Float) {
        shell("settings put system font_scale $scale")
        ui.activityRule.scenario.recreate()
        ui.waitForIdle()
        assertEquals(scale, ui.activity.resources.configuration.fontScale, 0.02f)
    }

    private fun selectEditorialSpecimen() {
        if (ui.onAllNodesWithText("Abrir laboratório P0").fetchSemanticsNodes().isNotEmpty()) {
            ui.onNodeWithText("Abrir laboratório P0").performScrollTo().performClick()
        }
        val axes = listOf("Materiais", "Geometria", "Densidade", "Interação", "Estados")
        val currentAxis = axes.firstOrNull { ui.onAllNodesWithText(it).fetchSemanticsNodes().isNotEmpty() }
        if (currentAxis != null) {
            ui.onNodeWithText(currentAxis).performScrollTo().performClick()
            ui.onNodeWithText("Tipografia").performClick()
        }
        val variants = listOf("A · Editorial mista", "B · Manrope normal", "C · Manrope semibold")
        val currentVariant = variants.firstOrNull { ui.onAllNodesWithText(it).fetchSemanticsNodes().isNotEmpty() }
        if (currentVariant != variants.first()) {
            currentVariant?.let { ui.onNodeWithText(it).performScrollTo().performClick() }
            ui.onNodeWithText(variants.first()).performClick()
        }
    }

    private fun capture(scale: Int) {
        ui.waitForIdle()
        instrumentation.waitForIdleSync()
        SystemClock.sleep(450)
        val node = ui.onNodeWithTag("p0-factor-typography-0").performScrollTo().assertIsDisplayed()
        val bitmap = node.captureToImage().asAndroidBitmap()
        val directory = File(instrumentation.targetContext.filesDir, "spatial-review").apply { mkdirs() }
        File(directory, "$theme-typography-$scale.png").outputStream().use {
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
        bitmap.recycle()
    }

    @Test fun editorialScaleRemainsVisibleAt100130And200Percent() {
        val roles = listOf("displayLarge", "displayMedium", "displaySmall", "headlineLarge",
            "headlineMedium", "headlineSmall", "titleLarge", "titleMedium", "titleSmall",
            "bodyLarge", "bodyMedium", "bodySmall", "labelLarge", "labelMedium", "labelSmall", "numerals")
        listOf(100 to 1f, 130 to 1.3f, 200 to 2f).forEachIndexed { index, (label, scale) ->
            setSystemFontScale(scale)
            if (index == 0) selectEditorialSpecimen()
            assertEquals(scale, ui.activity.resources.configuration.fontScale, 0.02f)
            roles.forEach { role ->
                val node = ui.onNodeWithTag("p0-type-role-$role")
                node.performScrollTo().assertIsDisplayed()
                val semantics = node.fetchSemanticsNode()
                val bounds = semantics.boundsInRoot
                assertTrue("Typography role clipped vertically: $role / $bounds",
                    bounds.height + 1f >= semantics.size.height)
                assertTrue("Typography role clipped horizontally: $role / $bounds",
                    bounds.width + 1f >= semantics.size.width)
            }
            capture(label)
        }
    }
}
