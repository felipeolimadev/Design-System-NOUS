package com.felipeserver.nous.designsystem

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.NousColors
import com.felipeserver.nous.designsystem.foundation.NousProductProfile
import com.felipeserver.nous.designsystem.spatial.OrganicSpatialTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Identical controls on the same paper, with one finish change at a time. */
@RunWith(AndroidJUnit4::class)
class ControlFinishStudyTest {
    @get:Rule val compose = createComposeRule()

    private val cases = listOf(
        Triple("current", "Base atual", NousControlStudy(NousControlFinish.Current, NousControlQuality.Full)),
        Triple("directional", "Luz direcional", NousControlStudy(NousControlFinish.Directional, NousControlQuality.Full)),
        Triple("satin-full", "Acetinado · Completa", NousControlStudy(NousControlFinish.Satin, NousControlQuality.Full)),
        Triple("satin-balanced", "Acetinado · Equilibrada", NousControlStudy(NousControlFinish.Satin, NousControlQuality.Balanced)),
        Triple("satin-minimal", "Acetinado · Mínima", NousControlStudy(NousControlFinish.Satin, NousControlQuality.Minimal)),
    )

    private fun capture(dark: Boolean, key: String, largeText: Boolean = false) {
        compose.setContent {
            OrganicSpatialTheme(NousProductProfile.Editorial, darkTheme = dark,
                reduceTransparency = true, reduceMotion = true) {
                val density = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(density.density, if (largeText) 2f else 1f)) {
                    Column(Modifier.width(320.dp).verticalScroll(rememberScrollState())) {
                        cases.forEach { (id, label, study) ->
                            CompositionLocalProvider(LocalNousControlStudy provides study) {
                                var value by remember { mutableFloatStateOf(.5f) }
                                var saved by remember { mutableStateOf(false) }
                                Column(Modifier.fillMaxWidth().testTag("finish-$id").background(NousColors.Canvas).padding(16.dp)) {
                                    Text(label, style = MaterialTheme.typography.titleMedium)
                                    NousButton({ saved = !saved }, Modifier.testTag("finish-button-$id"),
                                        style = NousButtonStyle.Secondary) { Text(if (saved) "Nota guardada" else "Guardar nota") }
                                    NousSlider(value, { value = it }, Modifier.fillMaxWidth().testTag("finish-slider-$id"))
                                }
                            }
                        }
                    }
                }
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = File(context.filesDir, "nous-screenshots").apply { mkdirs() }
        cases.forEach { (id, _, _) ->
            val specimen = compose.onNodeWithTag("finish-$id").performScrollTo().assertIsDisplayed()
            val button = compose.onNodeWithTag("finish-button-$id").assertHeightIsAtLeast(48.dp)
            button.performClick().assertTextContains("Nota guardada")
            button.performClick().assertTextContains("Guardar nota")
            val slider = compose.onNodeWithTag("finish-slider-$id").assertHeightIsAtLeast(48.dp)
            slider.performTouchInput { click(Offset(width - 16.dp.toPx(), centerY)) }
            check(slider.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current > .5f)
            slider.performSemanticsAction(SemanticsActions.SetProgress) { check(it(.5f)) }
            slider.assertRangeInfoEquals(ProgressBarRangeInfo(.5f, 0f..1f))
            val bitmap = specimen.captureToImage().asAndroidBitmap()
            try {
                check(bitmap.width > 0 && bitmap.height > 0)
                File(directory, "contact-$key-$id.png").outputStream().use {
                    check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
                }
            } finally {
                bitmap.recycle()
            }
        }
    }

    @Test fun light() = capture(dark = false, key = "light")
    @Test fun dark() = capture(dark = true, key = "dark")
    @Test fun enlargedType() = capture(dark = false, key = "font200", largeText = true)
}
