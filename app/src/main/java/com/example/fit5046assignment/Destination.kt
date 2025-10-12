package com.example.fit5046assignment

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.ui.graphics.vector.ImageVector

enum class Destination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    DASHBOARD("dashboard", "Dashboard", Icons.Default.Home),
    PLANHISTORY("planhistory", "PlanHistory", Icons.Default.History),
    TREE("tree", "TreeStore", Icons.Default.Storefront),
    PROFILE("profile", "Profile", Icons.Default.AccountCircle)
}