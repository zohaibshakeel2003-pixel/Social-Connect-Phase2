package com.example.social_connect.navigation

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.social_connect.models.FeedViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(navController: NavController, viewModel: FeedViewModel) {
    val context = LocalContext.current
    var postText by remember { mutableStateOf("") }
    val isLoading by viewModel.isLoading.collectAsState()

    val backgroundDark = Color(0xFF0D0E12) // Obsidian Black
    val inputGlassBg = Color(0xFF161820)// Glass Translucent Text Field

    val premiumGradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFFEC4899), Color(0xFF8B5CF6), Color(0xFF3B82F6))
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Create Inspiration",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                },
                actions = {
                    // Premium Spark Post Button
                    if (!isLoading) {
                        TextButton(
                            onClick = {
                                if (postText.trim().isEmpty()) {
                                    Toast.makeText(context, "Write something first!", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.createPost(
                                        content = postText,
                                        onSuccess = {
                                            Toast.makeText(context, "Shared successfully! ✨", Toast.LENGTH_SHORT).show()
                                            navController.popBackStack() // Wapas Feed par bhej do
                                        },
                                        onError = { error ->
                                            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                                        }
                                    )
                                }
                            }
                        ) {
                            Text(
                                text = "Post",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                style = TextStyle(brush = premiumGradient)
                            )
                        }
                    } else {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp).padding(end = 8.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF8B5CF6)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = backgroundDark)
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundDark)
                .padding(paddingValues)
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {

                // Translucent Glass Input Box
                OutlinedTextField(
                    value = postText,
                    onValueChange = { if (it.length <= 280) postText = it }, // Max character limit 280
                    placeholder = {
                        Text(
                            "What's inspiring you today? Share your thoughts...",
                            color = Color.Gray,
                            fontSize = 15.sp
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(listOf(Color(0xFF8B5CF6).copy(alpha = 0.2f), Color.Transparent)),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = inputGlassBg,
                        unfocusedContainerColor = inputGlassBg,
                        disabledContainerColor = inputGlassBg,
                        focusedIndicatorColor = Color.Transparent,    // Wapas indicator line transparent
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = Color(0xFFEC4899),              // Pink Cursor Restored
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    textStyle = TextStyle(color = Color.White, fontSize = 16.sp, lineHeight = 24.sp),
                    shape = RoundedCornerShape(16.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Character Counter Ring indicator look-alike text
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "${postText.length} / 280",
                        color = if (postText.length >= 250) Color(0xFFEC4899) else Color.Gray.copy(alpha = 0.6f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}