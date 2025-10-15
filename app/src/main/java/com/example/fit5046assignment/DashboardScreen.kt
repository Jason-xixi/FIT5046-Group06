package com.example.fit5046assignment

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fit5046assignment.components.ScreenHeader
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
    val heartRate = metrics.heartRate
    val ecoPoints = (metrics.calories * 0.5).toInt()
    val ecoDeltaToday = (metrics.calories * 0.1).toInt()

    var showHighHeartAlert by remember { mutableStateOf(false) }
    var alertDismissed by remember { mutableStateOf(false) }

    LaunchedEffect(heartRate) {
        if (heartRate > 120 && !alertDismissed) {
            showHighHeartAlert = true
        } else if (heartRate < 100) {
            showHighHeartAlert = false
            alertDismissed = false
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(title = "Home")

            if (showHighHeartAlert) {
                HeartRateAlert(
                    heartRate = heartRate,
                    onDismiss = {
                        alertDismissed = true
                        showHighHeartAlert = false
                    }
                )
            }

            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .navigationBarsPadding()
                    .padding(bottom = 72.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StatCard(
                    icon = {
                        androidx.compose.material3.Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "Heart Rate",
                            tint = Color(0xFFE53935)
                        )
                    },
                    title = "Heart Rate",
                    value = if (heartRate > 0) "$heartRate bpm" else "--",
                    modifier = Modifier.fillMaxWidth()
                )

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

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        StatCard(
                            icon = { androidx.compose.material3.Icon(Icons.AutoMirrored.Filled.DirectionsWalk, contentDescription = "Steps") },
                            title = "Steps",
                            value = steps.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            icon = { androidx.compose.material3.Icon(Icons.Filled.Place, contentDescription = "Distance") },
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
                            icon = { androidx.compose.material3.Icon(Icons.Filled.LocalFireDepartment, contentDescription = "Calories") },
                            title = "Calories",
                            value = "$calories cal",
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            icon = { androidx.compose.material3.Icon(Icons.Filled.AccessTime, contentDescription = "Active Time") },
                            title = "Active Time",
                            value = "$activeMin min",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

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
            val diameter = min(size.width, size.height)
            val stroke = Stroke(width = ringWidth.toPx(), cap = StrokeCap.Round)
            val half = stroke.width / 2
            val arcSize = Size(
                width = diameter - stroke.width,
                height = diameter - stroke.width
            )
            val topLeft = Offset(half, half)
            val startAngle = -90f

            drawArc(
                color = trackColor,
                startAngle = startAngle,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = stroke
            )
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

@Composable
private fun HeartRateAlert(
    heartRate: Int,
    onDismiss: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = "High heart rate warning",
                tint = Color(0xFFD32F2F)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Heart rate is too high",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFFD32F2F),
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Your heart rate is $heartRate bpm. Slow down, rest, and stay hydrated.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF5A5A5A)
                )
            }
            TextButton(onClick = onDismiss) {
                Text("Dismiss")
            }
        }
    }
}
