package com.felipeserver.nous.designsystem

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.felipeserver.nous.designsystem.components.LocalNousSwitchReliefStudy
import com.felipeserver.nous.designsystem.components.NousSwitch
import com.felipeserver.nous.designsystem.foundation.NousColors
import com.felipeserver.nous.designsystem.foundation.NousProductProfile
import com.felipeserver.nous.designsystem.spatial.OrganicSpatialTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Same real switch, shared state and clock; only the proposed relief differs. */
@RunWith(AndroidJUnit4::class)
class SwitchReliefStudyTest {
    @get:Rule val ui = createComposeRule()

    private fun review(dark: Boolean, key: String) {
        ui.setContent {
            OrganicSpatialTheme(NousProductProfile.Editorial, darkTheme = dark,
                reduceTransparency = true, reduceMotion = false) {
                var checked by remember { mutableStateOf(false) }
                Row(Modifier.width(288.dp).background(NousColors.Canvas)
                    .testTag("relief-comparison").padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly) {
                    for (candidate in listOf(false, true)) {
                        val id = if (candidate) "relief" else "baseline"
                        CompositionLocalProvider(LocalNousSwitchReliefStudy provides candidate) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(if (candidate) "Encaixe" else "Atual")
                                NousSwitch(checked, { checked = it }, Modifier.testTag(id))
                                Text("Desabilitado")
                                NousSwitch(false, {}, Modifier.testTag("$id-disabled"), enabled = false)
                            }
                        }
                    }
                }
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val dir = File(context.filesDir, "nous-screenshots")
        check(dir.isDirectory || dir.mkdirs())
        val group = ui.onNodeWithTag("relief-comparison").assertIsDisplayed()
        val baseline = ui.onNodeWithTag("baseline").assertIsOff()
        val candidate = ui.onNodeWithTag("relief").assertIsOff()
        ui.onNodeWithTag("relief-disabled").assertIsNotEnabled()
        val frames = mutableListOf<Bitmap>()
        fun capture(phase: String): Bitmap {
            val bitmap = group.captureToImage().asAndroidBitmap()
            frames.add(bitmap)
            File(dir, "switch-relief-$key-$phase.png").outputStream().use {
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
            return bitmap
        }
        ui.mainClock.autoAdvance = false
        try {
            val off = capture("off")
            candidate.performTouchInput { down(center) }
            ui.mainClock.advanceTimeBy(128)
            val pressed = capture("pressed")
            check(!pressed.sameAs(off)) { "No visible contact response" }
            candidate.performTouchInput { cancel() }
            ui.mainClock.advanceTimeBy(600)
            candidate.assertIsOff()
            capture("cancelled")
            candidate.performClick()
            ui.mainClock.advanceTimeBy(96)
            candidate.assertIsOn()
            baseline.assertIsOn()
            val forward = capture("forward")
            ui.mainClock.advanceTimeBy(600)
            val on = capture("on")
            check(!forward.sameAs(off) && !forward.sameAs(on)) { "No intermediate frame" }
            candidate.performClick()
            ui.mainClock.advanceTimeBy(96)
            candidate.assertIsOff()
            capture("returning")
            ui.mainClock.advanceTimeBy(600)
            check(capture("restored").sameAs(off)) { "Relief did not restore its initial frame" }
        } finally {
            frames.forEach(Bitmap::recycle)
            ui.mainClock.autoAdvance = true
        }
    }

    @Test fun light() = review(false, "light")
    @Test fun dark() = review(true, "dark")
}
