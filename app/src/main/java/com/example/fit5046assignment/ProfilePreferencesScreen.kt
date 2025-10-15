@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.fit5046assignment

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.firebase.auth.FirebaseAuth
import com.example.fit5046assignment.data.User

@Composable
fun ProfilePreferencesScreen(
    user: User?,
    onSignOut: () -> Unit,
    onViewProfile: () -> Unit
) {
    var goalType by remember { mutableStateOf("steps") }
    var region by remember { mutableStateOf("north-america") }
    var reminderTime by remember { mutableStateOf("09:00") }
    var notificationsEnabled by remember { mutableStateOf(true) }

    var showGoalTypeDropdown by remember { mutableStateOf(false) }
    var showRegionDropdown by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFB))
    ) {
        AppHeader(title = "Profile")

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

            // Activity Goal Type
            item {
                PreferenceCard {
                    PreferenceItem(
                        icon = Icons.Default.Flag,
                        iconColor = Color(0xFF2563EB),
                        iconBackground = Color(0xFFDBEAFE),
                        title = "Activity Goal Type",
                        subtitle = "Choose your primary fitness metric",
                        trailing = {
                            ExposedDropdownMenuBox(
                                expanded = showGoalTypeDropdown,
                                onExpandedChange = { showGoalTypeDropdown = it }
                            ) {
                                OutlinedTextField(
                                    value = when (goalType) {
                                        "steps" -> "Steps"
                                        "distance" -> "Distance"
                                        "calories" -> "Calories"
                                        "active-time" -> "Active Time"
                                        else -> "Steps"
                                    },
                                    onValueChange = {},
                                    readOnly = true,
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = showGoalTypeDropdown)
                                    },
                                    modifier = Modifier
                                        .width(120.dp),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp),
                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                                )
                                ExposedDropdownMenu(
                                    expanded = showGoalTypeDropdown,
                                    onDismissRequest = { showGoalTypeDropdown = false }
                                ) {
                                    listOf(
                                        "steps" to "Steps",
                                        "distance" to "Distance",
                                        "calories" to "Calories",
                                        "active-time" to "Active Time"
                                    ).forEach { (value, label) ->
                                        DropdownMenuItem(
                                            text = { Text(label, fontSize = 12.sp) },
                                            onClick = {
                                                goalType = value
                                                showGoalTypeDropdown = false
                                            }
                                        )
                                    }
                                 }
                            }
                        }
                    )
                }
            }

            // Region
            item {
                PreferenceCard {
                    PreferenceItem(
                        icon = Icons.Default.LocationOn,
                        iconColor = Color(0xFF059669),
                        iconBackground = Color(0xFFD1FAE5),
                        title = "Region",
                        subtitle = "For relevant tree planting locations",
                        trailing = {
                            ExposedDropdownMenuBox(
                                expanded = showRegionDropdown,
                                onExpandedChange = { showRegionDropdown = it }
                            ) {
                                OutlinedTextField(
                                    value = when (region) {
                                        "north-america" -> "North America"
                                        "europe" -> "Europe"
                                        "asia" -> "Asia"
                                        "south-america" -> "South America"
                                        "africa" -> "Africa"
                                        "oceania" -> "Oceania"
                                        else -> "North America"
                                    },
                                    onValueChange = {},
                                    readOnly = true,
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = showRegionDropdown)
                                    },
                                    modifier = Modifier
                                        .width(140.dp),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp),
                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                                )
                                ExposedDropdownMenu(
                                    expanded = showRegionDropdown,
                                    onDismissRequest = { showRegionDropdown = false }
                                ) {
                                    listOf(
                                        "north-america" to "North America",
                                        "europe" to "Europe",
                                        "asia" to "Asia",
                                        "south-america" to "South America",
                                        "africa" to "Africa",
                                        "oceania" to "Oceania"
                                    ).forEach { (value, label) ->
                                        DropdownMenuItem(
                                            text = { Text(label, fontSize = 12.sp) },
                                            onClick = {
                                                region = value
                                                showRegionDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    )
                }
            }

            // Daily Reminder
            item {
                PreferenceCard {
                    PreferenceItem(
                        icon = Icons.Default.Schedule,
                        iconColor = Color(0xFFEA580C),
                        iconBackground = Color(0xFFFED7AA),
                        title = "Daily Reminder",
                        subtitle = "Get motivated to start walking",
                        trailing = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = reminderTime,
                                    onValueChange = { reminderTime = it },
                                    modifier = Modifier.width(80.dp),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp),
                                    placeholder = { Text("09:00", fontSize = 12.sp) }
                                )
                                Switch(
                                    checked = notificationsEnabled,
                                    onCheckedChange = { notificationsEnabled = it }
                                )
                            }
                        }
                    )
                }
            }

            item {
                MenuItemCard(
                    icon = Icons.Default.Favorite,
                    iconColor = Color(0xFFDC2626),
                    iconBackground = Color(0xFFFEE2E2),
                    title = "Wish List",
                    onClick = {}
                )
            }

            // Additional Menu Items（only keep Notifications + Sign out）
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    MenuItemCard(
                        icon = Icons.Default.Notifications,
                        iconColor = Color(0xFF4F46E5),
                        iconBackground = Color(0xFFE0E7FF),
                        title = "Notifications",
                        onClick = {}
                    )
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

            // Save Button
            item {
                Button(
                    onClick = {
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2563EB)
                    )
                ) {
                    Text(
                        text = "Save Preferences",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

}

@Composable
fun AppHeader(title: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF111827)
            )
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
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFB))
            .padding(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back"
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Profile Details",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF111827)
            )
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
        } else {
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
                            Text(
                                text = user.nickname?.takeIf { it.isNotBlank() } ?: user.name ?: "EcoWalker",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF111827)
                            )
                            Text(
                                text = user.email ?: "ID: eco_walker_2024",
                                fontSize = 14.sp,
                                color = Color(0xFF6B7280)
                            )
                        }
                    }

                    Divider(color = Color(0xFFF3F4F6))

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
    subtitle: String,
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
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = Color(0xFF6B7280)
            )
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
