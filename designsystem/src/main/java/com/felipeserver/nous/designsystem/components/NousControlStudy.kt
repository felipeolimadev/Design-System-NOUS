package com.felipeserver.nous.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.foundation.LocalReduceMotion
import com.felipeserver.nous.designsystem.motion.NousHaptic
import com.felipeserver.nous.designsystem.spatial.SpatialFinishPolicy
import com.felipeserver.nous.designsystem.spatial.SpatialMaterial
import com.felipeserver.nous.designsystem.spatial.SpatialProceduralMaterials

internal enum class NousControlFinish { Current, Directional, Satin }
internal enum class NousControlQuality { Full, Balanced, Minimal }

internal data class NousControlStudy(val finish: NousControlFinish, val quality: NousControlQuality)
internal val LocalNousControlStudy = staticCompositionLocalOf {
    NousControlStudy(NousControlFinish.Current, NousControlQuality.Full)
}

/** Isolated G32 proposal; never changes the public default. */
internal val LocalNousSwitchReliefStudy = staticCompositionLocalOf { false }

/** G02 candidate and native haptic seam; current public actions are unchanged. */
internal val LocalNousButtonPressureStudy = staticCompositionLocalOf { false }
internal val LocalNousButtonStudyHaptic = staticCompositionLocalOf<((NousHaptic) -> Unit)?> { null }

/** G30 candidate only; no public default or new slider/dial API. */
internal val LocalNousInstrumentReliefStudy = staticCompositionLocalOf { false }

/** R124 dial-only candidate; independent of the accepted slider study. */
internal val LocalNousDialCrownStudy = staticCompositionLocalOf { false }

@Composable
internal fun nousInstrumentContact(active: Boolean, enabled: Boolean): State<Float> {
    val reduced = LocalReduceMotion.current
    return animateFloatAsState(
        if (active && enabled) 1f else 0f,
        animationSpec = when {
            reduced || !enabled -> snap()
            active -> tween(90, easing = CubicBezierEasing(.20f, 0f, 0f, 1f))
            else -> spring(dampingRatio = 1f, stiffness = 900f)
        }, label = "NOUS instrument contact")
}

/** Preserve existing signal contrast/polarity even for custom palettes below 3:1.
 * The decorative shading must never reduce the baseline ratio below the lower of 3:1 and that ratio. */
internal fun nousInstrumentTone(base: Color, signal: Color, tint: Color, strength: Float): Color {
    val proposed = tint.copy(alpha = strength).compositeOver(base)
    val sameSide = (base.luminance() > signal.luminance()) == (proposed.luminance() > signal.luminance())
    return if (sameSide && SpatialFinishPolicy.contrast(signal, proposed) >=
        minOf(3f, SpatialFinishPolicy.contrast(signal, base))) proposed else base
}

private fun Density.studyOutlineWidth() = 1f.toDp().coerceAtLeast(.5.dp)

@Composable
internal fun nousStudyOutlineWidth() = LocalDensity.current.studyOutlineWidth()

/** Preserve the foreground's luminance polarity as well as its contrast.
 * A custom palette that cannot support the proposed relief keeps its base. */
internal fun nousStudyTint(base: Color, content: Color, tint: Color, strength: Float): Color {
    val candidate = tint.copy(alpha = strength).compositeOver(base)
    val foreground = content.luminance()
    val sameSide = (base.luminance() > foreground) == (candidate.luminance() > foreground)
    return if (sameSide && SpatialFinishPolicy.contrast(content, candidate) >= 4.5f) candidate else base
}

@Composable
internal fun Modifier.nousStudyFace(
    study: NousControlStudy, shape: Shape, dark: Boolean, base: Color, content: Color,
    pressure: State<Float>? = null,
): Modifier {
    if (study.finish == NousControlFinish.Current) return this
    val hardware = LocalView.current.isHardwareAccelerated
    val satin = study.finish == NousControlFinish.Satin
    return drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val shader = if (satin && study.quality == NousControlQuality.Full && hardware &&
            size.width * size.height in 1f..150_000f) {
            SpatialProceduralMaterials.create(SpatialMaterial.Porcelain, "Satin",
                dark, base, content, content, density, size.width / density, size.height / density)
        } else null
        val body = when {
            shader != null -> ShaderBrush(shader)
            // B: broad convex face, rather than a second narrow highlight.
            // Keep the direction fixed to the screen and retain the existing
            // functional outline. Minimal deliberately has no body gradient.
            !satin && study.quality != NousControlQuality.Minimal -> Brush.linearGradient(
                0f to nousStudyTint(base, content, Color.White, if (dark) .05f else .06f),
                .43f to base,
                1f to nousStudyTint(base, content, Color.Black, if (dark) .04f else .05f),
                start = Offset.Zero,
                end = Offset(size.height * .72f, size.height),
            )
            satin && study.quality != NousControlQuality.Minimal -> Brush.verticalGradient(
                0f to Color.White.copy(alpha = if (dark) .015f else .03f).compositeOver(base),
                .37f to base,
                1f to Color.Black.copy(alpha = .02f).compositeOver(base),
            )
            else -> null
        }
        // A pressed face loses its convex highlight and takes the inverse broad light.
        // Both brushes are cached; animation only changes the composited opacity.
        val compressed = if (pressure != null && !satin && study.quality != NousControlQuality.Minimal)
            Brush.linearGradient(
                0f to nousStudyTint(base, content, Color.Black, if (dark) .065f else .08f),
                .43f to base,
                1f to nousStudyTint(base, content, Color.White, if (dark) .035f else .045f),
                start = Offset.Zero, end = Offset(size.height * .72f, size.height),
            ) else null
        // One physical pixel immediately inside the existing functional outline.
        // Keep the light in screen coordinates even in RTL.
        val rimInset = studyOutlineWidth().toPx() + .5f
        val rimSize = Size((size.width - rimInset * 2).coerceAtLeast(0f),
            (size.height - rimInset * 2).coerceAtLeast(0f))
        val rimOutline = if (!rimSize.isEmpty()) shape.createOutline(rimSize, layoutDirection, this) else null
        val rim = Brush.linearGradient(
            0f to Color.White.copy(alpha = if (dark) .06f else .12f),
            .56f to Color.Transparent,
            1f to Color.Transparent,
            start = Offset.Zero,
            end = Offset(size.height * .45f, size.height * .89f),
        )
        val stroke = Stroke(1f)
        onDrawBehind {
            val contact = pressure?.value?.coerceIn(0f, 1f) ?: 0f
            if (body != null) drawOutline(outline, body)
            if (compressed != null && contact > 0f) drawOutline(outline, compressed, alpha = contact)
            if (rimOutline != null) translate(rimInset, rimInset) {
                drawOutline(rimOutline, rim, alpha = 1f - .75f * contact, style = stroke)
            }
        }
    }
}
