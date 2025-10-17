@file:OptIn(ExperimentalMaterial3Api::class)
@file:Suppress("NewApi")

package com.example.fit5046assignment

import android.app.TimePickerDialog
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.fit5046assignment.calendar.GoogleCalendarRepository
import com.example.fit5046assignment.components.ScreenHeader
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.android.gms.auth.api.signin.GoogleSignIn
import androidx.navigation.NavController
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val DEFAULT_RUN_DURATION_MINUTES = 60L

@Composable
fun PlanCreateScreen(
    planViewModel: PlanViewModel,
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val zoneId = remember { ZoneId.systemDefault() }
    val uiState = planViewModel.uiState

    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var startTime by remember { mutableStateOf(LocalTime.now().withSecond(0).withNano(0)) }
    var showTimePicker by remember { mutableStateOf(false) }
    var distanceKmInput by remember { mutableStateOf("") }

    val colorScheme = MaterialTheme.colorScheme

    val account = remember { GoogleSignIn.getLastSignedInAccount(context) }
    val calendarScopes = remember { listOf("https://www.googleapis.com/auth/calendar.events") }
    val credential = remember(account) {
        account?.let {
            GoogleAccountCredential.usingOAuth2(
                context,
                calendarScopes
            ).apply {
                selectedAccount = it.account
            }
        }
    }
    val repository = remember(credential) {
        credential?.let { GoogleCalendarRepository.create(context, it) }
    }

    LaunchedEffect(Unit) {
        planViewModel.resetStatus()
    }

    LaunchedEffect(repository) {
        planViewModel.setCalendarRepository(repository)
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onBack?.invoke()
            planViewModel.resetStatus()
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(title = "Create Plan", onBack = onBack)

            if (showDatePicker) {
                val datePickerState = rememberDatePickerState(
                    initialSelectedDateMillis = selectedDate.atStartOfDay(zoneId)
                        .toInstant().toEpochMilli()
                )
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            val selected = datePickerState.selectedDateMillis
                            if (selected != null) {
                                selectedDate = Instant.ofEpochMilli(selected)
                                    .atZone(zoneId)
                                    .toLocalDate()
                            }
                            showDatePicker = false
                        }) { Text("OK") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
                    }
                ) {
                    DatePicker(state = datePickerState, showModeToggle = false)
                }
            }

            if (showTimePicker) {
                LaunchedEffect(Unit) {
                    TimePickerDialog(
                        context,
                        { _, hour, minute ->
                            startTime = LocalTime.of(hour, minute)
                            showTimePicker = false
                        },
                        startTime.hour,
                        startTime.minute,
                        true
                    ).apply {
                        setOnDismissListener { showTimePicker = false }
                    }.show()
                }
            }

            val scrollState = rememberScrollState()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalAlignment = Alignment.Start
            ) {
                PlanFormSection(
                    selectedDate = selectedDate,
                    onSelectDate = { showDatePicker = true },
                    startTime = startTime,
                    onSelectTime = { showTimePicker = true },
                    distanceKm = distanceKmInput,
                    onDistanceChange = { distanceKmInput = it }
                )

                if (account == null || credential == null || repository == null) {
                    Text(
                        text = "Not signed in with Google. Plan will be kept locally unless you sign in.",
                        color = colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    Text(
                        text = "Current account: ${account.email}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = {
                        val distanceKm = distanceKmInput.toDoubleOrNull()
                        if (distanceKm == null || distanceKm <= 0.0) {
                            planViewModel.showError("Enter a valid distance (km).")
                            return@Button
                        }

                        val start = ZonedDateTime.of(selectedDate, startTime, zoneId)
                        val end = start.plusMinutes(DEFAULT_RUN_DURATION_MINUTES)

                        val draft = PlanDraft(
                            start = start,
                            end = end,
                            distanceKm = distanceKm
                        )

                        planViewModel.createPlan(draft)
                    },
                    enabled = !uiState.isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (uiState.isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .padding(horizontal = 8.dp)
                                .size(18.dp),
                            strokeWidth = 2.dp
                        )
                    }
                    Text(
                        text = if (uiState.isSubmitting) "Syncing..." else "Save & Sync to Calendar",
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }

                uiState.statusMessage?.let { message ->
                    val statusColor = if (uiState.isSuccess) {
                        colorScheme.primary
                    } else {
                        colorScheme.error
                    }
                    Text(
                        text = message,
                        color = statusColor,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun PlanFormSection(
    selectedDate: LocalDate,
    onSelectDate: () -> Unit,
    startTime: LocalTime,
    onSelectTime: () -> Unit,
    distanceKm: String,
    onDistanceChange: (String) -> Unit
) {
    val dateFormatter = remember { DateTimeFormatter.ofPattern("EEE, MMM d yyyy", Locale.getDefault()) }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()) }

    val readOnlyColors = TextFieldDefaults.colors(
        disabledTextColor = MaterialTheme.colorScheme.onSurface,
        disabledContainerColor = Color.Transparent,
        disabledIndicatorColor = MaterialTheme.colorScheme.outline,
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "Schedule", style = MaterialTheme.typography.titleMedium)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = selectedDate.format(dateFormatter),
                        onValueChange = {},
                        modifier = Modifier.weight(1f),
                        label = { Text("Date") },
                        readOnly = true,
                        colors = readOnlyColors
                    )
                    Button(onClick = onSelectDate) {
                        Text("Pick")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = startTime.format(timeFormatter),
                        onValueChange = {},
                        modifier = Modifier.weight(1f),
                        label = { Text("Start time") },
                        readOnly = true,
                        colors = readOnlyColors
                    )
                    Button(onClick = onSelectTime) {
                        Text("Pick")
                    }
                }

                OutlinedTextField(
                    value = distanceKm,
                    onValueChange = onDistanceChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Distance (km)") },
                    singleLine = true
                )
            }
        }

        Text(
            text = "Plans default to a one-hour session. Adjust distance as needed.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun PlanListScreen(
    navController: NavController,
    planViewModel: PlanViewModel
) {
    val uiState = planViewModel.uiState
    val plans = uiState.plans
    var planPendingDelete by remember { mutableStateOf<PlannedEvent?>(null) }
    val listDateFormatter = remember {
        DateTimeFormatter.ofPattern("MMM d yyyy, HH:mm", Locale.getDefault())
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ScreenHeader(title = "Plans")

            Button(
                onClick = { navController.navigate(Destination.PLAN_CREATE.route) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Create New Plan")
            }

            if (plans.isEmpty()) {
                Text(
                    text = "No plans yet. Tap the button above to create one.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(plans, key = { it.id }) { plan ->
                        PlanListItem(
                            plan = plan,
                            formattedTime = listDateFormatter.format(plan.start),
                            onClick = { navController.navigate(planDetailsRoute(plan.id)) },
                            onDelete = { planPendingDelete = plan }
                        )
                    }
                }
            }

            planPendingDelete?.let { pending ->
                AlertDialog(
                    onDismissRequest = { planPendingDelete = null },
                    title = { Text("Delete plan") },
                    text = { Text("Are you sure you want to delete \"${pending.summary}\"?") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                planViewModel.deletePlan(pending.id)
                                planPendingDelete = null
                            }
                        ) {
                            Text("Delete")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { planPendingDelete = null }) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun PlanListItem(
    plan: PlannedEvent,
    formattedTime: String,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = plan.summary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Starts: $formattedTime",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = String.format(Locale.getDefault(), "Distance: %.1f km", plan.distanceKm),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete plan",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun PlanDetailScreen(
    planId: String,
    navController: NavController,
    planViewModel: PlanViewModel
) {
    val plan = planViewModel.getPlan(planId)
    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("MMM d yyyy, HH:mm", Locale.getDefault())
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ScreenHeader(title = "Plan Details", onBack = { navController.popBackStack() })

            if (plan == null) {
                Text(
                    text = "Plan not found.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
                return@Column
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = plan.summary,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Divider(color = MaterialTheme.colorScheme.outlineVariant)
                    InfoRow(label = "Starts", value = dateFormatter.format(plan.start))
                    InfoRow(label = "Ends", value = dateFormatter.format(plan.end))
                    InfoRow(
                        label = "Distance",
                        value = String.format(Locale.getDefault(), "%.1f km", plan.distanceKm)
                    )
                    plan.calendarLink?.takeIf { it.isNotBlank() }?.let {
                        InfoRow(label = "Calendar link", value = it)
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

fun planDetailsRoute(planId: String): String = "plan/details/$planId"
