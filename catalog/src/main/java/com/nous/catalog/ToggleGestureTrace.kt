package com.nous.catalog

import android.util.Log
import android.view.MotionEvent
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChangeIgnoreConsumed
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned

/** Catalog-only aggregate traces for scripted gestures. Never installed in consumers. */
internal const val ToggleTraceTag = "NousToggleTrace"

internal class WindowGestureTrace {
    private var active = false
    private var startX = 0f
    private var startY = 0f
    private var moves = 0
    private var historical = 0
    private var lastMoveX = 0f
    private var lastMoveY = 0f

    fun observe(event: MotionEvent) {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                active = true
                startX = event.x
                startY = event.y
                lastMoveX = startX
                lastMoveY = startY
                moves = 0
                historical = 0
                Log.i(ToggleTraceTag, "window down x=$startX y=$startY")
            }
            MotionEvent.ACTION_MOVE -> if (active) {
                moves++
                historical += event.historySize
                lastMoveX = event.x
                lastMoveY = event.y
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> if (active) {
                Log.i(ToggleTraceTag, "window end action=${event.actionMasked} moves=$moves history=$historical moveDx=${lastMoveX-startX} moveDy=${lastMoveY-startY} endDx=${event.x-startX} endDy=${event.y-startY}")
                active = false
            }
        }
    }
}

/** Observe only, never consume, at the external switch modifier. */
internal fun Modifier.traceToggleGesture(label: String): Modifier =
    onGloballyPositioned { coordinates ->
        Log.i(ToggleTraceTag, "$label layout=${coordinates.boundsInWindow()} size=${coordinates.size}")
    }.pointerInput(label) {
        awaitPointerEventScope {
            var active = false
            var moves = 0
            var consumedInitial = 0
            var consumedFinal = 0
            var dx = 0f
            var dy = 0f
            var upDx = 0f
            var upDy = 0f
            while (true) {
                val initial = awaitPointerEvent(PointerEventPass.Initial)
                val change = initial.changes.firstOrNull()
                if (change != null) {
                    if (change.pressed && !change.previousPressed) {
                        active = true
                        moves = 0
                        consumedInitial = 0
                        consumedFinal = 0
                        dx = 0f
                        dy = 0f
                        upDx = 0f
                        upDy = 0f
                        Log.i(ToggleTraceTag, "$label compose down x=${change.position.x} y=${change.position.y}")
                    }
                    if (active) {
                        val delta = change.positionChangeIgnoreConsumed()
                        if (change.isConsumed) consumedInitial++
                        if (change.pressed && change.previousPressed && delta != androidx.compose.ui.geometry.Offset.Zero) {
                            moves++
                            dx += delta.x
                            dy += delta.y
                        }
                        if (!change.pressed) {
                            upDx = delta.x
                            upDy = delta.y
                        }
                    }
                }
                val final = awaitPointerEvent(PointerEventPass.Final)
                if (active) {
                    val last = final.changes.firstOrNull()
                    if (last?.isConsumed == true) consumedFinal++
                    if (last != null && !last.pressed) {
                        Log.i(ToggleTraceTag, "$label compose end moves=$moves dx=$dx dy=$dy upDx=$upDx upDy=$upDy consumedInitial=$consumedInitial consumedFinal=$consumedFinal")
                        active = false
                    }
                }
            }
        }
    }
