package com.nous.probe

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nous.designsystem.ui.glass.GlassTextActionLabel

internal fun actionsRoute(): Boolean = js("window.location.search === '?demo=actions'")

/** Opaque specimen only. Android retains the original GlassPill and optical press. */
@Composable
internal fun ActionsPreview() {
    val dark = isSystemInDarkTheme()
    val canvas = if (dark) Color(0xFF19251E) else Color(0xFFF2F4ED)
    val ink = if (dark) Color(0xFFE8EEE5) else Color(0xFF23382B)
    val accent = if (dark) Color(0xFF9BC8A5) else Color(0xFF416548)
    val surface = if (dark) Color(0xFF293C30) else Color(0xFFE0E7DA)
    val faint = if (dark) Color(0xFF8A9B8D) else Color(0xFF768277)
    var saved by remember { mutableIntStateOf(0) }
    var cancelled by remember { mutableIntStateOf(0) }
    var disabledCalls by remember { mutableIntStateOf(0) }
    Box(Modifier.fillMaxSize().background(canvas)) {
        Column(Modifier.offset(24.dp,20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            BasicText("NOUS / ACTIONS", style=TextStyle(color=accent,fontSize=11.sp))
            BasicText("Commit or cancel", style=TextStyle(color=ink,fontSize=26.sp))
        }
        Column(Modifier.offset(y=96.dp).padding(horizontal=24.dp).widthIn(max=360.dp).fillMaxWidth(),
            verticalArrangement=Arrangement.spacedBy(12.dp)) {
            ActionCell("Save", true, true, ink, faint, accent, surface) { saved++ }
            ActionCell("Cancel", false, true, ink, faint, accent, surface) { cancelled++ }
            ActionCell("Unavailable", true, false, ink, faint, accent, surface) { disabledCalls++ }
        }
        BasicText("Saved: $saved  ·  Cancelled: $cancelled  ·  Blocked: $disabledCalls",
            Modifier.offset(y=282.dp).padding(horizontal=24.dp), style=TextStyle(color=ink,fontSize=13.sp))
        BasicText("Shared label · opaque web container", Modifier.offset(24.dp,312.dp),
            style=TextStyle(color=faint,fontSize=12.sp))
    }
}

@Composable
private fun ActionCell(label: String, primary: Boolean, enabled: Boolean,
    ink: Color, faint: Color, accent: Color, surface: Color, onClick: () -> Unit) {
    val shape=RoundedCornerShape(50)
    val interactions=remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    var focused by remember { mutableStateOf(false) }
    val fill=if (primary && enabled) Color(0xFF416548) else surface
    Box(Modifier.fillMaxWidth().height(48.dp).clip(shape)
        .onFocusChanged { focused=it.isFocused }
        .clickable(enabled=enabled, role=Role.Button, interactionSource=interactions,
            indication=null, onClick=onClick), contentAlignment=Alignment.Center) {
        Box(Modifier.fillMaxWidth().height(42.dp).background(fill,shape)
            .background(if (pressed) Color.Black.copy(alpha=.12f) else Color.Transparent,shape)
            .border(2.dp,if (focused) (if (primary && enabled) Color.White else accent) else Color.Transparent,shape)
            .padding(horizontal=16.dp), contentAlignment=Alignment.Center) {
            GlassTextActionLabel(label,TextStyle(fontSize=15.sp,fontWeight=FontWeight.SemiBold),
                primary,enabled,ink,faint)
        }
    }
}
