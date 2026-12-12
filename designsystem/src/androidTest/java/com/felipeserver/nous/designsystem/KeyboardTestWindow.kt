package com.felipeserver.nous.designsystem

import android.app.Instrumentation
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.test.ext.junit.rules.ActivityScenarioRule

/**
 * Match a connected keyboard before asking Compose to focus a non-text control.
 * The test still sends native key events for the action under test.
 */
internal fun AndroidComposeTestRule<ActivityScenarioRule<ComponentActivity>, ComponentActivity>
    .prepareKeyboardWindow(instrumentation: Instrumentation): Boolean {
    waitUntil(5_000) { runOnIdle { activity.window.decorView.hasWindowFocus() } }
    val wasInTouchMode = runOnIdle { activity.window.decorView.isInTouchMode }
    instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_TAB)
    awaitKeyboardMode()
    return wasInTouchMode
}

internal fun AndroidComposeTestRule<ActivityScenarioRule<ComponentActivity>, ComponentActivity>
    .awaitKeyboardMode() {
    waitUntil(5_000) {
        runOnIdle {
            val decor = activity.window.decorView
            decor.hasWindowFocus() && !decor.isInTouchMode
        }
    }
}
