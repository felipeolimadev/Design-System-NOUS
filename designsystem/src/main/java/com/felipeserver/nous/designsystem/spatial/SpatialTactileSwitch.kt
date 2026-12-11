package com.felipeserver.nous.designsystem.spatial

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.foundation.NousColors
import com.felipeserver.nous.designsystem.iconography.NousSymbols
import com.felipeserver.nous.designsystem.motion.*

/** Single toggleable row with a physical track/thumb and a non-color state cue.
 * Caller owns checked state. Existing NousSettingsSwitch remains unchanged. */
@Composable
fun SpatialTactileSwitch(label: String, subtitle: String?, checked: Boolean,
    onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val p = NousColors.current
    val haptic = rememberNousHaptics()
    val track by animateColorAsState(if (checked) p.olive else p.muted,
        animationSpec = spatialMotionSpec(SpatialMotionPhase.Feedback), label = "Spatial switch track")
    val position by animateDpAsState(if (checked) 24.dp else 3.dp,
        animationSpec = spatialMotionSpec(SpatialMotionPhase.Feedback), label = "Spatial switch detent")
    val thumb = if (checked && SpatialFinishPolicy.contrast(p.canvas, p.olive) >= 3f) p.canvas else p.surface
    val glyph = if (SpatialFinishPolicy.contrast(p.ink, thumb) >= 3f) p.ink else p.canvas
    Row(modifier.fillMaxWidth().heightIn(min = 48.dp)
        .toggleable(value = checked, enabled = enabled, role = Role.Switch,
            onValueChange = { haptic(NousHaptic.Selection); onCheckedChange(it) })
        .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label, style = MaterialTheme.typography.bodyMedium,
                color = if (enabled) p.ink else p.secondary)
            subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = p.secondary) }
        }
        Box(Modifier.size(54.dp, 32.dp)
            .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = .10f).compositeOver(track), track)),
                SpatialGeometry.capsule)
            .border(1.dp, if (enabled) p.secondary else p.border, SpatialGeometry.capsule)) {
            Surface(Modifier.align(Alignment.CenterStart).offset(x = position).size(26.dp),
                shape = SpatialGeometry.capsule, color = thumb,
                contentColor = glyph, shadowElevation = if (enabled) 2.dp else 0.dp) {
                Box(contentAlignment = Alignment.Center) {
                    if (checked) Icon(NousSymbols.Check, null, Modifier.size(16.dp))
                    else Box(Modifier.size(9.dp).border(1.dp, glyph, SpatialGeometry.capsule))
                }
            }
        }
    }
}
