package com.example.fit5046assignment

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.ui.graphics.vector.ImageVector

enum class Destination(
    val route: String,
    val label: String? = null,      // Make nullable and provide a default value
    val icon: ImageVector? = null  // Make nullable and provide a default value
){

    LOGIN("login"),
    REGISTER("register"),
    FORGET_PASSWORD("forget_password"),
    MAIN("main"),

    DASHBOARD("dashboard", "Dashboard", Icons.Default.Home),
    PLAN("plan", "Plan", Icons.Default.Flag),
    HISTORY("history", "History", Icons.Default.History),
    PLAN_CREATE("plan/create"),
    PLAN_DETAILS("plan/details/{planId}"),
    TREE("tree"),
    MY_TREES("profile/myTrees"),
    PROFILE("profile", "Profile", Icons.Default.AccountCircle),
    PROFILE_DETAILS("profile/details")
}
