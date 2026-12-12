package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
import android.graphics.Rect
import android.os.SystemClock
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Independent real-clock journey: no Compose test clock or root registry crosses
 * activities. Check the in-app lab and real Back dispatch. */
@RunWith(AndroidJUnit4::class)
class RecorderJourneyTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val automation get() = instrumentation.uiAutomation
    private val directory get() = File(instrumentation.targetContext.filesDir, "library-review").apply { mkdirs() }

    private fun activities(): String {
        var result = ""
        instrumentation.runOnMainSync {
            result = ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED)
                .joinToString { "${it.javaClass.simpleName}:focus=${it.hasWindowFocus()}" }
        }
        return result
    }

    private fun visibleNode(matches: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
        val root = automation.rootInActiveWindow ?: return null
        if (root.packageName?.toString() != instrumentation.targetContext.packageName) return null
        // Compose's virtual accessibility provider may expose a node through
        // getChild but not implement framework text search. The R26 diagnostic
        // proved this for Laboratório. Walk the actual visible tree instead.
        fun find(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
            if (node.isVisibleToUser && matches(node)) return node
            for (i in 0 until node.childCount) {
                val child = node.getChild(i) ?: continue
                find(child)?.let { return it }
            }
            return null
        }
        return find(root)
    }

    private fun visibleText(label: String) = visibleNode { it.text?.toString() == label }

    private fun visibleRoute(id: String) = visibleNode { it.viewIdResourceName == id }

    private fun await(label: String, condition: () -> Boolean) {
        val deadline = SystemClock.uptimeMillis() + 20_000
        while (SystemClock.uptimeMillis() < deadline) {
            instrumentation.waitForIdleSync()
            if (condition()) return
            SystemClock.sleep(150)
        }
        throw AssertionError("$label; activities=${activities()}; root=${automation.rootInActiveWindow?.packageName}")
    }

    private fun tap(label: String) {
        await("Visible target: $label") { visibleText(label) != null }
        val bounds = Rect()
        checkNotNull(visibleText(label)).getBoundsInScreen(bounds)
        check(!bounds.isEmpty) { "Empty native bounds for $label" }
        val now = SystemClock.uptimeMillis()
        for (action in listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
            val event = MotionEvent.obtain(now, SystemClock.uptimeMillis(), action,
                bounds.exactCenterX(), bounds.exactCenterY(), 0)
            try {
                event.source = android.view.InputDevice.SOURCE_TOUCHSCREEN
                assertTrue("Native touch injected", automation.injectInputEvent(event, true))
            } finally { event.recycle() }
            if (action == MotionEvent.ACTION_DOWN) SystemClock.sleep(70)
        }
    }

    private fun diagnostic(name: String) {
        val root = automation.rootInActiveWindow
        val lines = mutableListOf("resumed=${activities()}", "root=${root?.packageName}")
        fun visit(node: AccessibilityNodeInfo, depth: Int) {
            if (depth > 12 || lines.size > 500) return
            lines += "${" ".repeat(depth)}${node.className} text=${node.text} desc=${node.contentDescription} visible=${node.isVisibleToUser}"
            for (i in 0 until node.childCount) node.getChild(i)?.let { visit(it, depth + 1) }
        }
        root?.let { visit(it, 0) }
        File(directory, "$name.txt").writeText(lines.joinToString("\n"))
        automation.takeScreenshot()?.let { bitmap ->
            File(directory, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test fun nativeLaboratoryRoundTrip() {
        ActivityScenario.launch(LibraryActivity::class.java).use {
            try {
                await("Library focused") { activities().contains("LibraryActivity:focus=true") }
                tap("Laboratório")
                tap("Materiais e shaders")
                await("Materials visible") {
                    activities().contains("LibraryActivity:focus=true") &&
                        visibleRoute("lab-materials") != null && visibleText("Materiais e shaders") != null
                }
                diagnostic("recorder-entered")
                instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
                await("Library restored to Lab") {
                    activities().contains("LibraryActivity:focus=true") &&
                        visibleRoute("lab-index") != null && visibleText("Movimento e interação") != null
                }
                diagnostic("recorder-returned")
            } catch (failure: Throwable) {
                diagnostic("recorder-failure")
                throw failure
            }
        }
    }
}
