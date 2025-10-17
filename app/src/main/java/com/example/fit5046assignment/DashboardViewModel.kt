package com.example.fit5046assignment

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fit5046assignment.data.User
import com.example.fit5046assignment.data.dashboard.DashboardSnapshotRepository
import com.example.fit5046assignment.data.eco.EcoPointsRepository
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
    private val ecoPointsRepository = EcoPointsRepository(application)
    private val snapshotRepository = DashboardSnapshotRepository(application)
    private val _metrics = MutableStateFlow(LiveMetrics())
    val metrics: StateFlow<LiveMetrics> = _metrics.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _ecoPoints = MutableStateFlow(0)
    val ecoPoints: StateFlow<Int> = _ecoPoints.asStateFlow()

    private val _ecoPointsBaseline = MutableStateFlow(0)
    val ecoPointsBaseline: StateFlow<Int> = _ecoPointsBaseline.asStateFlow()

    private val _showTreePrompt = MutableStateFlow(false)
    val showTreePrompt: StateFlow<Boolean> = _showTreePrompt.asStateFlow()

    private val streamOptions = SensorRepository.StreamOptions()
    private var timeline: List<TimelineEntry> = emptyList()
    private var currentIndex = 0
    private var playbackJob: Job? = null
    private var ecoPointsJob: Job? = null
    private var baselineCaptured = false
    private var treePromptAcknowledged = false
    private var lastEcoSteps = 0
    private var baselineSteps = 0
    private var pointsAwardedFromSteps = 0
    private var currentUserId: String? = null
    private var accumulatedActiveMillis: Long = 0L
    private var activeSessionStart: Long? = null

    companion object {
        private const val TREE_THRESHOLD = 1_000
        private const val STEPS_PER_POINT = 100
    }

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
            lastEcoSteps = firstEntry.metrics.steps
        }
    }

    fun onUserChanged(user: User?) {
        val newUserId = user?.uid
        if (currentUserId == newUserId) return

        currentUserId = newUserId
        ecoPointsJob?.cancel()
        baselineCaptured = false
        treePromptAcknowledged = false

        pointsAwardedFromSteps = 0
        _showTreePrompt.value = false
        _ecoPoints.value = 0
        _ecoPointsBaseline.value = 0

        if (newUserId == null) {
            _metrics.value = LiveMetrics()
            lastEcoSteps = 0
            baselineSteps = 0
            accumulatedActiveMillis = 0L
            activeSessionStart = null
            return
        }

        viewModelScope.launch {
            snapshotRepository.load(newUserId)?.let { stored ->
                _metrics.value = stored
                accumulatedActiveMillis = stored.activeMillis
                activeSessionStart = null
                lastEcoSteps = stored.steps
                baselineSteps = stored.steps
                pointsAwardedFromSteps = 0
                currentIndex = timeline.indexOfFirst { it.metrics.steps > stored.steps }
                if (currentIndex < 0) {
                    currentIndex = timeline.size
                }
            } ?: run {
                currentIndex = 0
                accumulatedActiveMillis = 0L
                activeSessionStart = null
                lastEcoSteps = _metrics.value.steps
                baselineSteps = lastEcoSteps
                pointsAwardedFromSteps = 0
                _metrics.value = _metrics.value.copy(activeMillis = accumulatedActiveMillis)
            }
        }

        ecoPointsJob = viewModelScope.launch {
            ecoPointsRepository.ensureSeed(newUserId)
            ecoPointsRepository.ecoPointsFlow(newUserId).collect { points ->
                if (!baselineCaptured || points < _ecoPointsBaseline.value) {
                    _ecoPointsBaseline.value = points
                    baselineCaptured = true
                }
                val previous = _ecoPoints.value
                _ecoPoints.value = points
                if (points < TREE_THRESHOLD) {
                    treePromptAcknowledged = false
                    if (_showTreePrompt.value) {
                        _showTreePrompt.value = false
                    }
                } else if (!treePromptAcknowledged && previous < TREE_THRESHOLD) {
                    _showTreePrompt.value = true
                }
            }
        }
    }

    fun startSimulation() {
        if (_isPlaying.value || timeline.isEmpty()) return
        _isPlaying.value = true
        lastEcoSteps = _metrics.value.steps
        activeSessionStart = activeSessionStart ?: System.currentTimeMillis()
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

                    val metricsWithActive = entry.metrics.copy(activeMillis = currentActiveMillis())
                    _metrics.value = metricsWithActive
                    handleEcoPointsProgress(metricsWithActive)
                    currentIndex = index + 1
                    index = currentIndex
                }
                finishedNaturally = true
            } catch (_: CancellationException) {
                // Paused or stopped; keep currentIndex for resume.
            } finally {
                if (finishedNaturally) {
                    val totalActive = finalizeActiveSession()
                    updateMetricsActive(totalActive)
                    currentUserId?.let { userId ->
                        val metrics = _metrics.value
                        viewModelScope.launch {
                            snapshotRepository.save(userId, metrics)
                        }
                    }
                    currentIndex = 0
                    _isPlaying.value = false
                    timeline.firstOrNull()?.metrics?.let {
                        lastEcoSteps = it.steps
                    }
                }
            }
        }
    }

    fun pauseSimulation() {
        if (!_isPlaying.value) return
        _isPlaying.value = false
        playbackJob?.cancel()
        playbackJob = null

        val totalActive = finalizeActiveSession()
        updateMetricsActive(totalActive)

        currentUserId?.let { userId ->
            val metrics = _metrics.value
            viewModelScope.launch {
                snapshotRepository.save(userId, metrics)
            }
        }
    }

    fun dismissTreePrompt() {
        treePromptAcknowledged = true
        _showTreePrompt.value = false
    }

    private fun currentActiveMillis(): Long {
        val session = activeSessionStart?.let { System.currentTimeMillis() - it } ?: 0L
        return accumulatedActiveMillis + session
    }

    private fun finalizeActiveSession(): Long {
        val start = activeSessionStart ?: return accumulatedActiveMillis
        accumulatedActiveMillis += System.currentTimeMillis() - start
        activeSessionStart = null
        return accumulatedActiveMillis
    }

    private fun updateMetricsActive(activeMillis: Long) {
        _metrics.value = _metrics.value.copy(activeMillis = activeMillis)
    }

    private suspend fun handleEcoPointsProgress(metrics: LiveMetrics) {
        val userId = currentUserId ?: return
        val effectiveSteps = (metrics.steps - baselineSteps).coerceAtLeast(0)
        val targetPoints = effectiveSteps / STEPS_PER_POINT
        val deltaPoints = targetPoints - pointsAwardedFromSteps
        if (deltaPoints > 0) {
            ecoPointsRepository.adjustEcoPoints(userId, deltaPoints)
            pointsAwardedFromSteps += deltaPoints
        }
        lastEcoSteps = metrics.steps
        snapshotRepository.save(userId, metrics)
    }
}








