package com.example.social_connect.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.social_connect.models.FeedViewModel
import com.example.social_connect.ui.theme.components.TimeAgo
import com.example.social_connect.R
import com.example.social_connect.navigation.Screen
import com.example.social_connect.models.Post
import com.example.social_connect.ui.theme.components.AnimatedLikeButton
import com.example.social_connect.ui.theme.components.PostItemCard
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, viewModel: FeedViewModel) {
    val posts by viewModel.posts.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val mContext = androidx.compose.ui.platform.LocalContext.current

    var menuExpanded by remember { mutableStateOf(false) }
    val currentUserProfile by viewModel.currentUserState.collectAsState()

    val backgroundDark = Color(0xFF0D0E12) // Original Cyberpunk Charcoal Dark
    val cardBackground = Color(0xFF161820) // Original Card Bg

// 💎 Original Pink, Purple & Blue Horizontal Gradient
    val premiumGradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFFEC4899), Color(0xFF8B5CF6), Color(0xFF3B82F6))
    )

// Original Soft Glowing Border
    val neonGlowBorder = Brush.linearGradient(
        colors = listOf(Color(0xFFEC4899).copy(alpha = 0.8f), Color(0xFF8B5CF6).copy(alpha = 0.2f))
    )

    val avatarList = listOf(R.drawable.avatar1, R.drawable.avatar2, R.drawable.avatar3, R.drawable.avatar4)

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Screen.CreatePost.route) },
                shape = CircleShape, // Wapas circular shape
                containerColor = Color.Transparent,
                modifier = Modifier.size(60.dp).border(width = 1.5.dp, brush = premiumGradient, shape = CircleShape)
            ) {
                Box(modifier = Modifier.fillMaxSize().background(premiumGradient), contentAlignment = Alignment.Center) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Create", tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().background(backgroundDark).padding(paddingValues)) {
            Column(modifier = Modifier.fillMaxSize()) {

                // 🪐 Top Bar with Dropdown Action Menu
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("SocialConnect", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black, brush = premiumGradient))
                    // HomeScreen.kt ke Top Row ke andar profile avatar box ke pehle laga dein:
                    IconButton(onClick = { navController.navigate("notifications") }) {
                        Icon(
                            painter = painterResource(id = android.R.drawable.ic_popup_reminder), // Bell like notification icon placeholder
                            contentDescription = "Notifications",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = { navController.navigate("inbox") }) {
                        Icon(
                            painter = painterResource(id = android.R.drawable.stat_notify_chat), // Message placeholder icon
                            contentDescription = "Inbox",
                            tint = Color.White
                        )
                    }
                    Box {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .border(width = 2.dp, brush = premiumGradient, shape = CircleShape)
                                .padding(2.dp)
                                .clip(CircleShape)
                                .clickable { menuExpanded = true }
                        ) {
                            val myAvatar = avatarList.getOrNull(currentUserProfile?.avatarIndex ?: 0) ?: R.drawable.avatar1
                            Image(
                                painter = painterResource(id = myAvatar),
                                contentDescription = "Menu"
                            )
                        }

                        // Dropdown Option
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            modifier = Modifier.background(Color(0xFF1A1C24))
                        ) {
                            DropdownMenuItem(
                                text = { Text("View Profile", color = Color.White) },
                                onClick = {
                                    menuExpanded = false
                                    navController.navigate("profile/$currentUid")
                                }
                            )
                            Divider(color = Color.Gray.copy(alpha = 0.2f))
                            DropdownMenuItem(
                                text = { Text("Logout", color = Color.Red) },
                                onClick = {
                                    menuExpanded = false
                                    FirebaseAuth.getInstance().signOut()
                                    navController.navigate(Screen.Login.route) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }

                // Posts Stream
                if (isLoading && posts.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF8B5CF6))
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 90.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        items(posts) { post ->
                            PostItemCard(
                                post = post,
                                avatarList = avatarList,
                                cardBg = cardBackground,
                                currentUid = currentUid,
                                navController = navController,
                                onLikeClick = { viewModel.toggleLike(post.postId)
                                    viewModel.toggleLikeWithNotif(post)},
                                onDeleteClick = {
                                    viewModel.deletePost(
                                        postId = post.postId,
                                        onSuccess = {
                                            android.widget.Toast.makeText(mContext, "Post deleted successfully! 🗑️", android.widget.Toast.LENGTH_SHORT).show()
                                        },
                                        onError = { error ->
                                            android.widget.Toast.makeText(mContext, "Error: $error", android.widget.Toast.LENGTH_LONG).show()
                                        }
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}