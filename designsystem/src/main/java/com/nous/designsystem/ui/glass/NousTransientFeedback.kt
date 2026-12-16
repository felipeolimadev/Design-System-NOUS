package com.nous.designsystem.ui.glass

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.layout.onSizeChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.delay

/** This enum is presentation only: Queued is explicitly NOT a successful save. */
enum class NousTransientFeedbackState { Processing, Success, Error, Queued }

enum class NousFeedbackDismissalMode { Automatic, External }

/** Optional optical roles. Null colors inherit the existing product accent;
 * Color.Unspecified explicitly selects the reference palette for a Reference beam.
 * The caller owns eligibility: disable wave for restored success, and beam for waiting.
 */
@Immutable
data class NousFeedbackOptics(
    val beamEnabled: Boolean = true,
    val waveEnabled: Boolean = true,
    val beamPreset: NousBeamPreset? = null,
    val beamColor: Color? = null,
    val wavePalette: NousWavePalette = NousWavePalette.ProductTint,
    val waveColor: Color? = null,
    val waveOrigin: Offset = Offset(.5f, .5f),
    val waveReferenceUnits: Boolean = false,
    val waveReferenceScale: Float? = null,
    val waveLightSurface: Boolean? = null,
) {
    init {
        require(waveOriginValid(waveOrigin))
        require(waveReferenceScale == null ||
            (waveReferenceScale.isFinite() && waveReferenceScale in .05f..10f))
    }
}

internal fun feedbackBeamActive(state: NousTransientFeedbackState, present: Boolean, enabled: Boolean): Boolean =
    state == NousTransientFeedbackState.Processing && present && enabled

internal fun feedbackWaveEligible(state: NousTransientFeedbackState, present: Boolean, reduced: Boolean, enabled: Boolean): Boolean =
    state == NousTransientFeedbackState.Success && present && !reduced && enabled

private fun Modifier.feedbackBeam(
    active: Boolean, shape: androidx.compose.ui.graphics.Shape, optics: NousFeedbackOptics,
    accent: Color, style: NousBeamStyle, forceCanvas: Boolean,
): Modifier = if (optics.beamPreset == null) {
    nousActivityBeam(active, shape, optics.beamColor ?: accent, style = style, forceCanvas = forceCanvas)
} else {
    nousActivityBeam(active, shape, preset = optics.beamPreset, color = optics.beamColor ?: accent,
        style = style, forceCanvas = forceCanvas)
}


internal fun feedbackAutoDismiss(state: NousTransientFeedbackState): Boolean =
    feedbackAutoDismiss(state, NousFeedbackDismissalMode.Automatic)

internal fun feedbackAutoDismiss(state: NousTransientFeedbackState, mode: NousFeedbackDismissalMode): Boolean =
    mode == NousFeedbackDismissalMode.Automatic && state == NousTransientFeedbackState.Success

internal fun feedbackIsConfirmation(state: NousTransientFeedbackState, mode: NousFeedbackDismissalMode): Boolean =
    state == NousTransientFeedbackState.Success ||
        (mode == NousFeedbackDismissalMode.External && state == NousTransientFeedbackState.Queued)

internal fun feedbackMorphReady(outer: IntSize, inner: IntSize, corner: Dp, target: Dp): Boolean =
    outer.width > 0 && outer.height > 0 && outer == inner && corner == target

internal class FeedbackDismissalGate {
    private var delivered = false
    fun consume(): Boolean {
        if (delivered) return false
        delivered = true
        return true
    }
}

/**
 * Caller-owned state and unique operationId. Only Success starts the accessible
 * timeout. State/operation changes and disposal cancel it. Exactly one callback
 * per operation in this mounted instance; caller removes/persists the operation
 * if needed across navigation or process recreation. Slots supply localized labels,
 * retry and actions. This component performs no save, queue, or navigation.
 */
@Composable
fun NousTransientFeedback(
    operationId: Long,
    state: NousTransientFeedbackState,
    onDismiss: (Long) -> Unit,
    modifier: Modifier = Modifier,
    successTimeoutMillis: Long = 2000L,
    surfaceColor: Color = MaterialTheme.colorScheme.surface,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    beamStyle: NousBeamStyle = NousBeamStyle(),
    waveStyle: NousWaveStyle = NousWaveStyle.Success,
    forceCanvas: Boolean = false,
    processingContent: @Composable BoxScope.() -> Unit,
    successContent: @Composable BoxScope.() -> Unit,
    errorContent: @Composable BoxScope.() -> Unit,
    queuedContent: @Composable BoxScope.() -> Unit,
) {
    NousTransientFeedback(operationId, state, onDismiss, NousFeedbackDismissalMode.Automatic,
        modifier = modifier, successTimeoutMillis = successTimeoutMillis, surfaceColor = surfaceColor,
        accentColor = accentColor, beamStyle = beamStyle, waveStyle = waveStyle, forceCanvas = forceCanvas,
        processingContent = processingContent, successContent = successContent,
        errorContent = errorContent, queuedContent = queuedContent)
}

