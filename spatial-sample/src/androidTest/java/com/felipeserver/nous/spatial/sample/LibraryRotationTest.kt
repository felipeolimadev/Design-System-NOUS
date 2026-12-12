package com.felipeserver.nous.spatial.sample

import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Distinct from the static display matrix: change real Activity orientation
 * while a G32 detail is open, then return to the saved query. */
@RunWith(AndroidJUnit4::class)
class LibraryRotationTest {
    @get:Rule val ui = createAndroidComposeRule<LibraryActivity>()
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val directory get() = File(instrumentation.targetContext.filesDir, "rotation-review").apply { mkdirs() }

    private fun setOrientation(request: Int, expected: Int) {
        ui.activityRule.scenario.onActivity { it.requestedOrientation = request }
        ui.waitUntil(20_000) {
            val config = ui.activity.resources.configuration
            config.orientation == expected
        }
        ui.waitForIdle()
        val config = Configuration(ui.activity.resources.configuration)
        assertEquals(expected, config.orientation)
        assertTrue("Expected actual window aspect to change", if (expected == Configuration.ORIENTATION_LANDSCAPE)
            config.screenWidthDp > config.screenHeightDp else config.screenHeightDp > config.screenWidthDp)
    }

    private fun capture(name: String) {
        val config = Configuration(ui.activity.resources.configuration)
        val expected = ui.onNodeWithTag("sample-library-root").fetchSemanticsNode().size
        val deadline = SystemClock.uptimeMillis() + 15_000
        do {
            ui.waitForIdle()
            val bitmap = ui.onNodeWithTag("sample-library-root").captureToImage().asAndroidBitmap()
            if (bitmap.width == expected.width && bitmap.height == expected.height &&
                (if (config.orientation == Configuration.ORIENTATION_LANDSCAPE) bitmap.width > bitmap.height else bitmap.height > bitmap.width)) {
                File(directory, "$name.png").outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
                File(directory, "$name.txt").writeText("orientation=${config.orientation}\nwidthDp=${config.screenWidthDp}\nheightDp=${config.screenHeightDp}\n")
                bitmap.recycle()
                return
            }
            bitmap.recycle()
            SystemClock.sleep(200)
        } while (SystemClock.uptimeMillis() < deadline)
        throw AssertionError("No full screenshot matching orientation for $name")
    }

    @Test fun realOrientationChangePreservesDetailAndSearch() {
        val original = ui.activity.requestedOrientation
        try {
            setOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, Configuration.ORIENTATION_PORTRAIT)
            ui.onNodeWithTag("library-settings").performClick()
            ui.onNodeWithText("Claro", substring = false).performScrollTo().performClick()
            ui.onNodeWithText("Concluir", substring = false).performClick()
            ui.onNode(hasSetTextAction()).performTextReplacement("chave")
            ui.activityRule.scenario.onActivity { activity ->
                WindowCompat.getInsetsController(activity.window, activity.window.decorView)
                    .hide(WindowInsetsCompat.Type.ime())
            }
            val deadline = SystemClock.uptimeMillis() + 15_000
            var closed = false
            while (SystemClock.uptimeMillis() < deadline) {
                ui.activityRule.scenario.onActivity { activity ->
                    closed = ViewCompat.getRootWindowInsets(activity.window.decorView)
                        ?.isVisible(WindowInsetsCompat.Type.ime()) == false
                }
                if (closed) break
                SystemClock.sleep(100)
            }
            assertTrue("IME must be closed", closed)
            ui.onNodeWithTag("library-list").performScrollToKey("G32")
            ui.onNodeWithTag("library-entry-G32").assertIsDisplayed().performClick()
            ui.onNodeWithTag("library-switch").performScrollTo().assertIsOff().performClick().assertIsOn()
            capture("portrait-before")
            setOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE, Configuration.ORIENTATION_LANDSCAPE)
            ui.onNodeWithTag("library-switch").performScrollTo().assertIsOn()
            capture("landscape-detail")
            setOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, Configuration.ORIENTATION_PORTRAIT)
            ui.onNodeWithTag("library-switch").performScrollTo().assertIsOn()
            ui.onNodeWithText("Voltar", substring = false).performClick()
            ui.onNode(hasSetTextAction()).assertTextContains("chave")
            ui.onNodeWithTag("library-list").performScrollToKey("G32")
            ui.onNodeWithTag("library-entry-G32").assertIsDisplayed()
            capture("portrait-return")
        } finally {
            ui.activityRule.scenario.onActivity { it.requestedOrientation = original }
        }
    }

    @Test fun installedPackageHasOneLauncherAndExplicitReviewRoutes() {
        val context = instrumentation.targetContext
        val manager = context.packageManager
        val pkg = context.packageName
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(pkg)
        @Suppress("DEPRECATION")
        val entries = manager.queryIntentActivities(launcher, 0)
        assertEquals("Exactly one launcher activity", 1, entries.size)
        // Current pre-migration contract. Change this expectation only when
        // the manifest migration and its clean-launch gate are approved.
        assertEquals(ContinuousCatalogueActivity::class.java.name, entries.single().activityInfo.name)
        for (type in listOf(LibraryActivity::class.java, ContinuousCatalogueActivity::class.java, MainActivity::class.java)) {
            @Suppress("DEPRECATION")
            val info = manager.resolveActivity(Intent(context, type), 0)
            assertEquals(type.name, info?.activityInfo?.name)
            assertTrue("Explicit review route must remain accessible", info?.activityInfo?.exported == true)
        }
    }
}
