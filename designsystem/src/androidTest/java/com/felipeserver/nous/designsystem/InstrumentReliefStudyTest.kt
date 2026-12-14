package com.felipeserver.nous.designsystem

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.NousColors
import com.felipeserver.nous.designsystem.foundation.NousProductProfile
import com.felipeserver.nous.designsystem.spatial.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.math.roundToInt

/** Actual shared components, equal caller-owned values, no artificial pressed preview. */
@RunWith(AndroidJUnit4::class)
class InstrumentReliefStudyTest {
    @get:Rule val ui = createComposeRule()

    private fun review(dark: Boolean, key: String, dial: Boolean, stress: Boolean = false,
        crown: Boolean = false) {
        val kind = if (crown) "crown" else if (dial) "dial" else "slider"
        ui.setContent {
            OrganicSpatialTheme(NousProductProfile.Editorial, darkTheme = dark,
                reduceTransparency = true, reduceMotion = stress) {
                var value by remember { mutableFloatStateOf(.5f) }
                val density = LocalDensity.current
                CompositionLocalProvider(
                    LocalDensity provides Density(density.density, if (stress) 2f else 1f),
                    LocalLayoutDirection provides if (stress) LayoutDirection.Rtl else LayoutDirection.Ltr
                ) {
                    Column(Modifier.width(320.dp).background(NousColors.Canvas)
                        .testTag("comparison").padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (dial) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                for (candidate in listOf(false, true)) {
                                    val id = if (candidate) "Novo" else "Atual"
                                    CompositionLocalProvider(
                                        LocalNousInstrumentReliefStudy provides (candidate || crown),
                                        LocalNousDialCrownStudy provides (candidate && crown)
                                    ) {
                                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                            SpatialPrecisionDial(value, { value = it }, 0f..1f, .05f,
                                                id, "−", "+", display = { "${(it * 100).roundToInt()}%" })
                                        }
                                    }
                                }
                            }
                        } else {
                            for (candidate in listOf(false, true)) {
                                val id = if (candidate) "Novo" else "Atual"
                                CompositionLocalProvider(LocalNousInstrumentReliefStudy provides candidate) {
                                    SpatialPrecisionSlider(value, { value = it }, id,
                                        Modifier.fillMaxWidth(), display = { "${(it * 100).roundToInt()}%" })
                                }
                            }
                            SpatialPrecisionSlider(.5f, {}, "Indisponível", enabled = false,
                                modifier = Modifier.fillMaxWidth(), display = { "50%" })
                        }
                    }
                }
            }
        }
        val group = ui.onNodeWithTag("comparison").assertIsDisplayed()
        val progress = SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)
        val control = ui.onNode(hasContentDescription("Novo") and progress).assertIsDisplayed()
        if (!dial) ui.onNode(hasContentDescription("Indisponível") and progress).assertIsNotEnabled()
        val targetSize = control.fetchSemanticsNode().size
        val dir = File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir, "nous-screenshots")
        check(dir.isDirectory || dir.mkdirs())
        val frames = mutableListOf<Bitmap>()
        fun capture(phase: String): Bitmap {
            val bitmap = group.captureToImage().asAndroidBitmap()
            frames.add(bitmap)
            File(dir, "instrument-$kind-$key-$phase.png").outputStream().use {
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
            return bitmap
        }
        fun reading() = control.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current
        fun set(value: Float) {
            control.performSemanticsAction(SemanticsActions.SetProgress) { check(it(value)) }
            ui.mainClock.advanceTimeBy(600)
            check(kotlin.math.abs(reading() - value) < .001f)
        }
        ui.mainClock.autoAdvance = false
        try {
            val rest = capture("rest")
            if (dial) control.performTouchInput {
                down(Offset(centerX, height * .17f))
                moveTo(Offset(width * .84f, centerY), delayMillis = 160)
            } else control.performTouchInput {
                down(center)
                moveTo(Offset(width * if (stress) .20f else .80f, centerY), delayMillis = 160)
            }
            ui.mainClock.advanceTimeBy(160)
            check(reading() > .55f) { "Drag did not increase value: ${reading()}" }
            check(!capture("moving").sameAs(rest))
            check(control.fetchSemanticsNode().size == targetSize)
            control.performTouchInput { up() }
            ui.mainClock.advanceTimeBy(600)
            capture("settled")
            set(1f)
            capture("max")
            set(0f)
            capture("min")
            set(.5f)
            check(capture("restored").sameAs(rest)) { "Return did not restore original pixels" }
        } finally {
            frames.forEach(Bitmap::recycle)
            ui.mainClock.autoAdvance = true
        }
    }

    @Test fun sliderLight() = review(false, "light", false)
    @Test fun sliderDark() = review(true, "dark", false)
    @Test fun sliderRtlLargeText() = review(false, "rtl200", false, true)
    @Test fun dialLight() = review(false, "light", true)
    @Test fun dialDark() = review(true, "dark", true)
    @Test fun dialRtlLargeText() = review(false, "rtl200", true, true)
    @Test fun crownLight() = review(false, "light", true, crown = true)
    @Test fun crownDark() = review(true, "dark", true, crown = true)
    @Test fun crownRtlLargeText() = review(false, "rtl200", true, stress = true, crown = true)
}
