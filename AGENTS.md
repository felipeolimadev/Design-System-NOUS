# Agent contract

## R131 · Reaproveitamento e integração · 14/12/2026

Aplicar [fila I](docs/NOUS-INTEGRATION-ROADMAP.md) e [contratos do Sol](docs/NOUS-ASTRA-TO-SOL-HANDOFF.md) para o trabalho de integração. A fila V preserva provas e condições de passagem. A arquitetura e a procedência R131 prevalecem sobre alternativas técnicas anteriores. Manter o Haze 2.2.0, o programa opaco canônico e os aceites do proprietário. Não incorporar fontes ou dependências externas novas. A R131 é documentação. A implementação pertence às rodadas do Sol.

## Direção e execução · R61 · 12/12/2026

- Ler [guia do Sol](NOUS-Guia-GPT-Sol.md) seções 00–03 e 08. Aplicar [acabamento](docs/NOUS-ACABAMENTO.md) a toda peça e interação, [Sample](docs/SPATIAL-SAMPLE.md) ao aplicativo, [NOUS-M3](docs/NOUS-M3.md) aos 37 destinos e Reference. A fila V00–V08 no [TODO](docs/ORGANIC-SPATIAL-TODO.md) permanece como histórico e condições de passagem para a fila I. Conferir o último registro de [continuidade](docs/ORGANIC-SPATIAL-HANDOFF.md).
- O proprietário delegou decisões de design reversíveis na experiência. Durante a execução autônoma, preparar comparações e registrar pendências de aceite sem interromper outras tarefas ou perguntar. A regra vale também para trechos históricos sobre escolhas. Preservar aceite explícito de baselines, mudanças protegidas e publicação estável. Não confundir liberdade de explorar com aprovação de resultado.
- Exclusivamente em experiment/organic-spatial, um commit por rodada coerente. “Continue” executa seção 02. Nada de restaurar interfaces antigas no Sample de distribuição. As provas históricas permanecem isoladas. Sem sobrepor alterações concorrentes.

- Treat this repository as the single source of truth for visual identity, not as a host for app business logic.
- Read docs/DESIGN.md and docs/COMPONENTS.md before changing UI. Read docs/VALIDATION.md before publishing.
- Consumers use public tokens and components; no Haze types in public signatures. Do not duplicate tokens or use arbitrary colors in consumers.
- Preserve the paper/olive/clay palette and editorial display typography. Changes require owner approval and before/after preview on light and dark themes.
- Prefer Material 3 primitives for semantics, touch and focus. Keep interaction targets >=48 dp, labels localized by callers, test RTL and enlarged text.
- Provide opaque fallback for reduced transparency, unsupported devices, missing host, and previews. Do not sample a floating control into its own source. Use separate-window solid menus/dialogs.
- Add a catalog example and state coverage for every new component. Check on an actual Android device for optical effects.
- Do not claim build, test, or visual approval without evidence. Do not publish or tag a stable version without owner approval.
- Do not edit consumer repositories without a separate authorized migration task. Keep app logic separate, update changelog and migration docs, preserve API compatibility.

## Required component contribution workflow

- Before implementing any missing or changed shared component, follow [docs/COMPONENT-CONTRIBUTION.md](docs/COMPONENT-CONTRIBUTION.md). Check existing public APIs before creating a new component; keep product-specific composites in consumers.
- Produce preview evidence for owner visual approval before finalizing or releasing visual changes. Prepare draft code, catalog fixtures and tests while approval is pending; do not claim approval or publish prematurely.
- For consumer repositories, use [docs/CONSUMER-AGENTS.md](docs/CONSUMER-AGENTS.md) as the root AGENTS.md template, merging existing product rules.

## Continuous publishing

Every push to main triggers validation and a uniquely versioned development Maven publication. Stable tags still require owner approval. Keep unapproved visual changes off main. Consumers must use the remote package and synchronize before APK builds.

## Organic Spatial experimental execution and sample delivery