/**
 * External mode is a controlled presentation: the caller owns visibility and
 * dismissal (including lifecycle/accessibility timing). No internal timer or
 * callback fires in External mode. onMorphComplete reports settled geometry,
 * once per confirmation state per mounted operation. Queued never emits a wave.
 * Use unique operation IDs; persist dismissal and presentation across remounts
 * in the caller. Original Automatic overload remains source/binary compatible.
 */
@Composable
fun NousTransientFeedback(
    operationId: Long,
    state: NousTransientFeedbackState,
    onDismiss: (Long) -> Unit,
    dismissalMode: NousFeedbackDismissalMode,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    successTimeoutMillis: Long = 2000L,
    surfaceColor: Color = MaterialTheme.colorScheme.surface,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    beamStyle: NousBeamStyle = NousBeamStyle(),
    waveStyle: NousWaveStyle = NousWaveStyle.Success,
    forceCanvas: Boolean = false,
    cardCornerRadius: Dp = 24.dp,
    capsuleCornerRadius: Dp = 50.dp,
    morphAlignment: Alignment = Alignment.Center,
    morphMillis: Int = 280,
    onMorphComplete: (Long, NousTransientFeedbackState) -> Unit = { _, _ -> },
    processingContent: @Composable BoxScope.() -> Unit,
    successContent: @Composable BoxScope.() -> Unit,
    errorContent: @Composable BoxScope.() -> Unit,
    queuedContent: @Composable BoxScope.() -> Unit,
) {
    NousTransientFeedback(
        operationId = operationId, state = state, onDismiss = onDismiss,
        dismissalMode = dismissalMode, optics = NousFeedbackOptics(),
        modifier = modifier, visible = visible, successTimeoutMillis = successTimeoutMillis,
        surfaceColor = surfaceColor, accentColor = accentColor, beamStyle = beamStyle,
        waveStyle = waveStyle, forceCanvas = forceCanvas, cardCornerRadius = cardCornerRadius,
        capsuleCornerRadius = capsuleCornerRadius, morphAlignment = morphAlignment,
        morphMillis = morphMillis, onMorphComplete = onMorphComplete,
        processingContent = processingContent, successContent = successContent,
        errorContent = errorContent, queuedContent = queuedContent,
    )
}

/** Controlled optical configuration; existing overloads preserve legacy roles.
 * waveEnabled is sampled when confirmation geometry settles. A disabled or
 * cancelled event is not replayed when eligibility later changes.
 */
