package com.example.fit5046assignment.sensors

import android.content.Context
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.max

/**
 * Utility object that loads CSV samples from assets and exposes them as time-aware flows.
 * It allows us to simulate live sensors (heart rate / steps) by replaying the dataset
 * with a configurable playback speed.
 */
object CsvSensors {

    /** Data class representing a time-stamped sample */
    private interface TimeStamped {
        val timestampMs: Long
    }

    data class HeartRateSample(override val timestampMs: Long, val bpm: Int) : TimeStamped
    data class StepSample(override val timestampMs: Long, val steps: Int) : TimeStamped

    data class LiveMetrics(
        val steps: Int = 0,
        val distanceKm: Double = 0.0,
        val activeMinutes: Int = 0,
        val heartRate: Int = 0,
        val calories: Double = 0.0
    )

    data class TimelineEntry(val timestampMs: Long, val metrics: LiveMetrics)

    /**
     * Public entry point: returns a Flow producing live dashboard metrics computed from
     * the heart-rate and step CSV sources.
     */
    fun metricsFlow(
        context: Context,
        speed: Double = 10.0,
        loop: Boolean = true,
        defaultIntervalMs: Long = 1_000L,
        userHeightCm: Int? = null,
        userWeightKg: Int? = null
    ): Flow<LiveMetrics> = channelFlow {
        val heartSamples = loadHeartRate(context, "heart_rate.csv", defaultIntervalMs)
        val stepSamples = loadSteps(context, "steps_tracker_dataset.csv", defaultIntervalMs)
        if (heartSamples.isEmpty() && stepSamples.isEmpty()) {
            close()
            return@channelFlow
        }

        val accumulator = MetricsAccumulator(userHeightCm, userWeightKg)

        val jobHr = launch {
            stream(heartSamples, speed, loop, defaultIntervalMs).collect { sample ->
                accumulator.onHeart(sample)
                trySend(accumulator.snapshot())
            }
        }
        val jobSteps = launch {
            stream(stepSamples, speed, loop, defaultIntervalMs).collect { sample ->
                accumulator.onSteps(sample)
                trySend(accumulator.snapshot())
            }
        }

        awaitClose {
            jobHr.cancel()
            jobSteps.cancel()
        }
    }

    fun metricsTimeline(
        context: Context,
        defaultIntervalMs: Long = 1_000L,
        userHeightCm: Int? = null,
        userWeightKg: Int? = null
    ): List<TimelineEntry> {
        val heartSamples = loadHeartRate(context, "heart_rate.csv", defaultIntervalMs)
        val stepSamples = loadSteps(context, "steps_tracker_dataset.csv", defaultIntervalMs)
        if (heartSamples.isEmpty() && stepSamples.isEmpty()) return emptyList()

        val timestamps = (heartSamples.map { it.timestampMs } + stepSamples.map { it.timestampMs })
            .distinct()
            .sorted()

        val timeline = mutableListOf<TimelineEntry>()
        val accumulator = MetricsAccumulator(userHeightCm, userWeightKg)
        var heartIndex = 0
        var stepIndex = 0

        for (ts in timestamps) {
            while (heartIndex < heartSamples.size && heartSamples[heartIndex].timestampMs <= ts) {
                accumulator.onHeart(heartSamples[heartIndex])
                heartIndex++
            }
            while (stepIndex < stepSamples.size && stepSamples[stepIndex].timestampMs <= ts) {
                accumulator.onSteps(stepSamples[stepIndex])
                stepIndex++
            }
            timeline += TimelineEntry(ts, accumulator.snapshot())
        }
        return timeline
    }

    // region CSV loading -------------------------------------------------------------------------

    private fun loadHeartRate(
        context: Context,
        fileName: String,
        defaultIntervalMs: Long
    ): List<HeartRateSample> {
        val rows = readCsv(context, fileName)
        if (rows.isEmpty()) return emptyList()

        val header = rows.first()
        val body = rows.drop(1)
        val timestampIdx = findIndex(header, listOf("timestamp", "time", "datetime", "date_time", "ts"))
        val bpmIdx = findIndex(header, listOf("bpm", "heart_rate", "heartrate", "hr", "value"))

        var fallbackTs = 0L
        return body.mapNotNull { columns ->
            val bpm = columns.getOrNull(bpmIdx)?.toDoubleOrNull()?.toInt()
                ?: columns.getOrNull(bpmIdx)?.filter { it.isDigit() }?.toIntOrNull()
                ?: return@mapNotNull null
            val timestamp = columns.getOrNull(timestampIdx)?.let { parseTimestamp(it) }
                ?: fallbackTs.also { fallbackTs += defaultIntervalMs }
            HeartRateSample(timestamp, bpm)
        }.sortedBy { it.timestampMs }
    }

