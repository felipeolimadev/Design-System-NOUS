package com.felipeserver.nous.benchmark

import androidx.benchmark.macro.*
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val TARGET = "com.felipeserver.nous.catalog"

@RunWith(AndroidJUnit4::class)
class StudioBenchmark {
    @get:Rule val benchmark = MacrobenchmarkRule()

    @Test fun coldStartup() = benchmark.measureRepeated(
        packageName = TARGET, metrics = listOf(StartupTimingMetric()),
        compilationMode = CompilationMode.None(), startupMode = StartupMode.COLD, iterations = 5,
        setupBlock = { pressHome() }
    ) { startActivityAndWait() }

    @Test fun componentScroll() = benchmark.measureRepeated(
        packageName = TARGET, metrics = listOf(FrameTimingMetric()),
        compilationMode = CompilationMode.None(), iterations = 5,
        setupBlock = { pressHome(); startActivityAndWait() }
    ) {
        repeat(4) {
            device.swipe(device.displayWidth / 2, device.displayHeight * 3 / 4,
                device.displayWidth / 2, device.displayHeight / 4, 25)
            device.waitForIdle()
        }
    }
}

@RunWith(AndroidJUnit4::class)
class StudioProfileGenerator {
    @get:Rule val baseline = BaselineProfileRule()
    @Test fun generate() = baseline.collect(packageName = TARGET, includeInStartupProfile = true) {
        pressHome()
        startActivityAndWait()
        device.swipe(device.displayWidth / 2, device.displayHeight * 3 / 4,
            device.displayWidth / 2, device.displayHeight / 4, 25)
        device.waitForIdle()
    }
}
