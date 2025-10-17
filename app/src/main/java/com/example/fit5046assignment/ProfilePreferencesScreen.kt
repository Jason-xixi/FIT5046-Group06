@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.fit5046assignment

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.fit5046assignment.components.ScreenHeader
import com.example.fit5046assignment.data.User
import com.example.fit5046assignment.data.UserRepository
import com.example.fit5046assignment.reminder.ReminderPreferences
import com.example.fit5046assignment.reminder.ReminderScheduler
import com.example.fit5046assignment.R
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ProfilePreferencesScreen(
    user: User?,
    onSignOut: () -> Unit,
    onViewProfile: () -> Unit,
    onOpenTreeStore: () -> Unit,
    onOpenMyTrees: () -> Unit
) {
    var reminderTime by rememberSaveable { mutableStateOf(ReminderPreferences.DEFAULT_TIME) }
    var notificationsEnabled by rememberSaveable { mutableStateOf(false) }

    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    val reminderPreferences = remember(appContext) { ReminderPreferences(appContext) }
    val reminderScheduler = remember(appContext) { ReminderScheduler(appContext) }
    val ecoPointsViewModel: EcoPointsViewModel = viewModel()

    var pendingReminderAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var onPermissionDenied by remember { mutableStateOf<(() -> Unit)?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(
                context,
                context.getString(R.string.reminder_permission_denied),
                Toast.LENGTH_SHORT
            ).show()
            onPermissionDenied?.invoke()
        } else {
            pendingReminderAction?.invoke()
        }
        pendingReminderAction = null
        onPermissionDenied = null
    }

    LaunchedEffect(ecoPointsViewModel) {
        ecoPointsViewModel.events.collect { event ->
            when (event) {
                is EcoPointsViewModel.EcoPointsEvent.Success -> {
                    Toast.makeText(
                        context,
                        "EcoPoints updated to ${event.points}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                is EcoPointsViewModel.EcoPointsEvent.Error -> {
                    Toast.makeText(
                        context,
                        "Failed to update EcoPoints",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        reminderTime = reminderPreferences.getReminderTime()
        notificationsEnabled = reminderPreferences.isReminderEnabled()
        if (notificationsEnabled) {
            val hasNotificationPermission =
                Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED

            val canScheduleExactAlarm = reminderScheduler.canScheduleExactAlarms()

            if (hasNotificationPermission && canScheduleExactAlarm) {
                val (hour, minute) = reminderPreferences.getReminderTimeComponents()
                reminderScheduler.scheduleReminder(
                    hour,
                    minute,
                    appContext.getString(R.string.reminder_default_title),
                    appContext.getString(R.string.reminder_default_message)
                )
            } else {
                if (!hasNotificationPermission) {
                    Toast.makeText(
                        context,
                        context.getString(R.string.reminder_permission_denied),
                        Toast.LENGTH_SHORT
                    ).show()
                } else if (!canScheduleExactAlarm) {
                    Toast.makeText(
                        context,
                        context.getString(R.string.reminder_exact_alarm_required),
                        Toast.LENGTH_LONG
                    ).show()
                }
                notificationsEnabled = false
                reminderPreferences.saveReminder(reminderTime, false)
            }
        }
    }

    fun scheduleReminderWithChecks(
        enabled: Boolean,
        time: String = reminderTime,
        showToast: Boolean = true
    ) {
        if (!enabled) {
            reminderScheduler.cancelReminder()
            reminderPreferences.saveReminder(time, false)
            notificationsEnabled = false
            if (showToast) {
                Toast.makeText(
                    context,
                    context.getString(R.string.reminder_cancelled),
                    Toast.LENGTH_SHORT
                ).show()
            }
            return
        }

        val parsedTime = parseReminderTime(time)
        if (parsedTime == null) {
            Toast.makeText(
                context,
                context.getString(R.string.reminder_time_invalid),
                Toast.LENGTH_SHORT
            ).show()
            notificationsEnabled = false
            reminderPreferences.saveReminder(reminderPreferences.getReminderTime(), false)
            return
        }

        if (!reminderScheduler.canScheduleExactAlarms()) {
            Toast.makeText(
                context,
                context.getString(R.string.reminder_exact_alarm_required),
                Toast.LENGTH_LONG
            ).show()
            reminderScheduler.requestExactAlarmPermission()
            notificationsEnabled = false
            reminderPreferences.saveReminder(time, false)
            return
        }

        val (hour, minute) = parsedTime
        val scheduleAction = {
            reminderScheduler.scheduleReminder(
                hour,
                minute,
                appContext.getString(R.string.reminder_default_title),
                appContext.getString(R.string.reminder_default_message)
            )
            reminderPreferences.saveReminder(time, true)
            notificationsEnabled = true
            if (showToast) {
                Toast.makeText(
                    context,
                    context.getString(R.string.reminder_set, time),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        val hasNotificationPermission =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED

        if (hasNotificationPermission) {
            scheduleAction()
        } else {
            pendingReminderAction = scheduleAction
            onPermissionDenied = {
                notificationsEnabled = false
                reminderScheduler.cancelReminder()
                reminderPreferences.saveReminder(time, false)
            }
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFB))
    ) {
        ScreenHeader(title = "Profile")

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // User Profile Section
            item {
                ProfileCard(user = user, onClick = {
                    if (user != null) onViewProfile()
                })
            }

            // Daily Reminder
            item {
                PreferenceCard {
                    PreferenceItem(
                        icon = Icons.Default.Schedule,
                        iconColor = Color(0xFFEA580C),
                        iconBackground = Color(0xFFFED7AA),
                        title = "Daily Reminder",
                        trailing = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val timeFieldInteractionSource = remember { MutableInteractionSource() }
                                val openTimePicker = {
                                    val (hour, minute) = parseReminderTime(reminderTime) ?: (9 to 0)
                                    TimePickerDialog(
                                        context,
                                        { _, selectedHour, selectedMinute ->
                                            val newTime = "%02d:%02d".format(selectedHour, selectedMinute)
                                            reminderTime = newTime
                                            if (notificationsEnabled) {
                                                scheduleReminderWithChecks(true, newTime, showToast = true)
                                            }
                                        },
                                        hour,
                                        minute,
                                        true
                                    ).show()
                                }
                                Box(
                                    modifier = Modifier
                                        .width(96.dp)
                                        .clickable(
                                            interactionSource = timeFieldInteractionSource,
                                            indication = null
                                        ) { openTimePicker() }
                                ) {
                                    OutlinedTextField(
                                        value = reminderTime,
                                        onValueChange = {},
                                        readOnly = true,
                                        enabled = false,
                                        singleLine = true,
                                        maxLines = 1,
                                        interactionSource = timeFieldInteractionSource,
                                        modifier = Modifier.fillMaxWidth(),
                                        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp),
                                        placeholder = { Text("09:00", fontSize = 12.sp) },
                                        trailingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.AccessTime,
                                                contentDescription = "Select reminder time",
                                                tint = Color(0xFF6B7280),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        colors = TextFieldDefaults.colors(
                                            disabledTextColor = Color(0xFF111827),
                                            disabledIndicatorColor = Color(0xFFD1D5DB),
                                            disabledContainerColor = Color.Transparent,
                                            disabledTrailingIconColor = Color(0xFF6B7280),
                                            disabledPlaceholderColor = Color(0xFF6B7280)
                                        )
                                    )
                                }
                                Switch(
                                    checked = notificationsEnabled,
                                    onCheckedChange = {
                                        notificationsEnabled = it
                                        if (it) {
                                            scheduleReminderWithChecks(true, reminderTime, showToast = true)
                                            openTimePicker()
                                        } else {
                                            scheduleReminderWithChecks(false, reminderTime, showToast = true)
                                        }
                                    }
                                )
                            }
                        }
                    )
                }
            }

            item {
                MenuItemCard(
                    icon = Icons.Default.Storefront,
                    iconColor = Color(0xFF059669),
                    iconBackground = Color(0xFFD1FAE5),
                    title = "Tree Store",
                    onClick = onOpenTreeStore
                )
            }
            item {
                MenuItemCard(
                    icon = Icons.Default.Favorite,
                    iconColor = Color(0xFF2563EB),
                    iconBackground = Color(0xFFDBEAFE),
                    title = "My Trees",
                    onClick = onOpenMyTrees
                )
            }
            item {
                MenuItemCard(
                    icon = Icons.Default.Star,
                    iconColor = Color(0xFFF59E0B),
                    iconBackground = Color(0xFFFDE68A),
                    title = "Set EcoPoints to 999",
                    onClick = {
                        val userId = user?.uid
                        if (userId.isNullOrBlank()) {
                            Toast.makeText(
                                context,
                                "Please sign in to update EcoPoints",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            ecoPointsViewModel.setEcoPoints(userId, 999)
                        }
                    }
                )
            }

            // Additional Menu Items（only keep Notifications + Sign out）
            item {
                MenuItemCard(
                    icon = Icons.Default.Logout,
                    iconColor = Color(0xFFDC2626),
                    iconBackground = Color(0xFFFEE2E2),
                    title = "Sign out",
                    onClick = {
                        FirebaseAuth.getInstance().signOut()
                        onSignOut()
                    }
                )
            }

        }
    }

}

@Composable
fun ProfileCard(user: User?, onClick: () -> Unit) {
    val displayName = user?.nickname?.takeIf { it.isNotBlank() } ?: user?.name ?: "EcoWalker"
    val identifier = user?.email?.let { "Email: $it" } ?: "ID: eco_walker_2024"
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = user != null, onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data("https://images.unsplash.com/photo-1640960543409-dbe56ccc30e2?w=200")
                    .crossfade(true)
                    .build(),
                contentDescription = "Profile Avatar",
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayName,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF111827)
                )
                Text(
                    text = identifier,
                    fontSize = 12.sp,
                    color = Color(0xFF6B7280)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(Color(0xFF10B981), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Active today",
                        fontSize = 12.sp,
                        color = Color(0xFF059669)
                    )
                    Text(
                        text = " • ",
                        fontSize = 12.sp,
                        color = Color(0xFF9CA3AF)
                    )
                    Text(
                        text = "12.5k steps this week",
                        fontSize = 12.sp,
                        color = Color(0xFF6B7280)
                    )
                }
            }
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = "Go to profile",
                tint = Color(0xFF9CA3AF)
            )
        }
    }
}

