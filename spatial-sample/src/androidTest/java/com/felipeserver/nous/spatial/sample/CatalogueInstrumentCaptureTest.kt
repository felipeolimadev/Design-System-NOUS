package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Actual launcher screenshots of R3.5 changed instrument components. */
@RunWith(AndroidJUnit4::class)
class CatalogueInstrumentCaptureTest {
    @get:Rule val ui = createAndroidComposeRule<ContinuousCatalogueActivity>()
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()

    private fun capture(id: String, name: String) {
        ui.onNodeWithTag("recording-catalogue").performScrollToKey(id)
        val node = ui.onNodeWithTag("figma-master-" + id).assertIsDisplayed()
        ui.waitForIdle()
        instrumentation.waitForIdleSync()
        SystemClock.sleep(450)
        val bitmap = node.captureToImage().asAndroidBitmap()
        val directory = File(instrumentation.targetContext.filesDir, "catalogue-review")
        check(directory.isDirectory || directory.mkdirs())
        File(directory, "$name.png").outputStream().use {
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun lightInstruments() {
        capture("10:2062", "light-slider-default")
        capture("10:2072", "light-slider-disabled")
        capture("10:2117", "light-range-default")
        capture("10:2129", "light-range-disabled")
        capture("10:3883", "light-precision-slider-default")
        capture("10:3913", "light-precision-slider-disabled")
    }

    @Test fun darkInstruments() {
        capture("10:2067", "dark-slider-default")
        capture("10:2077", "dark-slider-disabled")
        capture("10:2123", "dark-range-default")
        capture("10:2135", "dark-range-disabled")
        capture("10:3898", "dark-precision-slider-default")
        capture("10:3928", "dark-precision-slider-disabled")
    }
}