@Composable
fun NousTransientFeedback(
    operationId: Long,
    state: NousTransientFeedbackState,
    onDismiss: (Long) -> Unit,
    dismissalMode: NousFeedbackDismissalMode,
    optics: NousFeedbackOptics,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    successTimeoutMillis: Long = 2000L,
    surfaceColor: Color = MaterialTheme.colorScheme.surface,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    beamStyle: NousBeamStyle = when (optics.beamPreset) {
        NousBeamPreset.Reference -> NousBeamStyle.ReferenceLarge
        NousBeamPreset.Elegant -> NousBeamStyle.Elegant
        null -> NousBeamStyle()
    },
    waveStyle: NousWaveStyle = if (optics.waveReferenceUnits) NousWaveStyle.ReferenceCenter else NousWaveStyle.Success,
    forceCanvas: Boolean = false,
    cardCornerRadius: Dp = 24.dp,
    capsuleCornerRadius: Dp = 50.dp,
    morphAlignment: Alignment = Alignment.Center,
    morphMillis: Int = 280,
    onMorphComplete: (Long, NousTransientFeedbackState) -> Unit = { _, _ -> },
    onWaveBackendUsed: ((NousWaveBackend) -> Unit)? = null,
    processingContent: @Composable BoxScope.() -> Unit,
    successContent: @Composable BoxScope.() -> Unit,
    errorContent: @Composable BoxScope.() -> Unit,
    queuedContent: @Composable BoxScope.() -> Unit,
) {
    require(successTimeoutMillis in 500L..60000L)
    require(cardCornerRadius.value.isFinite() && cardCornerRadius.value >= 0f)
    require(capsuleCornerRadius.value.isFinite() && capsuleCornerRadius.value >= 0f)
    require(morphMillis in 0..3000)
    val reduced = LocalNousMorphMotion.current == NousMorphMotion.Reduced || rememberSystemAnimationScale() == 0f
    val gate = remember(operationId) { FeedbackDismissalGate() }
    var dismissed by remember(operationId) { mutableStateOf(false) }
    val callback by rememberUpdatedState(onDismiss)
    val morphCallback by rememberUpdatedState(onMorphComplete)
    val timeout = LocalAccessibilityManager.current?.calculateRecommendedTimeoutMillis(
        originalTimeoutMillis = successTimeoutMillis, containsIcons = true,
        containsText = true, containsControls = true
    ) ?: successTimeoutMillis
    LaunchedEffect(operationId, state, timeout, dismissalMode, visible) {
        if (!feedbackAutoDismiss(state, dismissalMode) || dismissed || !visible) return@LaunchedEffect
        delay(timeout.coerceAtLeast(successTimeoutMillis))
        if (gate.consume()) {
            dismissed = true
            callback(operationId)
        }
    }
    val isSuccess = state == NousTransientFeedbackState.Success
    val confirmation = feedbackIsConfirmation(state, dismissalMode)
    val cornerTarget = if (confirmation) capsuleCornerRadius else cardCornerRadius
    // A single transition owns content size and radius. Outgoing content is
    // fully faded before incoming text appears, avoiding overlapping glyphs.
    val duration = if (reduced) 0 else morphMillis
    val transition = updateTransition(state, label = "feedback morph")
    val animatedCorner by transition.animateDp(
        transitionSpec = { tween(duration, easing = FastOutSlowInEasing) },
        label = "feedback corner",
    ) { target ->
        if (feedbackIsConfirmation(target, dismissalMode)) capsuleCornerRadius else cardCornerRadius
    }
    val currentCorner = if (reduced) cornerTarget else animatedCorner
    val shape = RoundedCornerShape(currentCorner)
    val present = visible && (dismissalMode == NousFeedbackDismissalMode.External || !isSuccess || !dismissed)
    var outerSize by remember { mutableStateOf(IntSize.Zero) }
    val ready by rememberUpdatedState(outerSize.width > 0 && outerSize.height > 0 &&
        currentCorner == cornerTarget && transition.currentState == state &&
        transition.targetState == state && !transition.isRunning)
    val morphStates = remember(operationId) { mutableSetOf<NousTransientFeedbackState>() }
    var waveEvent by remember(operationId) { mutableStateOf<Long?>(null) }
    val waveAllowed by rememberUpdatedState(optics.waveEnabled)
    LaunchedEffect(optics.waveEnabled) {
        if (!optics.waveEnabled) waveEvent = null
    }
    LaunchedEffect(operationId, state, present, reduced, cornerTarget, morphMillis) {
        waveEvent = null
        if (!present || !confirmation) return@LaunchedEffect
        withFrameNanos { }
        withFrameNanos { }
        snapshotFlow { ready }.first { it }
        if (morphStates.add(state)) {
            morphCallback(operationId, state)
            if (feedbackWaveEligible(state, present, reduced, waveAllowed)) waveEvent = operationId
        }
    }
    AnimatedVisibility(
        visible = present,
        modifier = modifier,
        enter = if (reduced) EnterTransition.None else fadeIn(tween(160)),
        exit = if (reduced) ExitTransition.None else fadeOut(tween(180)),
    ) {
        Box(
            Modifier.onSizeChanged { outerSize = it }
                .clip(shape)
                .nousDistortionWave(waveEvent.takeIf {
                    feedbackWaveEligible(state, present, reduced, optics.waveEnabled)
                }, palette = optics.wavePalette, origin = optics.waveOrigin, shape = shape,
                    style = waveStyle, color = optics.waveColor ?: accentColor, forceCanvas = forceCanvas,
                    referenceScale = optics.waveReferenceScale, lightSurface = optics.waveLightSurface,
                    useReferenceUnits = optics.waveReferenceUnits, onBackendUsed = onWaveBackendUsed)
                .background(surfaceColor)
                .feedbackBeam(feedbackBeamActive(state, present, optics.beamEnabled), shape, optics, accentColor,
                    style = beamStyle.copy(exitMillis = 0), forceCanvas = forceCanvas)
                .semantics { liveRegion = LiveRegionMode.Polite },
            contentAlignment = morphAlignment,
        ) {
            transition.AnimatedContent(
                transitionSpec = {
                    val exitMillis = (duration * .28f).toInt()
                    val enterDelay = (duration * .30f).toInt()
                    val enterMillis = (duration - enterDelay).coerceAtLeast(0)
                    val enter = if (duration == 0) EnterTransition.None else
                        fadeIn(tween(enterMillis, delayMillis = enterDelay, easing = FastOutSlowInEasing))
                    val exit = if (duration == 0) ExitTransition.None else fadeOut(tween(exitMillis))
                    (enter togetherWith exit).using(SizeTransform(clip = false) { _, _ ->
                        tween(duration, easing = FastOutSlowInEasing)
                    })
                },
                contentAlignment = morphAlignment,
            ) { target ->
                Box(
                    if (target != state) Modifier.clearAndSetSemantics {} else Modifier,
                    contentAlignment = Alignment.Center,
                ) {
                    when (target) {
                        NousTransientFeedbackState.Processing -> processingContent()
                        NousTransientFeedbackState.Success -> successContent()
                        NousTransientFeedbackState.Error -> errorContent()
                        NousTransientFeedbackState.Queued -> queuedContent()
                    }
                }
            }
        }
    }
}
