package com.felipeserver.nous.designsystem.spatial

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import com.felipeserver.nous.designsystem.motion.NousHaptic
import com.felipeserver.nous.designsystem.motion.rememberNousHaptics
import com.felipeserver.nous.designsystem.patterns.SettingsToggle

/** Internal dispatch seam; normal callers always use the native adapter.
 * Do not substitute LocalView, which also belongs to Compose accessibility and ripple. */
internal val LocalSpatialSwitchHaptic = staticCompositionLocalOf<((NousHaptic) -> Unit)?> { null }

/** Shared physical switch with spatial motion and a single selection haptic. Caller owns state. */
@Composable
fun SpatialTactileSwitch(label: String, subtitle: String?, checked: Boolean,
    onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val platformHaptic = rememberNousHaptics()
    val haptic = LocalSpatialSwitchHaptic.current ?: platformHaptic
    SettingsToggle(label, subtitle, checked, { next ->
        if (enabled && next != checked) {
            haptic(NousHaptic.Selection)
            onCheckedChange(next)
        }
    }, modifier, enabled, tactile = true)
}
