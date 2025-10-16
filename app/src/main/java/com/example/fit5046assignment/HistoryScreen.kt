package com.example.fit5046assignment

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.fit5046assignment.components.ScreenHeader
import java.io.BufferedReader
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun HistoryScreen() {
    val context = LocalContext.current
    val entries = remember { loadHistoryRecords(context) }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(title = "History")

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "Past 5 Days Progress",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                items(entries) { entry ->
                    HistoryCard(entry)
                }
                item { Spacer(modifier = Modifier.height(32.dp)) }
            }
        }
    }
}

private data class HistoryEntry(
    val label: String,
    val distanceGoalKm: Double,
    val distanceKm: Double
)

@Composable
private fun HistoryCard(entry: HistoryEntry) {
    val progress = (entry.distanceKm / entry.distanceGoalKm).coerceIn(0.0, 1.0)
    val percent = (progress * 100).toInt()
    val reached = percent >= 100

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
            Text(
                text = if (reached) "Goal reached!" else "$percent% of daily distance goal",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            val distanceLabel = String.format(Locale.getDefault(), "%.2f km", entry.distanceKm)
            val goalLabel = String.format(Locale.getDefault(), "%.2f km", entry.distanceGoalKm)
            Text(
                text = "$distanceLabel / $goalLabel",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private fun loadHistoryRecords(
    context: Context,
    assetName: String = "History.csv",
    goalDistanceKm: Double = 5.0
): List<HistoryEntry> {
    return runCatching {
        context.assets.open(assetName).use { input ->
            BufferedReader(InputStreamReader(input)).useLines { lines ->
                lines
                    .drop(1)
                    .mapNotNull { parseHistoryLine(it, goalDistanceKm) }
                    .take(5)
                    .toList()
            }
        }
    }.getOrElse { emptyList() }
}

private fun parseHistoryLine(line: String, goalDistanceKm: Double): HistoryEntry? {
    if (line.isBlank()) return null
    val columns = line.split(',', ';', '\t')
    if (columns.size < 3) return null

    val dateRaw = columns[0].trim()
    val distanceKm = columns[2].trim().toDoubleOrNull() ?: return null
    val label = formatHistoryLabel(dateRaw)

    return HistoryEntry(
        label = label,
        distanceGoalKm = goalDistanceKm,
        distanceKm = distanceKm
    )
}

private fun formatHistoryLabel(raw: String): String {
    val parser = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val formatter = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
    return runCatching {
        val date = parser.parse(raw)
        if (date != null) formatter.format(date) else raw
    }.getOrElse { raw }
}
