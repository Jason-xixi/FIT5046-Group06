package com.example.fit5046assignment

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.fit5046assignment.components.ScreenHeader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Calendar

private data class DayPlan(
    val dateMillis: Long,
    var stepsGoal: Int,
    val stepsActual: Int
)

@Composable
fun PlanHistoryScreen() {
    val currentMonday = remember { mondayOfWeek(System.currentTimeMillis()) }
    val minMonday = remember { shiftWeek(currentMonday, -1) }
    val maxMonday = remember { shiftWeek(currentMonday, +1) }
    val startOfToday = remember { startOfTodayMillis() }

    var monday by remember { mutableStateOf(currentMonday) }
    var days by remember(monday) { mutableStateOf(generateWeek(monday)) }

    var editing by remember { mutableStateOf<DayPlan?>(null) }
    var tmpGoal by remember { mutableStateOf("") }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(title = "Plan / History")

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { monday = shiftWeek(monday, -1) },
                        enabled = monday > minMonday
                    ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous Week") }

                    Text(
                        text = "${fmtRange(days.first().dateMillis)} — ${fmtRange(days.last().dateMillis)}",
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    IconButton(
                        onClick = { monday = shiftWeek(monday, +1) },
                        enabled = monday < maxMonday
                    ) { Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next Week") }
                }

                Spacer(Modifier.height(12.dp))

                Card {
                    Text(
                        text = "Set a daily steps goal. Status is based only on steps.",
                        modifier = Modifier.padding(14.dp),
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Spacer(Modifier.height(12.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(days) { day ->
                        val canEdit = day.dateMillis >= startOfToday
                        DayRow(
                            day = day,
                            canEdit = canEdit,
                            onEdit = {
                                editing = day
                                tmpGoal = day.stepsGoal.toString()
                            }
                        )
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                }
            }
        }

        if (editing != null) {
            AlertDialog(
                onDismissRequest = { editing = null },
                confirmButton = {
                    TextButton(onClick = {
                        val newGoal = tmpGoal.toIntOrNull()
                        if (newGoal != null && newGoal > 0) editing!!.stepsGoal = newGoal
                        editing = null
                    }) { Text("Save") }
                },
                dismissButton = { TextButton(onClick = { editing = null }) { Text("Cancel") } },
                title = { Text("Edit Steps Goal") },
                text = {
                    OutlinedTextField(
                        value = tmpGoal,
                        onValueChange = { tmpGoal = it },
                        label = { Text("Steps goal") },
                        singleLine = true
                    )
                }
            )
        }
    }
}

@Composable
private fun DayRow(day: DayPlan, canEdit: Boolean, onEdit: () -> Unit) {
    val progress = (day.stepsActual.toFloat() / day.stepsGoal).coerceIn(0f, 1f)
    val percent = (progress * 100).toInt()
    val reached = percent >= 100

    Card {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${fmtWeekday(day.dateMillis)}, ${fmtMd(day.dateMillis)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.weight(1f))
                AssistChip(onClick = {}, label = { Text(if (reached) "Goal Reached" else "$percent%") })
            }

            Spacer(Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Steps", modifier = Modifier.width(64.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("$percent%", fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = "${day.stepsActual} / ${day.stepsGoal}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = onEdit, enabled = canEdit) { Text("Edit Goal") }
        }
    }
}

private fun startOfTodayMillis(): Long =
    Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

private fun mondayOfWeek(timeMillis: Long): Long {
    val c = Calendar.getInstance().apply { timeInMillis = timeMillis; setHMSMZero() }
    val dow = c.get(Calendar.DAY_OF_WEEK)
    val delta = when (dow) {
        Calendar.MONDAY -> 0
        Calendar.SUNDAY -> -6
        else -> Calendar.MONDAY - dow
    }
    c.add(Calendar.DAY_OF_MONTH, delta)
    return c.timeInMillis
}

private fun shiftWeek(mondayMillis: Long, deltaWeeks: Int): Long =
    Calendar.getInstance().apply { timeInMillis = mondayMillis; add(Calendar.DAY_OF_MONTH, deltaWeeks * 7) }.timeInMillis

private fun Calendar.setHMSMZero() {
    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
}

private fun generateWeek(mondayMillis: Long): List<DayPlan> {
    val actuals = listOf(9200, 11500, 7800, 12300, 8500, 2847, 6000)
    val c = Calendar.getInstance().apply { timeInMillis = mondayMillis }
    return (0 until 7).map { i ->
        DayPlan(dateMillis = c.timeInMillis, stepsGoal = 10_000, stepsActual = actuals[i % actuals.size]).also {
            c.add(Calendar.DAY_OF_MONTH, 1)
        }
    }
}

private fun fmtMd(millis: Long) = SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(millis))
private fun fmtWeekday(millis: Long) = SimpleDateFormat("EEE", Locale.getDefault()).format(Date(millis))
private fun fmtRange(millis: Long) = SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(millis))
