package com.example.fit5046assignment

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import android.graphics.Color as AndroidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.fit5046assignment.components.ScreenHeader
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.utils.ColorTemplate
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
            fontSize = 18.sp,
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
                HistoryBarChart(entries)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    entries.forEach { entry ->
                        HistoryListItem(entry)
                    }
                }
            }
        }
    )
}

data class HistoryRecord(
    val label: String,
    val steps: Int,
    val distanceKm: Double,
    val calories: Double,
    val activeMinutes: Int
)

@Composable
private fun HistoryBarChart(entries: List<HistoryRecord>) {
    val barEntries = entries.mapIndexed { index, record ->
        BarEntry(index.toFloat(), record.steps.toFloat())
    }

    val dataSet = BarDataSet(barEntries, "Steps").apply {
        colors = ColorTemplate.MATERIAL_COLORS.toList()
        valueTextColor = AndroidColor.BLACK
        valueTextSize = 12f
    }

    val barData = BarData(dataSet)
    barData.barWidth = 0.5f

    AndroidView(
        factory = { context ->
            BarChart(context).apply {
                data = barData
                description.isEnabled = false
                axisLeft.axisMinimum = 0f
                axisRight.isEnabled = false
                setFitBars(true)
                xAxis.position = XAxis.XAxisPosition.BOTTOM
                xAxis.granularity = 1f
                xAxis.setDrawGridLines(false)
                xAxis.valueFormatter = IndexAxisValueFormatter(entries.map { it.label })
                legend.isEnabled = false
                animateY(800)
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
    )
}

@Composable
private fun HistoryListItem(entry: HistoryRecord) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = entry.label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("Steps: ${entry.steps}", style = MaterialTheme.typography.bodyMedium)
            Text(
                text = String.format(Locale.getDefault(), "Distance: %.2f km", entry.distanceKm),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = String.format(Locale.getDefault(), "Calories: %.0f cal", entry.calories),
                style = MaterialTheme.typography.bodyMedium
            )
            Text("Active Minutes: ${entry.activeMinutes}", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private fun loadHistoryRecords(
    context: Context,
    assetName: String = "history.csv"
): List<HistoryRecord> {
    return runCatching {
        context.assets.open(assetName).use { input ->
            BufferedReader(InputStreamReader(input)).useLines { lines ->
                lines
                    .drop(1)
                    .mapNotNull { parseHistoryLine(it) }
                    .toList()
            }
        }
    }.getOrElse { emptyList() }
}

private fun parseHistoryLine(line: String): HistoryRecord? {
    if (line.isBlank()) return null
    val columns = line.split(",", ";", "\t")
    if (columns.size < 5) return null

    val dateRaw = columns[0].trim()
    val steps = columns[1].trim().toIntOrNull() ?: return null
    val distance = columns[2].trim().toDoubleOrNull() ?: return null
    val calories = columns[3].trim().toDoubleOrNull() ?: return null
    val active = columns[4].trim().toIntOrNull() ?: return null

    val label = formatHistoryLabel(dateRaw)

    return HistoryRecord(
        label = label,
        steps = steps,
        distanceKm = distance,
        calories = calories,
        activeMinutes = active
    )
}

private fun formatHistoryLabel(raw: String): String {
    val parser = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val formatter = SimpleDateFormat("EEE", Locale.getDefault())
    return runCatching {
        val date = parser.parse(raw)
        if (date != null) formatter.format(date) else raw
    }.getOrElse { raw }
}

