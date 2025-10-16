package com.example.fit5046assignment.sensors

import android.content.Context

class SensorRepository(
    private val provider: SensorProvider = SensorProvider()
) {

    fun getMetricsStream(
        context: Context,
        options: StreamOptions,
        accumulator: MetricsAccumulator
    ) = provider.metricsFlow(
        context = context,
        speed = options.speed,
        loop = options.loop,
        defaultIntervalMs = options.defaultIntervalMs,
        accumulator = accumulator
    )

    fun getTimeline(
        context: Context,
        options: TimelineOptions,
        accumulator: MetricsAccumulator
    ) = provider.metricsTimeline(
        context = context,
        defaultIntervalMs = options.defaultIntervalMs,
        accumulator = accumulator
    )

    data class StreamOptions(
        val speed: Double = 10.0,
        val loop: Boolean = true,
        val defaultIntervalMs: Long = 1_000L
    )

    data class TimelineOptions(
        val defaultIntervalMs: Long = 1_000L
    )
}
