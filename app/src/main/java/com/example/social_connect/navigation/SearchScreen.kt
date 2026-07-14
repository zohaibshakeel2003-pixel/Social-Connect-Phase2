package com.example.social_connect.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(navController: NavController) {
    var searchQuery by remember { mutableStateOf("") }
    var userList by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var filteredList by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    val backgroundDark = Color(0xFF0D0E12)
    val cardBg = Color(0xFF161820)

    // Initial load: Sare users fetch kar rahe hain cache/realtime ke liye
    LaunchedEffect(Unit) {
        val firestore = FirebaseFirestore.getInstance()
        firestore.collection("users")
            .get()
            .addOnSuccessListener { snapshot ->
                val list = snapshot.documents.mapNotNull { doc ->
                    doc.data?.plus("uid" to doc.id)
                }
                userList = list
                filteredList = list
                isLoading = false
            }
            .addOnFailureListener {
                isLoading = false
            }
    }

    // Real-time query filter local list par lagayein ta-ke search instant ho
    LaunchedEffect(searchQuery) {
        filteredList = if (searchQuery.trim().isEmpty()) {
            userList
        } else {
            userList.filter { user ->
                val username = (user["username"] as? String)?.lowercase() ?: ""
                val name = (user["name"] as? String)?.lowercase() ?: ""
                username.contains(searchQuery.lowercase().trim()) || name.contains(searchQuery.lowercase().trim())
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Search Users 🔍", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = backgroundDark)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundDark)
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // 🔎 Input Search Bar Row
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search by @username or name...", color = Color.Gray) },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = Color.Gray) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = cardBg,
                    unfocusedContainerColor = cardBg,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color(0xFFEC4899),
                    focusedIndicatorColor = Color(0xFFEC4899),
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(12.dp)
            )

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFFEC4899))
                }
            } else if (filteredList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No users found 🌌", color = Color.Gray, fontSize = 14.sp)
                }
            } else {
                // 📋 Filtered Users List
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredList) { user ->
                        val uid = user["uid"] as? String ?: ""
                        val username = user["username"] as? String ?: "user"
                        val name = user["name"] as? String ?: "No Name"

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    // User profile par redirect karein
                                    navController.navigate("profile/$uid")
                                },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBg)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("👤", fontSize = 24.sp)
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(text = name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text(text = "@$username", color = Color.Gray, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}