package com.example.social_connect

import LoginScreen
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.social_connect.auth.AuthViewModel
import com.example.social_connect.models.ChatViewModel
import com.example.social_connect.models.FeedViewModel
import com.example.social_connect.models.GeneralProfileViewModel
import com.example.social_connect.models.ProfileViewModel
import com.example.social_connect.navigation.ChatScreen
import com.example.social_connect.navigation.CommentsScreen
import com.example.social_connect.navigation.CreatePostScreen
import com.example.social_connect.navigation.HomeScreen
import com.example.social_connect.navigation.InboxScreen
import com.example.social_connect.navigation.MainScaffold
import com.example.social_connect.navigation.NotificationsScreen
import com.example.social_connect.navigation.ProfileScreen
import com.example.social_connect.navigation.SetupProfileScreen
import com.example.social_connect.navigation.Screen
import com.example.social_connect.navigation.SearchScreen
import com.example.social_connect.navigation.SettingsScreen
import com.example.social_connect.navigation.SignUpScreen
//import com.example.social_connect.navigation.SplashScreen
import com.example.social_connect.ui.SplashScreen
import com.example.social_connect.ui.theme.SocialConnectTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // OnCreate ke andar setContent block:
        setContent {
            SocialConnectTheme {
                val navController = rememberNavController()

                // ViewModel ka instance create karein
                val authViewModel = androidx.lifecycle.viewmodel.compose.viewModel<AuthViewModel>()
                val profileViewModel = androidx.lifecycle.viewmodel.compose.viewModel<ProfileViewModel>()
                val feedViewModel = androidx.lifecycle.viewmodel.compose.viewModel<FeedViewModel>()
                val generalProfileViewModel = androidx.lifecycle.viewmodel.compose.viewModel<GeneralProfileViewModel>()
                val chatViewModel = androidx.lifecycle.viewmodel.compose.viewModel<ChatViewModel>()
                NavHost(
                    navController = navController,
                    startDestination = Screen.Splash.route // Ab app Splash se shuru hogi!
                ) {
                    composable(Screen.Splash.route) {
                        SplashScreen(navController = navController, profileViewModel)
                    }
                    composable(Screen.Login.route) {
                        LoginScreen(navController = navController, viewModel = authViewModel,profileViewModel)
                    }
                    composable(Screen.SignUp.route) {
                        SignUpScreen(navController = navController, viewModel = authViewModel)
                    }
                    composable(Screen.SetupProfile.route) {
                        SetupProfileScreen(navController = navController, viewModel = profileViewModel)
                    }
                    composable(Screen.Home.route) {
                        HomeScreen(navController = navController, viewModel = feedViewModel)
                    }
                    composable(Screen.CreatePost.route) {
                        CreatePostScreen(navController = navController, viewModel = feedViewModel)
                    }
                    composable("profile/{userId}") { backStackEntry ->
                        val targetUserId = backStackEntry.arguments?.getString("userId") ?: ""
                        ProfileScreen(
                            userId = targetUserId,
                            viewModel = generalProfileViewModel,
                            navController = navController // 👈 Yeh parameter yahan se pass kar dein
                        )
                    }
                    composable("comments/{postId}") { backStackEntry ->
                        val pid = backStackEntry.arguments?.getString("postId") ?: ""
                        CommentsScreen(postId = pid, viewModel = feedViewModel)
                    }
                    composable("notifications") {
                        NotificationsScreen()
                    }
                    composable(Screen.Home.route) {
                        MainScaffold(
                            rootNavController = navController,
                            feedViewModel = feedViewModel,
                            generalProfileViewModel = generalProfileViewModel
                        )
                    }
                    composable("chat/{userId}/{username}") { backStackEntry ->
                        val targetId = backStackEntry.arguments?.getString("userId") ?: ""
                        val targetUser = backStackEntry.arguments?.getString("username") ?: "Chat"
                        ChatScreen(receiverId = targetId, receiverUsername = targetUser, viewModel = chatViewModel)
                    }
                    composable("inbox") {
                        InboxScreen(navController = navController)
                    }
                    composable("search_users") {
                        SearchScreen(navController = navController)
                    }
                }
            }
        }
    }
}