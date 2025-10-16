package com.example.fit5046assignment

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fit5046assignment.sensors.LiveMetrics
import com.example.fit5046assignment.sensors.MetricsAccumulator
import com.example.fit5046assignment.sensors.SensorRepository
import com.example.fit5046assignment.sensors.TimelineEntry
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlin.math.max

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SensorRepository()
    private val _metrics = MutableStateFlow(LiveMetrics())
    val metrics: StateFlow<LiveMetrics> = _metrics.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val timeline: List<TimelineEntry>
    private var currentIndex = 0
    private var playbackJob: Job? = null

    init {
        val accumulator = MetricsAccumulator(heightCm = 170)
        timeline = repository.getTimeline(
            context = application,
            options = SensorRepository.TimelineOptions(),
            accumulator = accumulator
        )
        if (timeline.isNotEmpty()) {
            _metrics.value = timeline.first().metrics
        }
    }

    fun startSimulation() {
        if (_isPlaying.value || timeline.isEmpty()) return
        if (currentIndex >= timeline.size) currentIndex = 0
        _isPlaying.value = true
        playbackJob = viewModelScope.launch {
            playFrom(currentIndex)
        }
    }

    fun pauseSimulation() {
        if (!_isPlaying.value) return
        _isPlaying.value = false
        playbackJob?.cancel()
    }

    private suspend fun playFrom(startIndex: Int) {
        var index = startIndex
        try {
            while (index < timeline.size) {
                if (!_isPlaying.value) {
                    currentIndex = index
                    break
                }
                val entry = timeline[index]
                _metrics.value = entry.metrics

                val next = timeline.getOrNull(index + 1)
                if (next != null) {
                    val delta = (next.timestampMs - entry.timestampMs).coerceAtLeast(1L)
                    val steps = entry.metrics.steps
                    val speed = when {
                        steps >= 9_800 -> 0.5
                        steps >= 9_000 -> 2.0
                        else -> 10.0
                    }
                    var remaining = max(50L, (delta / speed).toLong())
                    while (remaining > 0 && _isPlaying.value) {
                        val slice = minOf(remaining, 100L)
                        delay(slice)
                        remaining -= slice
                    }
                    if (!_isPlaying.value) break
                }

                index++
            }
        } catch (_: CancellationException) {
            // handled in finally
        } finally {
            currentIndex = index.coerceAtMost((timeline.size - 1).coerceAtLeast(0))
            if (index >= timeline.size) {
                _isPlaying.value = false
                currentIndex = 0
            }
            playbackJob = null
        }
    }
}
