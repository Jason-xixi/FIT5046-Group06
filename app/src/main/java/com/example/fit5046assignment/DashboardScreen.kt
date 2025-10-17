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
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fit5046assignment.components.ScreenHeader
import com.example.fit5046assignment.data.User
import kotlin.math.min
import java.util.concurrent.TimeUnit

@Composable
fun DashboardScreen(
    currentUser: User?,
    viewModel: DashboardViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val metrics by viewModel.metrics.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val ecoPoints by viewModel.ecoPoints.collectAsState()
    val ecoBaseline by viewModel.ecoPointsBaseline.collectAsState()
    val showTreePrompt by viewModel.showTreePrompt.collectAsState()

    val steps = metrics.steps
    val goal = 10_000f
    val distanceKm = metrics.distanceKm
    val heartRate = metrics.heartRate
    val caloriesBurned = calculateCalories(steps, distanceKm)
    val activeMinutes = TimeUnit.MILLISECONDS.toMinutes(metrics.activeMillis).toInt()
    val activeDisplay = formatActiveMinutes(activeMinutes)
    val ecoDeltaToday = (ecoPoints - ecoBaseline).coerceAtLeast(0)

    var showHighHeartAlert by remember { mutableStateOf(false) }
    var alertDismissed by remember { mutableStateOf(false) }

    LaunchedEffect(currentUser?.uid) {
        viewModel.onUserChanged(currentUser)
    }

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

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { viewModel.startSimulation() },
                    enabled = !isPlaying,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Start")
                }
                OutlinedButton(
                    onClick = { viewModel.pauseSimulation() },
                    enabled = isPlaying,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Pause")
                }
            }

            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .navigationBarsPadding()
                    .padding(bottom = 72.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (showTreePrompt) {
                    TreeReadyAlert(
                        ecoPoints = ecoPoints,
                        onDismiss = { viewModel.dismissTreePrompt() }
                    )
                }

                if (showHighHeartAlert) {
                    HeartRateAlert(
                        heartRate = heartRate,
                        onDismiss = {
                            alertDismissed = true
                            showHighHeartAlert = false
                        }
                    )
                }

                StatCard(
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "Heart Rate",
                            tint = Color(0xFFE53935)
                        )
                    },
                    title = "Heart Rate",
                    value = if (heartRate > 0) "$heartRate bpm" else "--",
                    modifier = Modifier.fillMaxWidth()
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("EcoPoints", style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.height(2.dp))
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
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Today's View", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))

                        StepsDonut(
                            steps = steps,
                            goal = goal,
                            sizeDp = 190.dp,
                            ringWidth = 16.dp,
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
                            icon = { Icon(Icons.Filled.Whatshot, contentDescription = "Calories") },
                            title = "Calories",
                            value = String.format("%.0f kcal", caloriesBurned),
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            icon = { Icon(Icons.Filled.AccessTime, contentDescription = "Active minutes") },
                            title = "Active time",
                            value = activeDisplay,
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
                Spacer(Modifier.height(4.dp))
                Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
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
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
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

@Composable
private fun TreeReadyAlert(
    ecoPoints: Int,
    onDismiss: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Place,
                contentDescription = "Tree reward available",
                tint = Color(0xFF2E7D32)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "EcoPoints milestone reached",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF1B5E20),
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "You have more than 1000 EcoPoints. You can purchase a tree now!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF1B5E20)
                )
            }
            TextButton(onClick = onDismiss) {
                Text("Got it")
            }
        }
    }
}
