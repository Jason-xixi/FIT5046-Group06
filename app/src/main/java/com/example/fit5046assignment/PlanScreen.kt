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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun PlanCreateScreen(
    planViewModel: PlanViewModel = viewModel(),
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val zoneId = remember { ZoneId.systemDefault() }
    val uiState = planViewModel.uiState

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var startTime by remember { mutableStateOf(LocalTime.now().withSecond(0).withNano(0)) }
    var showTimePicker by remember { mutableStateOf(false) }
    var durationMinutesInput by remember { mutableStateOf("60") }
    var reminderMinutesInput by remember { mutableStateOf("30") }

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
        planViewModel.initialize(repository)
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
                    title = title,
                    onTitleChange = { title = it },
                    description = description,
                    onDescriptionChange = { description = it },
                    selectedDate = selectedDate,
                    onSelectDate = { showDatePicker = true },
                    startTime = startTime,
                    onSelectTime = { showTimePicker = true },
                    durationMinutes = durationMinutesInput,
                    onDurationChange = { durationMinutesInput = it },
                    reminderMinutes = reminderMinutesInput,
                    onReminderChange = { reminderMinutesInput = it }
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
                        val durationMinutes = durationMinutesInput.toLongOrNull()
                        if (durationMinutes == null || durationMinutes <= 0) {
                            planViewModel.showError("Enter a valid duration (minutes).")
                            return@Button
                        }

                        val reminderMinutes = reminderMinutesInput.toIntOrNull()
                        val start = ZonedDateTime.of(selectedDate, startTime, zoneId)
                        val end = start.plusMinutes(durationMinutes)

                        val draft = PlanDraft(
                            summary = title,
                            description = description.ifBlank { null },
                            start = start,
                            end = end,
                            reminderMinutes = reminderMinutes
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
    title: String,
    onTitleChange: (String) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    selectedDate: LocalDate,
    onSelectDate: () -> Unit,
    startTime: LocalTime,
    onSelectTime: () -> Unit,
    durationMinutes: String,
    onDurationChange: (String) -> Unit,
    reminderMinutes: String,
    onReminderChange: (String) -> Unit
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
        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Title") },
            singleLine = true
        )

        OutlinedTextField(
            value = description,
            onValueChange = onDescriptionChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Description (optional)") },
            minLines = 3
        )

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
                    value = durationMinutes,
                    onValueChange = onDurationChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Duration (minutes)") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = reminderMinutes,
                    onValueChange = onReminderChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Reminder before (minutes, optional)") },
                    singleLine = true
                )
            }
        }
    }
}

@Composable
fun PlanListScreen(
    navController: NavController,
    planViewModel: PlanViewModel = viewModel()
) {
    val uiState = planViewModel.uiState
    val plans = uiState.plans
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
                    items(plans) { plan ->
                        PlanListItem(
                            plan = plan,
                            formattedTime = listDateFormatter.format(plan.start),
                            onClick = { navController.navigate(planDetailsRoute(plan.id)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanListItem(
    plan: PlannedEvent,
    formattedTime: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = plan.summary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = formattedTime,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            plan.description?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun PlanDetailScreen(
    planId: String,
    navController: NavController,
    planViewModel: PlanViewModel = viewModel()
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
                        label = "Reminder",
                        value = plan.reminderMinutes?.let { "Reminder $it minutes before" } ?: "No custom reminder"
                    )
                    InfoRow(
                        label = "Description",
                        value = plan.description ?: "None"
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
