package com.felipeserver.nous.designsystem

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.felipeserver.nous.designsystem.components.NousSegmentedControl
import com.felipeserver.nous.designsystem.components.NousSwitch
import com.felipeserver.nous.designsystem.foundation.NousColors
import com.felipeserver.nous.designsystem.foundation.NousProductProfile
import com.felipeserver.nous.designsystem.spatial.OrganicSpatialTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Compose logical-clock PNGs from the actual shared library components. */
@RunWith(AndroidJUnit4::class)
class ControlMotionReviewTest {
    @get:Rule val ui = createComposeRule()
    private val evidence by lazy {
        File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir, "motion-review")
            .apply { check(isDirectory || mkdirs()) }
    }

    private fun capture(node: SemanticsNodeInteraction, name: String): Bitmap =
        node.captureToImage().asAndroidBitmap().also { bitmap ->
            File(evidence, "$name.png").outputStream().use {
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        }

    @Test fun segmentFinishReturnsAndDoesNotCrossTheMiddleOnADistantJump() {
        ui.setContent {
            OrganicSpatialTheme(NousProductProfile.Editorial, darkTheme = false, reduceTransparency = true) {
                var selection by remember { mutableStateOf("a") }
                Column(Modifier.width(320.dp).background(NousColors.Canvas)) {
                    NousSegmentedControl(listOf("a" to "Um", "b" to "Dois", "c" to "Três"),
                        selection, { selection = it }, Modifier.testTag("segments"))
                }
            }
        }
        val control = ui.onNodeWithTag("segments").assertIsDisplayed()
        val a = ui.onNodeWithText("Um").assertIsSelected()
        val b = ui.onNodeWithText("Dois")
        val c = ui.onNodeWithText("Três")
        val frames = mutableListOf<Bitmap>()
        fun frame(name: String) = capture(control, "segment-$name").also(frames::add)
        ui.mainClock.autoAdvance = false
        try {
            val rest = frame("rest")
            b.performClick()
            ui.mainClock.advanceTimeBy(96)
            b.assertIsSelected()
            val adjacent = frame("adjacent")
            check(!adjacent.sameAs(rest)) { "Adjacent selection has no visible response" }
            a.performClick()
            ui.mainClock.advanceTimeBy(64)
            a.assertIsSelected()
            frame("returning")
            ui.mainClock.advanceTimeBy(600)
            check(frame("restored").sameAs(rest)) { "Reverse did not return to the original frame" }
            c.performClick()
            ui.mainClock.advanceTimeByFrame()
            c.assertIsSelected()
            for (phase in listOf("distant-early", "distant-middle", "distant-settled")) {
                ui.mainClock.advanceTimeBy(if (phase == "distant-settled") 512 else 64)
                val far = frame(phase)
                val y = far.height / 5
                val x = far.width / 2
                check(far.getPixel(x, y) == rest.getPixel(x, y)) { "Indicator entered the middle option: $phase" }
            }
        } finally {
            frames.forEach(Bitmap::recycle)
            ui.mainClock.autoAdvance = true
        }
    }

    @Test fun switchPassesThroughAnIntermediateFrameBeforeItReturns() {
        ui.setContent {
            OrganicSpatialTheme(NousProductProfile.Editorial, darkTheme = true, reduceTransparency = true) {
                var checked by remember { mutableStateOf(false) }
                Column(Modifier.background(NousColors.Canvas)) {
                    NousSwitch(checked, { checked = it }, Modifier.testTag("switch"))
                }
            }
        }
        val control = ui.onNodeWithTag("switch").assertIsOff()
        val frames = mutableListOf<Bitmap>()
        fun frame(name: String) = capture(control, "switch-$name").also(frames::add)
        ui.mainClock.autoAdvance = false
        try {
            val off = frame("off")
            control.performClick()
            ui.mainClock.advanceTimeBy(96)
            control.assertIsOn()
            val forward = frame("forward")
            control.performClick()
            ui.mainClock.advanceTimeBy(64)
            control.assertIsOff()
            frame("returning")
            ui.mainClock.advanceTimeBy(512)
            check(frame("restored").sameAs(off)) { "Reverse did not restore the off frame" }
            control.performClick()
            ui.mainClock.advanceTimeBy(512)
            control.assertIsOn()
            val on = frame("on")
            check(!forward.sameAs(off) && !forward.sameAs(on)) { "No intermediate switch frame" }
        } finally {
            frames.forEach(Bitmap::recycle)
            ui.mainClock.autoAdvance = true
        }
    }
}
