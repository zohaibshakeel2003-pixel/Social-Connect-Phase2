package com.example.social_connect.models


data class Post(
    val postId: String = "",
    val uid: String = "",
    val username: String = "",
    val avatarIndex: Int = 0,
    val content: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val likedBy: List<String> = emptyList(), // Jin users ne like kiya unki UIDs
    val commentsCount: Int = 0
) {
    constructor() : this("", "", "", 0, "", System.currentTimeMillis(), emptyList(), 0)
}
