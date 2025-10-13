package com.example.fit5046assignment

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.getValue
import com.example.a2_profilepreference.ProfilePreferencesScreen
import com.example.fit5046assignment.ui.theme.Fit5046assignmentTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Fit5046assignmentTheme {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "login") {
                    composable("login") {
                        Login(
                            onLogin = { navController.navigate("main") { popUpTo("login") { inclusive = true } } },
                            onGoToRegister = { navController.navigate("register") },
                            onGoToForgetPassword = { navController.navigate("forget_password") }
                        )
                    }
                    composable("register") {
                        Register(
                            onRegister = {
                                navController.navigate("login") {
                                    popUpTo("login") { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            onGoToLogin = {
                                navController.navigate("login") {
                                    popUpTo("login") { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }
                    composable("forget_password") {
                        ForgetPassword(
                            onSendCode = {
                                navController.navigate("login") {
                                    popUpTo("login") { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            onGoToLogin = {
                                navController.navigate("login") {
                                    popUpTo("login") { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }
                    composable("main") {
                        MainScreen(trees = getSampleTrees())
                    }
                }
            }
        }
    }

    // sample data
    private fun getSampleTrees(): List<Tree> {
        return listOf(
            Tree("Gum Tree", "Location A", "Description", 1000, R.drawable.gum_tree),
            Tree("Maple Tree", "Location B", "Description", 1000, R.drawable.maple_tree),
            Tree("Callery Pear", "Location C", "Description", 1000, R.drawable.callery_pear)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(trees: List<Tree>) {
    val navController = rememberNavController()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(
                    "Echo Walk",
                    style = MaterialTheme.typography.titleLarge
                )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF4CAF50),
                    titleContentColor = Color.White,      // Title text
                    navigationIconContentColor = Color.White, // Menu icon
                )
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.padding(bottom = 20.dp),
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                // iterate through enum values
                Destination.entries.forEach { destination ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                destination.icon, contentDescription =
                                destination.label
                            )
                        },
                        label = { Text(destination.label) },
                        selected = currentDestination?.route == destination.route,
                        onClick = {
                            navController.navigate(destination.route) {

                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Destination.DASHBOARD.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Destination.DASHBOARD.route) { DashboardScreen() }
            composable(Destination.PLANHISTORY.route) { PlanHistoryScreen() }
            composable(Destination.TREE.route) { TreeStoreScreen(trees = trees) }
            composable(Destination.PROFILE.route) { ProfilePreferencesScreen() }
        }
    }
}