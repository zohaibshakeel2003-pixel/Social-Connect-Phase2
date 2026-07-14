package com.example.social_connect.models

data class UserProfile(
    val uid: String = "",
    val fullName: String = "",
    val username: String = "",
    val avatarIndex: Int = 0, // Image URL ki jagah hum avatar ka index (0, 1, 2, 3) save karenge
    val bio: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    constructor() : this("", "", "", 0, "", System.currentTimeMillis())
}
