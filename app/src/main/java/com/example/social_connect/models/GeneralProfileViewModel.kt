package com.example.social_connect.models

import androidx.lifecycle.ViewModel
import com.example.social_connect.models.Post
import com.example.social_connect.models.UserProfile
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class GeneralProfileViewModel : ViewModel() {

    private val _isFollowing = MutableStateFlow(false)
    val isFollowing: StateFlow<Boolean> = _isFollowing

    private val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile

    private val _userPosts = MutableStateFlow<List<Post>>(emptyList())
    val userPosts: StateFlow<List<Post>> = _userPosts

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun loadUserData(userId: String) {
        _isLoading.value = true
        // 1. Fetch User Data
        firestore.collection("users").document(userId).get()
            .addOnSuccessListener { doc ->
                _userProfile.value = doc.toObject(UserProfile::class.java)
            }

        // 2. Fetch specific User's Posts
        firestore.collection("posts")
            .whereEqualTo("uid", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                _isLoading.value = false
                if (snapshot != null) {
                    _userPosts.value = snapshot.toObjects(Post::class.java)
                }
            }
    }

    fun checkIfFollowing(targetUserId: String) {
        val currentUid = auth.currentUser?.uid ?: return
        if (currentUid == targetUserId) return

        firestore.collection("users").document(currentUid)
            .collection("following").document(targetUserId)
            .addSnapshotListener { snapshot, _ ->
                _isFollowing.value = snapshot != null && snapshot.exists()
            }
    }

    // 2. Toggle Follow / Unfollow System (Atomic Operations)
    fun toggleFollow(targetUserId: String) {
        val currentUid = auth.currentUser?.uid ?: return
        if (currentUid == targetUserId) return

        val myFollowingRef = firestore.collection("users").document(currentUid).collection("following").document(targetUserId)
        val theirFollowersRef = firestore.collection("users").document(targetUserId).collection("followers").document(currentUid)

        if (_isFollowing.value) {
            // Unfollow Operational Logic
            firestore.runBatch { batch ->
                batch.delete(myFollowingRef)
                batch.delete(theirFollowersRef)
            }
        } else {
            // Follow Operational Logic
            val timestampData = hashMapOf("timestamp" to System.currentTimeMillis())
            firestore.runBatch { batch ->
                batch.set(myFollowingRef, timestampData)
                batch.set(theirFollowersRef, timestampData)
            }.addOnSuccessListener {
                // Optional: Send Notification trigger setup here if needed later
            }
        }
    }
}