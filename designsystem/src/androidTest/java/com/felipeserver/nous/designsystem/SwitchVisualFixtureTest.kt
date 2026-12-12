package com.felipeserver.nous.designsystem

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.felipeserver.nous.designsystem.components.NousSwitch
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.patterns.NousSettingsSwitch
import com.felipeserver.nous.designsystem.spatial.OrganicSpatialTheme
import com.felipeserver.nous.designsystem.spatial.SpatialTactileSwitch
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Reproducible native comparison of all four switch states, before and after M02.
 * Resting screenshots are not keyboard, animation, contrast or accessibility approval. */
@RunWith(AndroidJUnit4::class)
class SwitchVisualFixtureTest {
    @get:Rule val compose = createComposeRule()
    private val states = listOf(
        Triple("Desligado", false, true),
        Triple("Ligado", true, true),
        Triple("Desligado indisponível", false, false),
        Triple("Ligado indisponível", true, false)
    )

    @Composable
    private fun Group(id: String, content: @Composable ColumnScope.() -> Unit) {
        Column(Modifier.fillMaxWidth().testTag(id).background(NousColors.Canvas).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }

    private fun capture(dark: Boolean, theme: String, stress: Boolean = false) {
        val specimens = if (stress) listOf(
            Triple("Sincronização automática de preferências", false, true),
            Triple("Preferência indisponível", true, false)
        ) else states
        compose.setContent {
            OrganicSpatialTheme(NousProductProfile.Editorial, darkTheme = dark,
                reduceTransparency = true, reduceMotion = true) {
                val density = LocalDensity.current
                val direction = LocalLayoutDirection.current
                val palette = NousColors.current
                val fixturePalette = if (stress) palette.copy(
                    surface = Color(0xFF787878), muted = Color(0xFF797979),
                    olive = Color(0xFF767676)
                ) else palette
                CompositionLocalProvider(
                    LocalNousPalette provides fixturePalette,
                    LocalDensity provides if (stress) Density(density.density, 2f) else density,
                    LocalLayoutDirection provides if (stress) LayoutDirection.Rtl else direction
                ) {
                Column(Modifier.width(320.dp).verticalScroll(rememberScrollState())) {
                    Group("standalone") {
                        specimens.forEach { (title, checked, enabled) ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(title, Modifier.weight(1f), color = NousColors.Ink)
                                NousSwitch(checked, {}, enabled = enabled)
                            }
                        }
                    }
                    Group("settings") {
                        specimens.forEach { (title, checked, enabled) ->
                            NousSettingsSwitch(title, "Preferência de exemplo", checked, {}, enabled = enabled)
                        }
                    }
                    Group("tactile") {
                        specimens.forEach { (title, checked, enabled) ->
                            SpatialTactileSwitch(title, "Preferência de exemplo", checked, {}, enabled = enabled)
                        }
                    }
                }
                }
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = File(context.filesDir, "nous-screenshots")
        check(directory.isDirectory || directory.mkdirs())
        for (id in listOf("standalone", "settings", "tactile")) {
            val node = compose.onNodeWithTag(id).performScrollTo().assertIsDisplayed()
            compose.waitForIdle()
            val semantics = node.fetchSemanticsNode()
            val bounds = semantics.boundsInRoot
            check(bounds.width + 1f >= semantics.size.width && bounds.height + 1f >= semantics.size.height) {
                "Switch specimen clipped: $id"
            }
            val bitmap = node.captureToImage().asAndroidBitmap()
            try {
                File(directory, "switch-$theme-$id.png").outputStream().use {
                    check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
                }
            } finally { bitmap.recycle() }
        }
    }

    @Test fun light() = capture(false, "light")
    @Test fun dark() = capture(true, "dark")
    @Test fun rtlLargeTextCustomPalette() = capture(false, "rtl-custom", stress = true)
}
