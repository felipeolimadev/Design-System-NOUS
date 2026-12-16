package com.nous.designsystem.ui.glass

/** One activation per complete key press; repeated downs and orphan ups are ignored. */
internal class ToggleKeyboardActivation {
    private var armedKey: Long? = null

    fun down(key: Long) {
        if (armedKey == null) armedKey = key
    }

    fun up(key: Long): Boolean {
        if (armedKey != key) return false
        armedKey = null
        return true
    }

    fun cancel() {
        armedKey = null
    }
}
