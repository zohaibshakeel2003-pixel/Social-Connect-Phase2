package com.example.social_connect.models

data class Comment(
    val commentId: String = "",
    val postId: String = "",
    val uid: String = "",
    val username: String = "",
    val avatarIndex: Int = 0,
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis()
) {
    constructor() : this("", "", "", "", 0, "", System.currentTimeMillis())
}
