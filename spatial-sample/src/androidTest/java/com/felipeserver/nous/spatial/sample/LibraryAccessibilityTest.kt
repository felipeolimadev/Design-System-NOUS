package com.felipeserver.nous.spatial.sample

import android.graphics.Bitmap
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.view.accessibility.AccessibilityManager
import android.os.Bundle
import android.os.SystemClock
import android.view.KeyEvent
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

/**
 * Native accessibility provider contract, without Compose test clock or
 * simulated semantic state. UiAutomation is not TalkBack speech/traversal.
 */
@RunWith(AndroidJUnit4::class)
class LibraryAccessibilityTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val automation get() = instrumentation.uiAutomation
    private val pkg get() = instrumentation.targetContext.packageName
    private val out get() = File(instrumentation.targetContext.filesDir, "library-ax-review").apply { mkdirs() }

    private fun nodes(): List<AccessibilityNodeInfo> {
        val root = automation.rootInActiveWindow ?: return emptyList()
        if (root.packageName?.toString() != pkg) return emptyList()
        val result = mutableListOf<AccessibilityNodeInfo>()
        fun walk(node: AccessibilityNodeInfo) {
            if (node.isVisibleToUser) result += node
            for (i in 0 until node.childCount) node.getChild(i)?.let(::walk)
        }
        walk(root)
        return result
    }

    private fun await(label: String, predicate: () -> Boolean) {
        val deadline = SystemClock.uptimeMillis() + 15_000
        while (SystemClock.uptimeMillis() < deadline) {
            instrumentation.waitForIdleSync()
            if (predicate()) return
            SystemClock.sleep(150)
        }
        throw AssertionError("Accessibility contract: $label")
    }

    private fun tagged(tag: String): AccessibilityNodeInfo? {
        val matches = nodes().filter { it.viewIdResourceName == tag || it.viewIdResourceName == "$pkg:id/$tag" }
        check(matches.size <= 1) { "Duplicate visible accessibility tag: $tag" }
        return matches.singleOrNull()
    }

    private fun node(tag: String): AccessibilityNodeInfo {
        await("visible $tag") { tagged(tag) != null }
        return checkNotNull(tagged(tag))
    }

    private fun action(tag: String, action: Int, args: Bundle? = null) {
        val target = node(tag)
        check(target.actionList.any { it.id == action }) { "$tag does not expose action $action" }
        assertTrue("Native action $action accepted for $tag", target.performAction(action, args))
    }

    private fun focus(tag: String) {
        val target = node(tag)
        if (!target.isAccessibilityFocused) {
            action(tag, AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS)
        }
        await("accessibility focus on $tag") { tagged(tag)?.isAccessibilityFocused == true }
    }

    private fun containsLabel(target: AccessibilityNodeInfo, label: String): Boolean {
        if (listOf(target.text, target.contentDescription).any { it?.toString()?.contains(label) == true }) return true
        return (0 until target.childCount).any { i -> target.getChild(i)?.let { containsLabel(it, label) } == true }
    }

    private fun switchState(checked: Boolean, enabled: Boolean) {
        await("switch checked=$checked enabled=$enabled") {
            tagged("library-switch")?.let { it.isCheckable && it.isChecked == checked && it.isEnabled == enabled } == true
        }
        val target = node("library-switch")
        assertTrue("Switch label must be exposed by native subtree", containsLabel(target, "Preferência"))
        if (enabled) assertTrue("Enabled switch exposes Click", target.actionList.any { it.id == AccessibilityNodeInfo.ACTION_CLICK })
    }

    private fun capture(name: String) {
        val tree = nodes().joinToString("\n") {
            "id=${it.viewIdResourceName} class=${it.className} text=${it.text} desc=${it.contentDescription} " +
                "checked=${it.isChecked} enabled=${it.isEnabled} axFocus=${it.isAccessibilityFocused} " +
                "actions=${it.actionList.map { action -> action.id }}"
        }
        File(out, "$name.txt").writeText("package=$pkg\n$tree")
        val bitmap = checkNotNull(automation.takeScreenshot())
        try { File(out, "$name.png").outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) } }
        finally { bitmap.recycle() }
    }

    private fun serviceSnapshot(stage: String) {
        val manager = instrumentation.targetContext.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val info = automation.serviceInfo
        File(out, "service-$stage.txt").writeText(
            "package=$pkg\nflags=${info.flags}\ncapabilities=${info.capabilities}\n" +
                "accessibilityEnabled=${manager.isEnabled}\ntouchExplorationEnabled=${manager.isTouchExplorationEnabled}\n")
    }

    @Test fun nativeAccessibilityActionsExposeAndChangeActualState() {
        val manager = instrumentation.targetContext.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val info = automation.serviceInfo
        val originalFlags = info.flags
        serviceSnapshot("before")
        try {
            // Compose can refuse accessibility focus while touch exploration
            // is off, even when ACTION_ACCESSIBILITY_FOCUS is advertised.
            // Request the mode from the existing automation session only.
            info.flags = originalFlags or AccessibilityServiceInfo.FLAG_REQUEST_TOUCH_EXPLORATION_MODE or
                AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
            automation.serviceInfo = info
            serviceSnapshot("requested")
            await("touch exploration enabled by automation session") {
                manager.isEnabled && manager.isTouchExplorationEnabled
            }
            serviceSnapshot("ready")
            exerciseJourney()
        } finally {
            val restore = automation.serviceInfo
            restore.flags = originalFlags
            automation.serviceInfo = restore
            await("automation service flags restored") { automation.serviceInfo.flags == originalFlags }
            serviceSnapshot("restored")
        }
    }

    private fun exerciseJourney() {
        ActivityScenario.launch(LibraryActivity::class.java).use {
            try {
                await("library window focused") {
                    var focused = false
                    instrumentation.runOnMainSync {
                        focused = ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED)
                            .any { activity -> activity is LibraryActivity && activity.hasWindowFocus() }
                    }
                    focused
                }
                assertTrue("Search is editable", node("library-search").isEditable)
                focus("library-search")
                action("library-search", AccessibilityNodeInfo.ACTION_SET_TEXT, Bundle().apply {
                    putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, "chave")
                })
                await("search query") { tagged("library-search")?.text?.toString()?.contains("chave") == true }
                val row = node("library-entry-G32")
                assertTrue("Search result exposes human label", containsLabel(row, "Interruptores"))
                focus("library-entry-G32")
                capture("search-focused")
                action("library-entry-G32", AccessibilityNodeInfo.ACTION_CLICK)
                switchState(false, true)
                focus("library-switch")
                action("library-switch", AccessibilityNodeInfo.ACTION_CLICK)
                switchState(true, true)
                capture("switch-on")
                focus("library-switch-editor-enabled")
                action("library-switch-editor-enabled", AccessibilityNodeInfo.ACTION_CLICK)
                switchState(true, false)
                capture("switch-disabled")
                focus("library-switch-editor-enabled")
                action("library-switch-editor-enabled", AccessibilityNodeInfo.ACTION_CLICK)
                switchState(true, true)
                instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
                await("query preserved on return") { tagged("library-search")?.text?.toString()?.contains("chave") == true }
                focus("library-entry-G32")
                capture("search-returned")
            } catch (failure: Throwable) {
                runCatching { capture("failure") }
                throw failure
            }
        }
    }
}
