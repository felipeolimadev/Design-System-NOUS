# Physical-device performance and Baseline Profiles

Run a release-like, profileable Studio build on a real device. Do not report emulator frame timing as production performance. With a connected API 33+ device:
```sh
gradle -PenableNousBenchmarks=true :nous-benchmark:connectedBenchmarkAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.felipeserver.nous.benchmark.StudioBenchmark
gradle -PenableNousBenchmarks=true :nous-benchmark:connectedBenchmarkAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.felipeserver.nous.benchmark.StudioProfileGenerator
```
Record cold-start metrics, CPU frame duration and deadline overrun; inspect traces. Export generated baseline profile, review rules for the library and consumers, then include the approved profile in the appropriate artifact. No performance result or baseline profile is approved yet. Studio's frame-clock observer is illustrative only.

Haze 2.2.0 supports named performance modes; NOUS Full maps to Quality and Balanced maps to Balanced. Measure the real Poco X8 Pro and a lower-end device before tuning defaults. See https://chrisbanes.github.io/haze/2.2.0/performance/.
