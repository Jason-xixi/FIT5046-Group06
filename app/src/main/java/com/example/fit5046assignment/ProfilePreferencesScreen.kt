@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.fit5046assignment

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.firebase.auth.FirebaseAuth

@Suppress("DEPRECATION")
@Composable
fun ProfilePreferencesScreen(onSignOut: () -> Unit) {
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
        AppHeader()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item { ProfileCard() }

            item {
                PreferenceCard {
                    PreferenceItem(
                        icon = Icons.Filled.Flag,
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
                                        .width(120.dp)
                                        .menuAnchor(),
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

            item {
                PreferenceCard {
                    PreferenceItem(
                        icon = Icons.Filled.LocationOn,
                        iconColor = Color(0xFF059669),
                        iconBackground = Color(0xFFD1FAE5),
                        title = "Region",
                        subtitle = "Choose where you want to plant trees",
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
                                        .width(160.dp)
                                        .menuAnchor(),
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

            item {
                PreferenceCard {
                    PreferenceItem(
                        icon = Icons.Filled.Schedule,
                        iconColor = Color(0xFFEA580C),
                        iconBackground = Color(0xFFFED7AA),
                        title = "Daily Reminder",
                        subtitle = "Stay motivated to start walking",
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
                    icon = Icons.Filled.Favorite,
                    iconColor = Color(0xFFDC2626),
                    iconBackground = Color(0xFFFEE2E2),
                    title = "Wish List",
                    onClick = {}
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    MenuItemCard(
                        icon = Icons.Filled.Notifications,
                        iconColor = Color(0xFF4F46E5),
                        iconBackground = Color(0xFFE0E7FF),
                        title = "Notifications",
                        onClick = {}
                    )
                    MenuItemCard(
                        icon = Icons.AutoMirrored.Filled.Logout,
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

            item {
                Button(
                    onClick = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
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
private fun AppHeader() {
    val title = "Profile"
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
private fun ProfileCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
                contentDescription = "Profile avatar",
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.LightGray, RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "EcoWalker",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF111827)
                )
                Text(
                    text = "ID: eco_walker_2024",
                    fontSize = 12.sp,
                    color = Color(0xFF6B7280)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(Color(0xFF10B981), shape = CircleShape)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Active today",
                        fontSize = 12.sp,
                        color = Color(0xFF059669)
                    )
                    Text(
                        text = " - ",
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
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = "Go to profile",
                tint = Color(0xFF9CA3AF)
            )
        }
    }
}

@Composable
private fun PreferenceCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        content()
    }
}

@Composable
private fun PreferenceItem(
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
                .background(iconBackground, shape = RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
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
private fun MenuItemCard(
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
                    .background(iconBackground, shape = RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF111827),
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = "Navigate",
                tint = Color(0xFF9CA3AF)
            )
        }
    }
}

