package au.monash.health2earth.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

/* ---------------- Data models ---------------- */

private data class DayPlan(
    val dateMillis: Long,
    var stepsGoal: Int,
    var distanceGoalKm: Float,
    var caloriesGoal: Int,
    var activeGoalMin: Int,

    var stepsActual: Int,
    var distanceActualKm: Float,
    var caloriesActual: Int,
    var activeActualMin: Int,

    var done: Boolean = false
)

private data class WeekBlock(val startOfWeekMillis: Long, val days: List<DayPlan>)

/* ---------------- Top level screen ---------------- */

@Composable
fun PlanHistoryScreen() {
    val borderColor = Color(0xFFDCE7DE)
    val greenContainer = MaterialTheme.colorScheme.primaryContainer

    var startOfWeek by remember { mutableStateOf(getThisMondayMillis()) }
    var week by remember(startOfWeek) { mutableStateOf(generateWeek(startOfWeek)) }

    // Dialog state hoisted here
    var editingDay by remember { mutableStateOf<DayPlan?>(null) }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

            WeekHeader(
                week = week,
                onPrev = { startOfWeek = shiftWeek(startOfWeek, -1) },
                onNext = { startOfWeek = shiftWeek(startOfWeek, 1) }
            )

            Spacer(Modifier.height(12.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = greenContainer),
                border = BorderStroke(1.dp, borderColor),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    "Plan your goals for Steps • Distance • Calories • Active Time. Tap Edit to set goals, Done to mark completion.",
                    modifier = Modifier.padding(14.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(week.days) { day ->
                    DayRow(
                        day = day,
                        borderColor = borderColor,
                        onEdit = { editingDay = day },
                        onToggleDone = { day.done = !day.done }
                    )
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
        }

        // Show dialog inside composition when needed
        editingDay?.let { day ->
            EditGoalsDialog(
                day = day,
                onSave = { newSteps, newDist, newCal, newAct ->
                    day.stepsGoal = newSteps
                    day.distanceGoalKm = newDist
                    day.caloriesGoal = newCal
                    day.activeGoalMin = newAct
                    editingDay = null
                },
                onDismiss = { editingDay = null }
            )
        }
    }
}

/* ---------------- UI pieces ---------------- */

@Composable
private fun WeekHeader(week: WeekBlock, onPrev: () -> Unit, onNext: () -> Unit) {
    val endMillis = week.days.last().dateMillis
    val title = "${formatDate(week.startOfWeekMillis)}  —  ${formatDate(endMillis)}"

    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onPrev) { Icon(Icons.Filled.ArrowBack, contentDescription = "Previous week") }
        Text(
            title,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        IconButton(onClick = onNext) { Icon(Icons.Filled.ArrowForward, contentDescription = "Next week") }
    }
}

@Composable
private fun DayRow(
    day: DayPlan,
    borderColor: Color,
    onEdit: () -> Unit,
    onToggleDone: () -> Unit
) {
    val goal = max(1, day.stepsGoal)
    val ratio = min(1f, day.stepsActual.toFloat() / goal.toFloat())
    val percent = (ratio * 100).toInt()
    val label = when {
        percent >= 100 -> "Goal Reached!"
        percent >= 80 -> "Almost There"
        else -> "Keep Going"
    }

    Card(
        border = BorderStroke(1.dp, borderColor),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${weekdayShort(day.dateMillis)}, ${monthDay(day.dateMillis)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.weight(1f))

                // Use BorderStroke for widest compatibility
                AssistChip(
                    onClick = {},
                    label = { Text(label) },
                    border = BorderStroke(
                        1.dp,
                        when {
                            percent >= 100 -> MaterialTheme.colorScheme.primary
                            percent >= 80 -> MaterialTheme.colorScheme.outline
                            else -> Color(0xFFD32F2F)
                        }
                    ),
                    colors = AssistChipDefaults.assistChipColors(
                        labelColor = when {
                            percent >= 100 -> MaterialTheme.colorScheme.primary
                            percent >= 80 -> MaterialTheme.colorScheme.onSurfaceVariant
                            else -> Color(0xFFD32F2F)
                        }
                    )
                )
            }

            Spacer(Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Steps", modifier = Modifier.width(64.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(8.dp))
                )
                Spacer(Modifier.width(8.dp))
                Text("$percent%", fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(8.dp))

            StatLine("Steps", day.stepsActual.toString(), "/ ${day.stepsGoal}")
            StatLine("Distance", "%.2f".format(day.distanceActualKm), " / ${day.distanceGoalKm} km")
            StatLine("Calories", day.caloriesActual.toString(), " / ${day.caloriesGoal}")
            StatLine("Active", "${day.activeActualMin} min", " / ${day.activeGoalMin} min")

            val points = day.stepsActual / 100
            Spacer(Modifier.height(6.dp))
            Text("Points: $points", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)

            Spacer(Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = onEdit, shape = RoundedCornerShape(12.dp)) { Text("Edit") }
                Spacer(Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = onToggleDone,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (day.done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                        contentColor = if (day.done) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    if (day.done) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Done")
                    } else {
                        Text("Mark as Done")
                    }
                }
            }
        }
    }
}

