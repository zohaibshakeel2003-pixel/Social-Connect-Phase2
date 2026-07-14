package com.example.social_connect.models

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.jvm.java

class FeedViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // Live posts ki list ke liye state flow
    private val _posts = MutableStateFlow<List<Post>>(emptyList())
    val posts: StateFlow<List<Post>> = _posts

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _currentUserState = MutableStateFlow<UserProfile?>(null)
    val currentUserState: StateFlow<UserProfile?> = _currentUserState

    // Current user ki profile cache karne ke liye taake post karte waqt kaam aaye
    private var currentUserProfile: UserProfile? = null

    init {
        fetchCurrentUserProfile()
        listenToLivePosts()
    }

    // 1. Current user ka data fetch karna taake post ke sath uska avatar/name lag sake

    // 2. Real-time Snapshot Listener: Jo posts ko har waqt live track karega
    private fun listenToLivePosts() {
        _isLoading.value = true

        // Latest posts ko top par dikhane ke liye timestamp par descending order lagaya
        firestore.collection("posts")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                _isLoading.value = false

                if (error != null) {
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val postList = snapshot.toObjects(Post::class.java)
                    _posts.value = postList
                }
            }
    }

    // 3. Nayi Post upload karne ka function
    fun createPost(content: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onError("User not authenticated")
            return
        }

        if (content.trim().isEmpty()) {
            onError("Post content cannot be empty")
            return
        }

        _isLoading.value = true

        // SMART CHECK: Agar shuruati init mein profile load nahi ho saki, to on-the-spot fetch karo
        if (currentUserProfile == null) {
            firestore.collection("users").document(uid).get()
                .addOnSuccessListener { document ->
                    currentUserProfile = document.toObject(UserProfile::class.java)

                    // Profile milne ke baad ab safe post execute karo
                    executePostUpload(uid, content, onSuccess, onError)
                }
                .addOnFailureListener { exception ->
                    _isLoading.value = false
                    onError("Failed to verify identity: ${exception.localizedMessage}")
                }
        } else {
            // Agar profile pehle se cache mein maujood hai (Normal Case)
            executePostUpload(uid, content, onSuccess, onError)
        }
    }

    // Actual Uploading helper function to avoid code duplication
    private fun executePostUpload(uid: String, content: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val postRef = firestore.collection("posts").document()

        val newPost = Post(
            postId = postRef.id,
            uid = uid,
            username = currentUserProfile?.username ?: "user_${uid.take(4)}", // Fallback agar username phir bhi na miley
            avatarIndex = currentUserProfile?.avatarIndex ?: 0,
            content = content.trim()
        )

        postRef.set(newPost)
            .addOnSuccessListener {
                _isLoading.value = false
                onSuccess()
            }
            .addOnFailureListener { exception ->
                _isLoading.value = false
                onError(exception.localizedMessage ?: "Failed to upload post")
            }
    }
    // FeedViewModel.kt ke andar mazeed functions add karein:

    // 1. Like / Unlike Toggle Function with Real-time DB Update
    fun toggleLike(postId: String) {
        val currentUid = auth.currentUser?.uid ?: return
        val postRef = firestore.collection("posts").document(postId)

        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(postRef)
            val post = snapshot.toObject(Post::class.java) ?: return@runTransaction

            val likedByList = post.likedBy.toMutableList()
            if (likedByList.contains(currentUid)) {
                likedByList.remove(currentUid) // If already liked, unlike it
            } else {
                likedByList.add(currentUid) // Else, add like
            }

            transaction.update(postRef, "likedBy", likedByList)
        }.addOnFailureListener {
            // Handle background silent error if any
        }
    }

    // 2. Comments direct firestore sub-collection mein add karne ke liye
    fun addComment(postId: String, text: String, onSuccess: () -> Unit) {
        val currentUid = auth.currentUser?.uid ?: return
        if (text.trim().isEmpty()) return

        // On the spot profile fetch karo taake kisi account se comment crash na ho
        firestore.collection("users").document(currentUid).get()
            .addOnSuccessListener { document ->
                val profile = document.toObject(com.example.social_connect.models.UserProfile::class.java)

                val commentRef = firestore.collection("posts").document(postId).collection("comments").document()
                val newComment = com.example.social_connect.models.Comment(
                    commentId = commentRef.id,
                    postId = postId,
                    uid = currentUid,
                    username = profile?.username ?: "user_${currentUid.take(4)}",
                    avatarIndex = profile?.avatarIndex ?: 0,
                    text = text.trim()
                )

                firestore.runBatch { batch ->
                    batch.set(commentRef, newComment)
                    val postRef = firestore.collection("posts").document(postId)
                    batch.update(postRef, "commentsCount", com.google.firebase.firestore.FieldValue.increment(1))
                }.addOnSuccessListener {
                    onSuccess()
                }
            }
    }
    private fun fetchCurrentUserProfile() {
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("users").document(uid).get()
            .addOnSuccessListener { document ->
                val profile = document.toObject(UserProfile::class.java)
                currentUserProfile = profile
                _currentUserState.value = profile // Live state update for UI
            }
    }

    // 1. Post Delete Feature
    fun deletePost(postId: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        _isLoading.value = true
        firestore.collection("posts").document(postId).delete()
            .addOnSuccessListener {
                _isLoading.value = false
                onSuccess() // UI ko btao ke kam ho gya
            }
            .addOnFailureListener { exception ->
                _isLoading.value = false
                onError(exception.localizedMessage ?: "Failed to delete post")
            }
    }

    // 2. In-App Notifications Structure Function
    fun sendNotification(targetUid: String, type: String, postContent: String) {
        val currentUid = auth.currentUser?.uid ?: return
        val username = currentUserProfile?.username ?: "Someone"
        if (targetUid == currentUid) return // Apne hi action par notification nahi chahiye

        val notifRef = firestore.collection("notifications").document()
        val notification = hashMapOf(
            "notifId" to notifRef.id,
            "targetUid" to targetUid,
            "triggeredByUid" to currentUid,
            "message" to if (type == "like") "@$username liked your post: \"${postContent.take(20)}...\"" else "@$username commented on your post",
            "timestamp" to System.currentTimeMillis()
        )
        notifRef.set(notification)
    }

    // 3. Like Toggle update (Sath notification trigger karne ke liye)
    fun toggleLikeWithNotif(post: Post) {
        val currentUid = auth.currentUser?.uid ?: return
        val postRef = firestore.collection("posts").document(post.postId)

        // 1. OPTIMISTIC UPDATE: Local list ko foran update karein ta-ke UI instant change ho
        val updatedPosts = _posts.value.map { currentPost ->
            if (currentPost.postId == post.postId) {
                val currentLikes = currentPost.likedBy.toMutableList()
                if (currentLikes.contains(currentUid)) {
                    currentLikes.remove(currentUid)
                } else {
                    currentLikes.add(currentUid)
                }
                currentPost.copy(likedBy = currentLikes) // Copy with new instant likes list
            } else {
                currentPost
            }
        }
        _posts.value = updatedPosts // Instant UI trigger

        // 2. Background Cloud Sync (Bina kisi UI block ke)
        val isAlreadyLiked = post.likedBy.contains(currentUid)
        if (isAlreadyLiked) {
            postRef.update("likedBy", com.google.firebase.firestore.FieldValue.arrayRemove(currentUid))
        } else {
            postRef.update("likedBy", com.google.firebase.firestore.FieldValue.arrayUnion(currentUid))
                .addOnSuccessListener {
                    sendNotification(post.uid, "like", post.content)
                }
        }
    }
    // FeedViewModel.kt ke andar update post function add karein:

}