    private fun loadSteps(
        context: Context,
        fileName: String,
        defaultIntervalMs: Long
    ): List<StepSample> {
        val rows = readCsv(context, fileName)
        if (rows.isEmpty()) return emptyList()

        val header = rows.first()
        val body = rows.drop(1)
        val timestampIdx = findIndex(header, listOf("timestamp", "time", "datetime", "date_time", "ts"))
        val stepIdx = findIndex(header, listOf("steps", "step_count", "steps_count", "value", "count"))

        var fallbackTs = 0L
        val raw = body.mapNotNull { columns ->
            val steps = columns.getOrNull(stepIdx)?.toDoubleOrNull()?.toInt()
                ?: columns.getOrNull(stepIdx)?.filter { it.isDigit() }?.toIntOrNull()
                ?: return@mapNotNull null
            val timestamp = columns.getOrNull(timestampIdx)?.let { parseTimestamp(it) }
                ?: fallbackTs.also { fallbackTs += defaultIntervalMs }
            timestamp to steps
        }.sortedBy { it.first }

        if (raw.isEmpty()) return emptyList()

        val nonDecreasing = raw.zipWithNext().count { it.second.second >= it.first.second }
        val isCumulative = nonDecreasing >= (raw.size - 1) * 0.8

        val result = mutableListOf<StepSample>()
        if (isCumulative) {
            var prev = raw.first().second
            result += StepSample(raw.first().first, prev)
            raw.drop(1).forEach { (ts, cumulative) ->
                val delta = max(cumulative - prev, 0)
                prev = cumulative
                if (delta > 0) result += StepSample(ts, delta)
            }
        } else {
            raw.forEach { (ts, delta) ->
                if (delta > 0) result += StepSample(ts, delta)
            }
        }

        return result
    }

    private fun readCsv(context: Context, fileName: String): List<List<String>> {
        val lines = mutableListOf<List<String>>()
        context.assets.open(fileName).use { input ->
            BufferedReader(InputStreamReader(input)).useLines { sequence ->
                sequence.forEach { line ->
                    if (line.isBlank()) return@forEach
                    lines += split(line)
                }
            }
        }
        return lines
    }

    private fun split(line: String): List<String> {
        val candidates = listOf(
            line.split(','),
            line.split(';'),
            line.split('\t')
        )
        val parts = candidates.maxByOrNull { it.size } ?: listOf(line)
        return parts.map { it.trim() }
    }

    private fun findIndex(header: List<String>, candidates: List<String>): Int {
        val normalized = header.map { it.lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "") }
        val candidateNorm = candidates.map { it.lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "") }
        candidateNorm.forEach { token ->
            val idx = normalized.indexOf(token)
            if (idx >= 0) return idx
        }
        return 0
    }

    private fun parseTimestamp(value: String): Long {
        val trimmed = value.trim()
        trimmed.toLongOrNull()?.let { num ->
            return when {
                num >= 1_000_000_000_000L -> num
                num >= 1_000_000_000L -> num * 1000
                else -> num
            }
        }
        val patterns = listOf(
            "yyyy-MM-dd HH:mm:ss",
            "yyyy/MM/dd HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd",
            "HH:mm:ss"
        )
        for (pattern in patterns) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US)
                sdf.isLenient = true
                val date = sdf.parse(trimmed)
                if (date != null) return date.time
            } catch (_: Throwable) { }
        }
        return 0L
    }

    // endregion ----------------------------------------------------------------------------------

    private fun <T : TimeStamped> stream(
        samples: List<T>,
        speed: Double,
        loop: Boolean,
        defaultIntervalMs: Long
    ): Flow<T> = channelFlow {
        if (samples.isEmpty()) {
            close()
            return@channelFlow
        }
        val sorted = samples.sortedBy { it.timestampMs }
        var keepLooping = true
        while (keepLooping) {
            for (index in sorted.indices) {
                val current = sorted[index]
                trySend(current)
                val nextTs = sorted.getOrNull(index + 1)?.timestampMs
                val currentTs = current.timestampMs
                val delta = ((nextTs ?: (currentTs + defaultIntervalMs)) - currentTs)
                    .coerceAtLeast(1L)
                val delayMs = (delta / speed).coerceAtLeast(1.0).toLong()
                delay(delayMs)
            }
            keepLooping = loop
        }
        awaitClose { }
    }

    private class MetricsAccumulator(
        private val heightCm: Int?,
        private val weightKg: Int?
    ) {
        private var latestHeartRate: Int = 0
        private var totalSteps: Int = 0
        private var activeMs: Long = 0L
        private var lastTimestamp: Long? = null

        fun onHeart(sample: HeartRateSample) {
            latestHeartRate = sample.bpm
            updateActive(sample.timestampMs, movement = false)
        }

        fun onSteps(sample: StepSample) {
            totalSteps += sample.steps
            updateActive(sample.timestampMs, movement = sample.steps > 0)
        }

        private fun updateActive(timestamp: Long, movement: Boolean) {
            val previous = lastTimestamp
            if (previous != null) {
                val delta = timestamp - previous
                if (delta > 0 && (movement || latestHeartRate >= 90)) {
                    activeMs += delta
                }
            }
            lastTimestamp = timestamp
        }

        fun snapshot(): LiveMetrics {
            val stepLengthMeters = (heightCm?.let { it / 100.0 * 0.415 } ?: 0.78)
            val distanceKm = totalSteps * stepLengthMeters / 1000.0
            val calories = estimateCalories(totalSteps, weightKg)
            val activeMinutes = (activeMs / 60_000L).toInt()
            return LiveMetrics(
                steps = totalSteps,
                distanceKm = distanceKm,
                activeMinutes = activeMinutes,
                heartRate = latestHeartRate,
                calories = calories
            )
        }

        private fun estimateCalories(steps: Int, weightKg: Int?): Double {
            val base = steps * 0.04
            return weightKg?.let { base * (it / 70.0) } ?: base
        }
    }
}
