package io.github.fugeekies.timeflies.benchmarks

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.time.Duration
import kotlin.time.Duration.Companion.nanoseconds
import kotlin.time.DurationUnit

/** Timing of one measured operation: [iterations] runs after [warmup] unmeasured ones. */
data class Measurement(val name: String, val iterations: Int, val median: Duration, val p95: Duration, val min: Duration) {
    /** One entry of `measures` in the common format of CI-Tools (`benchmark-report`). */
    fun toJson(): JsonObject = buildJsonObject {
        put("name", name)
        put("median_ms", median.toDouble(DurationUnit.MILLISECONDS))
        put("p95_ms", p95.toDouble(DurationUnit.MILLISECONDS))
        put("min_ms", min.toDouble(DurationUnit.MILLISECONDS))
    }
}

/** Runs [block] [warmup] times without measuring (JIT), then [iterations] times, and keeps median, p95 and minimum. */
inline fun measure(name: String, warmup: Int = 5, iterations: Int = 30, block: () -> Unit): Measurement {
    repeat(warmup) { block() }
    val samples = LongArray(iterations)
    for (i in 0 until iterations) {
        val start = System.nanoTime()
        block()
        samples[i] = System.nanoTime() - start
    }
    samples.sort()
    val p95Index = ((iterations - 1) * 0.95).toInt()
    return Measurement(name, iterations, samples[iterations / 2].nanoseconds, samples[p95Index].nanoseconds, samples[0].nanoseconds)
}
