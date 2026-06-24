package com.kelompok5.icetea.app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.kelompok5.icetea.app.databinding.ActivityAdminOrderBinding
import java.text.SimpleDateFormat
import java.util.Locale

class AdminOrderActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminOrderBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var adminAdapter: AdminOrderAdapter
    private var ordersList = mutableListOf<Order>()
    private var currentStatus = "all"
    private var userId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminOrderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()
        userId = auth.currentUser?.uid ?: ""

        checkAdminStatus()

        setupRecyclerView()
        setupTabs()
        setupListeners()
        loadOrders()
    }

    private fun checkAdminStatus() {
        if (userId.isEmpty()) {
            Toast.makeText(this, "Silakan login terlebih dahulu", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        db.collection("users").document(userId)
            .get()
            .addOnSuccessListener { document ->
                val isAdmin = document.getBoolean("isAdmin") ?: false
                if (!isAdmin) {
                    Toast.makeText(this, "Akses ditolak. Bukan admin", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal verifikasi admin", Toast.LENGTH_SHORT).show()
                finish()
            }
    }

    private fun setupRecyclerView() {
        adminAdapter = AdminOrderAdapter(
            ordersList,
            onItemClick = { order ->
                val intent = Intent(this, AdminOrderDetailActivity::class.java)
                intent.putExtra("order_id", order.id)
                startActivity(intent)
            }
        )
        binding.recyclerOrders.layoutManager = LinearLayoutManager(this)
        binding.recyclerOrders.adapter = adminAdapter
    }

    private fun setupTabs() {
        updateTabUI(0)
        currentStatus = "all"

        binding.tabAll.setOnClickListener {
            updateTabUI(0)
            currentStatus = "all"
            loadOrders()
        }

        binding.tabWaiting.setOnClickListener {
            updateTabUI(1)
            currentStatus = "Menunggu Pembayaran"
            loadOrders()
        }

        binding.tabProcessed.setOnClickListener {
            updateTabUI(2)
            currentStatus = "Diproses"
            loadOrders()
        }

        binding.tabShipped.setOnClickListener {
            updateTabUI(3)
            currentStatus = "Dikirim"
            loadOrders()
        }

        binding.tabCompleted.setOnClickListener {
            updateTabUI(4)
            currentStatus = "Selesai"
            loadOrders()
        }

        binding.tabCancelled.setOnClickListener {
            updateTabUI(5)
            currentStatus = "Dibatalkan"
            loadOrders()
        }
    }

    private fun updateTabUI(selectedPosition: Int) {
        val tabs = listOf(
            binding.tabAll, binding.tabWaiting, binding.tabProcessed,
            binding.tabShipped, binding.tabCompleted, binding.tabCancelled
        )
        tabs.forEachIndexed { index, tab ->
            if (index == selectedPosition) {
                tab.background = getDrawable(R.drawable.bg_tab_selected)
                tab.setTextColor(getColor(android.R.color.white))
            } else {
                tab.background = getDrawable(R.drawable.bg_tab_unselected)
                tab.setTextColor(getColor(R.color.figma_primary))
            }
        }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun loadOrders() {
        Toast.makeText(this, "Memuat pesanan...", Toast.LENGTH_SHORT).show()

        // Gunakan CollectionReference sebagai base
        var query: com.google.firebase.firestore.Query = db.collection("orders")
        // .orderBy("orderDate", com.google.firebase.firestore.Query.Direction.DESCENDING) // DIKOMENTAR

        if (currentStatus != "all") {
            query = query.whereEqualTo("status", currentStatus)
        }

        query.get()
            .addOnSuccessListener { result ->
                ordersList.clear()
                for (document in result) {
                    val order = document.toObject(Order::class.java)
                    order.id = document.id
                    ordersList.add(order)
                }

                // Urutkan manual
                ordersList.sortByDescending { it.orderDate }

                adminAdapter.updateOrders(ordersList)

                if (ordersList.isEmpty()) {
                    binding.emptyLayout.visibility = android.view.View.VISIBLE
                    binding.recyclerOrders.visibility = android.view.View.GONE
                } else {
                    binding.emptyLayout.visibility = android.view.View.GONE
                    binding.recyclerOrders.visibility = android.view.View.VISIBLE
                }

                android.util.Log.d("AdminOrder", "Loaded ${ordersList.size} orders with status: $currentStatus")
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Gagal memuat pesanan: ${exception.message}", Toast.LENGTH_SHORT).show()
                android.util.Log.e("AdminOrder", "Error loading orders: ${exception.message}")
            }
    }
}