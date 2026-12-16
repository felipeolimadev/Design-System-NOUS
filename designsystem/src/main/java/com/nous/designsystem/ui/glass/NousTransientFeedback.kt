package com.nous.designsystem.ui.glass

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/** This enum is presentation only: Queued is explicitly NOT a successful save. */
enum class NousTransientFeedbackState { Processing, Success, Error, Queued }

internal fun feedbackAutoDismiss(state: NousTransientFeedbackState): Boolean =
    state == NousTransientFeedbackState.Success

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
    require(successTimeoutMillis in 500L..60000L)
    val reduced = LocalNousMorphMotion.current == NousMorphMotion.Reduced || rememberSystemAnimationScale() == 0f
    val gate = remember(operationId) { FeedbackDismissalGate() }
    var dismissed by remember(operationId) { mutableStateOf(false) }
    val callback by rememberUpdatedState(onDismiss)
    val timeout = LocalAccessibilityManager.current?.calculateRecommendedTimeoutMillis(
        originalTimeoutMillis = successTimeoutMillis, containsIcons = true,
        containsText = true, containsControls = true
    ) ?: successTimeoutMillis
    LaunchedEffect(operationId, state, timeout) {
        if (!feedbackAutoDismiss(state) || dismissed) return@LaunchedEffect
        delay(timeout.coerceAtLeast(successTimeoutMillis))
        if (gate.consume()) {
            dismissed = true
            callback(operationId)
        }
    }
    val isSuccess = state == NousTransientFeedbackState.Success
    val cornerTarget = if (isSuccess) 50.dp else 24.dp
    val animatedCorner by animateDpAsState(cornerTarget, tween(280), label = "feedback corner")
    val shape = RoundedCornerShape(if (reduced) cornerTarget else animatedCorner)
    AnimatedVisibility(
        visible = !isSuccess || !dismissed,
        modifier = modifier,
        enter = if (reduced) EnterTransition.None else fadeIn(tween(160)),
        exit = if (reduced) ExitTransition.None else fadeOut(tween(180)),
    ) {
        val motion = if (reduced) Modifier else Modifier.animateContentSize(tween(280), alignment = Alignment.Center)
        Box(
            motion.clip(shape)
                .nousDistortionWave(if (isSuccess) operationId else null, shape = shape,
                    style = waveStyle, color = accentColor, forceCanvas = forceCanvas)
                .background(surfaceColor)
                .nousActivityBeam(state == NousTransientFeedbackState.Processing, shape, accentColor,
                    style = beamStyle.copy(exitMillis = 0), forceCanvas = forceCanvas)
                .semantics { liveRegion = LiveRegionMode.Polite },
            contentAlignment = Alignment.Center,
        ) {
            when (state) {
                NousTransientFeedbackState.Processing -> processingContent()
                NousTransientFeedbackState.Success -> successContent()
                NousTransientFeedbackState.Error -> errorContent()
                NousTransientFeedbackState.Queued -> queuedContent()
            }
        }
    }
}
