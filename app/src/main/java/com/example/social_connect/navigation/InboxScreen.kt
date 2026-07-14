package com.example.social_connect.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxScreen(navController: NavController) {
    val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    var chatUsersList by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) } // Pair of (UserId, Username)
    var isLoading by remember { mutableStateOf(true) }

    val backgroundDark = Color(0xFF0D0E12)
    val cardBg = Color(0xFF161820)

    LaunchedEffect(currentUid) {
        val firestore = FirebaseFirestore.getInstance()

        firestore.collection("chats")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    isLoading = false
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val activeUsers = mutableListOf<String>()

                    for (doc in snapshot.documents) {
                        val roomId = doc.id
                        // Check karein agar room ID mein current logged-in user ki ID mojood hai
                        if (roomId.contains(currentUid)) {
                            // Room ID (senderId_receiverId) se target partner ki ID alag karein
                            val parts = roomId.split("_")
                            val partnerId = parts.firstOrNull { it != currentUid } ?: parts.lastOrNull { it != currentUid }
                            if (partnerId != null && !activeUsers.contains(partnerId)) {
                                activeUsers.add(partnerId)
                            }
                        }
                    }

                    if (activeUsers.isEmpty()) {
                        chatUsersList = emptyList()
                        isLoading = false
                    } else {
                        // Un tamam users ka exact data dhoondhein
                        firestore.collection("users")
                            .whereIn("uid", activeUsers)
                            .get()
                            .addOnSuccessListener { usersSnapshot ->
                                val list = usersSnapshot.documents.map {
                                    val uid = it.getString("uid") ?: ""
                                    val username = it.getString("username") ?: "user"
                                    Pair(uid, username)
                                }
                                chatUsersList = list
                                isLoading = false
                            }
                            .addOnFailureListener {
                                isLoading = false
                            }
                    }
                } else {
                    isLoading = false
                }
            }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("My Inbox 💬", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp) }, colors = TopAppBarDefaults.topAppBarColors(containerColor = backgroundDark)) }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().background(backgroundDark).padding(paddingValues)) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Color(0xFFEC4899))
            } else if (chatUsersList.isEmpty()) {
                Text("No active chats yet. Start a chat from user profiles! 💎", color = Color.Gray, modifier = Modifier.align(Alignment.Center), fontSize = 14.sp)
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(chatUsersList) { partner ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    navController.navigate("chat/${partner.first}/${partner.second}")
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBg)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("👤  ", fontSize = 20.sp)
                                Column {
                                    Text(text = "@${partner.second}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text(text = "Tap to view conversation", color = Color.Gray, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}