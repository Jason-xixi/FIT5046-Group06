package com.example.fit5046assignment

import android.content.Context
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.fit5046assignment.components.ScreenHeader
import com.example.fit5046assignment.data.User
import com.example.fit5046assignment.data.dashboard.DashboardSnapshotRepository
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.utils.ColorTemplate
import java.io.BufferedReader
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import com.example.fit5046assignment.sensors.LiveMetrics

@Composable
fun HistoryScreen(currentUser: User? = null) {
    val context = LocalContext.current
    val baseEntries = remember { loadHistoryRecords(context) }
    val snapshotRepository = remember(context) { DashboardSnapshotRepository(context) }
    var liveMetrics by remember { mutableStateOf<LiveMetrics?>(null) }

    LaunchedEffect(currentUser?.uid) {
        liveMetrics = null
        val userId = currentUser?.uid ?: return@LaunchedEffect
        snapshotRepository.snapshotFlow(userId).collect { metrics ->
            liveMetrics = metrics
        }
    }

    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)
    val entries = remember(baseEntries, liveMetrics, today) {
        val windowEntries = ensureFiveDayWindow(baseEntries, today, zone)
        mergeHistoryWithLiveMetrics(windowEntries, liveMetrics)
    }
    var selectedIndex by remember(entries) { mutableStateOf((entries.size - 1).coerceAtLeast(0)) }

    LaunchedEffect(entries) {
        if (selectedIndex >= entries.size) {
            selectedIndex = (entries.size - 1).coerceAtLeast(0)
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(title = "History")

            if (entries.isEmpty()) {
                EmptyHistoryState()
            } else {
                val selectedEntry = entries.getOrNull(selectedIndex) ?: entries.last()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Past 5 Days Overview",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    DateSelector(
                        entries = entries,
                        selectedIndex = selectedIndex,
                        onSelected = { selectedIndex = it }
                    )
                    HistoryChart(entry = selectedEntry)
                    HistoryCard(entry = selectedEntry)
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
private fun EmptyHistoryState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "No history yet",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Once you start tracking activity, your last five days will appear here.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private data class HistoryEntry(
    val label: String,
    val shortLabel: String,
    val steps: Int,
    val distanceKm: Double,
    val caloriesBurned: Double,
    val activeMinutes: Int,
    val timestampMs: Long
)

@Composable
private fun DateSelector(
    entries: List<HistoryEntry>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit
) {
    val scrollState = rememberScrollState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        entries.forEachIndexed { index, entry ->
            FilterChip(
                selected = index == selectedIndex,
                onClick = { onSelected(index) },
                label = {
                    Text(text = entry.shortLabel)
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}

@Composable
private fun HistoryChart(entry: HistoryEntry) {
    val bars = remember(entry) { entry.metricBars() }
    val labels = remember(bars) { bars.map { it.label } }
    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp),
        factory = { context ->
            BarChart(context).apply {
                description.isEnabled = false
                legend.isEnabled = false
                axisRight.isEnabled = false
                axisLeft.isEnabled = false
                xAxis.position = XAxis.XAxisPosition.BOTTOM
                xAxis.setDrawGridLines(false)
                xAxis.granularity = 1f
                axisLeft.axisMinimum = 0f
                xAxis.valueFormatter = IndexAxisValueFormatter(labels)
                setScaleEnabled(false)
                animateY(600)
            }
        },
        update = { chart ->
            val barEntries = bars.mapIndexed { index, bar ->
                BarEntry(index.toFloat(), bar.normalizedValue, bar.displayValue)
            }
            val dataSet = BarDataSet(barEntries, entry.label).apply {
                colors = ColorTemplate.COLORFUL_COLORS.toList()
                valueTextSize = 12f
                valueFormatter = object : ValueFormatter() {
                    override fun getBarLabel(barEntry: BarEntry?): String {
                        return barEntry?.data as? String ?: ""
                    }
                }
            }
            val barData = BarData(dataSet).apply {
                barWidth = 0.6f
            }
            chart.data = barData
            chart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
            chart.invalidate()
        }
    )
}

private data class MetricBar(
    val label: String,
    val normalizedValue: Float,
    val displayValue: String
)

private fun HistoryEntry.metricBars(): List<MetricBar> {
    data class MetricRaw(
        val label: String,
        val rawValue: Double,
        val scale: Double,
        val display: String
    )

    val metrics = listOf(
        MetricRaw(
            label = "Steps",
            rawValue = steps.toDouble(),
            scale = 1_000.0,
            display = String.format(Locale.getDefault(), "%,d steps", steps)
        ),
        MetricRaw(
            label = "Distance",
            rawValue = distanceKm,
            scale = 1.0,
            display = String.format(Locale.getDefault(), "%.2f km", distanceKm)
        ),
        MetricRaw(
            label = "Calories",
            rawValue = caloriesBurned,
            scale = 50.0,
            display = String.format(Locale.getDefault(), "%.0f kcal", caloriesBurned)
        ),
        MetricRaw(
            label = "Active",
            rawValue = activeMinutes.toDouble(),
            scale = 10.0,
            display = String.format(Locale.getDefault(), "%d min", activeMinutes)
        )
    )

    val scaledValues = metrics.map { it.rawValue / it.scale }
    val maxScaled = scaledValues.maxOrNull()?.takeIf { it > 0 } ?: 1.0

    return metrics.mapIndexed { index, metric ->
        val normalized = (scaledValues[index] / maxScaled).coerceIn(0.0, 1.0).toFloat()
        MetricBar(
            label = metric.label,
            normalizedValue = normalized,
            displayValue = metric.display
        )
    }
}

@Composable
private fun HistoryCard(entry: HistoryEntry) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = entry.label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(12.dp))
            StatRow(
                label = "Steps",
                value = String.format(Locale.getDefault(), "%,d", entry.steps)
            )
            StatRow(
                label = "Distance",
                value = String.format(Locale.getDefault(), "%.2f km", entry.distanceKm)
            )
            StatRow(
                label = "Calories burned",
                value = String.format(Locale.getDefault(), "%.0f kcal", entry.caloriesBurned)
            )
            StatRow(
                label = "Active minutes",
                value = "${entry.activeMinutes} min"
            )
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private val inputDateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply { isLenient = false }
private val fullLabelFormat = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
private val shortLabelFormat = SimpleDateFormat("MMM d", Locale.getDefault())

private fun loadHistoryRecords(
    context: Context,
    assetName: String = "History.csv"
): List<HistoryEntry> {
    return runCatching {
        context.assets.open(assetName).use { input ->
            BufferedReader(InputStreamReader(input)).useLines { lines ->
                val parsed = lines
                    .drop(1)
                    .mapNotNull { parseHistoryLine(it) }
                    .sortedBy { it.timestampMs }
                    .toList()

                parsed
            }
        }
    }.getOrElse { emptyList() }
}

private fun ensureFiveDayWindow(
    entries: List<HistoryEntry>,
    today: LocalDate,
    zone: ZoneId
): List<HistoryEntry> {
    val entryMap = entries.associateBy {
        Instant.ofEpochMilli(it.timestampMs).atZone(zone).toLocalDate()
    }

    return (4 downTo 0).map { daysBack ->
        val date = today.minusDays(daysBack.toLong())
        val instant = date.atStartOfDay(zone).toInstant()
        val dateForFormat = Date.from(instant)
        val normalizedBase = entryMap[date]?.copy(
            label = fullLabelFormat.format(dateForFormat),
            shortLabel = shortLabelFormat.format(dateForFormat),
            timestampMs = instant.toEpochMilli()
        ) ?: HistoryEntry(
            label = fullLabelFormat.format(dateForFormat),
            shortLabel = shortLabelFormat.format(dateForFormat),
            steps = 0,
            distanceKm = 0.0,
            caloriesBurned = 0.0,
            activeMinutes = 0,
            timestampMs = instant.toEpochMilli()
        )
        normalizedBase
    }
}

private fun mergeHistoryWithLiveMetrics(
    baseEntries: List<HistoryEntry>,
    metrics: LiveMetrics?
): List<HistoryEntry> {
    if (baseEntries.isEmpty() || metrics == null) return baseEntries
    val anchor = baseEntries.last()
    val activeMinutes = TimeUnit.MILLISECONDS.toMinutes(metrics.activeMillis).toInt()
    val updatedEntry = anchor.copy(
        steps = metrics.steps,
        distanceKm = metrics.distanceKm,
        caloriesBurned = calculateCalories(metrics.steps, metrics.distanceKm),
        activeMinutes = activeMinutes
    )
    return baseEntries.dropLast(1) + updatedEntry
}

private fun parseHistoryLine(line: String): HistoryEntry? {
    if (line.isBlank()) return null
    val columns = line.split(',', ';', '\t')
    if (columns.size < 5) return null

    val date = inputDateFormat.parse(columns[0].trim()) ?: return null
    val steps = columns[1].trim().toIntOrNull() ?: return null
    val distanceKm = columns[2].trim().toDoubleOrNull() ?: return null
    val calories = columns[3].trim().toDoubleOrNull() ?: return null
    val activeMinutes = columns[4].trim().toIntOrNull() ?: return null

    return HistoryEntry(
        label = fullLabelFormat.format(date),
        shortLabel = shortLabelFormat.format(date),
        steps = steps,
        distanceKm = distanceKm,
        caloriesBurned = calories,
        activeMinutes = activeMinutes,
        timestampMs = date.time
    )
}




