package com.felipeserver.nous.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.iconography.NousIcons
import com.felipeserver.nous.designsystem.iconography.NousSymbols

/** Enabled fields need a functional outline; disabled and decorative roles remain separate. */
internal fun nousUnfocusedFieldBorder(palette: NousPalette, forced: Boolean): Color =
    if (forced) palette.olive else palette.secondary

@Composable
internal fun nousFieldColors(): TextFieldColors {
    val p=NousColors.current
    val status=NousSemantic.status(NousStatus.Error)
    val forced=LocalNousSpecimenState.current=="Focused"
    return OutlinedTextFieldDefaults.colors(
        focusedContainerColor=p.surface, unfocusedContainerColor=p.surface,
        disabledContainerColor=p.muted, errorContainerColor=p.surface,
        focusedBorderColor=p.olive, unfocusedBorderColor=nousUnfocusedFieldBorder(p, forced),
        disabledBorderColor=p.border,errorBorderColor=status.foreground,
        focusedLabelColor=p.olive,unfocusedLabelColor=p.secondary,
        disabledLabelColor=p.secondary,errorLabelColor=status.foreground,
        disabledTextColor=p.secondary,errorSupportingTextColor=status.foreground
    )
}
@Composable
fun NousTextField(value: String, onValueChange: (String) -> Unit, label: String,
                  modifier: Modifier = Modifier, enabled: Boolean = true, isError: Boolean = false,
                  supportingText: String? = null, singleLine: Boolean = true) {
    OutlinedTextField(value, onValueChange, modifier, enabled = enabled, label = { Text(label) },
        isError = isError, singleLine = singleLine, shape = NousShapes.control,colors=nousFieldColors(),
        supportingText = supportingText?.let { message -> { Text(message) } })
}
@Composable
fun NousSearchBar(query: String, onQueryChange: (String) -> Unit, label: String,
                  clearLabel: String, modifier: Modifier = Modifier) {
    val clear: (@Composable () -> Unit)? = if (query.isNotEmpty()) { { NousIconButton(NousIcons.Close, clearLabel, { onQueryChange("") }) } } else null
    OutlinedTextField(value = query, onValueChange = onQueryChange, modifier = modifier.fillMaxWidth(),
        label = { Text(label) }, leadingIcon = { Icon(NousIcons.Search, null) },
        trailingIcon = clear,singleLine = true, shape = NousShapes.control,colors=nousFieldColors())
}
@Composable
internal fun NousSwitchTrack(checked:Boolean, enabled:Boolean) {
    val p=NousColors.current
    val reduced=LocalReduceMotion.current
    val track by animateColorAsState(if(!enabled)p.muted else if(checked)p.olive else p.muted,
        animationSpec=if(reduced)snap() else tween(180),label="NOUS switch pigment")
    val position by animateDpAsState(if(checked)25.dp else 3.dp,
        animationSpec=if(reduced)snap() else tween(180),label="NOUS switch thumb")
    Box(Modifier.size(54.dp,32.dp).background(Brush.verticalGradient(listOf(
        Color.Black.copy(alpha=.065f).compositeOver(track),track)),CircleShape)
        .border(1.dp,if(enabled)p.secondary else p.border,CircleShape)) {
        Surface(Modifier.align(Alignment.CenterStart).offset(x=position).size(26.dp),
            shape=CircleShape,color=if(checked)p.canvas else p.surface,
            contentColor=p.ink,shadowElevation=if(enabled)2.dp else 0.dp) {
            Box(contentAlignment=Alignment.Center) {
                if(checked) Icon(NousSymbols.Check,null,Modifier.size(16.dp))
                else Box(Modifier.size(8.dp).border(1.dp,p.secondary,CircleShape))
            }
        }
    }
}
@Composable
fun NousSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Box(modifier.sizeIn(minWidth=80.dp,minHeight=48.dp).toggleable(checked,enabled=enabled,
        role=Role.Switch,onValueChange=onCheckedChange),contentAlignment=Alignment.Center){NousSwitchTrack(checked,enabled)}
}
@Composable
fun NousCheckbox(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val p=NousColors.current
    val shape=RoundedCornerShape(4.dp)
    Box(modifier.sizeIn(minWidth=48.dp,minHeight=48.dp).toggleable(checked,enabled=enabled,
        role=Role.Checkbox,onValueChange=onCheckedChange),contentAlignment=Alignment.Center) {
        Box(Modifier.size(22.dp).background(if(!enabled)p.muted else if(checked)p.olive else Color.Transparent,shape)
            .border(1.dp,if(!enabled)p.border else if(checked)p.olive else p.secondary,shape),
            contentAlignment=Alignment.Center) {
            if(checked)Icon(NousSymbols.Check,null,Modifier.size(18.dp),tint=if(enabled)MaterialTheme.colorScheme.onPrimary else p.secondary)
        }
    }
}
/** Figma's disabled Touch track group uses 48% opacity in both themes.
 * Fade the entire visual group, not the labels or its native semantics. */