@Composable
fun ProfileDetailsScreen(
    user: User?,
    onBack: () -> Unit,
    onUserUpdated: (User) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isEditing by rememberSaveable { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var genderDropdownExpanded by remember { mutableStateOf(false) }

    var name by rememberSaveable(user?.uid) { mutableStateOf(user?.name.orEmpty()) }
    var nickname by rememberSaveable(user?.uid) { mutableStateOf(user?.nickname.orEmpty()) }
    var gender by rememberSaveable(user?.uid) { mutableStateOf(user?.gender.orEmpty()) }
    var age by rememberSaveable(user?.uid) { mutableStateOf(user?.age?.toString().orEmpty()) }
    var height by rememberSaveable(user?.uid) { mutableStateOf(user?.height?.let { trimTrailingZeros(it) }.orEmpty()) }
    var weight by rememberSaveable(user?.uid) { mutableStateOf(user?.weight?.let { trimTrailingZeros(it) }.orEmpty()) }

    fun resetFieldsFromUser(source: User?) {
        if (source == null) return
        name = source.name
        nickname = source.nickname.orEmpty()
        gender = source.gender.orEmpty()
        age = source.age?.toString().orEmpty()
        height = source.height?.let { trimTrailingZeros(it) }.orEmpty()
        weight = source.weight?.let { trimTrailingZeros(it) }.orEmpty()
    }

    LaunchedEffect(user) {
        if (!isEditing && user != null) {
            resetFieldsFromUser(user)
        }
    }

    LaunchedEffect(isEditing) {
        if (!isEditing) {
            genderDropdownExpanded = false
        }
    }

    fun handleSave() {
        if (!isEditing || user == null) return
        if (name.isBlank()) {
            Toast.makeText(context, "Name cannot be empty.", Toast.LENGTH_SHORT).show()
            return
        }
        val updatedUser = user.copy(
            name = name.trim(),
            nickname = nickname.trim().ifBlank { null },
            gender = gender.ifBlank { null },
            age = age.toIntOrNull(),
            height = height.toDoubleOrNull(),
            weight = weight.toDoubleOrNull()
        )
        isSaving = true
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                UserRepository.updateUserProfile(updatedUser)
            }
            isSaving = false
            result.onSuccess {
                Toast.makeText(context, "Profile updated.", Toast.LENGTH_SHORT).show()
                onUserUpdated(updatedUser)
                resetFieldsFromUser(updatedUser)
                isEditing = false
            }.onFailure { error ->
                Toast.makeText(
                    context,
                    error.localizedMessage ?: "Failed to update profile.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFB))
            .padding(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Profile Details",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF111827)
            )
            Spacer(modifier = Modifier.weight(1f))
            if (user != null) {
                TextButton(onClick = {
                    if (isEditing) {
                        resetFieldsFromUser(user)
                        isEditing = false
                    } else {
                        resetFieldsFromUser(user)
                        isEditing = true
                    }
                }) {
                    Text(if (isEditing) "Cancel" else "Edit")
                }
                TextButton(
                    onClick = { handleSave() },
                    enabled = isEditing && !isSaving
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Text("Save")
                    }
                }
            }
        }

        if (user == null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = null,
                        tint = Color(0xFF9CA3AF),
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "No profile data available.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF6B7280)
                    )
                }
            }
            return
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data("https://images.unsplash.com/photo-1640960543409-dbe56ccc30e2?w=200")
                            .crossfade(true)
                            .build(),
                        contentDescription = "Profile Avatar",
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Column {
                        val headerName = if (isEditing) {
                            nickname.takeIf { it.isNotBlank() } ?: name.ifBlank { "EcoWalker" }
                        } else {
                            user.nickname?.takeIf { it.isNotBlank() } ?: user.name
                        }
                        Text(
                            text = headerName ?: "EcoWalker",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF111827)
                        )
                        Text(
                            text = user.email,
                            fontSize = 14.sp,
                            color = Color(0xFF6B7280)
                        )
                    }
                }

                Divider(color = Color(0xFFF3F4F6))

                if (isEditing) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Name*") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            enabled = !isSaving
                        )
                        OutlinedTextField(
                            value = user.email,
                            onValueChange = {},
                            label = { Text("Email") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            enabled = false
                        )
                        OutlinedTextField(
                            value = nickname,
                            onValueChange = { nickname = it },
                            label = { Text("Nickname") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            enabled = !isSaving
                        )
                        ExposedDropdownMenuBox(
                            expanded = genderDropdownExpanded,
                            onExpandedChange = { genderDropdownExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = gender.ifBlank { "Select gender" },
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Gender") },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth(),
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderDropdownExpanded)
                                },
                                enabled = !isSaving
                            )
                            ExposedDropdownMenu(
                                expanded = genderDropdownExpanded,
                                onDismissRequest = { genderDropdownExpanded = false }
                            ) {
                                listOf("Male", "Female", "Other", "Prefer not to say").forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = {
                                            gender = option
                                            genderDropdownExpanded = false
                                        }
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text("Clear selection") },
                                    onClick = {
                                        gender = ""
                                        genderDropdownExpanded = false
                                    }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = age,
                            onValueChange = { input -> if (input.all { it.isDigit() }) age = input },
                            label = { Text("Age") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            enabled = !isSaving
                        )
                        OutlinedTextField(
                            value = height,
                            onValueChange = { height = it.filterValidDecimal() },
                            label = { Text("Height (cm)") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            enabled = !isSaving
                        )
                        OutlinedTextField(
                            value = weight,
                            onValueChange = { weight = it.filterValidDecimal() },
                            label = { Text("Weight (kg)") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            enabled = !isSaving
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ProfileDetailRow(label = "Name", value = user.name)
                        ProfileDetailRow(label = "Email", value = user.email)
                        ProfileDetailRow(label = "Nickname", value = user.nickname)
                        ProfileDetailRow(label = "Gender", value = user.gender)
                        ProfileDetailRow(label = "Age", value = user.age?.toString())
                        ProfileDetailRow(
                            label = "Height",
                            value = user.height?.let { "${trimTrailingZeros(it)} cm" }
                        )
                        ProfileDetailRow(
                            label = "Weight",
                            value = user.weight?.let { "${trimTrailingZeros(it)} kg" }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileDetailRow(label: String, value: String?) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = value?.takeIf { it.isNotBlank() } ?: "Not provided",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun trimTrailingZeros(number: Double): String =
    if (number % 1.0 == 0.0) number.toInt().toString() else number.toString()

private fun parseReminderTime(value: String): Pair<Int, Int>? {
    val parts = value.trim().split(":")
    if (parts.size != 2) return null
    val hour = parts[0].toIntOrNull() ?: return null
    val minute = parts[1].toIntOrNull() ?: return null
    if (hour !in 0..23 || minute !in 0..59) return null
    return hour to minute
}

private fun String.filterValidDecimal(): String {
    var dotSeen = false
    val builder = StringBuilder()
    for (char in this) {
        when {
            char.isDigit() -> builder.append(char)
            char == '.' && !dotSeen -> {
                builder.append(char)
                dotSeen = true
            }
        }
    }
    return builder.toString()
}

@Composable
fun PreferenceCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) { content() }
}

@Composable
fun PreferenceItem(
    icon: ImageVector,
    iconColor: Color,
    iconBackground: Color,
    title: String,
    subtitle: String? = null,
    trailing: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(iconBackground, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF111827)
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = Color(0xFF6B7280)
                )
            }
        }
        trailing()
    }
}

@Composable
fun MenuItemCard(
    icon: ImageVector,
    iconColor: Color,
    iconBackground: Color,
    title: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(iconBackground, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF111827),
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.Default.ChevronRight, contentDescription = "Navigate", tint = Color(0xFF9CA3AF))
        }
    }
}
