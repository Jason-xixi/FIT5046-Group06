package au.monash.health2earth.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/* ------------- Metric options for the ring ------------- */
private enum class Metric(val label: String, val unit: String) {
    STEPS("Steps", ""),
    DISTANCE("Distance", " km"),
    CALORIES("Calories", " cal"),
    ACTIVE("Active Time", " min")
}

@Composable
fun DashboardScreen() {
    // Demo data (replace with real data later)
    var steps by remember { mutableStateOf(2847) }
    var distanceKm by remember { mutableStateOf(2.28f) }
    var calories by remember { mutableStateOf(114) }
    var activeMin by remember { mutableStateOf(28) }

    var totalPoints by remember { mutableStateOf(1250) }
    var selectedMetric by remember { mutableStateOf(Metric.STEPS) }

    // Greens for the theme
    val green = Color(0xFF2E7D32)
    val greenDark = Color(0xFF1B5E20)
    val greenLight = Color(0xFFE8F5E9)
    val cardStroke = Color(0xFFDCE7DE)

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(10.dp))
            AppHeader()

            Spacer(Modifier.height(12.dp))
            PointsCard(totalPoints = totalPoints, container = greenLight, stroke = cardStroke)

            Spacer(Modifier.height(12.dp))
            // Main card with ring and tabs
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = greenLight),
                border = BorderStroke(1.dp, cardStroke)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Today's View", style = MaterialTheme.typography.titleMedium, color = greenDark)
                    Spacer(Modifier.height(10.dp))

                    // Tabs: either tabs or the cards can change the selected metric
                    val tabs = listOf(Metric.STEPS, Metric.DISTANCE, Metric.CALORIES, Metric.ACTIVE)
                    TabRow(
                        selectedTabIndex = tabs.indexOf(selectedMetric),
                        containerColor = Color.Transparent,
                        contentColor = green,
                        divider = {}
                    ) {
                        tabs.forEach { m ->
                            Tab(
                                selected = selectedMetric == m,
                                onClick = { selectedMetric = m },
                                text = {
                                    Text(
                                        m.label,
                                        fontSize = 13.sp,
                                        fontWeight = if (selectedMetric == m) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                }
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Fixed decorative ring (not goal-based)
                    MetricRing(
                        label = selectedMetric.label,
                        valueText = when (selectedMetric) {
                            Metric.STEPS -> steps.toString()
                            Metric.DISTANCE -> "%.2f".format(distanceKm)
                            Metric.CALORIES -> calories.toString()
                            Metric.ACTIVE -> activeMin.toString()
                        },
                        unitText = selectedMetric.unit,
                        trackColor = Color(0xFFD9ECD5),
                        arcColor = green
                    )
                    Spacer(Modifier.height(6.dp))
                }
            }

            Spacer(Modifier.height(14.dp))

            // 2x2 grid (Steps / Distance / Calories / Active Time)
            StatsGridSelectable(
                steps = "$steps",
                distance = "%.2f km".format(distanceKm),
                calories = "$calories cal",
                activeTime = "$activeMin min",
                stroke = cardStroke,
                green = green,
                onSelect = { selectedMetric = it },
                selectedMetric = selectedMetric // callback to change the ring
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}

/* ---------------------- Header ---------------------- */
@Composable
private fun AppHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.DirectionsWalk, contentDescription = null, tint = Color(0xFF3366CC))
        Spacer(Modifier.width(6.dp))
        Text("Health2Earth", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.width(6.dp))
        Icon(Icons.Filled.Eco, contentDescription = null, tint = Color(0xFF6BBF59))
    }
    Text(
        "Walk • Earn • Plant",
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
}

/* ---------------------- Points card ---------------------- */
@Composable
private fun PointsCard(totalPoints: Int, container: Color, stroke: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = container),
        border = BorderStroke(1.dp, stroke)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("EcoPoints", style = MaterialTheme.typography.labelLarge, color = Color(0xFF3D4B3F))
            Spacer(Modifier.height(6.dp))
            Text(totalPoints.toString(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("+28 today", style = MaterialTheme.typography.labelMedium, color = Color(0xFF2E7D32))
        }
    }
}

/* ---------------------- Pretty fixed ring ---------------------- */
@Composable
private fun MetricRing(
    label: String,
    valueText: String,
    unitText: String,
    trackColor: Color,
    arcColor: Color
) {
    val size = 180.dp
    val stroke = 16.dp

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size)) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = stroke.toPx()
            // base ring
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            // decorative arc
            drawArc(
                color = arcColor,
                startAngle = -90f,
                sweepAngle = 220f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(valueText, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            if (unitText.isNotEmpty()) {
                Text(
                    unitText,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF3D4B3F)
            )
        }
    }
}

/* ---------------------- 2x2 cards, each selectable ---------------------- */
@Composable
private fun StatsGridSelectable(
    steps: String,
    distance: String,
    calories: String,
    activeTime: String,
    stroke: Color,
    green: Color,
    onSelect: (Metric) -> Unit,
    selectedMetric: Metric? = null  // <-- new
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {

            StatCardPretty(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelect(Metric.STEPS) },
                title = "Steps",
                value = steps,
                iconBg = Color(0xFFE3F2FD),
                iconTint = Color(0xFF1976D2),
                stroke = stroke,
                isSelected = selectedMetric == Metric.STEPS    // <-- new
            ) {
                Icon(Icons.Outlined.DirectionsWalk, contentDescription = null, tint = Color(0xFF1976D2))
            }

            StatCardPretty(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelect(Metric.DISTANCE) },
                title = "Distance",
                value = distance,
                iconBg = Color(0xFFDFF3E1),
                iconTint = green,
                stroke = stroke,
                isSelected = selectedMetric == Metric.DISTANCE   // <-- new
            ) {
                Icon(Icons.Rounded.Place, contentDescription = null, tint = green)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {

            StatCardPretty(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelect(Metric.CALORIES) },
                title = "Calories",
                value = calories,
                iconBg = Color(0xFFFFEBEE),
                iconTint = Color(0xFFD32F2F),
                stroke = stroke,
                isSelected = selectedMetric == Metric.CALORIES   // <-- new
            ) {
                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Color(0xFFD32F2F))
            }

            StatCardPretty(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelect(Metric.ACTIVE) },
                title = "Active Time",
                value = activeTime,
                iconBg = Color(0xFFE8EDFF),
                iconTint = Color(0xFF3F51B5),
                stroke = stroke,
                isSelected = selectedMetric == Metric.ACTIVE    // <-- new
            ) {
                Icon(Icons.Rounded.AccessTime, contentDescription = null, tint = Color(0xFF3F51B5))
            }
        }
    }
}


@Composable
private fun StatCardPretty(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    iconBg: Color,
    iconTint: Color,
    stroke: Color,
    isSelected: Boolean = false,           // <-- new
    icon: @Composable () -> Unit
) {
    val container = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.White
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else stroke
    val titleColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = container),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 2.dp else 0.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) { icon() }

            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, color = titleColor)
            Spacer(Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        }
    }
}

