package com.felipeserver.nous.designsystem.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.motion.NousHaptic
import com.felipeserver.nous.designsystem.motion.rememberNousHaptics

/** Only the experimental recording catalogue supplies this state. It does not request
 * actual keyboard focus, invoke callbacks, or emit synthetic pointer events. */
val LocalNousSpecimenState = staticCompositionLocalOf<String?> { null }

enum class NousButtonStyle { Primary, Secondary, Text }

/** Two adjacent opaque edges keep keyboard focus visible over unknown/optical backdrops. */
internal object NousFocusIndicator {
    val outer = Color.White
    val inner = Color.Black
    const val strokeDp = 2f
}

internal fun Modifier.nousFocusIndicator(shape: Shape, outside: Boolean = false): Modifier = drawWithCache {
    val stroke = NousFocusIndicator.strokeDp.dp.toPx()
    val outerInset = if (outside) -1.5f * stroke else 0f
    val innerInset = outerInset + stroke
    fun path(inset: Float): Path {
        val bounds = Size((size.width - inset * 2).coerceAtLeast(1f),
            (size.height - inset * 2).coerceAtLeast(1f))
        return when (val outline = shape.createOutline(bounds, layoutDirection, this)) {
            is Outline.Rectangle -> Path().apply { addRect(outline.rect) }
            is Outline.Rounded -> Path().apply { addRoundRect(outline.roundRect) }
            is Outline.Generic -> outline.path
        }
    }
    val outerPath = path(outerInset)
    val innerPath = path(innerInset)
    val style = Stroke(stroke)
    onDrawBehind {
        drawContext.transform.translate(outerInset, outerInset)
        drawPath(outerPath, color = NousFocusIndicator.outer, style = style)
        drawContext.transform.translate(stroke, stroke)
        drawPath(innerPath, color = NousFocusIndicator.inner, style = style)
        drawContext.transform.translate(-innerInset, -innerInset)
    }
}

