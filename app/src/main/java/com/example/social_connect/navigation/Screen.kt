package com.example.social_connect.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    // Auth Screens
    object Login : Screen("login")
    object SignUp : Screen("signup")

    // Main App Screens
    object Home : Screen("home")
    object SetupProfile : Screen("setup_profile")
    object Settings : Screen("settings")
    object CreatePost : Screen("create_post")
    object ProfileScreen : Screen("profile/{userId}") {
        fun createRoute(userId: String) = "profile/$userId"
    }
}