- Owner decision (2026-12-10): historical sequencing superseded by the R61 queue in [the master TODO](docs/ORGANIC-SPATIAL-TODO.md) for the experimental library. Preserve validated experiments and Design System First. No automatic migration/merge or stable release.
- For each successful Android validation on experiment/organic-spatial, publish the original signed Spatial Sample APK to GitHub Releases as a uniquely tagged experimental prerelease after the artifact upload, with checksum, signature report and SHA/build provenance. This explicit experimental delivery rule does not grant visual approval, change main, authorize library publication, or supersede stable-release gates.
- Retain the existing private-release safety boundary. If repository visibility is public, require an explicit owner opt-in via repository Actions variable NOUS_SPATIAL_ALLOW_PUBLIC_RELEASES=true; otherwise preserve the APK artifact and report publication blocked. Do not change visibility or this variable on the owner's behalf without explicit approval for public APKs. Never publish production keys/data or mark sample latest.
- Review actual emulator screenshots, store them as CI artifacts linked to the run/SHA, and summarize findings in chat. Owner decision (2026-12-11, supersedes earlier no-inline preference): every changed component must be accompanied by actual screenshots displayed in chat, light/dark and affected states where applicable. For Figma edits show the changed master; for Android edits show actual build/device or emulator captures. Label platform, theme, state and SHA; retain artifact links. Never substitute a schematic or an older build for the changed component. If capture is pending or unavailable, explicitly report that, track the evidence as pending and display the actual screenshot in a later interaction once available. Never substitute conceptual images for real screenshot evidence. No unattended scheduled tasks; work during chat interactions.

## Branch governance

- Never create a new branch, locally or remotely, without the owner's explicit authorization for that branch. Work on an existing authorized branch. If a new branch is necessary, explain the reason and obtain approval first. This rule applies to all NOUS repositories, agents, subagents and automated workflows.
- Design-System-NOUS is the canonical design and shared-component source; NOUS-Components is historical and must not become a competing dependency or design source.

## Changelog obrigatório / Mandatory changelog
Before completing any task, including subagent work, append a Portuguese, user-facing, factual entry to root CHANGELOG.md, after <!-- NOUS-CHANGELOG-ENTRIES -->. Format: `- [unique-id] [exact-branch] **Correções:** Description`. Categories: Novidades, Melhorias, Correções, Design, Desempenho, Problemas conhecidos. Keep entries append-only; never invent changes or test outcomes, disclose secrets or personal data, or silently rewrite published notes. Add a separate `Changelog: unique-id` commit-message trailer for each entry actually covered by that commit. The CI generator compares published and built SHAs, groups new entries by category, and lists unlinked commits as fallback. No AI API in CI. Never create a branch without explicit owner authorization.


## Owner decision — Design System First (2026-12-11)

- Concluir a biblioteca independente antes de redesenhar quaisquer apps. A regra vigente está em [docs/DESIGN-SYSTEM-FIRST.md](docs/DESIGN-SYSTEM-FIRST.md) e prevalece sobre recomendações históricas de evolução de telas de produto.
- P0–P7: fundamentos, materiais, movimento, componentes, padrões genéricos, Figma library e catálogo neutro. Demos Hub/Orbit/Folio/Lens existentes são fixtures de regressão congeladas; preservar código e evidência, corrigir apenas incompatibilidades/regressões necessárias à biblioteca. Não refinar telas, fluxo ou layout desses produtos nesta etapa.
- P8-01 exige prontidão e aceite explícito da biblioteca sem depender de redesign de consumidores. Retomar design específico somente após esse gate e autorização separada do proprietário. Nenhuma autorização de migração, merge, mudança de paleta ou publicação estável é implícita.
- Antes de finalizar uma rodada, concluir a fatia, revisar diff, registrar testes reais e changelog; publicar o commit seguro como última ação, sem aguardar nova build. Não cancelar revisão necessária apenas para publicar outra alteração.

## Owner review — P0 direction (referência histórica para migração futura)
- 2026-12-10: owner selected Hub editorial functional, Orbit spatial contextual Link Sheet, Folio editorial immersive, Lens tactile instrumental, combining three dimensions by task. Owner explicitly wants less resemblance to Material You/Material Design. Prefer content planes, role-based geometry, typographic selection, intentional optical layers and instrument controls. Preserve native accessibility/focus/interaction primitives; do not mistake replacement of M3 internals for visual originality.
- In chat, whenever an owner decision is needed, offer selectable choices with a recommended default and short rationale; record the explicit selection, never infer approval. For changed components, show actual screenshots in chat as required by the latest owner decision; include evidence links.

## Owner command — Continue (2026-12-11)

A standalone user message "Continue" means: act as an autonomous, persistent software engineering agent and execute the next authorized iteration toward the established project objectives, roadmap, backlog, architecture and instructions. Persistence is maintained through project records and subsequent invocations, not by claiming unattended execution.

