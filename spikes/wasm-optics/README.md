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

## Compose 1.11.1 shader adapter
Run 49714335325 failed at compileKotlinWasmJs: ShaderBrush expects a Compose
Shader, not org.jetbrains.skia.Shader. Compose Multiplatform 1.11.1 documents
the new non-Android wrapper and asComposeShader() conversion:
https://kotlinlang.org/docs/multiplatform/whats-new-compose-111.html
Apply that conversion at the drawing boundary; retain the native Shader for
RuntimeShaderBuilder.child(), resource cleanup, shader source and pixel gates.
The earlier raster contract remains valid; new executable and capture are pending.

## Compose procedural proof approved
Run 49715518646, artifact 16960039966: both themes/phase 0 and 8, 9,658
refraction changes, 3,040 dispersion changes, all 14,080 core pixels updated
in all three panels, identical restoration in ROI. No claim of GPU acceleration.

The second screen records actual Compose drawing and text into GraphicsLayer
and explicitly snapshots it via toImageBitmap. The snapshot becomes a Skia
Image child of the unchanged lens shaders; not a procedural reconstruction.
The browser test checks captured core/rim/dispersion, stale snapshot after
source changes, recapture and restoration, then return to the procedural
fixture. Fixed DPR 1. This may allocate/read back pixels; no production
live renderer or zero-copy claim. CI pending. API references:
https://developer.android.com/develop/ui/compose/graphics/draw/modifiers#composable-to-bitmap
and https://jetbrains.github.io/skiko/skiko/org.jetbrains.skia/-image/index.html.

## Capture comparison boundary
Run 49716915652 compiled the executable and rendered captured text/shapes,
but failed exact core equality between the live Compose source and lens output.
Artifact 16962911980: light-layer-captured0.png, 1,147/14,080 core pixels
differ in each optical panel vs live, mean absolute RGB error 0.2887/channel,
594 pixels >3 in at least one channel, maximum 32. This is consistent with
rasterization/antialias differences, not proof of their precise cause.
A fourth panel draws the captured image unmodified through the same ShaderBrush
path, allowing exact optical core equality against that actual input.
Live-to-snapshot fidelity is independently gated (MAE <1, fraction >3 <8%,
fixture thresholds chosen conservatively, not a general perceptual metric).
All stale/recapture/restoration gates include the reference panel. Procedural
gates unchanged. New browser execution pending; not a production renderer.

## Captured image contract approved
49718076007, artifact 16961244309: exact optical core equality against
the captured input in both themes, stale snapshot stable, recapture and
restoration passed. Live-to-capture MAE .2887/.2142, above-3 counts 594/307
of 14,080 in phases 0/1. Rim changes 3910/3959; dispersion 2268/2273.
These are fixture metrics, not a general perceptual or performance guarantee.

## Direct raster surface candidate
A/B path replays the same GraphicsLayer recording into a reusable Skia
Surface.makeRasterN32Premul through CanvasDrawScope and asComposeCanvas, then
takes makeImageSnapshot directly. No explicit toImageBitmap in this path.
It remains a CPU raster surface and snapshot may allocate/copy; not zero-copy,
GPU-backed or continuous. The explicit bitmap method remains available.
Browser gates compare both methods on same source/phase, require optical
core equality, stale snapshot stability and restored ROI, and apply existing
fixture fidelity limits independently. APIs:
https://jetbrains.github.io/skiko/skiko/org.jetbrains.skia/-surface/-companion/index.html
https://developer.android.com/reference/kotlin/androidx/compose/ui/graphics/drawscope/CanvasDrawScope
CI pending. Fixed DPR1 only; no performance conclusions.

## Direct raster A/B approved; program reuse candidate
49719307654 (artifact 16964035536): both themes/phase 0 and 1 pass optical
core equality, stale/recapture/restoration, method gates. Surface-to-live MAE
.3599/.2976 (bitmap .2887/.2142). Between methods core MAE .07552/.08608,
maximum channel difference 3/2, no pixels above 3 in that ROI. Rim/dispersion
counts match. This is not a performance comparison and does not establish GPU.

