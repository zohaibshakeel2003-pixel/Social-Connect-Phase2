package com.example.social_connect.navigation

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.social_connect.models.FeedViewModel
import com.example.social_connect.R
import com.example.social_connect.models.Comment
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlin.jvm.java

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsScreen(postId: String, viewModel: FeedViewModel) {
    val context = LocalContext.current
    var commentText by remember { mutableStateOf("") }
    var commentsList by remember { mutableStateOf<List<Comment>>(emptyList()) }

    val backgroundDark = Color(0xFF0D0E12)
    val cardBg = Color(0xFF161820)
    val avatarList = listOf(R.drawable.avatar1, R.drawable.avatar2, R.drawable.avatar3, R.drawable.avatar4)

    // Real-time Sub-Collection Comments fetching
    LaunchedEffect(postId) {
        FirebaseFirestore.getInstance().collection("posts").document(postId)
            .collection("comments").orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    commentsList = snapshot.toObjects(Comment::class.java)
                }
            }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Comments Flow", fontSize = 18.sp, fontWeight = FontWeight.Bold) }) }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().background(backgroundDark).padding(paddingValues)) {

            // Comments Scroll list
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(commentsList) { comment ->
                    Row(modifier = Modifier
                        .fillMaxWidth()
                        .background(cardBg, RoundedCornerShape(14.dp)) // Restored original soft smooth corners
                        .padding(12.dp)) {
                        Image(painter = painterResource(id = avatarList.getOrNull(comment.avatarIndex) ?: R.drawable.avatar1), contentDescription = "Avatar", modifier = Modifier.size(36.dp).clip(CircleShape))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("@${comment.username}", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = comment.text, color = Color.LightGray, fontSize = 14.sp)
                        }
                    }
                }
            }

            // Input Send Bar
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                TextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    placeholder = { Text("Write a response...", color = Color.Gray) },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = cardBg,
                        unfocusedContainerColor = cardBg,
                        focusedTextColor = Color.White,     // Type karte waqt white text dikhega
                        unfocusedTextColor = Color.White,   // Type karte waqt white text dikhega
                        cursorColor = Color(0xFFEC4899)
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (commentText.trim().isNotEmpty()) {
                            viewModel.addComment(postId, commentText) {
                                // Comment post notification trigger setup
                                FirebaseFirestore.getInstance().collection("posts").document(postId).get().addOnSuccessListener { d ->
                                    val targetUid = d.getString("uid") ?: ""
                                    viewModel.sendNotification(targetUid, "comment", commentText)
                                }
                                commentText = ""
                                Toast.makeText(context, "Comment sent!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                ) { Text("Send") }
            }
        }
    }
}