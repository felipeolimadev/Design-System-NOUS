package com.nous.probe

import com.kyant.backdrop.RoundedRectRefractionShaderString
import com.kyant.backdrop.RoundedRectRefractionWithDispersionShaderString
import com.kyant.backdrop.ScaledDispersionShaderString
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Canvas
import org.jetbrains.skia.Paint
import org.jetbrains.skia.Rect
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder
import org.jetbrains.skia.Shader
import org.jetbrains.skiko.wasm.onWasmReady
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.TimeSource

// Test-module readiness, not per-test registration. The native runtime is
// shared across tests; retain completion even after the first callback fires.
// Cancellation of an individual waiter must not cancel this readiness signal.
private val skikoReadiness by lazy {
    CompletableDeferred<Unit>().also { ready ->
        onWasmReady { ready.complete(Unit) }
    }
}

/** Offline software raster fixture only: no Compose backdrop capture or GPU claim. */
class OpticsProbeTest {
    private val width = 256
    private val height = 160

    private fun render(shader: Shader, width: Int = this.width, height: Int = this.height): IntArray {
        val bitmap = Bitmap()
        check(bitmap.allocN32Pixels(width, height))
        val canvas = Canvas(bitmap)
        val paint = Paint()
        try {
            paint.shader = shader
            canvas.drawRect(Rect.makeWH(width.toFloat(), height.toFloat()), paint)
            return IntArray(width * height) { bitmap.getColor(it % width, it / width) }
        } finally {
            paint.close()
            canvas.close()
            bitmap.close()
        }
    }

    private fun lens(source: String, child: Shader, dispersion: Boolean, scaled: Boolean = false): IntArray {
        val effect = RuntimeEffect.makeForShader(source)
        val builder = RuntimeShaderBuilder(effect)
        try {
            builder.child("content", child)
            builder.uniform("size", width.toFloat(), height.toFloat())
            builder.uniform("offset", 0f, 0f)
            builder.uniform("cornerRadii", 24f, 24f, 24f, 24f)
            builder.uniform("refractionHeight", 24f)
            builder.uniform("refractionAmount", -32f)
            builder.uniform("depthEffect", 0f)
            if (dispersion) builder.uniform("chromaticAberration", 1f)
            if (scaled) builder.uniform("logicalSpreadMultiplier", 1f)
            val shader = builder.makeShader()
            try { return render(shader) } finally { shader.close() }
        } finally {
            builder.close()
            effect.close()
        }
    }

    @Test fun originalShaderSourceRendersWithUnchangedCoreAndRefractedRim() = runTest {
        // Public runtime initialization callback; do not rely on internal Promise.
        skikoReadiness.await()
        val effect = RuntimeEffect.makeForShader("""
            half4 main(float2 p) {
                float stripe = step(8.0, mod(p.x + p.y, 16.0));
                return half4(clamp(p.x / 256.0, 0.0, 1.0),
                    clamp(p.y / 160.0, 0.0, 1.0), 0.2 + stripe * 0.6, 1.0);
            }
        """.trimIndent())
        val builder = RuntimeShaderBuilder(effect)
        val child = builder.makeShader()
        try {
            val baseline = render(child)
            val refracted = lens(RoundedRectRefractionShaderString, child, false)
            val dispersive = lens(RoundedRectRefractionWithDispersionShaderString, child, true)
            val scaled = lens(ScaledDispersionShaderString, child, true, scaled = true)
            var rimChanges = 0
            var chromaticChanges = 0
            for (y in 40 until height - 40) for (x in 40 until width - 40) {
                val i = y * width + x
                assertEquals(baseline[i], refracted[i], "Unrefracted core at $x,$y")
                assertEquals(baseline[i], dispersive[i], "Dispersive core at $x,$y")
            }
            for (y in 8 until height - 8) for (x in 8 until width - 8) {
                val i = y * width + x
                if (baseline[i] != refracted[i]) rimChanges++
                if (refracted[i] != dispersive[i]) chromaticChanges++
                assertEquals(dispersive[i], scaled[i], "Scale=1 dispersion equivalence at $x,$y")
            }
            println("Optics fixture rimChanges=$rimChanges chromaticChanges=$chromaticChanges")
            assertTrue(rimChanges > 500, "Refraction did not change the synthetic source")
            assertTrue(chromaticChanges > 50, "Dispersion did not change refracted colors")
        } finally {
            child.close()
            builder.close()
            effect.close()
        }
    }

