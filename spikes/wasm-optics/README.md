# NOUS — isolated WASM optics probe

Independent candidate, not connected to Pages or the Android renderer. Uses Skiko's
RuntimeEffect and RuntimeShaderBuilder to compile the original refraction and
dispersion shader sources as SkSL, with a procedural child shader. Generation strips
only JVM IDE annotations; shader literals are checked and source SHA256 is recorded.
The Skia raster bitmap is a test-only readback fixture, not a production implementation.
The test checks interior invariance, meaningful rim changes, dispersion and the
scale=1 equivalence of the scaled-dispersion variant. It does not establish real
backdrop capture, GPU acceleration, frame performance, pixel parity with Android,
blur chains, resolution scaling, browser accessibility or a visual component.
No shaders are rewritten, no platform fallback is silently substituted.

Toolchain matches the successful foundation spike. CI compatibility and output
remain to be verified. API reference: https://jetbrains.github.io/skiko/skiko/org.jetbrains.skia/-runtime-shader-builder/index.html
and https://skia.org/docs/user/sksl/.

## Initial compiler result
Run 49711869252 failed at Kotlin compilation because awaitSkiko is internal in the
resolved dependency; no shader executed. Use the documented onWasmReady callback
(https://jetbrains.github.io/skiko/skiko/org.jetbrains.skiko.wasm/index.html)
and suspend until runtime initialization. Retain all shader literals, pixel assertions
and cleanup. This API correction remains subject to the actual resolved version's CI.

## Raster contract approved
Run 49713076211 (artifact 16959808342): 1/1 wasmJs/browser test, no failures,
9,685 changed pixels for refraction and 3,040 for dispersion in the interior
measurement ROI. Core invariant and scaled dispersion at 1x equal. Not Android parity.

A separate executable ComposeViewport fixture now draws the same source and two
original shaders through ShaderBrush. It changes the procedural input phase 0→8→0.
The browser test compares equal-sized ROIs, checks core/rim/dispersion and restored
pixels, and captures both system themes. Native Skia resources are scoped to each
phase and disposed. Fixed desktop 900×440 at DPR 1; no actual captured backdrop,
GPU claims, blur or Pages publication. Compilation and visual evidence pending.
