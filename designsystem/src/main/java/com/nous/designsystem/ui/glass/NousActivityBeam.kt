package com.nous.designsystem.ui.glass

import android.database.ContentObserver
import android.graphics.RuntimeShader
import android.os.Build
import android.util.Log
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
import androidx.compose.ui.graphics.colorspace.ColorSpaces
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

object NousBeamReferencePalette {
    val Colorful: List<Color> = listOf(Color(.25f,.85f,.45f), Color(.20f,.60f,.95f),
        Color(.70f,.35f,.95f), Color(1f,.35f,.65f), Color(1f,.65f,.25f))
    fun single(color: Color): List<Color> =
        listOf(color.copy(alpha = color.alpha * .3f), color, color.copy(alpha = color.alpha * .3f))
}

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
    companion object {
        /** Upstream Large orbit: original 36% arc, 20dp glow, 2.4s lap and 600ms fade. */
        val ReferenceLarge = NousBeamStyle(length = .36f, glow = 20.dp, glowIntensity = .55f,
            intensity = 1f, enterMillis = 600, exitMillis = 600)
        /** Upstream Small orbit: original 50% arc and 4dp glow. */
        val ReferenceSmall = ReferenceLarge.copy(length = .5f, glow = 4.dp)
    }
    init {
        require(thickness.value.isFinite() && thickness.value > 0f)
        require(length in .05f..1f && glow.value.isFinite() && glow.value >= 0f)
        require(glowIntensity in 0f..1f && intensity in 0f..1f)
        require(lapMillis >= 100 && speed in .05f..10f)
        require(enterMillis >= 0 && exitMillis >= 0)
    }
}

internal fun advanceBeamPhase(phase: Float, elapsedSeconds: Float, lapsPerSecond: Float): Float =
    (phase + elapsedSeconds.coerceAtLeast(0f) * lapsPerSecond) % 1f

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
): Modifier = nousActivityBeam(active, shape, listOf(color, headColor), style, forceCanvas)

