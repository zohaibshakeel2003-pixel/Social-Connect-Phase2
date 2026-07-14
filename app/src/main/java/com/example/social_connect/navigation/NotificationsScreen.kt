package com.example.social_connect.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen() {
    val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    var notificationsList by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }

    val backgroundDark = Color(0xFF0D0E12)
    val cardBg = Color(0xFF161820)

    LaunchedEffect(currentUid) {
        FirebaseFirestore.getInstance().collection("notifications")
            .whereEqualTo("targetUid", currentUid)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    notificationsList = snapshot.documents.map { it.data ?: emptyMap() }
                }
            }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Notifications activity", fontSize = 18.sp, fontWeight = FontWeight.Bold) }) }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().background(backgroundDark).padding(paddingValues)) {
            if (notificationsList.isEmpty()) {
                Text("No activity yet 💎", color = Color.Gray, modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(notificationsList) { notif ->
                        Box(modifier = Modifier.fillMaxWidth().background(cardBg, RoundedCornerShape(12.dp)).padding(14.dp)) {
                            Text(text = notif["message"]?.toString() ?: "", color = Color.White, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}