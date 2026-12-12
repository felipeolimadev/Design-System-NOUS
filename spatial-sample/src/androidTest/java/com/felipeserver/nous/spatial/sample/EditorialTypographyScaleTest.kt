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
    private var fontScaleSnapshot: SystemFontScaleSnapshot? = null

    private fun shell(command: String): String {
        val descriptor = instrumentation.uiAutomation.executeShellCommand(command)
        return ParcelFileDescriptor.AutoCloseInputStream(descriptor).bufferedReader().use { it.readText() }
    }

    @Before fun rememberOriginalScaleAndSelectTheme() {
        fontScaleSnapshot = SystemFontScaleSnapshot.record(::shell, ui.activity.resources.configuration.fontScale)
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

    @After fun restoreSystemFontScale() {
        fontScaleSnapshot?.restore(::shell, { ui.waitForIdle() }, {
            ui.activityRule.scenario.recreate()
            ui.waitForIdle()
        }, { ui.activity.resources.configuration.fontScale })
    }

    private fun setSystemFontScale(scale: Float) {
        shell("settings put system font_scale $scale")
        awaitSystemFontScale(scale, ::shell, { ui.waitForIdle() }, { ui.activity.resources.configuration.fontScale })
        ui.activityRule.scenario.recreate()
        awaitSystemFontScale(scale, ::shell, { ui.waitForIdle() }, { ui.activity.resources.configuration.fontScale })
        assertEquals(scale, ui.activity.resources.configuration.fontScale, 0.02f)
    }

    private fun selectEditorialSpecimen(index: Int = 0) {
        if (ui.onAllNodesWithText("Abrir laboratório P0").fetchSemanticsNodes().isNotEmpty()) {
            ui.onNodeWithText("Abrir laboratório P0").performScrollTo().performClick()
        }
        val axes = listOf("Materiais", "Geometria", "Densidade", "Interação", "Estados")
        val currentAxis = axes.firstOrNull { ui.onAllNodesWithText(it).fetchSemanticsNodes().isNotEmpty() }
        if (currentAxis != null) {
            ui.onNodeWithText(currentAxis).performScrollTo().performClick()
            ui.onNodeWithText("Tipografia").performClick()
        }
        val variants = listOf("A · Editorial mista", "B · Manrope normal", "C · Manrope semibold", "D · Source Serif óptica")
        val currentVariant = variants.firstOrNull { ui.onAllNodesWithText(it).fetchSemanticsNodes().isNotEmpty() }
        val desired = variants[index]
        if (currentVariant != desired) {
            checkNotNull(currentVariant) { "Typography variant selector not found" }
            ui.onNodeWithText(currentVariant).performScrollTo().performClick()
            ui.onNodeWithText(desired).performClick()
        }
    }

    private fun capture(scale: Int, variant: Int) {
        ui.waitForIdle()
        instrumentation.waitForIdleSync()
        SystemClock.sleep(450)
        val node = ui.onNodeWithTag("p0-factor-typography-$variant").performScrollTo().assertIsDisplayed()
        val bitmap = node.captureToImage().asAndroidBitmap()
        val directory = File(instrumentation.targetContext.filesDir, "spatial-review").apply { mkdirs() }
        File(directory, if (variant == 0) "$theme-typography-$scale.png" else "$theme-typography-optical-$scale.png").outputStream().use {
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
        bitmap.recycle()
    }

    private fun captureOpticalRole(node: SemanticsNodeInteraction, scale: Int, variant: Int, role: String) {
        // The long specimen is clipped to the current scroll viewport.
        // Capture the actual visible text node while it is fully displayed.
        ui.waitForIdle()
        val bitmap = node.captureToImage().asAndroidBitmap()
        val directory = File(instrumentation.targetContext.filesDir, "spatial-review").apply { mkdirs() }
        File(directory, "$theme-type-role-$variant-$scale-$role.png").outputStream().use {
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
        bitmap.recycle()
    }

    @Test fun editorialScaleRemainsVisibleAt100130And200Percent() {
        TechnicalNumeralChecks.verify(ui.activity.resources)
        val roles = listOf("displayLarge", "displayMedium", "displaySmall", "headlineLarge",
            "headlineMedium", "headlineSmall", "titleLarge", "titleMedium", "titleSmall",
            "bodyLarge", "bodyMedium", "bodySmall", "labelLarge", "labelMedium", "labelSmall", "numerals")
        listOf(100 to 1f, 130 to 1.3f, 200 to 2f).forEach { (label, scale) ->
            setSystemFontScale(scale)
            assertEquals(scale, ui.activity.resources.configuration.fontScale, 0.02f)
            for (variant in listOf(0, 3)) {
                selectEditorialSpecimen(variant)
                roles.forEach { role ->
                    val node = ui.onNodeWithTag("p0-type-role-$role")
                    node.performScrollTo().assertIsDisplayed()
                    val semantics = node.fetchSemanticsNode()
                    val bounds = semantics.boundsInRoot
                    assertTrue("Typography role clipped vertically: $variant / $role / $bounds",
                        bounds.height + 1f >= semantics.size.height)
                    assertTrue("Typography role clipped horizontally: $variant / $role / $bounds",
                        bounds.width + 1f >= semantics.size.width)
                    if (role == "displayLarge" || role == "headlineLarge") {
                        captureOpticalRole(node, label, variant, role)
                    }
                }
                capture(label, variant)
            }
        }
    }
}
