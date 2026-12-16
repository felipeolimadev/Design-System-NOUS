package com.nous.designsystem.ui.glass

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.nous.designsystem.ui.theme.clear
import kotlin.math.hypot

/** One finite wave, in local layer coordinates; no backdrop or window capture. */
@Immutable
data class NousWaveStyle(
    val durationMillis: Int = 620,
    val amplitude: Dp = 5.dp,
    val bandWidth: Dp = 25.dp,
    val decay: Float = 1.6f,
    val illumination: Float = .10f,
) {
    init {
        require(durationMillis in 100..3000)
        require(amplitude.value.isFinite() && amplitude.value in 0f..24f)
        require(bandWidth.value.isFinite() && bandWidth.value in 1f..100f)
        require(decay in .5f..4f && illumination in 0f.. .25f)
    }
    companion object {
        val Success = NousWaveStyle()
    }
}

internal fun waveOriginValid(origin: Offset): Boolean =
    origin.x in 0f..1f && origin.y in 0f..1f

internal fun waveExtent(width: Float, height: Float, origin: Offset): Float =
    hypot(maxOf(origin.x, 1f - origin.x) * width, maxOf(origin.y, 1f - origin.y) * height)

internal class WaveEventGate {
    private var last: Long? = null
    fun consume(id: Long?): Boolean {
        if (id == null || id == last) return false
        last = id
        return true
    }
}

/**
 * A new non-null, unique eventId triggers exactly one wave in this modifier lifetime.
 * Changing policy or leaving STARTED cancels the wave; an already consumed event never
 * restarts just because policy changes. The consumer owns the accessible success label.
 * API 33+ uses an AGSL image filter over this layer only. Canvas is a non-distorting
 * ring fallback; reduced motion, high contrast, clean and economy skip the effect.
 */
fun Modifier.nousDistortionWave(
    eventId: Long?,
    origin: Offset = Offset(.5f, .5f),
    shape: Shape = RectangleShape,
    style: NousWaveStyle = NousWaveStyle.Success,
    color: Color = Color.Unspecified,
    forceCanvas: Boolean = false,
): Modifier = composed {
    require(waveOriginValid(origin)) { "origin must be normalized to [0, 1]" }
    val tint = if (color == Color.Unspecified) MaterialTheme.colorScheme.primary else color
    val scale = rememberSystemAnimationScale()
    val quiet = LocalNousMorphMotion.current == NousMorphMotion.Reduced || scale == 0f ||
        clear.clean || GlassSettings.reduceTransparency ||
        currentGlassQualityLevel() != GlassQualityLevel.Full ||
        SystemAccessibility.highContrast(LocalContext.current)
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var started by remember(lifecycle) { mutableStateOf(lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, _ -> started = lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED) }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    val gate = remember { WaveEventGate() }
    val progress = remember { Animatable(0f) }
    var running by remember { mutableStateOf(false) }
    val durationScale = MotionSettings.duration.coerceIn(.3f, 3f)
    LaunchedEffect(eventId, quiet, started) {
        if (!gate.consume(eventId) || quiet || !started) return@LaunchedEffect
        progress.snapTo(0f)
        running = true
        try {
            progress.animateTo(1f, tween((style.durationMillis * durationScale).toInt(), easing = LinearEasing))
        } finally {
            running = false
        }
    }
    val cachedRenderer = remember { lazy {
        if (Build.VERSION.SDK_INT >= 33) runCatching { NousWaveShader() }.getOrNull() else null
    } }
    if (!running || quiet || !started) this
    else {
        val renderer = if (forceCanvas) null else cachedRenderer.value
        if (!forceCanvas && renderer != null && Build.VERSION.SDK_INT >= 33) {
            this.graphicsLayer {
                this.shape = shape
                clip = true
                if (size.width > 0f && size.height > 0f) {
                    renderEffect = renderer.effect(
                        size.width, size.height, origin, progress.value,
                        style.amplitude.toPx(), style.bandWidth.toPx(), style.decay, style.illumination
                    ).asComposeRenderEffect()
                } else renderEffect = null
            }
        } else this.graphicsLayer { this.shape = shape; clip = true }.drawWithCache {
            val center = Offset(origin.x * size.width, origin.y * size.height)
            val extent = waveExtent(size.width, size.height, origin)
            val band = style.bandWidth.toPx()
            onDrawWithContent {
                drawContent()
                val t = progress.value
                val envelope = (1f - t) * (t / .10f).coerceIn(0f, 1f)
                drawCircle(tint.copy(alpha = tint.alpha * .20f * envelope),
                    radius = (extent + band) * t, center = center,
                    style = Stroke(width = maxOf(1.dp.toPx(), band * .16f)))
            }
        }
    }
}

@RequiresApi(33)
private class NousWaveShader {
    private val shader = RuntimeShader(WAVE_AGSL)
    fun effect(w: Float, h: Float, origin: Offset, t: Float, amplitude: Float,
               band: Float, decay: Float, illumination: Float): RenderEffect {
        shader.setFloatUniform("resolution", w, h)
        shader.setFloatUniform("origin", origin.x * w, origin.y * h)
        shader.setFloatUniform("extent", waveExtent(w, h, origin))
        shader.setFloatUniform("progress", t)
        shader.setFloatUniform("amplitude", amplitude)
        shader.setFloatUniform("band", band)
        shader.setFloatUniform("decay", decay)
        shader.setFloatUniform("illumination", illumination)
        // Native image filter snapshots uniforms; reuse the compiled shader, not a stale filter.
        return RenderEffect.createRuntimeShaderEffect(shader, "content")
    }
}

// Independent radial impulse: one bounded sample of the modifier's own layer.
// No external pixel source. Outside the impulse the original sample is returned.
private const val WAVE_AGSL = """
uniform shader content;
uniform float2 resolution;
uniform float2 origin;
uniform float extent;
uniform float progress;
uniform float amplitude;
uniform float band;
uniform float decay;
uniform float illumination;
half4 main(float2 p) {
    float2 delta = p - origin;
    float d = length(delta);
    float r = (extent + band * 2.0) * progress;
    float u = (d - r) / max(band, 1.0);
    float envelope = (1.0 - smoothstep(0.65, 1.8, abs(u)))
        * smoothstep(0.0, 0.10, progress) * pow(max(0.0, 1.0-progress), decay);
    if (envelope < 0.001) return content.eval(p);
    float impulse = sin(u * 2.8) * envelope;
    float2 normal = delta / max(d, 1.0);
    float2 q = clamp(p + normal * amplitude * impulse, float2(0.5), max(float2(0.5), resolution-float2(0.5)));
    half4 c = content.eval(q);
    c.rgb = clamp(c.rgb * half(1.0 + illumination * impulse), half3(0.0), half3(c.a));
    return c;
}
"""
