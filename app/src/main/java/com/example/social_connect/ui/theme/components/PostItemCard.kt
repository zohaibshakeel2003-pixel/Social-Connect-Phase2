package com.example.social_connect.ui.theme.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.social_connect.R
import com.example.social_connect.models.Post
import com.example.social_connect.ui.theme.components.TimeAgo

@Composable
fun PostItemCard(
    post: Post,
    avatarList: List<Int>,
    cardBg: Color,
    currentUid: String,
    navController: NavController,
    onLikeClick: () -> Unit,
    onDeleteClick: () -> Unit = {}
) {
    val isLiked = post.likedBy.contains(currentUid)
    val isMyPost = post.uid == currentUid
    val neonGlowBorder = Brush.linearGradient(
        colors = listOf(Color(0xFFEC4899).copy(alpha = 0.8f), Color(0xFF8B5CF6).copy(alpha = 0.2f))
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            // Wapas ambient glowing shadows setup
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = Color(0xFFEC4899).copy(alpha = 0.15f),
                spotColor = Color(0xFF8B5CF6).copy(alpha = 0.25f)
            )
            .border(width = 1.2.dp, brush = neonGlowBorder, shape = RoundedCornerShape(22.dp)), // 22.dp radius restored
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Identity Click
                Row(
                    modifier = Modifier.weight(1f).clickable { navController.navigate("profile/${post.uid}") },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = avatarList.getOrNull(post.avatarIndex) ?: R.drawable.avatar1),
                        contentDescription = "Avatar",
                        modifier = Modifier.size(46.dp).clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = "@${post.username}", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                        Text(text = TimeAgo.format(post.timestamp), color = Color.Gray, fontSize = 11.sp)
                    }
                }

                // Delete Button: visible only for owner
                if (isMyPost) {
                    IconButton(onClick = onDeleteClick) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.7f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(text = post.content, color = Color.White.copy(alpha = 0.9f), fontSize = 15.sp, lineHeight = 22.sp)
            Spacer(modifier = Modifier.height(16.dp))

            // Interactions Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnimatedLikeButton(isLiked = isLiked, onLikeToggle = onLikeClick)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${post.likedBy.size}", color = Color.LightGray, fontSize = 13.sp)

                    Spacer(modifier = Modifier.width(20.dp))

                    // Comment Icon Click navigation to Comments Screen
                    Icon(
                        painter = painterResource(id = android.R.drawable.stat_notify_chat),
                        contentDescription = "Comment",
                        tint = Color.Gray,
                        modifier = Modifier.size(20.dp).clickable { navController.navigate("comments/${post.postId}") }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${post.commentsCount}", color = Color.LightGray, fontSize = 13.sp)
                }
                Icon(imageVector = Icons.Default.Share, contentDescription = "Share", tint = Color.Gray, modifier = Modifier.size(20.dp))
            }
        }
    }
}