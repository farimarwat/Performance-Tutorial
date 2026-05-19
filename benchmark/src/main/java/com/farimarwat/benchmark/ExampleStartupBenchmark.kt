package com.farimarwat.benchmark

import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExampleStartupBenchmark {

    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    // ── Startup Metrics ──────────────────────────────────────────
    // Captures both timeToInitialDisplayMs and timeToFullDisplayMs

    @Test
    fun startupCold() = benchmarkRule.measureRepeated(
        packageName = "com.farimarwat.performancetutorial",
        metrics = listOf(StartupTimingMetric()),
        compilationMode = CompilationMode.None(),
        startupMode = StartupMode.COLD,
        iterations = 5
    ) {
        pressHome()
        startActivityAndWait()

        // Wait for RecyclerView content so timeToFullDisplayMs is captured
        val recycler = By.res(packageName, "rv_items")
        device.wait(Until.hasObject(recycler), 10_000)
    }

    @Test
    fun startupWarm() = benchmarkRule.measureRepeated(
        packageName = "com.farimarwat.performancetutorial",
        metrics = listOf(StartupTimingMetric()),
        compilationMode = CompilationMode.None(),
        startupMode = StartupMode.WARM,
        iterations = 5
    ) {
        pressHome()
        startActivityAndWait()
    }

    @Test
    fun startupHot() = benchmarkRule.measureRepeated(
        packageName = "com.farimarwat.performancetutorial",
        metrics = listOf(StartupTimingMetric()),
        compilationMode = CompilationMode.None(),
        startupMode = StartupMode.HOT,
        iterations = 5
    ) {
        pressHome()
        startActivityAndWait()
    }

    // ── Frame Timing Metrics ─────────────────────────────────────
    // Captures frameDurationCpuMs and frameOverrunMs during scroll

    @Test
    fun scrollFrameMetrics() = benchmarkRule.measureRepeated(
        packageName = "com.farimarwat.performancetutorial",
        metrics = listOf(FrameTimingMetric()),
        compilationMode = CompilationMode.None(),
        iterations = 5,
        setupBlock = {
            pressHome()
            startActivityAndWait()
            // Wait for list to be populated before measuring scroll
            val recycler = By.res(packageName, "rv_items")
            device.wait(Until.hasObject(recycler), 10_000)
        }
    ) {
        // Only this block is measured for frame timing
        val recycler = device.findObject(By.res(packageName, "rv_items"))
        recycler.setGestureMargin(device.displayWidth / 5)

        repeat(3) {
            recycler.scroll(Direction.DOWN, 2.0f)
            Thread.sleep(300)
        }
        repeat(3) {
            recycler.scroll(Direction.UP, 2.0f)
            Thread.sleep(300)
        }
    }
}