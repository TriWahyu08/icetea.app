package com.kelompok5.icetea.app

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.kelompok5.icetea.app.databinding.ActivityNotificationBinding

class NotificationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNotificationBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var userId: String
    private lateinit var notificationAdapter: NotificationAdapter
    private var notifications = mutableListOf<Notification>()
    private var listener: com.google.firebase.firestore.ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        setupRecyclerView()
        setupListeners()
        loadNotifications()
    }

    private fun setupRecyclerView() {
        notificationAdapter = NotificationAdapter(notifications)
        binding.recyclerNotification.layoutManager = LinearLayoutManager(this)
        binding.recyclerNotification.adapter = notificationAdapter
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.tvMarkAllRead.setOnClickListener {
            markAllAsRead()
        }
    }

    private fun loadNotifications() {
        if (userId.isEmpty()) {
            Toast.makeText(this, "Silakan login terlebih dahulu", Toast.LENGTH_SHORT).show()
            showEmptyState(true, "Silakan login untuk melihat notifikasi")
            return
        }

        // HAPUS orderBy untuk menghindari error index
        listener = db.collection("notifications")
            .whereEqualTo("userId", userId)
            // .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING) // DIKOMENTAR
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    // Jangan tampilkan error, cukup tampilkan empty state
                    showEmptyState(true, "Belum ada notifikasi")
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    notifications.clear()
                    for (document in snapshot.documents) {
                        val notification = document.toObject(Notification::class.java)
                        notification?.let {
                            it.id = document.id
                            notifications.add(it)
                        }
                    }
                    // Urutkan manual
                    notifications.sortByDescending { it.timestamp }

                    if (notifications.isEmpty()) {
                        showEmptyState(true, "Belum ada notifikasi")
                    } else {
                        showEmptyState(false, "")
                        notificationAdapter.updateNotifications(notifications)
                    }
                }
            }
    }

    private fun showEmptyState(isEmpty: Boolean, message: String) {
        if (isEmpty) {
            binding.recyclerNotification.visibility = android.view.View.GONE
            binding.emptyLayout.visibility = android.view.View.VISIBLE
            binding.tvEmptyMessage.text = message
        } else {
            binding.recyclerNotification.visibility = android.view.View.VISIBLE
            binding.emptyLayout.visibility = android.view.View.GONE
        }
    }

    private fun markAllAsRead() {
        if (userId.isEmpty()) return

        val unreadNotifications = notifications.filter { !it.isRead }
        if (unreadNotifications.isEmpty()) {
            Toast.makeText(this, "Semua notifikasi sudah dibaca", Toast.LENGTH_SHORT).show()
            return
        }

        val batch = db.batch()
        unreadNotifications.forEach { notification ->
            val docRef = db.collection("notifications").document(notification.id)
            batch.update(docRef, "isRead", true)
        }

        batch.commit()
            .addOnSuccessListener {
                Toast.makeText(this, "Semua notifikasi telah dibaca", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal menandai notifikasi", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onDestroy() {
        super.onDestroy()
        listener?.remove()
    }
}