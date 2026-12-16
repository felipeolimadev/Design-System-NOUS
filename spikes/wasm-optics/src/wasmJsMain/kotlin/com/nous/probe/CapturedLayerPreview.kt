package com.nous.probe

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.asComposeCanvas
import androidx.compose.ui.graphics.skiaCanvas
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import org.jetbrains.skia.Surface
import org.jetbrains.skia.PictureRecorder
import org.jetbrains.skia.Rect
import org.jetbrains.skia.Paint
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.FilterMode
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.time.TimeSource

private class RecordedRevision { var value = -1 }

/**
 * Explicit snapshot experiment, not a live backdrop renderer. The capture may
 * allocate a bitmap and read back pixels. DPR 1 and fixed extent are intentional.
 */
@Composable
internal fun CapturedLayerPreview(back: () -> Unit) {
    val dark = isSystemInDarkTheme()
    val canvas = if (dark) Color(0xFF19251E) else Color(0xFFF2F4ED)
    val ink = if (dark) Color(0xFFE8EEE5) else Color(0xFF23382B)
    val button = if (dark) Color(0xFF35533E) else Color(0xFFDCE8D9)
    val layer = rememberGraphicsLayer()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    // Explicit raster A/B only. Snapshot may allocate or copy internally.
    val rasterSurface = remember { Surface.makeRasterN32Premul(256, 160) }
    DisposableEffect(rasterSurface) { onDispose { rasterSurface.close() } }
    val lensPrograms = remember { LensPrograms() }
    DisposableEffect(lensPrograms) { onDispose { lensPrograms.close() } }
    var cachePrograms by remember { mutableStateOf(false) }
    // Preserve the bitmap default and previous raster A/B. Picture is opt-in.
    var captureMethod by remember { mutableIntStateOf(0) }
    var captureCount by remember { mutableIntStateOf(0) }
    var lastCompilations by remember { mutableIntStateOf(0) }
    var phase by remember { mutableIntStateOf(0) }
    var capturedPhase by remember { mutableIntStateOf(-1) }
    var capturedMethod by remember { mutableIntStateOf(-1) }
    var busy by remember { mutableStateOf(false) }
    var specimen by remember { mutableStateOf<OpticalSpecimen?>(null) }
    var automatic by remember { mutableStateOf(false) }
    var revision by remember { mutableIntStateOf(0) }
    val recorded = remember { RecordedRevision() }
    val renderedRevision = revision
    var positioned by remember { mutableStateOf(false) }
    var lensX by remember { mutableFloatStateOf(16f) }
    var reusePositionAdapter by remember { mutableStateOf(false) }
    var reuseBuilders by remember { mutableStateOf(false) }
    val active = specimen
    DisposableEffect(active) { onDispose { active?.close() } }
    suspend fun capture() {
        if (busy) return
        busy = true
        val requested = revision
        try {
            // Do not sample the previous recording when composition has changed.
            // A bounded frame wait avoids busy spinning and is cancelled with the scope.
            repeat(30) {
                if (recorded.value != requested) withFrameNanos { }
            }
            check(recorded.value == requested) { "Source revision not recorded" }
            val programs = lensPrograms.takeIf { cachePrograms }
            val next = if (captureMethod == 2) {
                val recorder = PictureRecorder()
                val picture = try {
                    val recordingCanvas = recorder.beginRecording(Rect.makeWH(256f, 160f))
                    CanvasDrawScope().draw(density, direction, recordingCanvas.asComposeCanvas(),
                        Size(256f, 160f)) { drawLayer(layer) }
                    recorder.finishRecordingAsPicture()
                } finally { recorder.close() }
                // OpticalSpecimen takes ownership, including on construction failure.
                println("NOUS_PICTURE_CAPTURE ops=" + picture.approximateOpCount)
                OpticalSpecimen(0, programs = programs, sourcePicture = picture)
            } else if (captureMethod == 1) {
                rasterSurface.canvas.clear(0)
                CanvasDrawScope().draw(
                    density, direction, rasterSurface.canvas.asComposeCanvas(),
                    Size(256f, 160f)
                ) { drawLayer(layer) }
                OpticalSpecimen(0, surfaceImage = checkNotNull(rasterSurface.makeImageSnapshot()),
                    programs = programs)
            } else {
                OpticalSpecimen(0, layer.toImageBitmap(), programs = programs)
            }
            specimen=next
            capturedPhase=phase
            capturedMethod=captureMethod
            captureCount++
            lastCompilations = next.compilationCount
            println("NOUS_OPTICS_CAPTURE method=" + (when (captureMethod) { 1 -> "surface"; 2 -> "picture"; else -> "bitmap" }) +
                " cache=" + cachePrograms + " compiled=" + lastCompilations)
        } finally {
            busy = false
        }
    }
    LaunchedEffect(automatic, revision) {
        if (automatic) capture()
    }
    Box(Modifier.fillMaxSize().background(canvas)) {
        BasicText("NOUS / CAPTURED LAYER", Modifier.offset(24.dp,20.dp), style = TextStyle(color = ink,fontSize = 12.sp))
        BasicText("Compose content through the original lens", Modifier.offset(24.dp,42.dp), style = TextStyle(color = ink,fontSize = 24.sp))
        listOf("Live Compose source", "Captured refraction", "Captured dispersion").forEachIndexed { i,label ->
            BasicText(label, Modifier.offset((24+i*280).dp,90.dp), style = TextStyle(color = ink,fontSize = 14.sp))
        }
        Box(Modifier.offset(24.dp,112.dp).size(256.dp,160.dp)
            .clip(RoundedCornerShape(24.dp))
            .drawWithContent {
                layer.record { this@drawWithContent.drawContent() }
                recorded.value = renderedRevision
                drawLayer(layer)
            }.background(if (phase == 0) Color(0xFFE3C2A5) else Color(0xFF8CB9C6))) {
            // Actual Compose graphics and native text; no equivalent procedural shader.
            Canvas(Modifier.fillMaxSize()) {
                val stripe = if (phase == 0) Color(0xFF476D5D) else Color(0xFF465C86)
                for (i in -8..16) {
                    val x = i*24f + if (phase == 0) 0f else 12f
                    drawLine(stripe,Offset(x,0f),Offset(x+160f,size.height),strokeWidth = 9f)
                }
            }
            Box(Modifier.align(Alignment.Center).background(Color(0xFFF7F3EB),RoundedCornerShape(8.dp)).padding(horizontal = 18.dp,vertical = 10.dp)) {
                BasicText(if (phase == 0) "NOUS / 01" else "NOUS / 02",style = TextStyle(color=Color(0xFF23382B),fontSize=18.sp))
            }
        }
        if (active != null) {
            // Compare optical outputs against the exact same captured image and
            // drawing path. Live Compose text/edges can rasterize differently.
            BasicText("Captured source • no effect", Modifier.offset(24.dp,426.dp),
                style=TextStyle(color=ink,fontSize=14.sp))
            val sourceBrush = remember(active.source) { ShaderBrush(active.source.asComposeShader()) }
            Canvas(Modifier.offset(24.dp,448.dp).size(256.dp,160.dp)) {
                drawRoundRect(brush=sourceBrush,cornerRadius=CornerRadius(24f,24f))
            }
            listOf(active.refraction,active.dispersion).forEachIndexed { i,shader ->
                val brush = remember(shader) { ShaderBrush(shader.asComposeShader()) }
                Canvas(Modifier.offset((304+i*280).dp,112.dp).size(256.dp,160.dp)) {
                    drawRoundRect(brush=brush,cornerRadius=CornerRadius(24f,24f))
                }
            }
        } else {
            BasicText("Capture source to begin",Modifier.offset(320.dp,180.dp),style=TextStyle(color=ink,fontSize=14.sp))
        }
        Box(Modifier.offset(24.dp,300.dp).size(240.dp,48.dp).clip(RoundedCornerShape(12.dp)).background(button)
            .clickable(enabled=!busy) { phase=1-phase; revision++ },contentAlignment=Alignment.Center) {
            BasicText("Change source • "+phase,style=TextStyle(color=ink,fontSize=14.sp))
        }
        Box(Modifier.offset(304.dp,300.dp).size(240.dp,48.dp).clip(RoundedCornerShape(12.dp)).background(button)
            .clickable(enabled=!busy && !automatic) {
                scope.launch { capture() }
            },contentAlignment=Alignment.Center) {
            BasicText(if (busy) "Capturing" else "Capture layer • "+capturedPhase,style=TextStyle(color=ink,fontSize=14.sp))
        }
        Box(Modifier.offset(584.dp,300.dp).size(256.dp,48.dp).clip(RoundedCornerShape(12.dp)).background(button)
            .clickable(enabled=!busy,onClick=back),contentAlignment=Alignment.Center) {
            BasicText("Back to procedural source",style=TextStyle(color=ink,fontSize=14.sp))
        }
        Box(Modifier.offset(304.dp,448.dp).size(256.dp,48.dp)
            .clip(RoundedCornerShape(12.dp)).background(button)
            .clickable(enabled=!busy && !automatic && !positioned) { captureMethod = if (captureMethod == 0) 1 else 0 },contentAlignment=Alignment.Center) {
            BasicText(when (captureMethod) {
                1 -> "Method: Skia raster surface"
                2 -> "Picture diagnostic only"
                else -> "Method: Compose bitmap"
            },
                style=TextStyle(color=ink,fontSize=14.sp))
        }
        BasicText("Captures: "+captureCount,Modifier.offset(304.dp,510.dp),
            style=TextStyle(color=ink,fontSize=14.sp))
        Box(Modifier.offset(584.dp,448.dp).size(256.dp,48.dp)
            .clip(RoundedCornerShape(12.dp)).background(button)
            .clickable(enabled=!busy && !automatic) { cachePrograms = !cachePrograms },contentAlignment=Alignment.Center) {
            BasicText(if (cachePrograms) "Programs: reuse" else "Programs: compile",
                style=TextStyle(color=ink,fontSize=14.sp))
        }
        BasicText("Program compilations: "+lastCompilations,Modifier.offset(584.dp,510.dp),
            style=TextStyle(color=ink,fontSize=14.sp))

        Box(Modifier.offset(304.dp,550.dp).size(256.dp,48.dp)
            .clip(RoundedCornerShape(12.dp)).background(button)
            .clickable(enabled=!busy && captureMethod != 2) { automatic = !automatic },contentAlignment=Alignment.Center) {
            BasicText(if (automatic) "Capture: on change" else "Capture: manual",
                style=TextStyle(color=ink,fontSize=14.sp))
        }
        Box(Modifier.offset(584.dp,550.dp).size(256.dp,48.dp)
            .clip(RoundedCornerShape(12.dp)).background(button)
            .clickable(enabled=!busy && !automatic && active != null && capturedMethod != 2 && captureMethod != 2) { positioned = !positioned; lensX = 16f },
            contentAlignment=Alignment.Center) {
            BasicText(if (positioned) "Positioned lens: on" else "Positioned lens: off",
                style=TextStyle(color=ink,fontSize=14.sp))
        }
        if (positioned && active != null) {
            // Quantize only the rendered origin; retain fractional pointer deltas.
            // This lab intentionally uses DPR 1 and integer optical coordinates.
            val originX = lensX.roundToInt().toFloat()
            val dragState = rememberDraggableState { delta ->
                lensX = (lensX + delta).coerceIn(16f, 112f)
            }
            val originY = 40f
            val pool = remember(active, reusePositionAdapter, reuseBuilders) {
                if (reusePositionAdapter && reuseBuilders) {
                    ReusablePositionBuilders(active.source, lensPrograms).also {
                        println("NOUS_POSITION_POOL builders=" + it.builderCreations +
                            " adapterCompiled=" + it.adapterCompilations + " lensCompiled=" + it.lensCompilations)
                    }
                } else null
            }
            DisposableEffect(pool) { onDispose { pool?.close() } }
            val lens = remember(active, originX, reusePositionAdapter, pool) {
                // Synchronous construction only: excludes draw, disposal, input,
                // Compose scheduling, logging and GPU execution. Clock may quantize.
                val start = TimeSource.Monotonic.markNow()
                val next = pool?.frame(originX, originY)
                    ?: PositionedLens(active.source, originX, originY, lensPrograms, reusePositionAdapter)
                val elapsed = start.elapsedNow().inWholeNanoseconds
                println("NOUS_POSITION_ADAPTER cache=" + reusePositionAdapter +
                    " x=" + originX.toInt() + " compiled=" + next.adapterCompilations +
                    " builders=" + next.builderCount + " lensCompiled=" + next.lensCompilations +
                    " constructionNs=" + elapsed)
                next
            }
            DisposableEffect(lens) { onDispose { lens.close() } }
            val base = remember(active.source) { ShaderBrush(active.source.asComposeShader()) }
            val refraction = remember(lens) { ShaderBrush(lens.refraction.asComposeShader()) }
            val dispersion = remember(lens) { ShaderBrush(lens.dispersion.asComposeShader()) }
            listOf("Captured reference", "Positioned refraction", "Positioned dispersion").forEachIndexed { i, label ->
                BasicText(label, Modifier.offset((24+i*280).dp,626.dp), style=TextStyle(color=ink,fontSize=14.sp))
                Canvas(Modifier.offset((24+i*280).dp,648.dp).size(256.dp,160.dp)
                    .then(if (i == 0) Modifier else Modifier.draggable(
                        state=dragState, orientation=Orientation.Horizontal, enabled=reusePositionAdapter && !busy))) {
                    drawRoundRect(brush=base,cornerRadius=CornerRadius(24f,24f))
                    if (i != 0) translate(originX, originY) {
                        drawRoundRect(brush=if (i == 1) refraction else dispersion,
                            size=Size(128f,80f),cornerRadius=CornerRadius(16f,16f))
                    }
                }
            }
            Box(Modifier.offset(24.dp,820.dp).size(240.dp,40.dp).clip(RoundedCornerShape(10.dp))
                .background(button).clickable { lensX = if (lensX > 64f) 16f else 112f }, contentAlignment=Alignment.Center) {
                BasicText("Move lens • x=" + originX.toInt(),style=TextStyle(color=ink,fontSize=14.sp))
            }
            Box(Modifier.offset(304.dp,820.dp).size(256.dp,40.dp).clip(RoundedCornerShape(10.dp))
                .background(button).clickable(enabled=reusePositionAdapter && !busy) { reuseBuilders = !reuseBuilders },
                contentAlignment=Alignment.Center) {
                BasicText(if (reuseBuilders) "Builders: reuse" else "Builders: recreate",
                    style=TextStyle(color=ink,fontSize=14.sp))
            }
            BasicText(if (reusePositionAdapter) "Drag either lens horizontally" else "Same snapshot · no recapture",Modifier.offset(24.dp,866.dp),
                style=TextStyle(color=ink,fontSize=11.sp))
            Box(Modifier.offset(584.dp,820.dp).size(256.dp,40.dp).clip(RoundedCornerShape(10.dp))
                .background(button).clickable { reusePositionAdapter = !reusePositionAdapter; reuseBuilders = false },
                contentAlignment=Alignment.Center) {
                BasicText(if (reusePositionAdapter) "Adapter: reuse" else "Adapter: compile",
                    style=TextStyle(color=ink,fontSize=14.sp))
            }
        }
        // Known-failing backend is not a normal selectable capture method.
        // Explicitly opt in to reproduce the incompatibility.
        if (!positioned) {
            Box(Modifier.offset(584.dp,610.dp).size(256.dp,32.dp)
                .clip(RoundedCornerShape(8.dp)).background(button)
                .clickable(enabled=!busy && !automatic) { captureMethod = 2 },
                contentAlignment=Alignment.Center) {
                BasicText("Picture diagnostic • not approved",style=TextStyle(color=ink,fontSize=12.sp))
            }
        }
        if (capturedMethod == 2 && active != null && !positioned) {
            // Diagnostic control: distinguish empty recording from failure to
            // sample a recorded picture as a shader. No production fallback.
            val controlPicture = remember {
                val recorder = PictureRecorder()
                val paint = Paint()
                try {
                    val c = recorder.beginRecording(Rect.makeWH(256f,160f))
                    paint.color = 0xFFBB7755.toInt()
                    c.drawRect(Rect.makeWH(256f,160f),paint)
                    paint.color = 0xFF366856.toInt()
                    c.drawRect(Rect.makeLTRB(64f,40f,192f,120f),paint)
                    recorder.finishRecordingAsPicture()
                } finally {
                    paint.close()
                    recorder.close()
                }
            }
            val controlShader = remember(controlPicture) {
                controlPicture.makeShader(FilterTileMode.CLAMP,FilterTileMode.CLAMP,
                    FilterMode.NEAREST,tileRect=Rect.makeWH(256f,160f))
            }
            DisposableEffect(controlPicture,controlShader) {
                onDispose { controlShader.close(); controlPicture.close() }
            }
            val controlBrush = remember(controlShader) { ShaderBrush(controlShader.asComposeShader()) }
            listOf("Captured picture replay","Control picture replay","Control picture shader").forEachIndexed { i,label ->
                BasicText(label,Modifier.offset((24+i*280).dp,650.dp),
                    style=TextStyle(color=ink,fontSize=14.sp))
                Canvas(Modifier.offset((24+i*280).dp,672.dp).size(256.dp,160.dp)) {
                    when(i) {
                        0 -> active.replayPicture(drawContext.canvas.skiaCanvas)
                        1 -> drawContext.canvas.skiaCanvas.drawPicture(controlPicture)
                        else -> drawRect(brush=controlBrush)
                    }
                }
            }
        }
        BasicText("Snapshot experiment • manual or on explicit content revision",Modifier.offset(24.dp,372.dp),style=TextStyle(color=ink,fontSize=12.sp))
        BasicText("Automatic mode captures once per revision; no periodic refresh.",Modifier.offset(24.dp,395.dp),style=TextStyle(color=ink,fontSize=12.sp))
    }
}
