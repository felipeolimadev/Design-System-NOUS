# NOUS Build Pipeline V2

GitHub-hosted runners only; no self-hosted runners or external caches.

## Implemented baseline
- Keep existing signing, immutable commit provenance, and validation gates.
- Restore Orbit build cache and remove forced dependency refresh in consumers.
- Verify pinned Design System publication on push; manual/event runs resolve current successful upstream publication without polling.
- Optional publication dispatch: configure a fine-grained credential scoped to Folio, Lens and Orbit with Contents write permission as NOUS_CONSUMER_DISPATCH_TOKEN in this repository. Do not reuse the package read credential. Consumers verify publication independently.
- Device API 35 on relevant PRs, full matrix scheduled/manual. Ubuntu 24.04 is a compatibility experiment.
- Gradle profiling and reusable preflight (requires private workflow sharing permission for other repos).

## Follow-up implementation and acceptance
1. Measure cold/warm build, queue, cache transfer, compile, test, signing and release duration over five runs per scenario.
2. Fast Build (publish before independent validation), and full validation: explicit nonvalidated prerelease status; promote only the exact APK digest/commit after gates pass; never label unvalidated APK as validated.
3. Reuse compiled instrumentation APK across API jobs; maintain both device and visual assertions.
4. Benchmark task cache and configuration cache separately; use encrypted configuration cache only after compatibility probes and secret handling review.
5. Benchmark selective SDK/NDK/LFS caches and ccache; use package manager lock-based caches only for tools that exist; no duplicate Gradle cache.
6. Consolidate duplicate Design System validation and publish only relevant changes without breaking pinned publication provenance.
7. Add change detector with conservative full fallback and required final check; sharding only when observed duration justifies additional runner cost.
8. Move publish to separate idempotent job, with trusted immutable APK plus signing metadata, allowing publication retry without rebuilding.
9. Centralize private reusable workflows, pin versions, review Actions access permissions; Docker BuildKit gha cache only for actual Docker workloads.
10. Complete NOUS Linux/native migration before enabling automatic builds; never remove the migration guard.

Do not weaken certificate, ABI, package provenance, or secret cleanup checks for performance.
