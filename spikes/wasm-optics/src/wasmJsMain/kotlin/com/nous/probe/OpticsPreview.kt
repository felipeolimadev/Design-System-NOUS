package com.nous.probe

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.ComposeViewport
import com.kyant.backdrop.RoundedRectRefractionShaderString
import com.kyant.backdrop.RoundedRectRefractionWithDispersionShaderString
import org.jetbrains.skia.Image
import org.jetbrains.skia.Picture
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.Rect
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder
import org.jetbrains.skia.Shader

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    ComposeViewport {
        var capturedLayer by remember { mutableStateOf(false) }
        if (capturedLayer) CapturedLayerPreview { capturedLayer = false }
        else OpticsPreview { capturedLayer = true }
    }
}

/** Procedural child source only, not a captured Compose backdrop.
 * Real original lens shaders run inside the Compose draw pipeline.
 */
internal class OpticalSpecimen(
    phase: Int, captured: ImageBitmap? = null, surfaceImage: Image? = null,
    private val programs: LensPrograms? = null,
    sourcePicture: Picture? = null,
) {
    var compilationCount = 0
        private set
    private var capturedImage: Image? = null
    private var capturedPicture: Picture? = sourcePicture
    private val effects = mutableListOf<RuntimeEffect>()
    private val builders = mutableListOf<RuntimeShaderBuilder>()
    private val shaders = mutableListOf<Shader>()

    val source: Shader
    val refraction: Shader
    val dispersion: Shader

    init {
        try {
            source = if (sourcePicture != null) {
                require(captured == null && surfaceImage == null)
                // Skia owns any internal tile rasterization. This path records
                // commands, not an explicit bitmap or image-surface snapshot.
                sourcePicture.makeShader(
                    FilterTileMode.CLAMP, FilterTileMode.CLAMP, FilterMode.NEAREST,
                    tileRect = Rect.makeWH(256f, 160f)
                ).also { shaders.add(it) }
            } else if (surfaceImage != null) {
                capturedImage = surfaceImage
                require(captured == null)
                require(surfaceImage.width == 256 && surfaceImage.height == 160)
                surfaceImage.makeShader().also { shaders.add(it) }
            } else if (captured != null) {
                require(captured.width == 256 && captured.height == 160)
                val image = Image.makeFromBitmap(captured.asSkiaBitmap())
                capturedImage = image
                image.makeShader().also { shaders.add(it) }
            } else build("""
                uniform float phase;
                half4 main(float2 p) {
                    float stripe = step(8.0, mod(p.x + p.y + phase, 16.0));
                    return half4(clamp(p.x / 256.0, 0.0, 1.0),
                        clamp(p.y / 160.0, 0.0, 1.0), 0.2 + stripe * 0.6, 1.0);
                }
            """.trimIndent()) { uniform("phase", phase.toFloat()) }
            refraction = lens(RoundedRectRefractionShaderString, false)
            dispersion = lens(RoundedRectRefractionWithDispersionShaderString, true)
        } catch (failure: Throwable) {
            close()
            throw failure
        }
    }

    private fun build(code: String, configure: RuntimeShaderBuilder.() -> Unit): Shader {
        val effect = if (programs != null &&
            (code == RoundedRectRefractionShaderString || code == RoundedRectRefractionWithDispersionShaderString)) {
            val before = programs.compilationCount
            programs.obtain(code).also { compilationCount += programs.compilationCount - before }
        } else {
            RuntimeEffect.makeForShader(code).also {
                effects.add(it)
                compilationCount++
            }
        }
        val builder = RuntimeShaderBuilder(effect).also { builders.add(it) }
        builder.configure()
        return builder.makeShader().also { shaders.add(it) }
    }

    private fun lens(code: String, chromatic: Boolean): Shader = build(code) {
        child("content", source)
        uniform("size", 256f, 160f)
        uniform("offset", 0f, 0f)
        uniform("cornerRadii", 24f, 24f, 24f, 24f)
        uniform("refractionHeight", 24f)
        uniform("refractionAmount", -32f)
        uniform("depthEffect", 0f)
        if (chromatic) uniform("chromaticAberration", 1f)
    }

    // Borrowed only during drawing. The specimen owns and closes the picture.
    internal fun replayPicture(canvas: org.jetbrains.skia.Canvas) {
        capturedPicture?.let { canvas.drawPicture(it) }
    }

    fun close() {
        shaders.asReversed().forEach { it.close() }
        builders.asReversed().forEach { it.close() }
        effects.asReversed().forEach { it.close() }
        capturedImage?.close()
        capturedImage = null
        capturedPicture?.close()
        capturedPicture = null
    }
}

@Composable
private fun OpticsPreview(openCapturedLayer: () -> Unit) {
    val dark = isSystemInDarkTheme()
    val background = if (dark) Color(0xFF19251E) else Color(0xFFF2F4ED)
    val ink = if (dark) Color(0xFFE8EEE5) else Color(0xFF23382B)
    val accent = if (dark) Color(0xFF35533E) else Color(0xFFDCE8D9)
    var phase by remember { mutableIntStateOf(0) }
    val specimen = remember(phase) { OpticalSpecimen(phase) }
    DisposableEffect(specimen) { onDispose { specimen.close() } }
    val panels = listOf("Source" to specimen.source, "Refraction" to specimen.refraction, "Dispersion" to specimen.dispersion)
    Box(Modifier.fillMaxSize().background(background)) {
        Column(Modifier.offset(24.dp, 20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            BasicText("NOUS / OPTICAL LAB", style = TextStyle(color = ink, fontSize = 12.sp))
            BasicText("One source, three optical states", style = TextStyle(color = ink, fontSize = 26.sp))
        }
        panels.forEachIndexed { index, (label, shader) ->
            val left = (24 + index * 280).dp
            BasicText(label, Modifier.offset(left, 90.dp), style = TextStyle(color = ink, fontSize = 14.sp))
            val brush = remember(shader) { ShaderBrush(shader.asComposeShader()) }
            Canvas(Modifier.offset(left, 112.dp).size(256.dp, 160.dp)) {
                drawRoundRect(brush = brush, cornerRadius = CornerRadius(24f, 24f))
            }
        }
        Box(Modifier.offset(24.dp, 300.dp).size(240.dp, 48.dp)
            .clip(RoundedCornerShape(12.dp)).background(accent)
            .clickable { phase = if (phase == 0) 8 else 0 },
            contentAlignment = Alignment.Center) {
            BasicText("Shift source • phase " + phase, style = TextStyle(color = ink, fontSize = 14.sp))
        }
        Box(Modifier.offset(584.dp, 300.dp).size(256.dp, 48.dp)
            .clip(RoundedCornerShape(12.dp)).background(accent)
            .clickable(onClick = openCapturedLayer), contentAlignment = Alignment.Center) {
            BasicText("Captured Compose layer", style = TextStyle(color = ink, fontSize = 14.sp))
        }
        BasicText("Original NOUS shaders · procedural input · experimental desktop fixture",
            Modifier.offset(24.dp, 372.dp), style = TextStyle(color = ink, fontSize = 12.sp))
        BasicText("Not a captured backdrop or GPU performance measurement.",
            Modifier.offset(24.dp, 395.dp), style = TextStyle(color = ink, fontSize = 12.sp))
    }
}