/** Original upstream multi-stop palette, up to eight evenly sampled colors. */
fun Modifier.nousActivityBeam(
    active: Boolean,
    shape: Shape,
    palette: List<Color>,
    style: NousBeamStyle = NousBeamStyle.ReferenceLarge,
    forceCanvas: Boolean = false,
): Modifier = composed {
    val color = palette.firstOrNull() ?: Color.Unspecified
    val headColor = palette.lastOrNull() ?: Color.Unspecified
    val tail = if (color.isSpecified) color else LocalNousThemeConfig.current.colors.actionPrimary ?: MaterialTheme.colorScheme.primary
    val head = if (headColor.isSpecified) headColor else tail
    val stops = remember(palette, tail, head) {
        val input = if (palette.isEmpty()) listOf(tail, head) else palette.mapIndexed { i, c ->
            if (c.isSpecified) c else if (i == palette.lastIndex) head else tail
        }
        if (input.size <= 8) input else List(8) { input[it * (input.size - 1) / 7] }
    }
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
    val shader = remember { lazy { if (Build.VERSION.SDK_INT >= 33) runCatching { NousBeamShader() }
        .onFailure { Log.w("NOUSBeam", "Reference shader compilation failed; Canvas fallback", it) }.getOrNull() else null } }
    var shaderFailed by remember { mutableStateOf(false) }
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
                        val renderer = if (!forceCanvas && !shaderFailed && !economy && radius != null && Build.VERSION.SDK_INT >= 33) shader.value else null
                        if (renderer != null && radius != null && Build.VERSION.SDK_INT >= 33) {
                            try {
                                renderer.draw(this, radius, phase.floatValue, direction, style, stroke, glow, stops, alpha)
                            } catch (e: RuntimeException) {
                                Log.w("NOUSBeam", "Reference shader binding failed; Canvas fallback", e)
                                shaderFailed = true
                                drawCanvasBeam(measure, segment, phase.floatValue, direction, style, stroke, glow, stops, alpha)
                            }
                        } else {
                            drawCanvasBeam(measure, segment, phase.floatValue, direction, style, stroke, glow, stops, alpha)
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawCanvasBeam(
    measure: PathMeasure, segment: Path, phase: Float, direction: Float,
    style: NousBeamStyle, stroke: Float, glow: Float, colors: List<Color>, alpha: Float,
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
        val position = t * (colors.size - 1)
        val index = position.toInt().coerceIn(0, colors.lastIndex)
        val c = lerp(colors[index], colors[(index + 1).coerceAtMost(colors.lastIndex)], position - index)
        val weight = beamEnvelope(t) * alpha * c.alpha
        if (glow > 0f) drawPath(segment, c.copy(alpha = weight * style.glowIntensity), style = Stroke(2f * (stroke + glow), cap = StrokeCap.Round))
        drawPath(segment, c.copy(alpha = weight), style = Stroke(stroke * 2f, cap = StrokeCap.Round))
    }
}

@RequiresApi(33)
private class NousBeamShader {
    private val shader = RuntimeShader(NOUS_BEAM_AGSL)
    private val brush = ShaderBrush(shader)
    private val packed = FloatArray(32)
    private var lastColors: List<Color>? = null
    fun draw(scope: DrawScope, radius: Float, phase: Float, direction: Float, style: NousBeamStyle,
             stroke: Float, glow: Float, colors: List<Color>, alpha: Float) = with(scope) {
        shader.setFloatUniform("size", size.width / density, size.height / density)
        shader.setFloatUniform("density", density)
        shader.setFloatUniform("cornerRadius", radius / density)
        shader.setFloatUniform("phase", phase)
        shader.setFloatUniform("direction", direction)
        shader.setFloatUniform("mode", 0f)
        shader.setFloatUniform("side", 2f)
        shader.setFloatUniform("arc", style.length)
        shader.setFloatUniform("glow", glow / density)
        shader.setFloatUniform("glowWeight", if (glow > 0f) style.glowIntensity else 0f)
        shader.setFloatUniform("strokeScale", stroke / density / 1.5f)
        shader.setFloatUniform("intensity", style.intensity)
        if (lastColors != colors) {
            lastColors = colors
            packed.fill(0f)
            colors.forEachIndexed { i, c ->
                val srgb = c.convert(ColorSpaces.Srgb)
                packed[i*4] = srgb.red
                packed[i*4+1] = srgb.green
                packed[i*4+2] = srgb.blue
                packed[i*4+3] = srgb.alpha
            }
            shader.setFloatUniform("count", colors.size.toFloat())
            shader.setFloatUniform("colors", packed)
        }
        drawRect(brush, alpha = (alpha / style.intensity.coerceAtLeast(.001f)).coerceIn(0f, 1f))
    }
}

// Border Beam Android, MIT, ismnoiet, SHA 0855cf96819203fa803c4f3b5be1657e8b4620d7.
// Original shader retained; only stroke and glow weights parameterized for NOUS.
private const val NOUS_BEAM_AGSL = """

uniform float2 size;          // view size in dp
uniform float density;        // pixels per dp
uniform float cornerRadius;   // dp, clamped to half the shortest side
uniform float phase;          // 0...1, loops
uniform float direction;      // +1 clockwise (left to right on top), -1 counter-clockwise
uniform float mode;           // 0 = orbit the border, 1 = sweep along one edge
uniform float side;           // mode 1: 1 top, 2 bottom, 3 left, 4 right
uniform float arc;            // mode 0: length of the comet (fraction of the lap)
uniform float glowWeight;
uniform float strokeScale;
uniform float glow;           // soft inner glow reach in dp
uniform float intensity;      // overall brightness 0...1
uniform float count;          // number of colors in the palette (1...8)
uniform float4 colors[8];     // palette, tail to head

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

// Linear blend across the palette. t in 0...1. Written with constant array indices only.
float4 samplePalette(float t) {
    int n = int(count);
    float4 result = colors[0];
    if (n <= 1) {
        return result;
    }
    float x = clamp(t, 0.0, 1.0) * float(n - 1);
    for (int i = 0; i < 7; i++) {
        if (i + 1 < n) {
            result = mix(result, colors[i + 1], clamp(x - float(i), 0.0, 1.0));
        }
    }
    return result;
}

// Inverse of perimeterParam: the point on the border at distance `s` (dp), clockwise from
// the right-edge midpoint.
float2 boundaryPoint(float s, float2 hs, float r) {
    float2 ih = max(hs - r, float2(0.0));
    float q = PI * r * 0.5;
    float L = 4.0 * ih.x + 4.0 * ih.y + 4.0 * q;
    s = s - L * floor(s / max(L, 0.001));
    float l = ih.y;
    if (s < l) { return float2(hs.x, s); }
    s -= l;
    l = q;
    if (s < l) { float a = s / r; return float2(ih.x, ih.y) + r * float2(cos(a), sin(a)); }
    s -= l;
    l = 2.0 * ih.x;
    if (s < l) { return float2(ih.x - s, hs.y); }
    s -= l;
    l = q;
    if (s < l) { float a = PI * 0.5 + s / r; return float2(-ih.x, ih.y) + r * float2(cos(a), sin(a)); }
    s -= l;
    l = 2.0 * ih.y;
    if (s < l) { return float2(-hs.x, ih.y - s); }
    s -= l;
    l = q;
    if (s < l) { float a = PI + s / r; return float2(-ih.x, -ih.y) + r * float2(cos(a), sin(a)); }
    s -= l;
    l = 2.0 * ih.x;
    if (s < l) { return float2(-ih.x + s, -hs.y); }
    s -= l;
    l = q;
    if (s < l) { float a = PI * 1.5 + s / r; return float2(ih.x, -ih.y) + r * float2(cos(a), sin(a)); }
    s -= l;
    return float2(hs.x, -ih.y + s);
}

// Soft glow of the orbiting beam = a chain of round Gaussian blobs laid along the beam's path on
// the border (like blurring a stroke). It never asks "which edge is nearest", so it cannot make
// seams, triangles or inset rectangles, and corners come out naturally round on any shape.
// Returns premultiplied rgb + brightness, with a peak of about 1 on the border.
float4 orbitGlowBlobs(float2 p, float dist, float2 hs, float r, float sigmaBase) {
    float2 ih = max(hs - r, float2(0.0));
    float q = PI * r * 0.5;
    float L = 4.0 * ih.x + 4.0 * ih.y + 4.0 * q;

    float delta = arc * L / 24.0;                    // spacing between blobs along the border
    float sigma = max(sigmaBase, 0.8 * delta);       // keep blobs overlapping so there is no beading
    if (dist > 3.0 * sigma) { return float4(0.0); }  // far from the border: nothing to draw
    float inv2s2 = 0.5 / (sigma * sigma);
    float norm = delta / (sigma * 2.50663);          // makes the summed peak ~1 along the beam

    float start = 1.0 - arc;
    float4 acc = float4(0.0);
    for (int k = 0; k < 24; k++) {
        float t = (float(k) + 0.5) / 24.0;           // 0 = tail ... 1 = head
        float sp = fract(start + t * arc + direction * phase);
        float2 pt = boundaryPoint(sp * L, hs, r);
        float2 dv = p - pt;
        float g = exp(-dot(dv, dv) * inv2s2);
        if (g < 0.003) { continue; }
        float bell = pow(max(sin(PI * t), 0.0), 1.6); // lighter toward both ends
        float4 c4 = samplePalette(t);
        float v = g * norm * bell * clamp(c4.a, 0.0, 1.0);
        acc += float4(c4.rgb * v, v);
    }
    return acc;
}

half4 main(float2 fragCoord) {
    float2 position = fragCoord / density;           // dp
    float2 hs = size * 0.5;
    float r = min(cornerRadius, min(hs.x, hs.y));
    float2 p = position - hs;
    float dist = -sdRoundedBox(p, hs, r);            // dp inside the shape, measured from the edge
    if (dist < 0.0) { return half4(0.0); }

    float4 acc = float4(0.0);                        // premultiplied rgb + weight, summed over layers

    if (mode < 0.5) {
        // --- crisp line + tight halo, hugging the edge (nearest-edge param is fine this close) ---
        float a = perimeterParam(p, hs, r);
        float tt = (fract(a - direction * phase) - (1.0 - arc)) / arc;
        if (tt >= 0.0) {
            // bell shape: brightest around the middle of the beam, lighter toward both ends
            float profile = pow(max(sin(PI * clamp(tt, 0.0, 1.0)), 0.0), 1.2);
            float crisp = 1.0 - smoothstep(0.5 * strokeScale, 2.25 * strokeScale, dist);
            float halo = glow > 0.0 ? 0.6 * exp(-dist / max(glow * 0.1, 0.6)) : 0.0;
            float4 c4 = samplePalette(tt);
            float w = (crisp + halo) * profile * clamp(c4.a, 0.0, 1.0);
            acc += float4(c4.rgb * w, w);
        }
        // --- wide soft glow: chain of blobs along the beam ---
        if (glowWeight > 0.0) acc += glowWeight * orbitGlowBlobs(p, dist, hs, r, max(glow, 0.001) * 0.7);
    } else {
        // --- edge sweep: ping-pong along one side with ease in/out ---
        float u;
        float edgeDist;
        int s = int(side + 0.5);
        if (s == 1) {
            u = position.x / size.x;
            edgeDist = position.y;
        } else if (s == 2) {
            u = position.x / size.x;
            edgeDist = size.y - position.y;
        } else if (s == 3) {
            u = position.y / size.y;
            edgeDist = position.x;
        } else {
            u = position.y / size.y;
            edgeDist = size.x - position.x;
        }

        float len = 0.28;
        float tri = phase < 0.5 ? phase * 2.0 : (1.0 - phase) * 2.0;
        float eased = tri * tri * (3.0 - 2.0 * tri);
        float c = len * 0.5 + (1.0 - len) * eased;
        float k = (u - (c - len * 0.5)) / len;
        if (k < 0.0 || k > 1.0) { return half4(0.0); }
        float tp = 1.0 - abs(2.0 * k - 1.0);
        float profile = tp * tp * (3.0 - 2.0 * tp);
        float4 c4 = samplePalette(k);

        float crisp = 1.0 - smoothstep(0.5, 2.25, edgeDist);
        float halo = 0.8 * exp(-edgeDist / max(glow * 0.2, 0.5));
        float wide = 0.6 * exp(-pow(edgeDist / max(glow, 0.001), 1.4));
        float w = ((crisp + halo) * profile + wide * profile) * clamp(c4.a, 0.0, 1.0);
        acc += float4(c4.rgb * w, w);
    }

    float total = acc.a;
    if (total <= 0.0001) { return half4(0.0); }
    float3 rgb = acc.rgb / total;                    // average color of everything contributing here
    float a = clamp(total * intensity, 0.0, 1.0);
    return half4(half3(rgb) * half(a), half(a));     // premultiplied
}
"""
