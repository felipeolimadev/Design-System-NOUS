package com.nous.designsystem.ui.glass

import android.os.Build
import android.util.Log
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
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
        require(durationMillis in 100..10000)
        require(amplitude.value.isFinite() && amplitude.value in 0f..24f)
        require(bandWidth.value.isFinite() && bandWidth.value in 1f..100f)
        require(decay in .5f..4f && illumination in 0f.. .25f)
    }
    companion object {
        val Success = NousWaveStyle()
        /** Short optical confirmation; full reference remains available. */
        val Elegant = NousWaveStyle(durationMillis = 1150, amplitude = 4.dp,
            bandWidth = 32.dp, decay = 2.2f, illumination = .055f)
        /** Smooth Center reference timeline (4.18s); dimensions scaled to the card. */
        val ReferenceCenter = NousWaveStyle(durationMillis = ReferenceCenterDurationMillis,
            amplitude = 20.4.dp, bandWidth = 90.dp)
    }
}

enum class NousWavePreset { ReferenceCenter, Elegant }

enum class NousWavePalette { ProductTint, ReferenceGreen }
enum class NousWaveBackend { Agsl, Canvas }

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

/** A single event can downgrade its backend once; recovery cannot upgrade it. */
internal fun waveCanvasOnly(
    alreadyCanvas: Boolean, level: GlassQualityLevel, forced: Boolean, shaderFailed: Boolean,
): Boolean = alreadyCanvas || level != GlassQualityLevel.Full || forced || shaderFailed

/**
 * A new non-null, unique eventId triggers exactly one wave in this modifier lifetime.
 * Accessibility suppression, explicit Performance or leaving STARTED cancel the wave;
 * an already consumed event never restarts. Adaptive pressure selects or downgrades
 * to Canvas for the event without restarting its clock. The consumer owns the accessible success label.
 * API 33+ uses an AGSL image filter over this layer only. Canvas is a non-distorting
 * ring fallback; reduced motion, high contrast, clean and explicit Performance skip the effect.
 */
fun Modifier.nousDistortionWave(
    eventId: Long?,
    origin: Offset = Offset(.5f, .5f),
    shape: Shape = RectangleShape,
    style: NousWaveStyle = NousWaveStyle.Success,
    color: Color = Color.Unspecified,
    forceCanvas: Boolean = false,
): Modifier = nousDistortionWave(eventId, NousWavePalette.ProductTint, origin, shape, style,
    color, forceCanvas, useReferenceUnits = false)

/** Explicit optical profile; style overrides timing, amplitude, width and illumination. */
fun Modifier.nousDistortionWave(
    eventId: Long?,
    preset: NousWavePreset,
    origin: Offset = Offset(.5f, .5f),
    shape: Shape = RectangleShape,
    style: NousWaveStyle? = null,
    color: Color = Color.Unspecified,
    forceCanvas: Boolean = false,
    lightSurface: Boolean? = null,
    onBackendUsed: ((NousWaveBackend) -> Unit)? = null,
): Modifier = referenceWaveModifier(
    eventId, if (preset == NousWavePreset.ReferenceCenter && color == Color.Unspecified)
        NousWavePalette.ReferenceGreen else NousWavePalette.ProductTint,
    origin, shape, style ?: if (preset == NousWavePreset.Elegant) NousWaveStyle.Elegant else NousWaveStyle.ReferenceCenter,
    color, forceCanvas, null, lightSurface, preset == NousWavePreset.ReferenceCenter, onBackendUsed, preset
)

/**
 * Reference profile: smooth Center, full original timeline and native local-layer optics.
 * referenceScale is in dp per upstream point; null adapts 390 reference points to card width.
 * The original overload retains dp units for amplitude/bandWidth.
 */
fun Modifier.nousDistortionWave(
    eventId: Long?,
    palette: NousWavePalette,
    origin: Offset = Offset(.5f, .5f),
    shape: Shape = RectangleShape,
    style: NousWaveStyle = NousWaveStyle.ReferenceCenter,
    color: Color = Color.Unspecified,
    forceCanvas: Boolean = false,
    referenceScale: Float? = null,
    lightSurface: Boolean? = null,
    useReferenceUnits: Boolean = true,
    onBackendUsed: ((NousWaveBackend) -> Unit)? = null,
): Modifier = referenceWaveModifier(eventId, palette, origin, shape, style, color,
    forceCanvas, referenceScale, lightSurface, useReferenceUnits, onBackendUsed,
    if (style == NousWaveStyle.Elegant) NousWavePreset.Elegant else NousWavePreset.ReferenceCenter)

