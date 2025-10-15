package com.example.fit5046assignment

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.fit5046assignment.components.ScreenHeader
import java.io.BufferedReader
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun PlanHistoryScreen() {
    var showHistory by remember { mutableStateOf(false) }
    var showPlan by remember { mutableStateOf(false) }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(title = "Plan / History")

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Plan & History",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                PrimaryLargeButton(
                    text = "Create / Manage Plan",
                    onClick = { showPlan = true }
                )

                PrimaryLargeButton(
                    text = "View History",
                    onClick = { showHistory = true }
                )
            }
        }
    }

    if (showPlan) {
        PlanDialog(onDismiss = { showPlan = false })
    }

    if (showHistory) {
        HistoryDialog(onDismiss = { showHistory = false })
    }
}

@Composable
private fun PrimaryLargeButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .width(240.dp)
            .height(120.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PlanDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Create / Manage Plan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "This section is under development. You will soon be able to create or edit walking plans.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    )
}

@Composable
private fun HistoryDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val entries = remember { loadHistoryRecords(context).take(5) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Past 5 Days Progress",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(entries) { entry ->
                        HistoryCard(entry)
                    }
                }
            }
        }
    )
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = entry.label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.weight(1f))
                Surface(
                    color = if (reached) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.small,
                    tonalElevation = 1.dp
                ) {
                    Text(
                        text = if (reached) "Goal Reached" else "$percent%",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (reached) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Distance",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { progress.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = String.format(Locale.getDefault(), "%.2f km", entry.distanceKm),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = String.format(Locale.getDefault(), "/ %.2f km", entry.distanceGoalKm),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun loadHistoryRecords(
    context: Context,
    assetName: String = "history.csv",
    goalDistanceKm: Double = 5.0
): List<HistoryEntry> {
    return runCatching {
        context.assets.open(assetName).use { input ->
            BufferedReader(InputStreamReader(input)).useLines { lines ->
                lines
                    .drop(1)
                    .mapNotNull { parseHistoryLine(it, goalDistanceKm) }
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
    val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val formatter = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
    return runCatching {
        val date = parser.parse(raw)
        if (date != null) formatter.format(date) else raw
    }.getOrElse { raw }
}

