package com.felipeserver.nous.designsystem

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.NousColors
import com.felipeserver.nous.designsystem.foundation.NousProductProfile
import com.felipeserver.nous.designsystem.motion.NousHaptic
import com.felipeserver.nous.designsystem.spatial.OrganicSpatialTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** G02 comparison uses the real action, never a mock or a synthetic pressed preview. */
@RunWith(AndroidJUnit4::class)
class ButtonPressureStudyTest {
    @get:Rule val ui = createComposeRule()

    private fun review(dark: Boolean, key: String, reduced: Boolean = false, unified: Boolean = false) {
        val pulses = mutableListOf<NousHaptic>()
        var accepted = 0
        ui.setContent {
            OrganicSpatialTheme(NousProductProfile.Editorial, darkTheme = dark,
                reduceTransparency = true, reduceMotion = reduced) {
                val density = LocalDensity.current
                CompositionLocalProvider(
                    LocalDensity provides Density(density.density, if (reduced) 2f else 1f),
                    LocalNousControlStudy provides NousControlStudy(NousControlFinish.Directional, NousControlQuality.Full),
                    LocalNousButtonStudyHaptic provides { pulse -> pulses.add(pulse); Unit }
                ) {
                    Column(Modifier.width(320.dp).background(NousColors.Canvas)
                        .testTag("button-comparison").padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        for (candidate in listOf(false, true)) {
                            val id = if (candidate) "physical" else "current"
                            CompositionLocalProvider(LocalNousButtonPressureStudy provides candidate,
                                LocalNousUnifiedContactStudy provides (candidate && unified)) {
                                Text(if (candidate) "Contato físico" else "Direcional R119")
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    NousButton({ accepted++ }, Modifier.weight(1f).testTag(id),
                                        style = NousButtonStyle.Secondary) {
                                        Text("Salvar", Modifier.testTag("label-$id"))
                                    }
                                    NousButton({ accepted++ }, Modifier.weight(1f).testTag("$id-disabled"),
                                        enabled = false, style = NousButtonStyle.Secondary) { Text("Salvar") }
                                }
                            }
                        }
                    }
                }
            }
        }
        val group = ui.onNodeWithTag("button-comparison").assertIsDisplayed()
        val button = ui.onNodeWithTag("physical").assertHeightIsAtLeast(48.dp)
        val label = ui.onNodeWithTag("label-physical", useUnmergedTree = true)
        val disabled = ui.onNodeWithTag("physical-disabled").assertIsNotEnabled()
        val labelSize = label.fetchSemanticsNode().size
        val labelBounds = label.fetchSemanticsNode().boundsInRoot
        val targetSize = button.fetchSemanticsNode().size
        val dir = File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir, "nous-screenshots")
        check(dir.isDirectory || dir.mkdirs())
        val frames = mutableListOf<Bitmap>()
        fun capture(phase: String): Bitmap {
            val bitmap = group.captureToImage().asAndroidBitmap()
            frames.add(bitmap)
            File(dir, "button-pressure-$key-$phase.png").outputStream().use {
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
            return bitmap
        }
        fun counts(expected: Int) = ui.runOnIdle {
            check(accepted == expected)
            check(pulses.size == expected && pulses.all { it == NousHaptic.Confirm })
        }
        ui.mainClock.autoAdvance = false
        try {
            val rest = capture("rest")
            button.performTouchInput { down(center) }
            ui.mainClock.advanceTimeBy(48)
            capture("early")
            ui.mainClock.advanceTimeBy(112)
            check(!capture("pressed").sameAs(rest)) { "No contact response" }
            check(label.fetchSemanticsNode().size == labelSize && button.fetchSemanticsNode().size == targetSize) {
                "Contact remeasured label or touch target"
            }
            if (unified) check(label.fetchSemanticsNode().boundsInRoot == labelBounds) {
                "Shared contact moved the glyph target"
            }
            counts(0)
            button.performTouchInput { cancel() }
            ui.mainClock.advanceTimeBy(600)
            check(capture("cancelled").sameAs(rest)) { "Cancel did not restore original pixels" }
            counts(0)
            button.performTouchInput { down(center) }
            ui.mainClock.advanceTimeBy(128)
            button.performTouchInput { up() }
            ui.mainClock.advanceTimeBy(48)
            capture("returning")
            ui.mainClock.advanceTimeBy(600)
            check(capture("restored").sameAs(rest)) { "Release did not restore original pixels" }
            counts(1)
            disabled.performTouchInput { click(center) }
            ui.mainClock.advanceTimeBy(600)
            counts(1)
        } finally {
            frames.forEach(Bitmap::recycle)
            ui.mainClock.autoAdvance = true
        }
    }

    @Test fun light() = review(false, "light")
    @Test fun dark() = review(true, "dark")
    @Test fun reducedMotionLargeText() = review(false, "font200", reduced = true)
    @Test fun unifiedLight() = review(false, "unified-light", unified = true)
    @Test fun unifiedDark() = review(true, "unified-dark", unified = true)
}