@Composable
internal fun NousTactileAction(onClick: () -> Unit, modifier: Modifier, enabled: Boolean,
    base: Color, foreground: Color, shape: Shape, outlined: Boolean = false,
    loading: Boolean = false, raised: Boolean = true, compact: Boolean = false,
    height: Dp = 48.dp, content: @Composable RowScope.() -> Unit) {
    val p = NousColors.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val focused by source.collectIsFocusedAsState()
    val preview = LocalNousSpecimenState.current
    val usable = enabled && !loading
    val press = usable && (pressed || preview == "Pressed")
    val focus = usable && (focused || preview == "Focused")
    val reduced = LocalReduceMotion.current
    val transparent = base == Color.Transparent
    val study = LocalNousControlStudy.current.takeIf { enabled && outlined && raised && !transparent }
    val underStudy = study != null && study.finish != NousControlFinish.Current
    val physical = usable && study?.finish == NousControlFinish.Directional &&
        study.quality != NousControlQuality.Minimal && LocalNousButtonPressureStudy.current
    val unified = physical && LocalNousUnifiedContactStudy.current
    var measured by remember { mutableStateOf(IntSize.Zero) }
    val frame = if (unified) rememberNousContactFrame(source, usable, measured) else null
    val pressure = nousContactAnimation(if (unified) frame?.value?.press == true || preview == "Pressed" else press, physical)
    // Reserve a fixed 1dp perimeter so motion does not remeasure text or its hit target.
    val inset by animateDpAsState(if(focus) 4.dp else if(physical) 1.dp else if(press) 2.dp else 0.dp,
        animationSpec = if(reduced) snap() else tween(140), label="NOUS button inset")
    val platformHaptic = rememberNousHaptics(enabled = physical)
    val haptic = LocalNousButtonStudyHaptic.current ?: platformHaptic
    val outlineWidth = if (underStudy) nousStudyOutlineWidth() else 1.dp
    val bg = when {
        !enabled && !transparent -> p.muted
        !enabled -> Color.Transparent
        transparent && (press || focus) -> p.muted
        else -> base
    }
    val ink = if(!enabled) p.secondary else foreground
    val depth by animateDpAsState(
        if (!enabled || !raised || transparent || press) 0.dp else if (underStudy) 1.dp else 2.dp,
        animationSpec = if(reduced) snap() else tween(140), label="NOUS button depth")
    Box(modifier.heightIn(min=height).then(if (unified) Modifier.onSizeChanged { measured = it } else Modifier).then(if(focus) Modifier.nousFocusIndicator(shape) else Modifier)
        .clickable(interactionSource=source, indication=null, enabled=usable, role=Role.Button) {
            if (physical) haptic(NousHaptic.Confirm)
            onClick()
        },
        contentAlignment=Alignment.Center, propagateMinConstraints=true) {
        val surfaceModifier = Modifier.padding(inset).then(if (physical && !unified && !reduced) Modifier.graphicsLayer {
            translationY = 1.dp.toPx() * pressure.value.coerceIn(0f, 1f)
        } else Modifier)
        Surface(surfaceModifier, shape=shape, color=bg, contentColor=ink,
            border=if(outlined || (press && !transparent)) BorderStroke(outlineWidth,if(enabled) p.secondary else p.border) else null,
            shadowElevation=if (physical) (1f - (if (unified) .55f else 1f) * pressure.value.coerceIn(0f, 1f)).dp else depth) {
            val lighting = if(enabled && raised && !transparent) Brush.verticalGradient(
                listOf((if(press) Color.Black.copy(alpha=.07f) else Color.White.copy(alpha=.055f)).compositeOver(bg),
                    bg, (if(press) Color.White.copy(alpha=.025f) else Color.Black.copy(alpha=.045f)).compositeOver(bg)))
                else Brush.verticalGradient(listOf(bg,bg))
            val face = if (underStudy) Modifier.nousStudyFace(checkNotNull(study), shape,
                p.canvas.luminance() < .5f, bg, ink, if (physical) pressure else null) else Modifier.background(lighting)
            Row(Modifier.heightIn(min=(height-inset*2).coerceAtLeast(32.dp))
                .then(face).padding(horizontal=if(compact) 0.dp else 18.dp),
                horizontalArrangement=Arrangement.Center, verticalAlignment=Alignment.CenterVertically) {
                ProvideTextStyle(MaterialTheme.typography.labelLarge) { content() }
            }
        }
    }
}
@Composable
fun NousButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
               style: NousButtonStyle = NousButtonStyle.Primary, content: @Composable RowScope.() -> Unit) {
    val p=NousColors.current
    NousTactileAction(onClick,modifier,enabled,
        when(style){NousButtonStyle.Primary->p.olive;NousButtonStyle.Secondary->p.surface;NousButtonStyle.Text->Color.Transparent},
        if(style==NousButtonStyle.Primary) MaterialTheme.colorScheme.onPrimary else p.ink,
        NousShapes.control, outlined=style==NousButtonStyle.Secondary, raised=style!=NousButtonStyle.Text, content=content)
}
@Composable
fun NousIconButton(icon: ImageVector, label: String, onClick: () -> Unit,
                   modifier: Modifier = Modifier, enabled: Boolean = true) {
    NousTactileAction(onClick, modifier.sizeIn(minWidth=48.dp,minHeight=48.dp),enabled,
        Color.Transparent,NousColors.Ink,NousShapes.menu,raised=false,compact=true) {
        Box(Modifier.size(40.dp),contentAlignment=Alignment.Center){Icon(icon,contentDescription=label,modifier=Modifier.size(24.dp))}
    }
}
@Composable
fun NousFloatingButton(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    NousTactileAction(onClick,modifier.sizeIn(minWidth=56.dp,minHeight=56.dp),true,
        NousColors.Olive,MaterialTheme.colorScheme.onPrimary,NousShapes.card,compact=true,height=56.dp){
        Box(Modifier.size(48.dp),contentAlignment=Alignment.Center){Icon(icon,contentDescription=label,modifier=Modifier.size(24.dp))}
    }
}