Separate opt-in experiment: retain at most two immutable RuntimeEffect programs
in a screen-local owner, keyed by original complete source. Create fresh
RuntimeShaderBuilder and child shader per specimen, close each specimen as before;
release cache on screen exit. Baseline defaults unchanged. Browser compares three
uncached surface captures to three cached captures in phase 0/1/0, exact ROI
equality and actual successful compile-call logs (expected 6 vs 2), both themes.
Counts are calls to RuntimeEffect.makeForShader, not driver compile time or FPS.
No GPU-backed or continuous renderer claim. CI pending.


## Program reuse approved; revision scheduling candidate
Run 49720515700 artifact 16963461881: both themes, uncached Surface captures
2+2+2 successful makeForShader calls vs cached 2+0+0, exact ROI equality for
phase 0/1/restored. Not native compile cost or frame timing.
An opt-in automatic snapshot experiment uses an explicit monotonic content
revision, waits for the matching GraphicsLayer recording, and captures once
on enable and per revision. No periodic refresh, manual mode remains default.
Fixed fixture only: source revisions are caller supplied, not generic
draw invalidation. Browser gates compare against the prior cached images and
require no additional capture during two idle waits or after disabling.
Still software raster, snapshot and new builders per capture; not continuous
frame-rate or production readiness. CI pending.

## Revision scheduling approved / positioned lens candidate
Run 49721703543, artifact 16964946232: both themes, three automatic captures,
zero extra in the two idle checks and after disabling, exact ROI versus
manual surface cache. Explicit revision only, not generic invalidation.

A new optional fixture draws a 128x80 lens over the same 256x160 snapshot at
x=16 or x=112, y=40. A small coordinate adapter samples the borrowed source
at p+origin; original lens programs and uniforms' local coordinate contract
are preserved. No recapture when moving the lens. Tests require exact core
alignment and unchanged outside region, visible refraction/dispersion, same
reference image, and exact restoration. Fixed DPR1, translation only; no GPU,
arbitrary transforms, cross-layer backdrop, animation or production claim.
New visual gate pending.

## Positioned lens approved / coordinate adapter reuse candidate
Run 49723055962 (artifact 16965152557), both themes: x16→112→16, zero
additional captures, exact unchanged source, core, outside and restoration.
Refraction changes 556/608 pixels; dispersion 315/313. Fixed DPR1.

The original coordinate adapter was compiled per position. Candidate A/B
reuses only its immutable RuntimeEffect, scoped to LensPrograms' lifetime
with separate compilation accounting. It retains independent builders,
child shader, origin uniforms, and disposal of local resources. Default
remains compile per specimen. Browser gate repeats identical positions and
requires exact full panel pixels, zero source captures, and successful
makeForShader calls 3→1. No GPU/frame-time/animation claim; CI pending.

## Adapter cache approved / real horizontal drag candidate
Run 49724259122 (artifact 16965432372): in each theme, adapter makeForShader
calls 3→1, exact full panels for three positions, zero additional source captures.

The optional cache-enabled positioned lens now accepts horizontal Compose drag
gestures on either optical output. A bounded fractional accumulator preserves
small deltas; only the rendered origin rounds to an integer pixel (DPR 1).
The original button and uncached A/B are preserved. Browser test sends actual
pointer down/move/up in both directions, requires at least three distinct
interior positions each way, monotonic movement, exact endpoints and restoration,
verified intermediate geometry, no new capture or compilation and no rebuild
in a 2.5s idle interval. Counts successful builder creations as remaining work,
not elapsed time or GPU cost. Still creates builders/shaders for each sampled
position; no frame-rate, arbitrary transform or production performance claim.
CI and visual evidence pending.

## Real drag approved / scoped builder reuse candidate
Run 49725577508 (artifact 16964509861), both themes: 22 forward and 20
reverse position updates, zero extra captures or program compilation,
126 builders created per gesture pair. Exact endpoints/restoration, middle
x=65, no rebuild in the measured idle interval. Not FPS.

Optional builder pool retains three mutable builders per active snapshot,
with fixed lens uniforms and per-position adapter origin/child updates.
Each update still creates three shaders. No sharing across source/screen
or concurrent owners. Raster test compares fresh and pooled output at
16/65/112/16 and rerenders held old frames after mutation to ensure shader
immutability. Browser repeats real pointer gestures with the same source
and warmed programs; requires three initial builders, zero during gesture,
exact endpoints and matching middle if same coordinate, no recaptures,
no program compilation, and idle stability. This is a candidate, not
production or GPU optimization. CI pending.

