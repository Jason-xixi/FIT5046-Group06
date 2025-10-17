package com.example.fit5046assignment.sensors

import android.content.Context
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.BufferedReader
import java.io.InputStreamReader
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

private data class CsvSample(
    val timestampMs: Long,
    val value: Int
)

private val DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

class SensorProvider(
    private val heartFile: String = "heart_rate.csv",
    private val stepsFile: String = "steps_tracker_dataset.csv"
) {

    fun metricsFlow(
        context: Context,
        speed: Double,
        loop: Boolean,
        defaultIntervalMs: Long,
        accumulator: MetricsAccumulator
    ): Flow<LiveMetrics> = flow {
        val timeline = metricsTimeline(
            context = context,
            defaultIntervalMs = defaultIntervalMs,
            accumulator = accumulator
        )
        if (timeline.isEmpty()) return@flow

        do {
            timeline.forEachIndexed { index, entry ->
                emit(entry.metrics)
                val current = entry.timestampMs
                val next = timeline.getOrNull(index + 1)?.timestampMs ?: (current + defaultIntervalMs)
                val interval = ((next - current).coerceAtLeast(1L) / speed)
                    .coerceAtLeast(1.0)
                    .toLong()
                delay(interval)
            }
        } while (loop)
    }

    fun metricsTimeline(
        context: Context,
        defaultIntervalMs: Long,
        accumulator: MetricsAccumulator
    ): List<TimelineEntry> {
        val heartSamples = loadHeartSamples(context, heartFile, defaultIntervalMs)
        val stepSamples = loadStepSamples(context, stepsFile, defaultIntervalMs)
        if (heartSamples.isEmpty() && stepSamples.isEmpty()) return emptyList()

        val workingAccumulator = accumulator.freshCopy()
        val allEvents = buildList {
            heartSamples.forEach { sample ->
                add(sample.timestampMs to {
                    workingAccumulator.onHeart(HeartRateSample(sample.timestampMs, sample.value))
                })
            }
            stepSamples.forEach { sample ->
                add(sample.timestampMs to {
                    workingAccumulator.onSteps(StepSample(sample.timestampMs, sample.value))
                })
            }
        }.sortedBy { it.first }

        val timeline = mutableListOf<TimelineEntry>()
        var lastTimestamp = allEvents.firstOrNull()?.first ?: 0L

        for ((timestamp, applySample) in allEvents) {
            val adjustedTimestamp = if (timestamp > 0L) timestamp else lastTimestamp + defaultIntervalMs
            lastTimestamp = adjustedTimestamp
            applySample()
            timeline += TimelineEntry(
                timestampMs = adjustedTimestamp,
                metrics = workingAccumulator.snapshot()
            )
        }
        return timeline
    }

    private fun loadHeartSamples(
        context: Context,
        fileName: String,
        defaultIntervalMs: Long
    ): List<CsvSample> {
        val raw = loadRawSamples(context, fileName, defaultIntervalMs)
        return shapeHeartRate(raw)
    }

    private fun loadStepSamples(
        context: Context,
        fileName: String,
        defaultIntervalMs: Long
    ): List<CsvSample> {
        val raw = loadRawSamples(context, fileName, defaultIntervalMs)
        if (raw.isEmpty()) return emptyList()
        val timestamps = raw.map { it.timestampMs }
        return shapeStepSamples(timestamps, defaultIntervalMs)
    }

    private fun loadRawSamples(
        context: Context,
        fileName: String,
        defaultIntervalMs: Long
    ): List<CsvSample> {
        val lines = readCsvLines(context, fileName)
        if (lines.isEmpty()) return emptyList()

        var fallbackTime = 0L
        return lines.mapNotNull { columns ->
            val timestampMs = columns.getOrNull(0)?.let { parseTimestamp(it) }
                ?: fallbackTime.also { fallbackTime += defaultIntervalMs }
            val value = columns.getOrNull(1)?.filter { !it.isWhitespace() }
                ?.toIntOrNull() ?: return@mapNotNull null
            CsvSample(timestampMs, value)
        }
    }

    private fun readCsvLines(context: Context, fileName: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        context.assets.open(fileName).use { input ->
            BufferedReader(InputStreamReader(input)).useLines { sequence ->
                sequence.drop(1).forEach { line ->
                    if (line.isBlank()) return@forEach
                    val split = line.split(',')
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                    if (split.isNotEmpty()) rows += split
                }
            }
        }
        return rows
    }

    private fun parseTimestamp(raw: String): Long {
        raw.toLongOrNull()?.let { numeric ->
            return when {
                numeric >= 1_000_000_000_000L -> numeric
                numeric >= 1_000_000_000L -> numeric * 1_000
                else -> numeric
            }
        }
        return runCatching {
            LocalDateTime.parse(raw, DATE_FORMAT)
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        }.getOrElse { 0L }
    }

    private fun shapeHeartRate(samples: List<CsvSample>): List<CsvSample> {
        if (samples.isEmpty()) return samples
        val low = 90
        val high = 130
        val rampSteps = 30
        val holdHigh = 15
        val holdLow = 20
        val cycleLength = rampSteps + holdHigh + rampSteps + holdLow
        val rampUpIncrement = (high - low).toDouble() / rampSteps
        val rampDownIncrement = (high - low).toDouble() / rampSteps
        val random = kotlin.random.Random(42)
        return samples.mapIndexed { index, sample ->
            val position = index % cycleLength
            val bpm = when {
                position < rampSteps -> (low + rampUpIncrement * position).roundToInt()
                position < rampSteps + holdHigh -> high
                position < rampSteps + holdHigh + rampSteps -> {
                    val downIndex = position - (rampSteps + holdHigh)
                    (high - rampDownIncrement * downIndex).roundToInt()
                }
                else -> low
            }
            val jitter = random.nextInt(-2, 3)
            sample.copy(value = (bpm + jitter).coerceIn(60, 180))
        }
    }

    private fun shapeStepSamples(
        timestamps: List<Long>,
        defaultIntervalMs: Long,
        maxSteps: Int = 10_000
    ): List<CsvSample> {
        if (timestamps.isEmpty()) return emptyList()
        val random = kotlin.random.Random(1337)
        var accumulated = 0
        var reachedMax = false
        val result = mutableListOf<CsvSample>()
        var currentRate = random.nextInt(2, 5)
        var rateDuration = random.nextInt(20, 40)
        val baseSeconds = defaultIntervalMs.coerceAtLeast(1L) / 1000.0

        for (index in timestamps.indices) {
            val currentTs = timestamps[index]
            if (!reachedMax) {
                if (rateDuration <= 0) {
                    currentRate = random.nextInt(2, 5)
                    rateDuration = random.nextInt(20, 40)
                }
                rateDuration--
            }

            var steps = if (reachedMax) 0 else (baseSeconds * currentRate)
                .roundToInt()
                .coerceAtLeast(0)

            val remaining = (maxSteps - accumulated).coerceAtLeast(0)
            if (steps > remaining) steps = remaining
            accumulated += steps
            if (accumulated >= maxSteps) {
                reachedMax = true
            }

            result += CsvSample(currentTs, steps)
        }

        return result
    }
}
