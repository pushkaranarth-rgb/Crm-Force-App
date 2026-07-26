package com.example

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.BiometricLockOverlay
import com.example.ui.screens.AddEditInquiryScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.InquiryDetailScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.StakeholdersDirectoryScreen
import com.example.ui.screens.UpdatesScreen
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SalesProTheme
import com.example.ui.viewmodel.SalesViewModel

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: SalesViewModel = viewModel()
            val isDarkMode by viewModel.isDarkMode.collectAsState()
            SalesProTheme(darkTheme = isDarkMode) {
                MainAppScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainAppScreen(viewModel: SalesViewModel = viewModel()) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val unreadCount by viewModel.unreadUpdateCount.collectAsState()
    val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsState()
    val isBiometricUnlocked by viewModel.isBiometricUnlocked.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    if (isBiometricEnabled && !isBiometricUnlocked) {
        BiometricLockOverlay(
            currentUser = currentUser,
            onUnlockSuccess = { viewModel.setBiometricUnlocked(true) }
        )
    } else {
        // Hide bottom navigation bar on detail and add inquiry screens
        val showBottomBar = currentRoute in listOf("dashboard", "updates", "directory", "reminders")

        Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = NavyPrimary,
                    contentColor = Color.White
                ) {
                    NavigationBarItem(
                        selected = currentRoute == "dashboard",
                        onClick = {
                            navController.navigate("dashboard") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Analytics, contentDescription = "Pipeline") },
                        label = { Text("Pipeline", fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyanAccent,
                            selectedTextColor = CyanAccent,
                            indicatorColor = NavyPrimary.copy(alpha = 0.5f),
                            unselectedIconColor = Color.White.copy(alpha = 0.6f),
                            unselectedTextColor = Color.White.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.testTag("nav_tab_pipeline")
                    )

                    NavigationBarItem(
                        selected = currentRoute == "updates",
                        onClick = {
                            navController.navigate("updates") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            if (unreadCount > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge(containerColor = Color.Red) {
                                            Text("$unreadCount", color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.History, contentDescription = "Updates")
                                }
                            } else {
                                Icon(Icons.Default.History, contentDescription = "Updates")
                            }
                        },
                        label = { Text("Updates", fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyanAccent,
                            selectedTextColor = CyanAccent,
                            indicatorColor = NavyPrimary.copy(alpha = 0.5f),
                            unselectedIconColor = Color.White.copy(alpha = 0.6f),
                            unselectedTextColor = Color.White.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.testTag("nav_tab_updates")
                    )

                    NavigationBarItem(
                        selected = currentRoute == "directory",
                        onClick = {
                            navController.navigate("directory") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Contacts, contentDescription = "Directory") },
                        label = { Text("Directory", fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyanAccent,
                            selectedTextColor = CyanAccent,
                            indicatorColor = NavyPrimary.copy(alpha = 0.5f),
                            unselectedIconColor = Color.White.copy(alpha = 0.6f),
                            unselectedTextColor = Color.White.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.testTag("nav_tab_directory")
                    )

                    NavigationBarItem(
                        selected = currentRoute == "reminders",
                        onClick = {
                            navController.navigate("reminders") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Notifications, contentDescription = "Alerts") },
                        label = { Text("Reminders", fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyanAccent,
                            selectedTextColor = CyanAccent,
                            indicatorColor = NavyPrimary.copy(alpha = 0.5f),
                            unselectedIconColor = Color.White.copy(alpha = 0.6f),
                            unselectedTextColor = Color.White.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.testTag("nav_tab_reminders")
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "dashboard",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("dashboard") {
                DashboardScreen(
                    viewModel = viewModel,
                    onInquiryClick = { inquiryId ->
                        navController.navigate("inquiry_detail/$inquiryId")
                    },
                    onAddNewInquiryClick = {
                        navController.navigate("add_edit_inquiry")
                    },
                    onEditInquiryClick = { inquiryId ->
                        navController.navigate("add_edit_inquiry?inquiryId=$inquiryId")
                    }
                )
            }

            composable("updates") {
                UpdatesScreen(
                    viewModel = viewModel,
                    onInquiryClick = { inquiryId ->
                        navController.navigate("inquiry_detail/$inquiryId")
                    }
                )
            }

            composable(
                route = "inquiry_detail/{inquiryId}",
                arguments = listOf(navArgument("inquiryId") { type = NavType.LongType })
            ) { backStackEntry ->
                val inquiryId = backStackEntry.arguments?.getLong("inquiryId") ?: 0L
                InquiryDetailScreen(
                    inquiryId = inquiryId,
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() },
                    onEditClick = { id ->
                        navController.navigate("add_edit_inquiry?inquiryId=$id")
                    }
                )
            }

            composable(
                route = "add_edit_inquiry?inquiryId={inquiryId}",
                arguments = listOf(navArgument("inquiryId") {
                    type = NavType.LongType
                    defaultValue = -1L
                })
            ) { backStackEntry ->
                val inquiryId = backStackEntry.arguments?.getLong("inquiryId") ?: -1L
                AddEditInquiryScreen(
                    inquiryId = inquiryId,
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable("directory") {
                StakeholdersDirectoryScreen(viewModel = viewModel)
            }

            composable("reminders") {
                RemindersScreen(viewModel = viewModel)
            }
        }
    }
}
}