## Shared test runtime readiness
Run 49727025026 (artifact 16965997586) compiled and passed the original shader
contract, but the second async test timed out at 2000 ms. No pixel assertion
failure was reported and the visual stage did not run. The per-test
onWasmReady registration is a plausible cause, not proven by that timeout.
Both tests now await a single lazily registered CompletableDeferred at module
scope; completion persists for later tests, and cancellation of a waiter
does not cancel the readiness signal. No timeout increase, builder changes,
or weakened raster/visual assertions. Rerun required.

## Second timeout: bound the actual raster workload
Run 49728097820 (artifact 16966951746) repeated the same second-test 2000 ms
timeout despite shared readiness. The first contract still passed; cause not
established. The builder contract was reading a 256x160 source-sized raster
for every output although the positioned lens is 128x80. It now compares all
10,240 actual lens pixels per render (75% fewer reads per render), preserves
all positions and prior-frame equality, and additionally checks that changing
origin really changes the raster. Logs before/after readiness, initial raster
and each position identify the stage of failure. A dedicated Karma/Mocha
configuration explicitly bounds these expensive native tests at 15 seconds
instead of the generic 2-second budget. This is a test-harness change, not a
runtime performance claim. Keep the original full-size shader test and all
browser visual gates unchanged. Rerun required.

## Raster safety approved; browser activation blocked
Run 49729323088: XML artifact 16966773678 confirms both contracts passed,
including every lens pixel at x=16/65/112/16 and preserved old shaders.
The browser reached the builder-mode switch but failed its exact pool event
gate (empty event list). Actual light-layer-builder-cache0.png in artifact
16966524103 still shows Builders: recreate after click. The click followed
a viewport resize; timing is a hypothesis, not a proven cause. Move the
three controls into a single row within the existing 900x880 viewport and
remove this resize. Keep pool event, pixel, gesture and idle gates intact.
No claims of reuse in Compose or performance improvement until replay passes.

## Builder reuse interaction approved / construction telemetry
Run 49730581151 (artifact 16967947368): both themes, identical 22 forward and 20
reverse positions, 126 new builders in the baseline gesture vs zero in the
candidate gesture, with three pool builders at initialization. Initial,
intermediate x65, endpoints and restored panels equal. No extra capture,
compilation or idle rebuild. Raster safety contract remains approved.

Add synchronous positioned-frame construction timings using Kotlin monotonic
clock, before console logging. Reports raw nanosecond samples, nearest-rank
P50/P90/P95/P99, total, maximum and zero samples (clock quantization), and
whether actual position sequences match. Excludes pool initialization,
disposal, composition scheduling, input, raster/draw, GPU and frame presentation.
One fixed-order A/B gesture per theme, not a statistically robust benchmark;
no speed threshold or FPS claim. Existing visual/work gates remain. CI pending.

## Construction telemetry approved / paired batch timing
Run 49731918252 (artifact 16968706738) passed all visual gates. Same 42 positions
per method and theme. Synchronous construction total light 2.5 vs 1.7 ms, dark
2.7 vs 1.2 ms. Zero samples 18/26 and 15/30, respectively; nonzero samples
quantized at 0.1 ms, fixed order, one repetition each. Not robust FPS evidence.

New observational browser test uses the actual recorded 42-position sequence,
8 sweeps per batch (336 updates), six paired batches alternating AB/BA, two
warmup sweeps per method, shared compiled programs and an already initialized
pool. Measures synchronous construction, accounting and disposal (no draw,
GPU, raster, input or presentation). Checks exact builder counts, no program
compilations, retains previous raster/visual gates. No speed threshold. Exports
raw pair totals and paired median differences from test XML to JSON artifact.
No real-device claim; CI pending.

