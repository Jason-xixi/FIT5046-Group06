package com.example.fit5046assignment

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fit5046assignment.sensors.CsvSensors
import com.example.fit5046assignment.sensors.CsvSensors.LiveMetrics
import kotlin.math.min

@Composable
fun DashboardScreen() {
    val context = LocalContext.current
    val metricsFlow = remember(context) {
        CsvSensors.metricsFlow(
            context = context,
            speed = 10.0,
            loop = true,
            userHeightCm = 170,
            userWeightKg = 70
        )
    }
    val metrics by metricsFlow.collectAsState(initial = LiveMetrics())

    val steps = metrics.steps
    val goal = 10_000f
    val distanceKm = metrics.distanceKm
    val calories = metrics.calories.toInt()
    val activeMin = metrics.activeMinutes
    val ecoPoints = (metrics.calories * 0.5).toInt()
    val ecoDeltaToday = (metrics.calories * 0.1).toInt()

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                // avoid being covered by gesture bar / bottom nav area
                .navigationBarsPadding()
                .padding(bottom = 72.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Center title like "Tree Store"
            Text(
                text = "Home",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            // EcoPoints: value left, "+x today" right
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("EcoPoints", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            ecoPoints.toString(),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "+$ecoDeltaToday today",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Today's View: donut only (locked to Steps)
            Card {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Today's View", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))

                    StepsDonut(
                        steps = steps,
                        goal = goal,
                        sizeDp = 240.dp,
                        ringWidth = 20.dp,
                        trackColor = MaterialTheme.colorScheme.primaryContainer,
                        progressColor = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // 2×2 stat grid with icons
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StatCard(
                        icon = { Icon(Icons.AutoMirrored.Filled.DirectionsWalk, contentDescription = "Steps") },
                        title = "Steps",
                        value = steps.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        icon = { Icon(Icons.Filled.Place, contentDescription = "Distance") },
                        title = "Distance",
                        value = String.format("%.2f km", distanceKm),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StatCard(
                        icon = { Icon(Icons.Filled.LocalFireDepartment, contentDescription = "Calories") },
                        title = "Calories",
                        value = "$calories cal",
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        icon = { Icon(Icons.Filled.AccessTime, contentDescription = "Active Time") },
                        title = "Active Time",
                        value = "$activeMin min",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // extra bottom space so the last row never feels cramped near bottom bar
            Spacer(Modifier.height(24.dp))
            // also respect system gesture bar height if present
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        }
    }
}

/** Donut chart locked to Steps. */
@Composable
private fun StepsDonut(
    steps: Int,
    goal: Float,
    sizeDp: Dp,
    ringWidth: Dp,
    trackColor: Color,
    progressColor: Color
) {
    val progress = (steps / goal).coerceIn(0f, 1f)

    Box(modifier = Modifier.size(sizeDp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // use Canvas size (px)
            val diameter = min(size.width, size.height)
            val stroke = Stroke(width = ringWidth.toPx(), cap = StrokeCap.Round)
            val half = stroke.width / 2
            val arcSize = Size(
                width = diameter - stroke.width,
                height = diameter - stroke.width
            )
            val topLeft = Offset(half, half)
            val startAngle = -90f

            // Track
            drawArc(
                color = trackColor,
                startAngle = startAngle,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = stroke
            )
            // Progress
            drawArc(
                color = progressColor,
                startAngle = startAngle,
                sweepAngle = 360f * progress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = stroke
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(steps.toString(), fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Text("Steps", style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun StatCard(
    icon: @Composable () -> Unit,
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) { icon() }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
