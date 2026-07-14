package com.example.social_connect.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.social_connect.R
import com.example.social_connect.models.ProfileViewModel
import com.example.social_connect.navigation.Screen
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(navController: NavController,profileViewModel: ProfileViewModel) {
    // Shuru mein scale bohot chota (0.2f) hoga taake "burst" effect aaye
    val scale = remember { Animatable(0.2f) }
    val logoAlpha = remember { Animatable(0f) }
    val currentUser = FirebaseAuth.getInstance().currentUser
    LaunchedEffect(key1 = true) {
        // Dono animations ko parallel chalane ke liye launch blocks
        launch {
            logoAlpha.animateTo(
                targetValue = 1f,
                // 700ms mein soft fade-in
                animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
            )
        }

        launch {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 1100, // Duration thodi barha di taake makkhan jaisa flow aaye
                    easing = { t ->
                        // Clean Cubic-Overshoot Formula (Sirf 1 dafa smoothly bada ho kar wapas aayega)
                        val tension = 2.0f
                        val newValue = t - 1.0f
                        newValue * newValue * ((tension + 1.0f) * newValue + tension) + 1.0f
                    }
                )
            )
        }

        // Splash Screen hold time (Total 2.5 seconds screen stay karegi)
        delay(2500)
        // SplashScreen.kt ke LaunchedEffect ke andar delay(2000) ke baad:

        if (currentUser != null) {
            // Agar logged in hai, to check karo profile bani hai ya nahi
            profileViewModel.checkUserProfileExists { exists ->
                if (exists) {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                } else {
                    navController.navigate(Screen.SetupProfile.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            }
        } else {
            navController.navigate(Screen.Login.route) {
                popUpTo(Screen.Splash.route) { inclusive = true }
            }
        }

        // Firebase Auth Navigation Check

        if (currentUser != null) {
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Splash.route) { inclusive = true }
            }
        } else {
            navController.navigate(Screen.Login.route) {
                popUpTo(Screen.Splash.route) { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF000000)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_app_logo),
                contentDescription = "Social Connect Logo",
                modifier = Modifier
                    .size(240.dp) // Size barha kar 240.dp kar diya
                    .scale(scale.value)
                    .alpha(logoAlpha.value)
            )

            Spacer(modifier = Modifier.height(16.dp))

//            Text(
//                text = "CONNECT . SHARE . INSPIRE",
//                style = MaterialTheme.typography.bodySmall.copy(
//                    fontWeight = FontWeight.Bold,
//                    letterSpacing = 3.sp
//                ),
//                color = Color.White.copy(alpha = 0.6f * logoAlpha.value),
//                modifier = Modifier.alpha(logoAlpha.value)
//            )
        }
    }
}