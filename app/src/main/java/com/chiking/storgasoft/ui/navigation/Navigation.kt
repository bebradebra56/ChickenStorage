package com.chiking.storgasoft.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.chiking.storgasoft.data.model.ThemeMode
import com.chiking.storgasoft.ui.screens.*
import com.chiking.storgasoft.viewmodel.EggViewModel

sealed class BottomNavItem(val route: String, val icon: String, val title: String) {
    object Home : BottomNavItem("main", "🏠", "Home")
    object Storage : BottomNavItem("storage", "📦", "Storage")
    object Calendar : BottomNavItem("calendar", "📅", "Calendar")
    object Analytics : BottomNavItem("analytics", "📊", "Stats")
    object Settings : BottomNavItem("settings", "⚙️", "Settings")
}

@Composable
fun AppNavigation(
    onThemeChange: (ThemeMode) -> Unit,
    viewModel: EggViewModel = viewModel()
) {
    val navController = rememberNavController()
    val currentRoute = currentRoute(navController)
    
    val bottomNavItems = listOf(
        BottomNavItem.Home,
        BottomNavItem.Storage,
        BottomNavItem.Calendar,
        BottomNavItem.Analytics,
        BottomNavItem.Settings
    )
    
    val showBottomBar = currentRoute in bottomNavItems.map { it.route }
    
    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            icon = {
                                Text(
                                    text = item.icon,
                                    style = MaterialTheme.typography.titleLarge
                                )
                            },
                            label = {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            selected = currentRoute == item.route,
                            onClick = {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.startDestinationId) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Main.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.Main.route) {
                MainScreen(
                    onNavigateToAddBatch = {
                        navController.navigate(Screen.AddBatch.route)
                    },
                    onNavigateToStorage = {
                        navController.navigate(Screen.Storage.route)
                    },
                    onNavigateToCalendar = {
                        navController.navigate(Screen.Calendar.route)
                    },
                    onNavigateToAnalytics = {
                        navController.navigate(Screen.Analytics.route)
                    },
                    onNavigateToBatchDetails = { batchId ->
                        navController.navigate(Screen.BatchDetails.createRoute(batchId))
                    },
                    viewModel = viewModel
                )
            }
            
            composable(Screen.AddBatch.route) {
                AddBatchScreen(
                    onNavigateBack = {
                        navController.navigateUp()
                    },
                    viewModel = viewModel
                )
            }
            
            composable(Screen.Storage.route) {
                StorageScreen(
                    onNavigateBack = {
                        navController.navigateUp()
                    },
                    onNavigateToBatchDetails = { batchId ->
                        navController.navigate(Screen.BatchDetails.createRoute(batchId))
                    },
                    viewModel = viewModel
                )
            }
            
            composable(
                route = Screen.BatchDetails.route,
                arguments = listOf(navArgument("batchId") { type = NavType.LongType })
            ) { backStackEntry ->
                val batchId = backStackEntry.arguments?.getLong("batchId") ?: 0L
                BatchDetailsScreen(
                    batchId = batchId,
                    onNavigateBack = {
                        navController.navigateUp()
                    },
                    viewModel = viewModel
                )
            }
            
            composable(Screen.Calendar.route) {
                CalendarScreen(
                    onNavigateBack = {
                        navController.navigateUp()
                    },
                    viewModel = viewModel
                )
            }
            
            composable(Screen.Analytics.route) {
                AnalyticsScreen(
                    onNavigateBack = {
                        navController.navigateUp()
                    },
                    viewModel = viewModel
                )
            }
            
            composable(Screen.Settings.route) {
                SettingsScreen(
                    onNavigateBack = {
                        navController.navigateUp()
                    },
                    onThemeChange = onThemeChange,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun currentRoute(navController: NavHostController): String? {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    return navBackStackEntry?.destination?.route
}