At the start of each iteration:
1. Review the previous iteration, its actual implementation, build/test logs, warnings, errors and evidence.
2. Verify correctness, completeness and consistency with requirements. Investigate root causes, correct issues and validate before marking them complete.
3. If the previous task is validated, mark it completed and execute the highest-priority independent actionable task.

Execution rules:
- Do not repeat completed or validated work, stop merely to report or plan, or ask whether to continue. Use available tools to implement and verify.
- Make reasonable reversible decisions within scope; preserve existing architecture, design system, documentation, branch governance, release gates and owner approval requirements.
- Never fabricate implementation, test/build results or tool outputs. Require sufficient evidence before completion. Detect unproductive loops; change strategy or defer when repeated attempts fail.
- Review correctness, compatibility, maintainability, performance, security and requirements as applicable. Run relevant tests/builds. While external operations are pending, advance independent work rather than repeatedly polling.
- Track tasks persistently in canonical backlog/handoff records with states COMPLETED (implemented and validated), IN_PROGRESS, PENDING (actionable), BLOCKED (unresolved dependency), WAITING_FOR_OWNER (human intervention) and WAITING_FOR_EXTERNAL_RESULT (pending build/test/external operation).
- For a blocked task, record the precise dependency, required owner action if any, evidence and partial progress; temporarily defer it and immediately advance the next independent authorized task. Revisit once dependencies become available. Avoid repeating requests. Never bypass permissions or simulate physical device results.
- At the end of each iteration, report briefly what was reviewed, accomplished, blocked and next. Preserve a verifiable handoff. Continue as long as authorized actionable work remains within the available interaction and tool limits.
- Termination: emit the exact standalone marker TASK_COMPLETE only after all required tasks are sufficiently validated. Emit the exact standalone marker OWNER_APPROVAL_REQUIRED only when no actionable task remains and meaningful progress genuinely requires owner intervention, after listing every outstanding blocker and required owner action. Neither marker applies to ordinary progress, pending external results, or quoting this protocol.

This command does not authorize new branches, merges, stable releases, consumer modifications, external automations or bypassing existing gates. It does authorize independent QA, draft implementation, documentation and other reversible work already in scope.

## Owner decision — NOUS public reference (2026-12-11)

- Canonical public documentation: https://felipeolimadev.github.io/Design-System-NOUS/. Maintain the reference source in `reference/`, generated from the canonical Figma catalogue, Kotlin APIs and documentation. Publish via NOUS Reference Pages on main, automatically after a successful trusted WebAssembly candidate push on experiment/organic-spatial; manual dispatch remains available for recovery and verified evidence; no consumer migration or stable release is implied.
- Every component change must update its actual usage, API, variants, relevant state/accessibility notes and evidence. Capture light/dark and changed states on the emulator; show the real images in chat and archive the original PNGs in `reference/evidence/` through the verified import workflow. Include exact SHA, run, theme/state, dimensions and SHA256. Never reuse an old capture as evidence of a changed implementation, substitute a rendering, or imply physical-device/owner approval. If captures are pending, document that status and import/publish after a successful run. Historical captures remain explicitly labelled by SHA.
- After each validated component change, archive successful visual review evidence with run IDs oldest first through the evidence import path. Automatic Pages deployment uses the successful WebAssembly candidate for the exact SHA and must preserve all browser gates; do not replace a working interactive site with a static-only deployment for routine documentation changes. Verify the deployment and affected component page, then report the live link. Preserve existing unaffected evidence; do not import failing runs, unknown capture files, secrets, personal data, videos or unrelated device files. Extend the capture mapping and documentation for new states/components. No scheduled agents or Android build trigger changes.

## NOUS Reference — web candidate (owner authorized 2026-12-11)
- Follow docs/REFERENCE-WEB.md. Keep Android and consumers unchanged during isolated Wasm POC; reuse canonical Kotlin, no manually replicated HTML/CSS components. The source bridge is temporary until commonMain extraction and ABI verification. Do not claim availability or visual parity before real build/browser tests. Preserve Android screenshots/provenance, P0 priority and branch/release gates. Separate web candidate CI; automatic and manual Pages publication must not include unvalidated runtime.

## Reference IA (owner 2026-12-11)
Use M3 reference information architecture: overview/specs/guidelines/accessibility tabs, family navigation, contextual TOC. Show canonical Compose Wasm inline; never display Android PNGs in public component pages or copy capture PNGs into Pages. Keep real Android evidence in git/CI and show in chat as requested. Label unported components pending. Keep one lazy runtime per page and synchronize theme.

