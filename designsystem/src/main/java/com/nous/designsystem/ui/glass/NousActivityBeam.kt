package com.nous.designsystem.ui.glass

import android.database.ContentObserver
import android.graphics.RuntimeShader
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.nous.designsystem.ui.foundation.LocalNousThemeConfig
import com.nous.designsystem.ui.theme.clear
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class NousBeamDirection { Clockwise, CounterClockwise }

/** The activity beam never represents determinate progress. All lengths are in dp. */
@Immutable
data class NousBeamStyle(
    val thickness: Dp = 1.5.dp,
    val length: Float = .28f,
    val glow: Dp = 5.dp,
    val glowIntensity: Float = .25f,
    val intensity: Float = .85f,
    val lapMillis: Int = 2400,
    val speed: Float = 1f,
    val direction: NousBeamDirection = NousBeamDirection.Clockwise,
    val enterMillis: Int = 220,
    val exitMillis: Int = 320,
) {
    init {
        require(thickness.value.isFinite() && thickness.value > 0f)
        require(length in .05f..1f && glow.value.isFinite() && glow.value >= 0f)
        require(glowIntensity in 0f..1f && intensity in 0f..1f)
        require(lapMillis >= 100 && speed in .05f..10f)
        require(enterMillis >= 0 && exitMillis >= 0)
    }
}

internal fun advanceBeamPhase(phase: Float, elapsedSeconds: Float, lapsPerSecond: Float): Float =
    (phase + elapsedSeconds.coerceIn(0f, .1f) * lapsPerSecond) % 1f

internal fun beamEnvelope(t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    val head = ((1f - x) / .14f).coerceIn(0f, 1f)
    return x * x * head
}

@Composable
internal fun rememberSystemAnimationScale(): Float {
    val resolver = LocalContext.current.contentResolver
    fun read() = runCatching {
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    }.getOrDefault(1f).coerceAtLeast(0f)
    var scale by remember(resolver) { mutableFloatStateOf(read()) }
    DisposableEffect(resolver) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) { scale = read() }
        }
        val registered = runCatching {
            resolver.registerContentObserver(Settings.Global.getUriFor(
                Settings.Global.ANIMATOR_DURATION_SCALE), false, observer)
        }.isSuccess
        onDispose { if (registered) resolver.unregisterContentObserver(observer) }
    }
    return scale
}

/**
 * Draws over an existing surface. Supply its actual shape. Callers own the accessible
 * processing label and state. No content, click action or layout is replaced.
 */
