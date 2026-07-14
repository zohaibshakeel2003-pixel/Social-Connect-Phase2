package com.example.social_connect.models

import androidx.lifecycle.ViewModel
import com.example.social_connect.models.Message
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ChatViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages

    // Unique Chat Room ID dynamic generate karne ke liye helper function
    private fun getChatRoomId(user1: String, user2: String): String {
        return if (user1 < user2) "${user1}_${user2}" else "${user2}_${user1}"
    }

    // 📩 Real-Time Messages Listeners Hook
    fun listenForMessages(receiverId: String) {
        val senderId = auth.currentUser?.uid ?: return
        val chatRoomId = getChatRoomId(senderId, receiverId)

        firestore.collection("chats").document(chatRoomId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    _messages.value = snapshot.toObjects(Message::class.java)
                }
            }
    }

    // 📤 Send Text Message to Firestore
    fun sendMessage(receiverId: String, text: String, onComplete: () -> Unit) {
        val senderId = auth.currentUser?.uid ?: return
        if (text.trim().isEmpty()) return

        val chatRoomId = getChatRoomId(senderId, receiverId)

        // 👈 parent room document refer karein
        val roomRef = firestore.collection("chats").document(chatRoomId)
        val messageRef = roomRef.collection("messages").document()

        val newMessage = Message(
            messageId = messageRef.id,
            senderId = senderId,
            receiverId = receiverId,
            text = text.trim(),
            timestamp = System.currentTimeMillis()
        )

        // Parent document mein standard key set karein ta-ke query isay dhoond sake
        val roomData = hashMapOf(
            "lastUpdated" to System.currentTimeMillis(),
            "lastMessage" to text.trim()
        )

        firestore.runBatch { batch ->
            batch.set(roomRef, roomData) // Parent document update
            batch.set(messageRef, newMessage) // Message insert
        }.addOnSuccessListener {
            onComplete()
        }
    }
}