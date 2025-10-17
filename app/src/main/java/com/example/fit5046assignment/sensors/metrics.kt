package com.example.fit5046assignment.sensors

data class LiveMetrics(
    val steps: Int = 0,
    val distanceKm: Double = 0.0,
    val heartRate: Int = 0,
    val activeMillis: Long = 0L
)

data class TimelineEntry(val timestampMs: Long, val metrics: LiveMetrics)

data class HeartRateSample(val timestampMs: Long, val bpm: Int)
data class StepSample(val timestampMs: Long, val steps: Int)

class MetricsAccumulator(
    private val heightCm: Int?
) {
    private var latestHeartRate: Int = 0
    private var totalSteps: Int = 0

    fun onHeart(sample: HeartRateSample) {
        latestHeartRate = sample.bpm
    }

    fun onSteps(sample: StepSample) {
        val maxSteps = 10_000
        totalSteps = (totalSteps + sample.steps).coerceIn(0, maxSteps)
    }

    fun snapshot(): LiveMetrics {
        val stepLengthMeters = (heightCm?.let { it / 100.0 * 0.415 } ?: 0.78)
        val distanceKm = totalSteps * stepLengthMeters / 1000.0
        return LiveMetrics(
            steps = totalSteps,
            distanceKm = distanceKm,
            heartRate = latestHeartRate,
            activeMillis = 0L
        )
    }

    fun freshCopy(): MetricsAccumulator = MetricsAccumulator(heightCm)
}

