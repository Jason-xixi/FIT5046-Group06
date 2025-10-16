package com.example.fit5046assignment

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fit5046assignment.sensors.LiveMetrics
import com.example.fit5046assignment.sensors.MetricsAccumulator
import com.example.fit5046assignment.sensors.SensorRepository
import com.example.fit5046assignment.sensors.TimelineEntry
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SensorRepository()
    private val _metrics = MutableStateFlow(LiveMetrics())
    val metrics: StateFlow<LiveMetrics> = _metrics.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val streamOptions = SensorRepository.StreamOptions()
    private var timeline: List<TimelineEntry> = emptyList()
    private var currentIndex = 0
    private var playbackJob: Job? = null

    init {
        val accumulator = MetricsAccumulator(heightCm = 170)
        timeline = repository.getTimeline(
            context = application,
            options = SensorRepository.TimelineOptions(defaultIntervalMs = streamOptions.defaultIntervalMs),
            accumulator = accumulator
        )
        timeline.firstOrNull()?.let { firstEntry ->
            _metrics.value = firstEntry.metrics
            currentIndex = 1.coerceAtMost(timeline.size)
        }
    }

    fun startSimulation() {
        if (_isPlaying.value || timeline.isEmpty()) return
        _isPlaying.value = true
        playbackJob = viewModelScope.launch {
            var index = currentIndex.coerceAtMost((timeline.size - 1).coerceAtLeast(0))
            var finishedNaturally = false
            try {
                while (index < timeline.size) {
                    val entry = timeline[index]
                    val previousTimestamp = timeline.getOrNull((index - 1).coerceAtLeast(0))?.timestampMs
                        ?: entry.timestampMs
                    val delta = (entry.timestampMs - previousTimestamp).coerceAtLeast(1L)
                    val delayMs = (delta / streamOptions.speed)
                        .coerceAtLeast(1.0)
                        .toLong()

                    try {
                        delay(delayMs)
                    } catch (c: CancellationException) {
                        currentIndex = index
                        throw c
                    }

                    _metrics.value = entry.metrics
                    currentIndex = index + 1
                    index = currentIndex
                }
                finishedNaturally = true
            } catch (_: CancellationException) {
                // Paused or stopped; keep currentIndex for resume.
            } finally {
                if (finishedNaturally) {
                    currentIndex = 0
                    _isPlaying.value = false
                }
            }
        }
    }

    fun pauseSimulation() {
        if (!_isPlaying.value) return
        _isPlaying.value = false
        playbackJob?.cancel()
        playbackJob = null
    }
}
