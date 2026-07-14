package com.example.social_connect.models

import androidx.lifecycle.ViewModel
import com.example.social_connect.models.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ProfileViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    // ProfileViewModel.kt ke andar add karein:

    fun checkUserProfileExists(onResult: (Boolean) -> Unit) {
        val currentUid = auth.currentUser?.uid
        if (currentUid == null) {
            onResult(false)
            return
        }

        firestore.collection("users")
            .document(currentUid)
            .get()
            .addOnSuccessListener { document ->
                // Agar document exist karta hai aur us mein username khali nahi hai
                if (document.exists() && !document.getString("username").isNullOrEmpty()) {
                    onResult(true)
                } else {
                    onResult(false)
                }
            }
            .addOnFailureListener {
                onResult(false) // Kisi error ki surat mein bhi setup screen pe bhej dein safe side ke liye
            }
    }

    // Firestore mein Profile Save karne ka function
    fun saveUserProfile(
        fullName: String,
        username: String,
        avatarIndex: Int,
        bio: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val currentUid = auth.currentUser?.uid
        if (currentUid == null) {
            onError("User not authenticated")
            return
        }

        _isLoading.value = true

        // Data object taiyar karein
        val profile = UserProfile(
            uid = currentUid,
            fullName = fullName,
            username = username.trim().lowercase(),
            avatarIndex = avatarIndex,
            bio = bio
        )

        // Firestore mein 'users' collection ke andar UID wale document mein save karein
        firestore.collection("users")
            .document(currentUid)
            .set(profile)
            .addOnSuccessListener {
                _isLoading.value = false
                onSuccess()
            }
            .addOnFailureListener { exception ->
                _isLoading.value = false
                onError(exception.localizedMessage ?: "Failed to save profile")
            }
    }
}