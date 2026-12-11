package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class MineralReviewTest {
    @get:Rule val ui = createAndroidComposeRule<MineralReviewActivity>()

    @Test fun compareIdenticalContentAcrossMineralGradients() {
        val directory = File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir,
            "mineral-review").apply { mkdirs() }
        for (dark in listOf(false,true)) {
            val theme = if (dark) "dark" else "light"
            ui.runOnIdle { ui.activity.darkTheme = dark }
            for (id in listOf("control","slate","warm","moss")) {
                val node = ui.onNodeWithTag("mineral-$id").performScrollTo().assertIsDisplayed()
                val n = node.fetchSemanticsNode()
                check(n.boundsInRoot.height + 1f >= n.size.height &&
                    n.boundsInRoot.width + 1f >= n.size.width) { "Clipped mineral specimen $id" }
                val bitmap = node.captureToImage().asAndroidBitmap()
                File(directory, "$theme-$id.png").outputStream().use {
                    check(bitmap.compress(Bitmap.CompressFormat.PNG,100,it))
                }
                bitmap.recycle()
            }
        }
    }
}
