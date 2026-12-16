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
