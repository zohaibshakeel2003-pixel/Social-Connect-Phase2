package com.example.social_connect.navigation

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.social_connect.models.ProfileViewModel
import com.example.social_connect.R
import com.example.social_connect.navigation.Screen
import com.example.social_connect.ui.theme.components.PrimaryButton
import com.example.social_connect.ui.theme.components.SocialTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupProfileScreen(navController: NavController, viewModel: ProfileViewModel) {
    val context = LocalContext.current
    val isLoading by viewModel.isLoading.collectAsState()

    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var selectedAvatarIndex by remember { mutableStateOf(0) }

    var usernameError by remember { mutableStateOf<String?>(null) }

    // Hamare drawables wale avatars ki list
    val avatarList = listOf(
        R.drawable.avatar1, // Make sure yeh images drawable mein hon
        R.drawable.avatar2,
        R.drawable.avatar3,
        R.drawable.avatar4
    )

    val premiumGradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFFEC4899), Color(0xFF8B5CF6), Color(0xFF3B82F6))
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Setup Profile", fontWeight = FontWeight.Bold, fontSize = 20.sp) }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Choose Your Avatar",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Horizontal Avatar Picker
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                itemsIndexed(avatarList) { index, avatarRes ->
                    val isSelected = selectedAvatarIndex == index
                    Box(
                        modifier = Modifier
                            .size(85.dp)
                            .clip(CircleShape)
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                brush = if (isSelected) premiumGradient else Brush.linearGradient(listOf(Color.Gray, Color.Gray)),
                                shape = CircleShape
                            )
                            .clickable { selectedAvatarIndex = index },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = avatarRes),
                            contentDescription = "Avatar $index",
                            modifier = Modifier.size(75.dp).clip(CircleShape)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Fields
            SocialTextField(value = fullName, onValueChange = { fullName = it }, hint = "Full Name", leadingIcon = Icons.Default.Person)
            SocialTextField(value = username, onValueChange = { username = it; usernameError = null }, hint = "Unique Username", leadingIcon = Icons.Default.Person, errorText = usernameError)
            SocialTextField(value = bio, onValueChange = { bio = it }, hint = "Write something about yourself...", leadingIcon = Icons.Default.Info)

            Spacer(modifier = Modifier.height(40.dp))

            if (isLoading) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            } else {
                PrimaryButton(
                    text = "Save & Finish",
                    onClick = {
                        if (username.isEmpty()) {
                            usernameError = "Username cannot be empty"
                        } else {
                            viewModel.saveUserProfile(
                                fullName = fullName,
                                username = username,
                                avatarIndex = selectedAvatarIndex,
                                bio = bio,
                                onSuccess = {
                                    Toast.makeText(context, "Profile Created!", Toast.LENGTH_SHORT).show()
                                    // Profile save hone ke baad direct Home Feed pe bhejein
                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(Screen.Splash.route) { inclusive = true }
                                    }
                                },
                                onError = { errorMsg ->
                                    Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                                }
                            )
                        }
                    }
                )
            }
        }
    }
}