internal fun Modifier.nousInstrumentState(enabled: Boolean): Modifier =
    heightIn(min = 48.dp).then(if (enabled) Modifier else Modifier.alpha(.48f))

/** Shared instrument geometry. Material3 owns the surrounding slider semantics and gestures. */
@Composable
internal fun NousInstrumentThumb(enabled: Boolean) {
    val p = NousColors.current
    Surface(Modifier.size(20.dp), shape = CircleShape, color = p.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, p.olive),
        shadowElevation = if (enabled) 2.dp else 0.dp) {}
}

/** Fractions are logical start-to-end, including in RTL. */
@Composable
internal fun NousInstrumentTrack(startFraction: Float, endFraction: Float,
    graduations: Boolean = false) {
    val p = NousColors.current
    val ink = p.olive
    Canvas(Modifier.fillMaxWidth().height(48.dp)) {
        val y = size.height / 2
        val rtl = layoutDirection == LayoutDirection.Rtl
        fun x(f: Float) = size.width * (if (rtl) 1f - f else f)
        drawLine(p.muted, Offset(0f,y), Offset(size.width,y), 6.dp.toPx(), StrokeCap.Round)
        drawLine(ink, Offset(x(startFraction),y), Offset(x(endFraction),y), 6.dp.toPx(), StrokeCap.Round)
        if (graduations) repeat(7) { i ->
            val tick = size.width * i / 6f
            drawLine(p.secondary, Offset(tick,y+11.dp.toPx()), Offset(tick,y+16.dp.toPx()), 1.dp.toPx())
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NousInstrumentSlider(value:Float,onValueChange:(Float)->Unit,modifier:Modifier=Modifier,
    range:ClosedFloatingPointRange<Float> = 0f..1f, enabled:Boolean=true, steps:Int=0,graduations:Boolean=false) {
    val fraction=((value-range.start)/(range.endInclusive-range.start).coerceAtLeast(.00001f)).coerceIn(0f,1f)
    // Material3 1.5 exposes custom thumb and track only through SliderState.
    val state = remember(range, steps) { SliderState(value=value, steps=steps, trackRange=range) }
    SideEffect { if (state.value != value) state.value = value }
    Slider(state=state, onValueChange=onValueChange, modifier=modifier.nousInstrumentState(enabled), enabled=enabled,
        thumb={ NousInstrumentThumb(enabled) },
        track={ NousInstrumentTrack(0f, fraction, graduations) })
}
@Composable
fun NousSlider(value: Float, onValueChange: (Float) -> Unit, modifier: Modifier = Modifier,
               valueRange: ClosedFloatingPointRange<Float> = 0f..1f, enabled: Boolean = true) =
    NousInstrumentSlider(value,onValueChange,modifier,valueRange,enabled)
