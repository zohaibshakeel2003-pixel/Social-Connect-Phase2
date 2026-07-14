package com.example.social_connect.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.social_connect.models.FeedViewModel
import com.example.social_connect.models.GeneralProfileViewModel
import com.example.social_connect.navigation.HomeScreen
import com.example.social_connect.navigation.ProfileScreen
import com.example.social_connect.navigation.SettingsScreen
import com.google.firebase.auth.FirebaseAuth

@Composable
fun MainScaffold(
    rootNavController: NavHostController,
    feedViewModel: FeedViewModel,
    generalProfileViewModel: GeneralProfileViewModel
) {
    val nestedNavController = rememberNavController()
    val navBackStackEntry by nestedNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF161820)) { // Cyberpunk Dark Tab Bar

                // 🪐 HOME TAB
                NavigationBarItem(
                    selected = currentRoute == Screen.Home.route,
                    onClick = {
                        nestedNavController.navigate(Screen.Home.route) {
                            popUpTo(nestedNavController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Text("🏠", fontSize = 20.sp) },
                    label = { Text("Home", color = Color.White) }
                )

                // 👤 PROFILE TAB
                NavigationBarItem(
                    selected = currentRoute?.startsWith("profile/") == true,
                    onClick = {
                        nestedNavController.navigate("profile/$currentUid") {
                            popUpTo(nestedNavController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Text("👤", fontSize = 20.sp) },
                    label = { Text("Profile", color = Color.White) }
                )
                // 🔍 SEARCH TAB
                NavigationBarItem(
                    selected = currentRoute == "search_users",
                    onClick = {
                        nestedNavController.navigate("search_users") {
                            popUpTo(nestedNavController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Text("🔍", fontSize = 20.sp) },
                    label = { Text("Search", color = Color.White) }
                )

                // ⚙️ SETTINGS TAB
                NavigationBarItem(
                    selected = currentRoute == Screen.Settings.route,
                    onClick = {
                        nestedNavController.navigate(Screen.Settings.route) {
                            popUpTo(nestedNavController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Text("⚙️", fontSize = 20.sp) },
                    label = { Text("Settings", color = Color.White) }
                )

            }
        }
    ) { paddingValues ->
        NavHost(
            navController = nestedNavController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(navController = rootNavController, viewModel = feedViewModel)
            }

            composable("profile/{userId}") { backStackEntry ->
                val targetUserId = backStackEntry.arguments?.getString("userId") ?: ""
                ProfileScreen(
                    userId = targetUserId,
                    viewModel = generalProfileViewModel,
                    navController = rootNavController
                )
            }
            composable("search_users") {
                SearchScreen(navController = rootNavController)
            }

            composable(Screen.Settings.route) {
                SettingsScreen(rootNavController = rootNavController)
            }
        }
    }
}