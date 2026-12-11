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

/** Uses the Android system font scale, not a local Compose Density override. */
@RunWith(AndroidJUnit4::class)
class CatalogueFontScaleTest {
    @get:Rule val ui = createAndroidComposeRule<ContinuousCatalogueActivity>()
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private var originalFontScale: String? = null
    private var originalFontScaleStored = false

    private fun shell(command: String): String {
        val descriptor = instrumentation.uiAutomation.executeShellCommand(command)
        return ParcelFileDescriptor.AutoCloseInputStream(descriptor).bufferedReader().use { it.readText() }
    }

    @Before fun recordOriginalFontScale() {
        val original = shell("settings get system font_scale").trim()
        check(original == "null" || original.toFloatOrNull()?.let { it.isFinite() && it > 0f } == true) {
            "Unexpected original font scale: $original"
        }
        originalFontScale = original
        originalFontScaleStored = fontScaleIsStored()
    }

    private fun applyFontScale(scale: Float) {
        require(scale == 1.3f || scale == 2f)
        shell("settings put system font_scale $scale")
        ui.activityRule.scenario.recreate()
        ui.waitForIdle()
        assertEquals(scale, ui.activity.resources.configuration.fontScale, 0.02f)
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

    private fun show(id: String) {
        ui.onNodeWithTag("recording-catalogue").performScrollToKey(id)
        ui.onNodeWithTag("figma-master-" + id).assertIsDisplayed()
    }

    private fun inRow(id: String, matcher: SemanticsMatcher) =
        ui.onNode(matcher and hasAnyAncestor(hasTestTag("figma-master-" + id)))

    private fun assertVisibleAndTarget(id: String, node: SemanticsNodeInteraction) {
        node.performScrollTo().assertIsDisplayed()
        ui.waitForIdle()
        val semantics = node.fetchSemanticsNode()
        val bounds = semantics.boundsInRoot
        val density = ui.activity.resources.displayMetrics.density
        assertTrue(id + " target height=" + (bounds.height / density) + "dp", bounds.height + 1f >= 48f * density)
        assertTrue(id + " target width=" + (bounds.width / density) + "dp", bounds.width + 1f >= 48f * density)
        // boundsInRoot is clipped by ancestors. Compare with measured size, not
        // only root bounds (which alone would also accept a partially clipped node).
        assertTrue(id + " clipped vertically: " + bounds, bounds.height + 1f >= semantics.size.height)
        assertTrue(id + " clipped horizontally: " + bounds, bounds.width + 1f >= semantics.size.width)
    }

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
        bitmap.recycle()
    }

    private fun verifyFontScale(scale: Float, suffix: String) {
        applyFontScale(scale)
        val cases = listOf(
            Triple("10:127", "10:1786", "light"),
            Triple("10:130", "10:1793", "dark")
        )
        cases.forEach { (buttonId, fieldId, theme) ->
            show(buttonId)
            val button = inRow(buttonId, hasText("Continuar") and hasClickAction())
            assertVisibleAndTarget(buttonId, button)
            capture(buttonId, "$theme-button-$suffix")

            show(fieldId)
            val field = inRow(fieldId, hasSetTextAction())
            assertVisibleAndTarget(fieldId, field)
            capture(fieldId, "$theme-field-$suffix")
        }
    }

    @Test fun largeSystemFontPreservesButtonAndFieldInBothThemes() =
        verifyFontScale(1.3f, "font130")

    @Test fun maximumSystemFontPreservesButtonAndFieldInBothThemes() =
        verifyFontScale(2f, "font200")
}