fun Modifier.nousActivityBeam(
    active: Boolean,
    shape: Shape,
    color: Color = Color.Unspecified,
    headColor: Color = Color.Unspecified,
    style: NousBeamStyle = NousBeamStyle(),
    forceCanvas: Boolean = false,
): Modifier = composed {
    val tail = if (color.isSpecified) color else LocalNousThemeConfig.current.colors.actionPrimary ?: MaterialTheme.colorScheme.primary
    val head = if (headColor.isSpecified) headColor else tail
    val scale = rememberSystemAnimationScale()
    val reduced = LocalNousMorphMotion.current == NousMorphMotion.Reduced || scale == 0f
    val economy = currentGlassQualityLevel() != GlassQualityLevel.Full
    val quiet = clear.clean || GlassSettings.reduceTransparency || economy || SystemAccessibility.highContrast(LocalContext.current)
    val durationScale = MotionSettings.duration.coerceIn(.3f, 3f)
    val opacity = remember { Animatable(0f) }
    LaunchedEffect(active, reduced, style.enterMillis, style.exitMillis, durationScale) {
        val target = if (active) 1f else 0f
        if (reduced) opacity.snapTo(target)
        else opacity.animateTo(target, tween(((if (active) style.enterMillis else style.exitMillis) * durationScale).toInt()))
    }
    var visible by remember { mutableStateOf(false) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var windowVisible by remember(lifecycle) {
        mutableStateOf(lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
    }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, _ ->
            windowVisible = lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    val phase = remember { mutableFloatStateOf(.15f) }
    val rate by rememberUpdatedState(1000f * style.speed / style.lapMillis / (scale.coerceAtLeast(.1f) * durationScale))
    LaunchedEffect(active, visible, windowVisible, reduced) {
        if (!active || !visible || !windowVisible || reduced) return@LaunchedEffect
        var last = 0L
        while (true) withFrameNanos { now ->
            if (last != 0L) phase.floatValue = advanceBeamPhase(phase.floatValue, (now - last) / 1e9f, rate)
            last = now
        }
    }
    val shader = remember { lazy { if (Build.VERSION.SDK_INT >= 33) runCatching { NousBeamShader() }.getOrNull() else null } }
    this.onGloballyPositioned {
        val bounds = it.boundsInWindow()
        visible = bounds.width > 0f && bounds.height > 0f
    }.drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val path = Path().apply {
            when (outline) {
                is Outline.Rectangle -> addRect(outline.rect)
                is Outline.Rounded -> addRoundRect(outline.roundRect)
                is Outline.Generic -> addPath(outline.path)
            }
        }
        val radius = when (outline) {
            is Outline.Rectangle -> if (outline.rect.size == size && outline.rect.topLeft == androidx.compose.ui.geometry.Offset.Zero) 0f else null
            is Outline.Rounded -> outline.roundRect.let { r ->
                val c = r.topLeftCornerRadius
                if (r.width == size.width && r.height == size.height && r.left == 0f && r.top == 0f &&
                    c.x == c.y && c == r.topRightCornerRadius && c == r.bottomLeftCornerRadius &&
                    c == r.bottomRightCornerRadius) c.x else null
            }
            else -> null
        }
        val measure = PathMeasure().apply { setPath(path, true) }
        val segment = Path()
        val stroke = style.thickness.toPx()
        val glow = if (quiet) 0f else style.glow.toPx()
        val direction = if (style.direction == NousBeamDirection.Clockwise) 1f else -1f
        onDrawWithContent {
            drawContent()
            val alpha = opacity.value * style.intensity
            if (alpha > .001f && size.width > 0f && size.height > 0f && visible && windowVisible) {
                clipPath(path) {
                    if (reduced) {
                        drawPath(path, tail.copy(alpha = tail.alpha * alpha), style = Stroke(stroke * 2))
                    } else {
                        val renderer = if (!forceCanvas && !economy && radius != null && Build.VERSION.SDK_INT >= 33) shader.value else null
                        if (renderer != null && radius != null && Build.VERSION.SDK_INT >= 33) {
                            renderer.draw(this, radius, phase.floatValue, direction, style, stroke, glow, tail, head, alpha)
                        } else {
                            drawCanvasBeam(measure, segment, phase.floatValue, direction, style, stroke, glow, tail, head, alpha)
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawCanvasBeam(
    measure: PathMeasure, segment: Path, phase: Float, direction: Float,
    style: NousBeamStyle, stroke: Float, glow: Float, tail: Color, head: Color, alpha: Float,
) {
    val perimeter = measure.length
    if (perimeter <= 0f) return
    val count = if (glow > 0f) 36 else 20
    fun wrapped(fraction: Float) = ((fraction % 1f) + 1f) % 1f * perimeter
    for (i in 0 until count) {
        val t = (i + .5f) / count
        val start = wrapped(direction * (phase - style.length + i * style.length / count))
        val end = wrapped(direction * (phase - style.length + (i + 1) * style.length / count))
        val a = if (direction > 0f) start else end
        val b = if (direction > 0f) end else start
        segment.reset()
        if (a <= b) measure.getSegment(a, b, segment, true)
        else {
            measure.getSegment(a, perimeter, segment, true)
            measure.getSegment(0f, b, segment, true)
        }
        val c = lerp(tail, head, t)
        val weight = beamEnvelope(t) * alpha * c.alpha
        if (glow > 0f) drawPath(segment, c.copy(alpha = weight * style.glowIntensity), style = Stroke(2f * (stroke + glow), cap = StrokeCap.Round))
        drawPath(segment, c.copy(alpha = weight), style = Stroke(stroke * 2f, cap = StrokeCap.Round))
    }
}

@RequiresApi(33)
private class NousBeamShader {
    private val shader = RuntimeShader(NOUS_BEAM_AGSL)
    private val brush = ShaderBrush(shader)
    fun draw(scope: DrawScope, radius: Float, phase: Float, direction: Float, style: NousBeamStyle,
             stroke: Float, glow: Float, tail: Color, head: Color, alpha: Float) = with(scope) {
        shader.setFloatUniform("size", size.width, size.height)
        shader.setFloatUniform("cornerRadius", radius)
        shader.setFloatUniform("phase", phase)
        shader.setFloatUniform("direction", direction)
        shader.setFloatUniform("arc", style.length)
        shader.setFloatUniform("strokeWidth", stroke)
        shader.setFloatUniform("glow", glow)
        shader.setFloatUniform("glowIntensity", style.glowIntensity)
        shader.setFloatUniform("intensity", alpha)
        shader.setColorUniform("tailColor", tail.toArgb())
        shader.setColorUniform("headColor", head.toArgb())
        drawRect(brush)
    }
}

// Perimeter and rounded-box functions adapted from Border Beam Android.
// Copyright (c) 2026 ismnoiet. MIT; see assets/nous_credits/border-beam-android.txt.
private const val NOUS_BEAM_AGSL = """
uniform float2 size;
uniform float cornerRadius;
uniform float phase;
uniform float direction;
uniform float arc;
uniform float strokeWidth;
uniform float glow;
uniform float glowIntensity;
uniform float intensity;
layout(color) uniform half4 tailColor;
layout(color) uniform half4 headColor;
const float PI = 3.14159265;

// Signed distance to a rounded box centred at the origin (negative inside).
float sdRoundedBox(float2 p, float2 hs, float r) {
    float2 q = abs(p) - (hs - r);
    return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - r;
}

// Position along the border, measured clockwise from the right-edge midpoint, as 0...1.
// Using distance ALONG the edge (not the angle around the centre) keeps the beam's ends
// perpendicular to the border, so the glow never fans out toward the centre.
float perimeterParam(float2 p, float2 hs, float r) {
    float2 ih = max(hs - r, float2(0.0));
    float q = PI * r * 0.5;                          // one corner arc
    float L = 4.0 * ih.x + 4.0 * ih.y + 4.0 * q;
    float baseBL = ih.y + q + 2.0 * ih.x;            // bottom-left corner start
    float baseL = baseBL + q;                        // left edge start
    float baseTL = baseL + 2.0 * ih.y;               // top-left corner start
    float baseTR = baseTL + q + 2.0 * ih.x;          // top-right corner start
    float2 ap = abs(p);
    float s = 0.0;
    if (ap.x > ih.x && ap.y > ih.y) {
        // corner: angle measured from the horizontal axis through the arc's centre
        float2 v = ap - ih;
        float ang = atan(v.y, v.x);                  // 0 ... pi/2
        if (p.x >= 0.0 && p.y >= 0.0) {
            s = ih.y + r * ang;                      // bottom-right
        } else if (p.x < 0.0 && p.y >= 0.0) {
            s = baseBL + r * (PI * 0.5 - ang);       // bottom-left
        } else if (p.x < 0.0) {
            s = baseTL + r * ang;                    // top-left
        } else {
            s = baseTR + r * (PI * 0.5 - ang);       // top-right
        }
    } else if ((hs.x - ap.x) < (hs.y - ap.y)) {
        // left / right edge
        if (p.x >= 0.0) {
            s = p.y >= 0.0 ? p.y : L + p.y;
        } else {
            s = baseL + (ih.y - p.y);
        }
    } else {
        // top / bottom edge
        if (p.y >= 0.0) {
            s = ih.y + q + (ih.x - p.x);
        } else {
            s = baseTL + q + (p.x + ih.x);
        }
    }
    return fract(s / max(L, 0.001));
}


half4 main(float2 coord) {
    float2 hs = size * 0.5;
    float r = min(cornerRadius, min(hs.x, hs.y));
    float2 p = coord - hs;
    float dist = -sdRoundedBox(p, hs, r);
    if (dist < 0.0 || dist > strokeWidth + glow * 3.0 + 1.0) return half4(0.0);
    float a = perimeterParam(p, hs, r);
    float back = fract(phase - direction * a);
    float t = 1.0 - back / arc;
    if (t < 0.0) return half4(0.0);
    float envelope = t*t*clamp((1.0-t)/0.14,0.0,1.0);
    float crisp = 1.0 - smoothstep(max(strokeWidth - 0.5,0.0), strokeWidth + 0.5, dist);
    float halo = glow > 0.0 ? glowIntensity * exp(-2.0 * dist / max(glow,0.001)) : 0.0;
    half4 c = mix(tailColor, headColor, half(t));
    half opacity = half(clamp((crisp + halo) * envelope * intensity, 0.0, 1.0)) * c.a;
    return half4(c.rgb * opacity, opacity);
}
"""
