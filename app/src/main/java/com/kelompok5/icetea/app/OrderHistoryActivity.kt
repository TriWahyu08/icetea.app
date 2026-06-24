package com.kelompok5.icetea.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.kelompok5.icetea.app.databinding.ActivityOrderHistoryBinding

class OrderHistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrderHistoryBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var userId: String
    private lateinit var orderAdapter: OrderHistoryAdapter
    private var ordersList = mutableListOf<Order>()
    private var currentStatus = "all"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        Log.d("OrderHistory", "UserId: $userId")

        setupRecyclerView()
        setupTabs()
        setupListeners()
        loadOrders()
        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        setBottomNavActive(2)

        binding.btnHomeLayout.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        binding.btnCartLayout.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
            finish()
        }

        binding.btnOrderLayout.setOnClickListener {
            // sudah di halaman pesanan
        }

        binding.btnProfileLayout.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
            finish()
        }
    }

    private fun setBottomNavActive(position: Int) {
        val icons = listOf(binding.ivHome, binding.ivCart, binding.ivOrder, binding.ivProfile)
        val texts = listOf(binding.tvHome, binding.tvCart, binding.tvOrder, binding.tvProfile)

        icons.forEach { it.setColorFilter(getColor(R.color.figma_bottom_nav_inactive)) }
        texts.forEach { it.setTextColor(getColor(R.color.figma_bottom_nav_inactive)) }

        when (position) {
            0 -> {
                binding.ivHome.setColorFilter(getColor(R.color.figma_primary))
                binding.tvHome.setTextColor(getColor(R.color.figma_primary))
            }
            1 -> {
                binding.ivCart.setColorFilter(getColor(R.color.figma_primary))
                binding.tvCart.setTextColor(getColor(R.color.figma_primary))
            }
            2 -> {
                binding.ivOrder.setColorFilter(getColor(R.color.figma_primary))
                binding.tvOrder.setTextColor(getColor(R.color.figma_primary))
            }
            3 -> {
                binding.ivProfile.setColorFilter(getColor(R.color.figma_primary))
                binding.tvProfile.setTextColor(getColor(R.color.figma_primary))
            }
        }
    }

    private fun setupRecyclerView() {
        orderAdapter = OrderHistoryAdapter(
            ordersList,
            onDetailClick = { order ->
                val intent = Intent(this, OrderDetailActivity::class.java)
                intent.putExtra("order_id", order.id)
                startActivity(intent)
            },
            onReorderClick = { order ->
                reorderItems(order)
            },
            onCancelClick = { order ->
                cancelOrder(order)
            },
            onCompleteClick = { order ->
                completeOrder(order)
            }
        )
        binding.recyclerOrders.layoutManager = LinearLayoutManager(this)
        binding.recyclerOrders.adapter = orderAdapter
    }

    private fun setupTabs() {
        // Set default tab "Semua" aktif
        updateTabUI(0)
        currentStatus = "all"

        binding.tabAll.setOnClickListener {
            updateTabUI(0)
            currentStatus = "all"
            loadOrders()
        }

        binding.tabProcessed.setOnClickListener {
            updateTabUI(1)
            currentStatus = "Diproses"
            loadOrders()
        }

        binding.tabShipped.setOnClickListener {
            updateTabUI(2)
            currentStatus = "Dikirim"
            loadOrders()
        }

        binding.tabCompleted.setOnClickListener {
            updateTabUI(3)
            currentStatus = "Selesai"
            loadOrders()
        }

        binding.tabCancelled.setOnClickListener {
            updateTabUI(4)
            currentStatus = "Dibatalkan"
            loadOrders()
        }
    }

    private fun updateTabUI(selectedPosition: Int) {
        val tabs = listOf(
            binding.tabAll, binding.tabProcessed, binding.tabShipped,
            binding.tabCompleted, binding.tabCancelled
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
        binding.btnStartShopping.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    private fun loadOrders() {
        if (userId.isEmpty()) {
            Log.e("OrderHistory", "UserId kosong! User tidak login")
            Toast.makeText(this, "Silakan login terlebih dahulu", Toast.LENGTH_SHORT).show()
            showEmptyState(true)
            return
        }

        Log.d("OrderHistory", "Loading orders for userId: $userId, status: $currentStatus")

        var query: com.google.firebase.firestore.Query = db.collection("orders")
            .whereEqualTo("userId", userId)

        if (currentStatus != "all") {
            query = query.whereEqualTo("status", currentStatus)
        }

        query.get()
            .addOnSuccessListener { result ->
                Log.d("OrderHistory", "Success! Found ${result.size()} orders")

                ordersList.clear()
                for (document in result) {
                    val order = document.toObject(Order::class.java)
                    order.id = document.id
                    ordersList.add(order)
                    Log.d("OrderHistory", "Order: ${order.id}, Status: ${order.status}, Total: ${order.total}")
                }

                ordersList.sortByDescending { it.orderDate }

                if (ordersList.isEmpty()) {
                    Log.d("OrderHistory", "No orders found")
                    showEmptyState(true)
                } else {
                    showEmptyState(false)
                    orderAdapter.updateOrders(ordersList)
                }
            }
            .addOnFailureListener { exception ->
                Log.e("OrderHistory", "Error loading orders: ${exception.message}")
                Toast.makeText(this, "Gagal memuat pesanan: ${exception.message}", Toast.LENGTH_LONG).show()
                showEmptyState(true)
            }
    }

    private fun showEmptyState(isEmpty: Boolean) {
        if (isEmpty) {
            binding.scrollViewContent.visibility = android.view.View.GONE
            binding.emptyStateLayout.visibility = android.view.View.VISIBLE
        } else {
            binding.scrollViewContent.visibility = android.view.View.VISIBLE
            binding.emptyStateLayout.visibility = android.view.View.GONE
        }
    }

    // Fungsi untuk membatalkan pesanan (hanya jika status Menunggu)
    private fun cancelOrder(order: Order) {
        if (order.status != "Menunggu Pembayaran" && order.status != "Menunggu") {
            Toast.makeText(this, "Pesanan tidak bisa dibatalkan", Toast.LENGTH_SHORT).show()
            return
        }

        android.app.AlertDialog.Builder(this)
            .setTitle("Batalkan Pesanan")
            .setMessage("Apakah Anda yakin ingin membatalkan pesanan ini?")
            .setPositiveButton("Ya, Batalkan") { _, _ ->
                db.collection("orders").document(order.id)
                    .update("status", "Dibatalkan")
                    .addOnSuccessListener {
                        Toast.makeText(this, "Pesanan berhasil dibatalkan", Toast.LENGTH_SHORT).show()
                        loadOrders()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Gagal membatalkan pesanan", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Tidak", null)
            .show()
    }

    // Fungsi untuk menyelesaikan pesanan (hanya jika status Dikirim)
    private fun completeOrder(order: Order) {
        if (order.status != "Dikirim") {
            Toast.makeText(this, "Pesanan belum dikirim", Toast.LENGTH_SHORT).show()
            return
        }

        android.app.AlertDialog.Builder(this)
            .setTitle("Selesaikan Pesanan")
            .setMessage("Apakah pesanan sudah Anda terima?")
            .setPositiveButton("Ya, Selesai") { _, _ ->
                db.collection("orders").document(order.id)
                    .update("status", "Selesai")
                    .addOnSuccessListener {
                        Toast.makeText(this, "Pesanan telah selesai!", Toast.LENGTH_SHORT).show()
                        loadOrders()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Gagal menyelesaikan pesanan", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Belum", null)
            .show()
    }

    private fun reorderItems(order: Order) {
        val items = order.items.mapNotNull { itemMap ->
            val name = itemMap["name"] as? String ?: ""
            val size = itemMap["size"] as? String ?: ""
            val quantity = (itemMap["quantity"] as? Long)?.toInt() ?: 1
            val price = (itemMap["price"] as? Long) ?: 0
            if (name.isNotEmpty()) {
                CartItem(name, size, quantity, price)
            } else null
        }

        if (items.isNotEmpty()) {
            CartManager.cartItems.clear()
            items.forEach { item ->
                CartManager.addItem(item)
            }
            Toast.makeText(this, "Item ditambahkan ke keranjang", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, CartActivity::class.java))
        } else {
            Toast.makeText(this, "Tidak ada item untuk dipesan ulang", Toast.LENGTH_SHORT).show()
        }
    }
}