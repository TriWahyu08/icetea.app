package com.kelompok5.icetea.app

import com.google.firebase.firestore.FirebaseFirestore

object NotificationHelper {

    private val db = FirebaseFirestore.getInstance()

    fun sendNotification(
        userId: String,
        orderId: String,
        title: String,
        message: String,
        type: String = "general"
    ) {
        if (userId.isEmpty()) return

        val notification = hashMapOf(
            "userId" to userId,
            "orderId" to orderId,
            "title" to title,
            "message" to message,
            "timestamp" to System.currentTimeMillis(),
            "isRead" to false,
            "type" to type
        )

        db.collection("notifications")
            .add(notification)
            .addOnSuccessListener {
                android.util.Log.d("NotificationHelper", "✅ Notification sent to: $userId")
            }
            .addOnFailureListener { e ->
                android.util.Log.e("NotificationHelper", "❌ Failed: ${e.message}")
            }
    }
}