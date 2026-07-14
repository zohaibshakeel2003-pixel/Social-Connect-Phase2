package com.example.social_connect.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.social_connect.models.GeneralProfileViewModel
import com.example.social_connect.R
import com.example.social_connect.ui.theme.components.PostItemCard

@Composable
fun ProfileScreen(userId: String, viewModel: GeneralProfileViewModel,navController: NavController) {
    val profile by viewModel.userProfile.collectAsState()
    val posts by viewModel.userPosts.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val mContext = androidx.compose.ui.platform.LocalContext.current

    val backgroundDark = Color(0xFF0D0E12)
    val cardBackground = Color(0xFF161820)
    val premiumGradient = Brush.horizontalGradient(colors = listOf(Color(0xFFEC4899), Color(0xFF8B5CF6), Color(0xFF3B82F6)))
    val avatarList = listOf(R.drawable.avatar1, R.drawable.avatar2, R.drawable.avatar3, R.drawable.avatar4)

    LaunchedEffect(userId) {
        viewModel.loadUserData(userId)
        viewModel.checkIfFollowing(userId)
    }

    Box(modifier = Modifier.fillMaxSize().background(backgroundDark)) {
        if (isLoading && profile == null) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Color(0xFFEC4899))
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 30.dp)) {
                item {
                    // Header Card Displaying info
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(modifier = Modifier.size(110.dp).border(3.dp, premiumGradient, CircleShape).padding(4.dp).clip(CircleShape)) {
                            Image(painter = painterResource(id = avatarList.getOrNull(profile?.avatarIndex ?: 0) ?: R.drawable.avatar1), contentDescription = "Profile")
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = profile?.fullName ?: "Loading...", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(text = "@${profile?.username ?: ""}", fontSize = 14.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = profile?.bio ?: "No bio yet.", fontSize = 14.sp, color = Color.LightGray, modifier = Modifier.padding(horizontal = 20.dp))
                        // ProfileScreen.kt ke andar bio text ke neeche add karein:
                        val currentUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
                        val isFollowing by viewModel.isFollowing.collectAsState()

// Apni profile par follow button hide karne ka safe condition check
                        if (userId != currentUid && profile != null) {
                            Spacer(modifier = Modifier.height(16.dp))

                            // Donon buttons ko ek sath row mein align karne ke liye
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // 1. ➕ FOLLOW / UNFOLLOW BUTTON
                                Button(
                                    onClick = { viewModel.toggleFollow(userId) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isFollowing) Color.DarkGray else Color(0xFFEC4899)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f) // Donon buttons barabar space lein ge
                                        .height(44.dp)
                                ) {
                                    Text(
                                        text = if (isFollowing) "Unfollow" else "Follow",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }

                                // 💬 2. REAL-TIME CHAT MESSAGE BUTTON
                                Button(
                                    onClick = {
                                        // Direct dynamic route mapping par navigate karein ge
                                        val safeUsername = profile?.username?.ifEmpty { "user" }
                                        navController.navigate("chat/$userId/$safeUsername")
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF8B5CF6) // Elegant Purple Theme Accent
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text("💬 ", fontSize = 14.sp)
                                        Text(
                                            text = "Message",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = Color.Gray.copy(alpha = 0.2f))
                        Spacer(modifier = Modifier.height(10.dp))

                        Text("Posts Contribution (${posts.size})", fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 16.sp, modifier = Modifier.align(Alignment.Start))
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }

                // Render specific users posted lists
                items(posts) { post ->
                    val currentUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
                    val feedViewModel = androidx.lifecycle.viewmodel.compose.viewModel<com.example.social_connect.models.FeedViewModel>()

                    PostItemCard(
                        post = post,
                        avatarList = avatarList,
                        cardBg = cardBackground,
                        currentUid = currentUid,
                        navController = navController, // Pass profile screen's nav controller here
                        onLikeClick = { feedViewModel.toggleLike(post.postId) },
                        onDeleteClick = {
                            feedViewModel.deletePost(
                                postId = post.postId,
                                onSuccess = {
                                    android.widget.Toast.makeText(mContext, "Post deleted from profile! 🗑️", android.widget.Toast.LENGTH_SHORT).show()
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