@Composable
private fun StatLine(label: String, actual: String, goal: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
        Text(label, modifier = Modifier.width(80.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(4.dp))
        Text(actual, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.width(4.dp))
        Text(goal, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/* ---------------- Edit dialog (non-click callback, true composable) ---------------- */

@Composable
private fun EditGoalsDialog(
    day: DayPlan,
    onSave: (steps: Int, distKm: Float, cal: Int, activeMin: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var gSteps by remember { mutableStateOf(day.stepsGoal.toString()) }
    var gDist by remember { mutableStateOf(day.distanceGoalKm.toString()) }
    var gCal by remember { mutableStateOf(day.caloriesGoal.toString()) }
    var gAct by remember { mutableStateOf(day.activeGoalMin.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                val steps = gSteps.toIntOrNull() ?: day.stepsGoal
                val dist = gDist.toFloatOrNull() ?: day.distanceGoalKm
                val cal = gCal.toIntOrNull() ?: day.caloriesGoal
                val act = gAct.toIntOrNull() ?: day.activeGoalMin
                onSave(steps, dist, cal, act)
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("Edit Goals (${weekdayShort(day.dateMillis)})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = gSteps, onValueChange = { gSteps = it }, label = { Text("Steps") }, singleLine = true)
                OutlinedTextField(value = gDist, onValueChange = { gDist = it }, label = { Text("Distance (km)") }, singleLine = true)
                OutlinedTextField(value = gCal, onValueChange = { gCal = it }, label = { Text("Calories") }, singleLine = true)
                OutlinedTextField(value = gAct, onValueChange = { gAct = it }, label = { Text("Active (min)") }, singleLine = true)
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}

/* ---------------- Date helpers ---------------- */

private fun getThisMondayMillis(): Long {
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
    val dow = cal.get(Calendar.DAY_OF_WEEK)
    val offsetToMon = when (dow) {
        Calendar.MONDAY -> 0
        Calendar.SUNDAY -> -6
        else -> Calendar.MONDAY - dow
    }
    cal.add(Calendar.DAY_OF_MONTH, offsetToMon)
    return cal.timeInMillis
}

private fun shiftWeek(mondayMillis: Long, deltaWeeks: Int): Long {
    val cal = Calendar.getInstance()
    cal.timeInMillis = mondayMillis
    cal.add(Calendar.DAY_OF_MONTH, deltaWeeks * 7)
    return cal.timeInMillis
}

private fun generateWeek(startOfWeekMillis: Long): WeekBlock {
    val days = mutableListOf<DayPlan>()
    val cal = Calendar.getInstance()
    cal.timeInMillis = startOfWeekMillis

    repeat(7) { idx ->
        val date = cal.timeInMillis

        val baseSteps = listOf(9200, 11500, 7800, 12300, 8500, 2847, 6000)[idx % 7]
        val goalSteps = 10_000

        val distanceKmActual = baseSteps * 0.0008f
        val caloriesActual = (baseSteps * 0.04f).toInt()
        val activeMinActual = (baseSteps / 120).coerceAtLeast(20)

        days += DayPlan(
            dateMillis = date,
            stepsGoal = goalSteps,
            distanceGoalKm = 8.0f,
            caloriesGoal = 500,
            activeGoalMin = 60,
            stepsActual = baseSteps,
            distanceActualKm = distanceKmActual,
            caloriesActual = caloriesActual,
            activeActualMin = activeMinActual,
            done = baseSteps >= goalSteps
        )
        cal.add(Calendar.DAY_OF_MONTH, 1)
    }
    return WeekBlock(startOfWeekMillis, days)
}

private val dfMd = SimpleDateFormat("MMM d", Locale.getDefault())
private val dfShort = SimpleDateFormat("EEE", Locale.getDefault())

private fun formatDate(millis: Long) = dfMd.format(Date(millis))
private fun weekdayShort(millis: Long) = dfShort.format(Date(millis))
private fun monthDay(millis: Long) = dfMd.format(Date(millis))