    @Test fun reusedPositionBuildersMatchFreshAndPreserveOldFrames() = runTest {
        println("NOUS_BUILDER_TEST waiting for runtime")
        skikoReadiness.await()
        println("NOUS_BUILDER_TEST runtime ready")
        // Evaluate every pixel of the actual 128x80 lens, not the 256x160
        // source extent. The previous readback tested four times that area.
        fun renderLens(shader: Shader) = render(shader, 128, 80)
        val source = OpticalSpecimen(0)
        val programs = LensPrograms()
        val pool = ReusablePositionBuilders(source.source, programs)
        val held = mutableListOf<PositionedFrame>()
        try {
            assertEquals(3, pool.builderCreations)
            val old = pool.frame(16f, 40f).also { held.add(it) }
            val initial = renderLens(old.refraction)
            val initialDispersion = renderLens(old.dispersion)
            println("NOUS_BUILDER_TEST initial frame sampled")
            for (x in listOf(16f,65f,112f,16f)) {
                val fresh = PositionedLens(source.source, x, 40f, programs, true)
                val reused = pool.frame(x, 40f).also { held.add(it) }
                try {
                    assertEquals(0, reused.builderCount)
                    val freshR = renderLens(fresh.refraction)
                    val freshD = renderLens(fresh.dispersion)
                    assertTrue(freshR.contentEquals(renderLens(reused.refraction)), "Refraction differs at x=$x")
                    assertTrue(freshD.contentEquals(renderLens(reused.dispersion)), "Dispersion differs at x=$x")
                    if (x != 16f) {
                        assertTrue(!initial.contentEquals(freshR), "Translation did not change refraction at x=$x")
                        assertTrue(!initialDispersion.contentEquals(freshD), "Translation did not change dispersion at x=$x")
                    }
                    assertTrue(initial.contentEquals(renderLens(old.refraction)), "Previously published refraction changed")
                    assertTrue(initialDispersion.contentEquals(renderLens(old.dispersion)), "Previously published dispersion changed")
                    println("NOUS_BUILDER_TEST full lens verified x=$x")
                } finally { fresh.close() }
            }
        } finally {
            held.asReversed().forEach { it.close() }
            pool.close()
            programs.close()
            source.close()
        }
    }

    @Test fun warmedPositionConstructionAndDisposalBatches() = runTest {
        skikoReadiness.await()
        val source = OpticalSpecimen(0)
        val programs = LensPrograms()
        val pool = ReusablePositionBuilders(source.source, programs)
        // Same measured gesture trajectory as the browser A/B, including return.
        val positions = intArrayOf(20,24,28,32,36,40,44,49,53,57,61,65,70,74,79,84,89,94,98,103,108,112,
            107,102,98,93,88,83,78,74,69,64,59,54,49,45,40,35,30,25,21,16)
        val sweeps = 8
        val pairs = 6
        fun batch(reuse: Boolean, repetitions: Int): Long {
            var created = 0
            var compiled = 0
            val start = TimeSource.Monotonic.markNow()
            repeat(repetitions) {
                for (x in positions) {
                    val frame = if (reuse) pool.frame(x.toFloat(), 40f)
                        else PositionedLens(source.source, x.toFloat(), 40f, programs, true)
                    try {
                        created += frame.builderCount
                        compiled += frame.adapterCompilations + frame.lensCompilations
                    } finally {
                        frame.close()
                    }
                }
            }
            val elapsed = start.elapsedNow().inWholeNanoseconds
            assertEquals(if (reuse) 0 else repetitions * positions.size * 3, created)
            assertEquals(0, compiled)
            assertTrue(elapsed >= 0)
            return elapsed
        }
        try {
            assertEquals(3, pool.builderCreations)
            // Both paths share already-compiled programs. Warm each before timing.
            repeat(2) { batch(false, 1); batch(true, 1) }
            val baseline = mutableListOf<Long>()
            val candidate = mutableListOf<Long>()
            for (pair in 0 until pairs) {
                val a: Long
                val b: Long
                if (pair % 2 == 0) {
                    a = batch(false, sweeps)
                    b = batch(true, sweeps)
                } else {
                    b = batch(true, sweeps)
                    a = batch(false, sweeps)
                }
                baseline.add(a)
                candidate.add(b)
            }
            // Emit one machine-readable record, outside the timed region.
            // No speed threshold: CI scheduler and browser are not a physical benchmark.
            println("NOUS_BATCH_TIMING " +
                "{\"updatesPerBatch\":" + (positions.size * sweeps) +
                ",\"pairs\":" + pairs +
                ",\"baselineNs\":[" + baseline.joinToString(",") + "]" +
                ",\"reuseNs\":[" + candidate.joinToString(",") + "]}")
        } finally {
            pool.close()
            programs.close()
            source.close()
        }
    }
}
