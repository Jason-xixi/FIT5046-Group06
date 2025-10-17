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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.fit5046assignment.ui.theme.Fit5046assignmentTheme
import com.example.fit5046assignment.data.User

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Fit5046assignmentTheme {
                val navController = rememberNavController()
                var currentUser by remember { mutableStateOf<User?>(null) }
                NavHost(navController = navController, startDestination = Destination.LOGIN.route) {
                    composable(Destination.LOGIN.route) {
                        Login(
                            onLogin = { user ->
                                currentUser = user
                                navController.navigate(Destination.MAIN.route) {
                                    popUpTo(Destination.LOGIN.route) { inclusive = true }
                                }
                            },
                            onGoToRegister = { navController.navigate(Destination.REGISTER.route) },
                            onGoToForgetPassword = { navController.navigate(Destination.FORGET_PASSWORD.route) }
                        )
                    }
                    composable(Destination.REGISTER.route) {
                        Register(
                            onRegister = {
                                navController.navigate(Destination.LOGIN.route) {
                                    popUpTo(Destination.LOGIN.route) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            onGoToLogin = {
                                navController.navigate(Destination.LOGIN.route) {
                                    popUpTo(Destination.LOGIN.route) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }
                    composable(Destination.FORGET_PASSWORD.route) {
                        ForgetPassword(
                            onSendCode = {
                                navController.navigate(Destination.LOGIN.route) {
                                    popUpTo(Destination.LOGIN.route) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            onGoToLogin = {
                                navController.navigate(Destination.LOGIN.route) {
                                    popUpTo(Destination.LOGIN.route) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }
                    composable(Destination.MAIN.route) {
                        MainScreen(
                            trees = getSampleTrees(),
                            currentUser = currentUser,
                            onSignOut = {
                                currentUser = null
                                navController.navigate(Destination.LOGIN.route) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            },
                            onUserUpdated = { updatedUser ->
                                currentUser = updatedUser
                            }
                        )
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
fun MainScreen(
    trees: List<Tree>,
    currentUser: User?,
    onSignOut: () -> Unit,
    onUserUpdated: (User) -> Unit
) {
    val navController = rememberNavController()
    val planViewModel: PlanViewModel = viewModel()
    val dashboardViewModel: DashboardViewModel = viewModel()

    LaunchedEffect(currentUser?.uid) {
        planViewModel.onUserChanged(currentUser)
        dashboardViewModel.onUserChanged(currentUser)
    }

    // List of destinations to be shown in the bottom bar
    val bottomBarDestinations = listOf(
        Destination.DASHBOARD,
        Destination.PLAN,
        Destination.HISTORY,
        Destination.PROFILE
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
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

                bottomBarDestinations.forEach { destination ->
                    // Since we are iterating through a list that we know has non-null icons and labels,
                    // we can use the non-null assertion operator (!!) for simplicity and clarity.
                    val destinationPrefix = destination.route.substringBefore("/")
                    val currentRoute = currentDestination?.route.orEmpty()
                    val isSelected = currentRoute == destination.route ||
                        currentRoute.startsWith("$destinationPrefix/")

                    NavigationBarItem(
                        icon = {
                            Icon(destination.icon!!, contentDescription = destination.label)
                        },
                        label = { Text(destination.label!!) },
                        selected = isSelected,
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
            composable(Destination.DASHBOARD.route) { DashboardScreen(currentUser = currentUser, viewModel = dashboardViewModel) }
            composable(Destination.PLAN.route) {
                PlanListScreen(
                    navController = navController,
                    planViewModel = planViewModel
                )
            }
            composable(Destination.PLAN_CREATE.route) {
                PlanCreateScreen(
                    planViewModel = planViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Destination.PLAN_DETAILS.route,
                arguments = listOf(navArgument("planId") { type = NavType.StringType })
            ) { backStackEntry ->
                val planId = backStackEntry.arguments?.getString("planId")
                if (planId == null) {
                    navController.popBackStack()
                } else {
                    PlanDetailScreen(
                        planId = planId,
                        navController = navController,
                        planViewModel = planViewModel
                    )
                }
            }
            composable(Destination.HISTORY.route) { HistoryScreen() }
            composable(Destination.TREE.route) {
                TreeStoreScreen(
                    trees = trees,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Destination.PROFILE.route) {
                ProfilePreferencesScreen(
                    user = currentUser,
                    onSignOut = onSignOut,
                    onViewProfile = {
                        navController.navigate(Destination.PROFILE_DETAILS.route)
                    },
                    onOpenTreeStore = {
                        navController.navigate(Destination.TREE.route)
                    }
                )
            }
            composable(Destination.PROFILE_DETAILS.route) {
                ProfileDetailsScreen(
                    user = currentUser,
                    onBack = { navController.popBackStack() },
                    onUserUpdated = { updatedUser ->
                        onUserUpdated(updatedUser)
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
