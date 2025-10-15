package com.example.fit5046assignment

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fit5046assignment.sensors.CsvSensors
import com.example.fit5046assignment.sensors.CsvSensors.LiveMetrics
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.max

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val _metrics = MutableStateFlow(LiveMetrics())
    val metrics: StateFlow<LiveMetrics> = _metrics.asStateFlow()

    init {
        val timeline = CsvSensors.metricsTimeline(
            context = application,
            userHeightCm = 170,
            userWeightKg = 70
        )

        viewModelScope.launch {
            if (timeline.isEmpty()) return@launch

            for (i in timeline.indices) {
                val entry = timeline[i]
                _metrics.value = entry.metrics

                val next = timeline.getOrNull(i + 1) ?: continue
                val delta = (next.timestampMs - entry.timestampMs).coerceAtLeast(1L)

                val steps = entry.metrics.steps
                val speed = when {
                    steps >= 9_800 -> 0.5
                    steps >= 9_000 -> 2.0
                    else -> 10.0
                }
                val delayMs = max(50L, (delta / speed).toLong())
                delay(delayMs)
            }
        }
    }
}

