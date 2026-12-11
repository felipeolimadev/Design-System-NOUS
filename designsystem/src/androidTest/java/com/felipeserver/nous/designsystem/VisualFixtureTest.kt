package com.felipeserver.nous.designsystem

import android.graphics.Bitmap
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class VisualFixtureTest {
    @get:Rule val compose = createComposeRule()
    private fun capture(dark: Boolean, name: String) {
        compose.setContent {
            NousProductTheme(NousProductProfile.Editorial, dark, reduceTransparency = true, reduceMotion = true) {
                NousCard(Modifier.width(320.dp)) {
                    Text("Organic Editorial")
                    NousActionButton("Primary", {})
                    NousActionButton("Loading", {}, loading = true)
                    NousStatusBadge("Ready", NousStatus.Success)
                    NousSegmentedControl(listOf("a" to "Alpha", "b" to "Beta"), "a", {})
                    NousSettingsRow("Preference", description = "Shared foundations")
                }
            }
        }
        compose.waitForIdle()
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = File(context.filesDir, "nous-screenshots")
        check(directory.isDirectory || directory.mkdirs())
        File(directory, name + ".png").outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }
    @Test fun light() = capture(false, "editorial-light")
    @Test fun dark() = capture(true, "editorial-dark")
}