private fun Modifier.referenceWaveModifier(
    eventId: Long?, palette: NousWavePalette, origin: Offset, shape: Shape,
    style: NousWaveStyle, color: Color, forceCanvas: Boolean, referenceScale: Float?,
    lightSurface: Boolean?, useReferenceUnits: Boolean,
    onBackendUsed: ((NousWaveBackend) -> Unit)?, preset: NousWavePreset,
): Modifier = composed {
    require(referenceScale == null || (referenceScale.isFinite() && referenceScale in .05f..10f))
    require(waveOriginValid(origin)) { "origin must be normalized to [0, 1]" }
    val tint = if (palette == NousWavePalette.ReferenceGreen) Color(0xFF35BA00)
        else if (color == Color.Unspecified) MaterialTheme.colorScheme.primary else color
    val scale = rememberSystemAnimationScale()
    val quiet = LocalNousMorphMotion.current == NousMorphMotion.Reduced || scale == 0f ||
        clear.clean || GlassSettings.reduceTransparency ||
        explicitGlassPerformance() ||
        SystemAccessibility.highContrast(LocalContext.current)
    val quality = currentGlassQualityLevel()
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
    var canvasOnly by remember { mutableStateOf(false) }
    var shaderFailed by remember { mutableStateOf(false) }
    val latestQuality by rememberUpdatedState(quality)
    val latestForced by rememberUpdatedState(forceCanvas)
    val durationScale = MotionSettings.duration.coerceIn(.3f, 3f)
    LaunchedEffect(eventId, quiet, started) {
        if (!gate.consume(eventId) || quiet || !started) return@LaunchedEffect
        canvasOnly = waveCanvasOnly(false, latestQuality, latestForced, shaderFailed)
        progress.snapTo(0f)
        running = true
        try {
            progress.animateTo(1f, tween((style.durationMillis * durationScale).toInt(), easing = LinearEasing))
        } finally {
            running = false
        }
    }
    val direction = LocalLayoutDirection.current
    val light = lightSurface ?: (MaterialTheme.colorScheme.surface.luminance() > .5f)
    // Commit a monotonic downgrade; transient quality recovery cannot switch back.
    SideEffect {
        if (running && waveCanvasOnly(canvasOnly, quality, forceCanvas, shaderFailed)) {
            canvasOnly = true
        }
    }
    val backendCallback by rememberUpdatedState(onBackendUsed)
    val cachedRenderer = remember { lazy {
        if (Build.VERSION.SDK_INT >= 33) runCatching { NousReferenceWaveShader() }
            .onFailure { Log.w("NOUSWave", "Reference shader compilation failed; Canvas fallback", it) }.getOrNull()
        else null
    } }
    if (!running || quiet || !started) this
    else {
        val renderer = if (waveCanvasOnly(canvasOnly, quality, forceCanvas, shaderFailed)) null else cachedRenderer.value
        val backend = if (renderer != null && Build.VERSION.SDK_INT >= 33) NousWaveBackend.Agsl else NousWaveBackend.Canvas
        LaunchedEffect(eventId, backend) { backendCallback?.invoke(backend) }
        if (renderer != null && Build.VERSION.SDK_INT >= 33) {
            this.drawWithCache {
                val outline = shape.createOutline(size, layoutDirection, this)
                val path = Path().apply {
                    when (outline) {
                        is Outline.Rectangle -> addRect(outline.rect)
                        is Outline.Rounded -> addRoundRect(outline.roundRect)
                        is Outline.Generic -> addPath(outline.path)
                    }
                }
                val k = referenceWaveScale(size.width, density, referenceScale)
                onDrawWithContent {
                    drawContent()
                    clipPath(path) { drawReferenceWaveParticles(progress.value, origin, k, light, preset) }
                }
            }.graphicsLayer {
                this.shape = shape
                clip = true
                if (size.width > 0f && size.height > 0f) {
                    val outline = shape.createOutline(size, direction, this)
                    val corner = (outline as? Outline.Rounded)?.roundRect?.topLeftCornerRadius?.x ?: 0f
                    renderEffect = runCatching {
                        renderer.effect(size.width, size.height, origin, progress.value,
                            style, tint, light, corner, density, referenceScale, useReferenceUnits,
                            palette, preset).asComposeRenderEffect()
                    }.onFailure {
                        Log.w("NOUSWave", "Reference shader binding failed; Canvas fallback", it)
                        shaderFailed = true
                    }.getOrNull()
                } else renderEffect = null
            }
        } else this.graphicsLayer { this.shape = shape; clip = true }.drawWithCache {
            val center = Offset(origin.x * size.width, origin.y * size.height)
            val extent = waveExtent(size.width, size.height, origin)
            val band = if (useReferenceUnits) style.bandWidth.value *
                referenceWaveScale(size.width, density, referenceScale) else style.bandWidth.toPx()
            onDrawWithContent {
                drawContent()
                val t = progress.value
                val envelope = (1f - t) * (t / .10f).coerceIn(0f, 1f)
                drawCircle(tint.copy(alpha = tint.alpha * (if (preset == NousWavePreset.Elegant) .13f else .20f) * envelope),
                    radius = (extent + band) * t, center = center,
                    style = Stroke(width = maxOf(1.dp.toPx(), band * .16f)))
            }
        }
    }
}