## Paired benchmark approved / graphics backend observation
Run 49733172920 (contracts artifact 16968894579; visual 16969670573) passed.
Six paired 336-update batches, 4032 measured updates. Baseline ms
30.5/11.7/10.2/9.1/8.5/8.5; reuse 3.4/3.2/2.4/2.4/2.2/2.3.
Median 9.65 vs 2.40 ms (-75.13%), paired median difference 7.25 ms.
No zero batches. First batch unusually high; reuse faster in all six.
Synchronous construction/counting/disposal only, warmed pool, no GPU/FPS claim.

New separate browser diagnostic observes actual successful getContext calls
in the page realm (HTMLCanvasElement/OffscreenCanvas), without requesting new
contexts, and records dimensions, context type and available renderer metadata
after rendering. CDP SystemInfo GPU metadata is browser-wide, not evidence of a
particular surface. Default and --disable-gpu control run the actual procedural
and captured fixtures with unchanged pixel gates; only default must render,
control failure is recorded. Worker contexts may escape instrumentation;
absence of observations does not prove a software path. No physical GPU,
readback-free path or timing claim. Separate JSON/screenshots artifact pending.

## Backend observed / picture-source experiment
Run 49734503098 (backend artifact 16969957416): actual attached HTML canvas
WebGL2, ANGLE Vulkan SwiftShader, both default and --disable-gpu, both visual
gates passed. Not hardware GPU A/B. CDP agrees on software renderer.
Published Compose 1.11.1 WASM POM requires Skiko 0.144.6; inspected exact
Maven source jars for ui-graphics-wasm-js and skiko-wasm-js. Canvas.surface
is absent in this version (added upstream by 7eef65916a, #1313); do not
create a new DirectContext on a context already owned by Compose, or assume
master APIs are available. Surface.makeSurface/recordingContext exist but
cannot acquire the existing surface through this public Canvas API.
Opt-in third source path uses available PictureRecorder.beginRecording,
finishRecordingAsPicture and Picture.makeShader(CLAMP, CLAMP, NEAREST)
with a fixed 256x160 tile. Replays the real recorded GraphicsLayer,
transfers Picture ownership to OpticalSpecimen, closes recorder after finish
and picture after dependent shaders. No explicit toImageBitmap or
makeImageSnapshot in this path; Skia may rasterize/cache picture tiles
internally. No GPU/zero-copy/readback-free claim. Preserves prior methods
and all gates; new capture, stale, changed, restored, core and method
fidelity checks in both themes, exactly three cached picture captures.
CI pending.

## Picture-source regression / diagnostic isolation
Run 49736098792 compiled but failed the strict picture fidelity gate
(artifact 16970940982, light-layer-picture0.png): all 14,080 core pixels
differ by more than three RGB levels, MAE 70.304498. Live source visible;
captured source and both optical outputs blank. Earlier baseline and
builder gesture gates reached successfully in light, not a complete
two-theme run. Do not promote Picture. The failure precedes lens math.
Add an independent diagnostic row: direct replay of the same captured
Picture, direct replay of a simple two-color native Picture, and a shader
from that same simple Picture. Log approximateOpCount and compare pixels,
save diagnostic JSON before the original gate. Distinguishes recording /
replay from picture-shader sampling; no relaxed fidelity gate, fallback
or GPU claim. A blank Picture is not yet proof of a Skia defect.

## Picture-source rejection and quarantine
Run 49737331644 (artifact 16970569424): approximate recording ops=1,
live vs direct replay core exactly equal (0 changed / MAE 0), direct replay
vs picture shader 14080/14080 changed / MAE 70.304498, independent native
two-color control replay vs shader 14080/14080 changed / MAE 146.30303.
Both shader panels sampled the page background, while direct replays
rendered. This isolates failure to Picture-as-shader in the tested
Skiko/Chromium environment, not the original NOUS lens formulas.
Exact underlying native cause unverified. Reject this path.

Normal method selector toggles only validated bitmap/raster paths.
A separate explicitly marked diagnostic button can select Picture;
automatic scheduling and positioned gestures are disabled for Picture.
Regular regression runs no longer execute rejected candidate; report
pictureShader.status=not-run with reason (never passed). Manual
workflow_dispatch picture_probe=true repeats the original strict gates and
captures, failing if incompatible. Normal two-theme tests and backend
diagnostic remain required; no tolerance change. Future work can revisit
this candidate only with evidence of compatible runtime/API. CI pending.
