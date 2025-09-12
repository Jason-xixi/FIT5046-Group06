package au.monash.health2earth.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.ui.graphics.vector.ImageVector

// Bottom bar destinations
enum class Destination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    DASHBOARD("dashboard", "Home", Icons.Filled.Home),

    PLAN_HISTORY("plan_history", "Plan/History", Icons.Filled.History)
}
