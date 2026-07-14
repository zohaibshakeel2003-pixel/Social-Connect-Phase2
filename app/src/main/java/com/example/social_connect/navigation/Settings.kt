package com.example.social_connect.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(rootNavController: NavController) {
    val backgroundDark = Color(0xFF0D0E12)
    val cardBg = Color(0xFF161820)

    Scaffold(
        topBar = { TopAppBar(title = { Text("App Settings", color = Color.White, fontWeight = FontWeight.Bold) }, colors = TopAppBarDefaults.topAppBarColors(containerColor = backgroundDark)) }
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().background(backgroundDark).padding(paddingValues).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Account Preferences", color = Color.Gray, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)

            // Version Indicator Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = cardBg)
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("SocialConnect Version", color = Color.White)
                    Text("v1.4.0 (2026)", color = Color.Cyan, fontWeight = FontWeight.Bold)
                }
            }

            // Logout Action Button
            Card(
                modifier = Modifier.fillMaxWidth().clickable {
                    FirebaseAuth.getInstance().signOut()
                    rootNavController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = cardBg)
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("🚪  Sign Out of Account", color = Color.Red, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}