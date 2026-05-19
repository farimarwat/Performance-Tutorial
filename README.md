# Android App Performance Tutorial

A hands-on tutorial project that teaches Android performance optimization through **measurement, profiling, and fixing** — not guessing.

We start with a deliberately slow app, measure it with Jetpack Macrobenchmark, pinpoint bottlenecks with Android Studio Profiler, fix them, and prove the improvement with the same benchmarks.

## Results

Tested on Samsung Galaxy A32 (SM-A325F) — 90Hz, Helio G80, Mali-G52 GPU.

### Startup

| Metric | Before | After | Improvement |
|--------|--------|-------|-------------|
| Cold (initial display) | 1,697ms | 730ms | **57% faster** |
| Warm (initial display) | 1,802ms | 276ms | **85% faster** |
| Hot (initial display) | 136ms | 111ms | **18% faster** |

### Scroll

| Metric | Before | After | Improvement |
|--------|--------|-------|-------------|
| frameDurationCpuMs P50 | 35.8ms | 13.6ms | **62% faster** |
| frameOverrunMs P50 | 39.0ms | 5.9ms | **85% less overrun** |
| frameOverrunMs P99 | 67.7ms | 25.5ms | **62% less overrun** |

## Branches

- **`main`** — The intentionally slow app with all performance anti-patterns
- **`01_add_macrobenchmark`** — Macrobenchmark module added for measurement
- **`02_optimized`** — All fixes applied: async startup, pre-computation, flat layouts

## What's Wrong (Before)

The app intentionally includes common performance mistakes:

- **Main thread blocking**: 500 items generated synchronously in `onCreate` with JSON parsing, SHA-256 hashing, and disk I/O — all before the first frame draws
- **Heavy `onBindViewHolder`**: bitmap creation, `SimpleDateFormat` allocation, regex compilation, and `Paint.measureText` on every bind
- **Deep layout nesting**: 6 levels of `LinearLayout` with `layout_weight` causing multiple measure passes

## What We Fixed (After)

- **Async startup**: `generateHeavyItems`, `simulateDiskIO`, and `parseConfig` run in parallel on `Dispatchers.IO` via coroutines
- **Pre-computation**: all formatting (dates, titles, hashes) moved to data generation time — adapter just assigns values
- **Bitmap caching**: bitmaps pre-generated on background thread, passed to adapter as a cache
- **Flat layouts**: nested `LinearLayout` replaced with single-level `ConstraintLayout` for both activity and item layouts
- **Dead code removed**: unused `Paint.measureText` deleted

## Tutorial Series

This project accompanies a three-part Medium series:

### [Part 1: Measuring with Macrobenchmark](https://medium.com/@farimarwat/android-app-performance-part-1-measuring-with-macro-bench-marking-023c0e5e082e)
Setting up Jetpack Macrobenchmark to measure startup time (`timeToInitialDisplayMs`, `timeToFullDisplayMs`) and scroll performance (`frameDurationCpuMs`, `frameOverrunMs`). Understanding cold/warm/hot startup, frame budgets, and percentiles.

### [Part 2: Profiling with Android Studio](https://medium.com/@farimarwat/android-app-performance-part-2-android-studio-profiling-aef7307b8ff6)
Using System Trace and Callstack Sample to pinpoint exact methods causing slowness. Reading flame charts, understanding the RenderThread, and discovering the 90Hz frame deadline.

### [Part 3: Optimizing the Code](https://medium.com/@farimarwat/android-app-performance-part-3-optimizing-the-code-491749f8973d)
Applying fixes based on profiler findings, re-running benchmarks to prove improvement, and understanding hardware limits (GPU-bound rendering on mid-range devices).

## Running the Benchmarks

1. Connect a physical device (emulator numbers aren't reliable)
2. Select the `benchmark` build variant for both `:app` and `:benchmark` modules
3. Right-click `ExampleStartupBenchmark` → Run
4. Results appear in the Run window

```bash
# Or from command line
./gradlew :benchmark:connectedBenchmarkAndroidTest
```

## Tech Stack

- Kotlin
- XML layouts (ConstraintLayout)
- Jetpack Macrobenchmark
- Coroutines
- RecyclerView

## License

MIT
