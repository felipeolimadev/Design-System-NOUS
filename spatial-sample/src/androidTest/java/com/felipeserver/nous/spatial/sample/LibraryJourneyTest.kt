package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
import android.os.SystemClock
import android.view.KeyEvent
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class LibraryJourneyTest {
    @get:Rule val ui = createAndroidComposeRule<LibraryActivity>()

    private fun theme(label: String) {
        ui.onNodeWithTag("library-settings").performClick()
        ui.onNodeWithText(label, substring = false).performClick()
        ui.onNodeWithText("Concluir", substring = false).performClick()
        ui.waitForIdle()
    }

    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()

    private fun awaitNative(label: String, condition: () -> Boolean) {
        val deadline = SystemClock.uptimeMillis() + 15_000
        var stableSince = 0L
        while (SystemClock.uptimeMillis() < deadline) {
            instrumentation.waitForIdleSync()
            if (condition()) {
                if (stableSince == 0L) stableSince = SystemClock.uptimeMillis()
                if (SystemClock.uptimeMillis() - stableSince >= 600) return
            } else stableSince = 0L
            SystemClock.sleep(100)
        }
        throw AssertionError(label)
    }

    private fun imeVisible(): Boolean {
        var visible = false
        val decor = ui.activity.window.decorView
        instrumentation.runOnMainSync {
            visible = ViewCompat.getRootWindowInsets(decor)
                ?.isVisible(WindowInsetsCompat.Type.ime()) == true
        }
        return visible
    }

    private fun awaitImeClosed() {
        awaitNative("Keyboard must be dismissed before capturing a detail") { !imeVisible() }
        ui.waitForIdle()
    }

    private fun capture(name: String, expectedHeight: Int? = null): Int {
        val context = instrumentation.targetContext
        val directory = File(context.filesDir, "library-review")
        check(directory.isDirectory || directory.mkdirs())
        // Semantics bounds can report the final layout while the platform IME
        // animation still crops PixelCopy. Verify the actual bitmap as well.
        val deadline = SystemClock.uptimeMillis() + 15_000
        do {
            awaitImeClosed()
            val bitmap = ui.onNodeWithTag("sample-library-root").captureToImage().asAndroidBitmap()
            if (expectedHeight == null || bitmap.height == expectedHeight) {
                File(directory, "$name.png").outputStream().use {
                    check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
                }
                return bitmap.height
            }
            SystemClock.sleep(200)
        } while (SystemClock.uptimeMillis() < deadline)
        throw AssertionError("Captured $name without full height $expectedHeight")
    }

    private fun verifySwitchContact(theme: String, beginsOn: Boolean, available: SemanticsNodeInteraction) {
        val control = ui.onNodeWithTag("library-switch").assertIsEnabled()
            .assertWidthIsAtLeast(80.dp).assertHeightIsAtLeast(48.dp)
        val density = ui.activity.resources.displayMetrics.density
        val directory = File(instrumentation.targetContext.filesDir, "library-review")
        check(directory.isDirectory || directory.mkdirs())
        fun captureControl(phase: String): Bitmap = control.captureToImage().asAndroidBitmap().also { frame ->
            File(directory, "$theme-switch-$phase.png").outputStream().use {
                check(frame.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        }
        fun assertInitialState() {
            if (beginsOn) control.assertIsOn() else control.assertIsOff()
        }

        assertInitialState()
        val rest = captureControl("rest")
        control.performTouchInput { down(Offset(2.dp.toPx(), centerY)) }
        ui.mainClock.advanceTimeBy(200)
        val press = captureControl("pressed")
        assertInitialState()
        // The mask includes a 3 dp allowance outside the track for rasterization and shadow.
        val limitX = 30 * density
        val limitY = 19 * density
        var changedInside = 0
        var changedOutside = 0
        check(rest.width == press.width && rest.height == press.height)
        for (y in 0 until rest.height) for (x in 0 until rest.width) {
            if (rest.getPixel(x, y) == press.getPixel(x, y)) continue
            if (kotlin.math.abs(x + .5f - rest.width / 2f) <= limitX &&
                kotlin.math.abs(y + .5f - rest.height / 2f) <= limitY) changedInside++
            else changedOutside++
        }
        control.performTouchInput { moveTo(Offset(-100.dp.toPx(), centerY)); up() }
        ui.waitForIdle()
        assertInitialState()
        val cancelled = captureControl("cancelled")
        check(changedInside > 0 && changedOutside == 0) {
            "Switch contact changed $changedInside pixels inside and $changedOutside outside the face/shadow mask"
        }
        check(rest.sameAs(cancelled)) { "Cancelled contact left a visible difference" }
        available.performClick()
        control.assertIsNotEnabled().performTouchInput { click(Offset(2.dp.toPx(), centerY)) }
        assertInitialState()
        available.performClick()
        control.assertIsEnabled().performTouchInput { click(Offset(2.dp.toPx(), centerY)) }
        if (beginsOn) control.assertIsOff().performTouchInput { click(Offset(2.dp.toPx(), centerY)) }.assertIsOn()
        else control.assertIsOn()
    }

    @Test fun searchToggleThemeRecreateAndReturn() {
        assertEquals("chave selecao", librarySearchKey("  CHAVE   seleção "))
        theme("Claro")
        awaitImeClosed()
        val fullHeight = ui.onNodeWithTag("sample-library-root").fetchSemanticsNode().size.height
        val fullBitmapHeight = capture("light-library")
        ui.onNode(hasSetTextAction()).performTextInput("chave")
        ui.onNodeWithTag("library-entry-G32").assertIsDisplayed()
            .assertTextContains("Ative uma preferência.").performClick()
        awaitImeClosed()
        val available = ui.onNodeWithTag("library-switch-editor-enabled")
        verifySwitchContact("light", beginsOn = false, available = available)
        ui.onNodeWithTag("library-switch").assertIsOn()
        ui.onNodeWithText("Estado atual: ligado").assertDoesNotExist()
        awaitImeClosed()
        ui.waitUntil(10_000) { ui.onNodeWithTag("sample-library-root").fetchSemanticsNode().size.height == fullHeight }
        capture("light-switch", fullBitmapHeight)
        theme("Escuro")
        awaitImeClosed()
        verifySwitchContact("dark", beginsOn = true, available = available)
        assertEquals(fullHeight, ui.onNodeWithTag("sample-library-root").fetchSemanticsNode().size.height)
        capture("dark-switch", fullBitmapHeight)
        ui.activityRule.scenario.recreate()
        ui.onNodeWithTag("library-switch").assertIsOn()
        ui.onNodeWithTag("library-nav-library").performClick()
        ui.onNodeWithTag("library-switch").assertIsOn()
        ui.onNodeWithTag("library-nav-examples").performClick().assertIsSelected()
        ui.onNodeWithTag("scene-entry-reading").performClick()
        ui.onNodeWithTag("scene-reading").assertExists()
        ui.onNodeWithTag("library-nav-library").performClick().assertIsSelected()
        ui.onNodeWithTag("library-switch").assertIsOn()
        ui.onNodeWithTag("library-nav-examples").performClick().assertIsSelected()
        ui.onNodeWithTag("scene-reading").assertExists()
        ui.onNodeWithTag("library-nav-library").performClick()
        ui.onNodeWithTag("library-switch").assertIsOn()
        ui.onNodeWithText("Voltar", substring = false).performClick()
        ui.onNode(hasSetTextAction()).assertTextContains("chave")
        ui.onNodeWithTag("library-entry-G32").assertIsDisplayed()
        ui.onNodeWithContentDescription("Limpar busca").performClick()
        // Allow any keyboard animation from the previous focus restoration to settle.
        SystemClock.sleep(600)
        if (imeVisible()) instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
        awaitImeClosed()
        ui.waitUntil(10_000) { ui.onNodeWithTag("sample-library-root").fetchSemanticsNode().size.height == fullHeight }
        capture("dark-library", fullBitmapHeight)
    }
}
