# NOUS — WASM foundation probe

Prova isolada de compilação e execução de contratos Kotlin/Wasm. Não é uma distribuição
da biblioteca nem backend de vidro. Inclui um espécime visual compartilhado.

O source set commonMain inclui por allowlist oito arquivos originais dos módulos Android,
sem cópia, reescrita ou alteração das coordenadas Maven. O build Android permanece intacto.
Testes em Chromium headless: spacing, precedência de cores, interação e aritmética de
resolução óptica. A execução não comprova CompositionLocal em tela, equivalência visual,
rasterização, AGSL, acessibilidade web ou performance.

Toolchain candidata isolada: Kotlin 2.3.21 (igual ao Android), Compose Multiplatform 1.11.1
([release](https://github.com/JetBrains/compose-multiplatform/releases/tag/v1.11.1)),
Gradle 8.14.3 e JDK 21. A combinação precisa passar no CI; não é upgrade da toolchain Android.
Executar com Gradle 8.14.3 e Chromium: `gradle -p spikes/wasm-foundation wasmJsBrowserTest`.

Próxima etapa, somente após aprovação: localizar uma primitiva visual real com closure
multiplataforma, separar dependências de tema e backend sem alterar APIs Android, compilar
o mesmo source em WASM e capturar interação real em navegador. Não desenhar cópias CSS
ou afirmar paridade óptica. Shader AGSL/RenderEffect requer investigação independente.

## Visual probe — GlassTick
O CI inicial 49705096401 executou os quatro contratos em ChromeHeadless158, sem falhas.
A segunda fatia extrai o corpo de desenho de GlassTick em GlassTickVisual, com
ink, accent, vetor e AnimationSpec explícitos; o wrapper Android mantém os mesmos
inputs e assinatura. O fixture WASM usa o mesmo arquivo e ícone Material Rounded Check
da biblioteca multiplataforma 1.7.3, spring base explícita (não simula preferências Android).
Captura Chromium por clique off/on/off nos dois temas com teste de pixels no glyph,
resposta .wasm e ausência de page errors. Não prova equivalência pixel a pixel,
acessibilidade integral ou refração. Não publicar no Pages antes de passar.

## Integração Reference
49707839641 aprovou contratos, distribuição e pixels off/on/off nos dois temas (0/298/0 claro; 0/320/0 escuro). O CI Pages passa a compilar e testar a distribuição do próprio SHA e incorporar os arquivos gerados em previews/tick/ apenas se todos os gates passarem. Carregamento sob demanda; teste adicional sob subpath realista desktop/mobile. O exemplo não é o tema Android completo, nem prova óptica, acessibilidade web ou paridade integral. Publicação pendente até CI.

## Radio visual
Pages 49709366469 e probe 49709366391 aprovados; distribuição Tick publicada sob previews/tick/.
.42 candidata extrai a primitiva de desenho do Radio preservando wrapper Android.
Nove arquivos originais na allowlist. Fixture web usa selectableGroup/selectable
e duas escolhas exclusivas, sem alegar equivalência do pressable Android. Gates
standalone e embedded verificam ambos glyphs, reversão e independência do Tick.
CI e publicação da extensão pendentes.

- .42 Android CI/Maven 49710608616/49710608315, probe 49710608386 e Pages 49710608391 aprovados; Radio e Tick publicados. Review Android adicional 49711590934 pendente.

## Keyboard selection candidate
.42 standalone/Pages and Android selection reviews passed (49710608386,
49710608391, 49711590934). Correct stale .41 copy in Reference. Web-only Tick
wrapper uses toggleable Role.Checkbox; Radio retains selectableGroup/selectable.
Explicit focus outline outside shared glyphs, same layout/drawing code.
Standalone gate reloads fixture, traverses actual Tab focus, checks outline
pixels, Space toggles Tick both ways and selects second Radio independently.
Existing pointer, color, embedded/mobile gates remain. Keyboard screenshots
staged in Pages evidence only. Screen-reader compatibility not established.
CI and publication pending.

## Keyboard focus diagnostic and corrected comparison
Runs 49740033047/49740033037 compiled but failed the light Space assertion;
Pages deploy skipped. Artifact 16971942966 shows actual Tick focused via Tab,
then selected via Space. Original 298 selected accent pixels RGB 65/101/72
become exactly 298 pixels RGB 58/91/65 under Compose focus indication;
row background 242/244/237 becomes 217/219/213. This is a false negative
from using unfocused color on a focused glyph, not evidence of failed Space.
Retain real Tab/Shift+Tab and outline detection, capture focused states,
move focus away via keyboard and evaluate original unfocused accent thresholds.
Check Tick on and restored, Radio exclusivity after focus returns to Tick.
No pointer activation, no tolerance relaxation, no component changes.
Pages uploads diagnostic screenshots even on failure, while deploy still
requires build success. Dark and complete keyboard sequence not yet validated.

## Keyboard approved / shared adjustment track candidate
49741447496 (16971683653) and Pages 49741447336 (16973245912) passed keyboard
Tab/Shift+Tab, Space, exclusivity, focus outlines and embedded pointer checks.
Candidate .43 extracts the actual two track boxes of GlassSlider into
GlassSliderTrack. Android passes its original Capsule, layerBackdrop, tap
modifier and drag.progress provider; optical thumb, gesture and defaults remain.
Web fixture uses shared track, explicit circular shape and palette, fixed LTR,
tap and shared keyboard/accessible target helpers. Not full slider parity.
Standalone pixel gates 50/25/75%, arrow 80/75%, embedded desktop/mobile
track width; prior selection gates retained. No screen-reader, physical or
optical-thumb claim. CI, Maven, Pages and Android regression pending.

## Shared track approved / opaque web thumb
.43 Android CI/Maven 49742939173/49742939180, standalone 49742938922
(artifact 16973876135) and Pages 49742938943 (16973019852) passed.
Real captures show 25/75 and 80% by keyboard in both themes; embedded
desktop/mobile passed. Android selection review 49743958647 dispatched.
Web-only opaque 40x24 thumb with outline and shadow, bounded travel,
shared track unchanged; pointer gesture uses explicit down/move/up and
clamp. No optical thumb or Android drag parity claim. Track pixel gate
excludes only known thumb footprint plus shadow guard, retains original
tolerance and separately checks white thumb position. New real held/moved,
release and both out-of-range endpoints tests. Existing keyboard, tick,
radio and embedded gates remain. CI pending. No new Maven.

## Opaque thumb approved / anchored gesture candidate
.43 Android selection review 49743958647 (16972619207), WASM 49744250733
(16973968241), Pages 49744250644 passed. Opaque thumb and absolute drag
including both endpoints verified, light/dark screenshots inspected.
The web specimen now distinguishes track taps from a grab of the thumb:
relative movement divided by constrained thumb travel preserves initial
contact position, including edge grabs. Zero travel keeps the initial value.
No change to track, thumb geometry, focus, keyboard, semantic range, Android
or Maven. Standalone gate checks no jump at 75%, +5% and reversal, and
retains continuous drag/limits; embedded gate verifies narrower frame
geometry and +10% movement. Mouse pointer on mobile-size viewport is not
a real touchscreen test. New CI pending.

## Switch track candidate
Contact-point refinement passed 49745675110 (16973977902) and Pages
49745674988 (16975020624), no jump and proportional reverse at desktop/mobile.
.44 extracts only the original 64x28dp switch track, retaining the Android
modifier order, Capsule, recorded layer and draw-time progress. Web supplies
the same dimensions, a 40x24 opaque thumb and animation, toggleable Role.Switch,
visible focus, pointer/Space activation. No optical drag or haptics port.
Standalone strict track/white-thumb checks on/off, focus transfer, independence;
embedded pointer check at actual responsive width. Existing gates unchanged.
CI Android/Maven/WASM/Pages pending, .43 remains verified in Reference.

## Shared switch / drag candidate
.44 Android 49747128858, Maven 49747128758, WASM 49747128806 (artifact
16974852498), Pages 49747128834 (16973924931) passed. Additional Android
selection review 49748250921 dispatched. Web-only gesture on the track
reuses advanceToggleFraction and resolveToggleRelease, 20dp travel,
3dp horizontal threshold, direct visual fraction while held and spring
toward the committed state. Parent toggleable remains for label/keyboard.
Vertical/consumed/cancelled gestures must not commit. Gates retain pointer,
keyboard, embedded/mobile checks and add short drag, midpoint, bidirectional
commit, vertical movement, label tap and other control independence.
No Android or Maven changes, optical thumb/haptics not ported. CI pending.

## Switch drag midpoint diagnostic
Android .44 selection review 49748250921 passed (artifact 16976405102).
WASM 49748597762 and Pages 49748597775 failed at the light held-midpoint
pixel gate (artifact 16976330798); previous tap/keyboard and short drag
passed. Screenshot shows the thumb centered, with neutral 229/229/229
instead of resting white under Compose pressed indication. Original gate
expected >=247. New midpoint gate requires a neutral bright center plateau,
strict probe counts at both interior and exterior positions, and contrast
against the two uncovered track regions. Verified offline against actual
failed-CI midpoint and rejects actual off, short-drag and on screenshots.
No change to switch implementation, endpoint gates, gesture sequence or
threshold. Remaining reverse/vertical and dark cases require CI; no claim
of completed gesture validation or new Pages deployment.

## Shared loader candidate
Switch drag 49750107979 (16976212292) and Pages 49750107987 (16975713974)
passed, including midpoint, reversal and vertical cancellation.
.45 extracts only the original Material3 Expressive LoadingIndicator call;
Android wrapper, 78% size, color, optical surface and entry animation unchanged.
Separate lazy feedback route shares the compiled Wasm binary; opaque web
container, explicit start/stop, startup prefers-reduced-motion fallback.
Gates compare actual animated pixels across five samples, exact idle restoration
and static reduced-motion alternative in both themes; embedded desktop/mobile
checks preserve selection gates and iframe disposal. Not frame-rate, screen-reader
or optical parity evidence. CI, paired Maven .45 and Pages pending.

## Expressive API compatibility candidate
Android .45 validation 49751827138 and Maven 49751827474 passed.
WASM 49751827545 and Pages 49751827930 failed at compileKotlinWasmJs:
ExperimentalMaterial3ExpressiveApi internal, LoadingIndicator and defaults
unresolved. No feedback PNGs generated. Inspected published Maven POMs and
source jars: material3-wasm-js 1.11.0-alpha07 exposes the public opt-in,
LoadingIndicator(modifier,color,polygons), and IndeterminateIndicatorPolygons
with seven original shapes. Its POM requires Compose 1.11.0-beta03 and Kotlin
2.3.20, so test it against the existing 1.11.1/2.3.21 toolchain. Newer 1.13.0
requires Compose 1.13.0 and Kotlin 2.4.20, not an isolated change.
Pin only the WASM Material3 dependency to 1.11.0-alpha07; do not upgrade
Android, change shared source or weaken selection/feedback gates. Compatibility
and visual fidelity remain pending until CI passes. Alpha dependency is
experimental; no production promotion or platform parity claim.

## Expressive compatibility approved in standalone browser
Run 49753365740 passed with Material3 1.11.0-alpha07 (contracts 16979075014,
screenshots 16977647032). All previous selection gates passed. Animated ROI
adjacent-frame changes light [100,166,182,220], dark [85,188,180,214];
reduced-motion changes [0,0,0,0] in both themes. Stop restores idle exactly
and stays stable at the sampled interval. Real screenshots inspected.
Preference is read on entry only; no live preference change or physical GPU,
screen-reader or Android optical parity claim. Pages 49753365912 failed
before compilation: Maven Central returned HTTP 429 resolving the Material3
POM. Deploy skipped. Update verified .45 coordinates and evidence; allow the
normal Pages trigger to retry without changing repositories, dependencies or
gates. No second simultaneous retry. Embedded and deploy pending.

## Pages published / live motion preference candidate
Runs 49754953109 (WASM), 49754953181 (Pages, artifact 16979420943),
49754950051 (Android catalog regression, artifact 16978592472) passed.
Pages recovered from the earlier HTTP 429 with unchanged dependency.
Web feedback now subscribes once to matchMedia change while mounted, reads
initial preference and releases listener in DisposableEffect.onDispose.
Running state stays independent: switch animated/static/animated without a
reload or new start action; preference changes while idle must not start
loading. New standalone gates sample five frames per state, preserve all
previous initial preference, stop, exact ROI restoration and embed checks.
No polling; actual listener disposal, background frame cost, screen readers
and physical GPU remain unproven. CI pending. Android/Maven .45 unchanged.

## Live preference approved / toast layout candidate
WASM 49756582519 (16979482636) and Pages 49756582437 (16978509694)
passed live reduced-motion transitions and idle invariance in both themes.
.46 candidate extracts the original toast Row layout (padding, weighted
message, spacing, optional action) with caller-owned surface and text/action
slots. Android keeps existing modifier order, adaptive ink, optics, motion,
typography and pill. Web feedback specimen adds opaque toast, optional Undo,
polite live-region semantics, reduced-motion entry and six-second expiry
with replacement cancellation. Duration/state are fixture-only decisions.
Tests exercise real action and dismissal, plain variant, replacement/expiry
and unchanged action status, integrated desktop/mobile. No claim of
screen-reader or optical parity. CI and previews pending.

## Toast .46 approved / focus lifetime candidate
Android 49758322422, Maven 49758322469, WASM 49758322494 (16979994591),
Pages 49758322476 (16979919390) passed. Real screenshots of optional action,
Undo, replacement and expiration inspected in both themes. Web-only lifetime
now pauses while Undo owns focus and starts a full six-second interval on blur;
focus returns to Show undo before removing a focused action. This is an
explicit specimen policy, not a change to Android Toast or a claim of WCAG
conformance. Standalone gate uses real Tab/Space, waits beyond original timeout,
checks action/count, reopens by restored focus, then tests expiry after blur.
Existing pointer, replacement, reduced motion and embedded gates retained.
New CI pending.

## Navigation candidate
Toast keyboard 49759994137 and Pages 49759994243 passed. .47 shares optical tab cell children and label reveal, not optical container, gesture or motion. Independent navigation route and lazy iframe, opaque capsule, three selections, pointer/keyboard and embedded gates. Reduced-motion preference observed; dynamic motion test and physical/accessibility parity pending. CI pending.

## Directional tab navigation candidate
.47 WASM 49762072799 (16982266389), Pages 49762072933 (16982447379)
and Android default optical selection 49763615290 (16981429986) passed.
Read/Notes/Index/Read semantic uniqueness and exclusivity preserved.
Web specimen adds directional automatic selection and focus transfer from
the focused cell, wrapping at edges; Home/End select first/last. Direction
respects Compose layout direction; physical RTL not verified. Keeps Tab and
Space and existing pointer/embedded gates. Tests compare destination label
to settled screenshots and check focus outlines after actual key events,
rapid retargeting, and live reduced-motion snap and stable ROI. These are
settled-state checks, not frame-by-frame continuity or GPU/FPS claims.
No Android/Maven change. New CI pending.

## Directional navigation approved / capsule drag candidate
WASM 49765542694 (16984280580) and Pages 49765542920 (16984186230)
passed; real keyboard selection and focus, wrap, Home/End, rapid retargeting
and reduced-motion settled-state evidence inspected in both themes.
Focus tint previously leaked into the rectangular cell corners. Clip cell
to capsule shape, retaining indication and focus outline. Candidate web-only
gesture observes down in Initial pass, lets ordinary clicks reach children,
starts horizontal drag only from the displayed capsule, preserves the
contact offset, tracks logical direction and clamps position. Commits nearest
destination on release, clears transient state on cancellation; 6dp threshold
chosen for specimen. Test corner pixels against unfocused state, actual
capsule centroid before/during/after gesture, unchanged label until release,
reverse and vertical-only movement. Existing keyboard and embedded gates
preserved. CI pending; not frame continuity, physical RTL/touch, GPU or
Android drag parity evidence.

## Pressed-capsule diagnostic
WASM 49767814278 (16985635181) and Pages 49767814178 failed at drag-grab,
before movement; rounded corner equality passed in light. Actual capsule
fill changes from (185,210,184) to (166,189,165) focused and
(129,147,128) focused+pressed. Recognize discrete fill variants with factors
1/.9/.78/.702 and the existing channel tolerance of 3, no broad brightness
threshold. Replayed against five real light captures: centroids 78.0/78.5/
78.5/179.73/280.99 for initial/focus/grab/second/third; sample counts
492/462/462/457/452. Dark pressed palette is a prediction, not evidence.
Preserve all geometry, label, focus, drag and cancellation assertions.
No component or lifecycle change in this correction. Repeat CI required.

## Drag approved / unified drag feedback candidate
WASM 49770578418 (16983734848) passed the full navigation gesture in both
themes. Pages 49770578897 build passed, including integrated search-filter
context preservation/detachment and no remount in all three viewports;
deployment pending at review. Screenshots show a stationary focus outline
overlapping the moving capsule. Web-only refinement: retain actual focus
until release, explicit press interaction source and 12% black rounded
wash, no default indication; stationary outline suppressed during drag,
single moving accent outline, restored focus on committed tab. Tests retain
geometry and state gates, use two exact fill variants, additionally require
no stationary ring and a visible moving outline, focus after release/reverse.
CI pending. No frame continuity, optical/physical parity or CPU savings claim.


## Action candidate
Unified capsule feedback approved in 49772639750 and 49772639877.
.48 extracts original TextAction label and ink precedence, no Android container
or callback changes. Web-only opaque action specimen uses shared label, primary,
secondary and disabled buttons, 48dp target/42dp visual, explicit focus and
press feedback, counters and real pointer/Space tests, disabled focus skip,
embedded and filter lifecycle checks. No optical or screen-reader parity.
CI pending.