## Editorial specimens (owner feedback 2026-12-11)
Present real Compose specimens as intentional centered comparative illustrations, not stretched form rows. Use nearby captions, adaptive grid and content-driven stage heights, canonical dp dimensions and NOUS palette content colors. Separate reference-only forced visual states from actual input states; preserve real interaction. Review light/dark screenshots before publishing; no PNGs in public pages.

## Owner decision — Component maturity and continuous reference updates (2026-12-11)

- Maintain a canonical, version-controlled maturity record for each of the 71 catalogue components (extend it whenever the inventory changes). The percentage measures readiness against the NOUS project requirements, NOT WebAssembly availability, porting progress, or number of Figma variants. Report web availability separately.
- Use the applicable requirements from DESIGN.md, COMPONENTS.md, VALIDATION.md, COMPONENT-CONTRIBUTION.md, ORGANIC-SPATIAL-TODO.md, approved Figma references, and recorded owner decisions. Evaluate nine dimensions: NOUS visual identity; fidelity to approved design; implementation and variant/state coverage; materials and optical treatment; interaction/motion/haptics; adaptive layouts and themes; accessibility; performance/stability; validation and owner acceptance.
- Derive scores from explicit, evidence-backed acceptance checklists for each dimension. Record criterion, applicability, status (verified / partial / pending / blocked / not applicable), evidence reference, tested SHA, and remaining work. Count only verified acceptance criteria toward completion; do not award estimated points for unverified work. Compute the overall percentage from applicable checklist items using a documented, consistent methodology; justify exclusions and any weights, preserve the denominator/history, and never silently change the rubric. Do not fabricate percentages: if the checklist or evidence has not yet been audited, display "Não auditado" rather than an invented number. 100% requires every applicable criterion verified, including required physical-device checks and explicit owner approval. A passing build alone is not approval.
- Whenever an agent changes a component, in the same task/commit update its maturity record, affected checklist items, evidence links and outstanding tasks; invalidate stale evidence when the change affects the criterion. If a shared token, material, motion policy or dependency changes, reassess every affected component. Update after subsequent CI/device results and owner decisions as well. Preserve prior valid evidence with its original SHA and never present it as evidence of a newer untested change.
- The public NOUS Reference must generate the catalogue percentages and a dedicated "Maturidade" tab from this canonical record, showing dimension scores, verified/pending/blocked requirements, next actions, evidence provenance and last review SHA/date. Allow sorting/filtering by maturity in the catalogue. Keep the separate Wasm status visible. Use text and progress indicators, not public Android PNG galleries; real screenshots remain QA artifacts and must be shown in chat as already required.
- Before finishing any component iteration, verify that maturity data, documentation, catalogue, backlog and changelog agree with the actual change and available evidence. Report any unverified criteria and pending captures/builds honestly; regenerate and publish the reference only through the existing authorized, validated Pages workflow. This rule applies to all agents/subagents and does not authorize unattended runs, new branches, merges, stable releases or consumer changes.

Implementation: canonical records in reference/maturity.json, rubric and stale-evidence guard in tools/reference_maturity.py, methodology in docs/COMPONENT-MATURITY.md. Never rerun bootstrap over existing records; update individual criteria with evidence and current fingerprint after review.

## Owner decision — automatic reference publication (2026-12-11)
Every successful trusted push-triggered NOUS Reference Web candidate on experiment/organic-spatial triggers NOUS Reference Pages on main automatically, using the exact candidate SHA and artifact. Require provenance, static checks and Chromium render validation before deployment; leave the previous site live on failure. Prevent automatic rollback to an older published SHA. Manual dispatch remains for recovery and evidence import, not routine updates. This authorization is limited to the experimental documentation portal, not Android release, stable Maven publication, merges, consumer changes or unattended agent work.

## Web procedural material contract
Keep Android SpatialProceduralMaterials as the canonical program and uniform calculation; the web bridge may adapt only platform execution. Verify exact shader text, parameters and safeAlpha in bridge tests. WebShaderBackend must retain bounded drawing, cached effects, canonical fallback, and separate opaque procedural and Haze capability. Never claim parity from compile success. Run real Chromium shader/fallback checks for all ten finishes in both themes before any automatic Pages deployment, preserve SHA-bound captures and report outstanding device/contrast/performance validation. Do not add public PNG specimens or change maturity solely for Wasm availability.
