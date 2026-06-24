package com.kelompok5.icetea.app

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.kelompok5.icetea.app.databinding.ActivityAdminOrderDetailBinding
import java.text.SimpleDateFormat
import java.util.Locale

class AdminOrderDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminOrderDetailBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var orderItemsAdapter: OrderItemsAdapter
    private var orderId: String = ""
    private var orderItems = mutableListOf<CartItem>()
    private var currentStatus: String = ""
    private var orderData: Order? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminOrderDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        orderId = intent.getStringExtra("order_id") ?: ""

        setupRecyclerView()
        setupListeners()
        loadOrderDetail()
    }

    private fun setupRecyclerView() {
        orderItemsAdapter = OrderItemsAdapter(orderItems)
        binding.recyclerOrderItems.layoutManager = LinearLayoutManager(this)
        binding.recyclerOrderItems.adapter = orderItemsAdapter
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnUpdateStatus.setOnClickListener {
            updateOrderStatus()
        }
    }

    private fun loadOrderDetail() {
        if (orderId.isEmpty()) {
            Toast.makeText(this, "Order ID tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        db.collection("orders").document(orderId)
            .get()
            .addOnSuccessListener { document ->
                val order = document.toObject(Order::class.java)
                order?.let {
                    it.id = document.id
                    orderData = it
                    currentStatus = it.status ?: "Menunggu"
                    displayOrderDetail(it)
                } ?: run {
                    Toast.makeText(this, "Data pesanan tidak ditemukan", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal memuat detail pesanan", Toast.LENGTH_SHORT).show()
            }
    }

    private fun displayOrderDetail(order: Order) {
        val dateFormat = SimpleDateFormat("dd MMM yyyy - HH:mm", Locale("id", "ID"))

        binding.tvOrderId.text = "#${order.id.take(8).uppercase()}"
        binding.tvOrderDate.text = dateFormat.format(order.orderDate)
        binding.tvStatus.text = order.status ?: "Menunggu"

        when (order.status) {
            "Menunggu" -> binding.tvStatus.setTextColor(0xFFF59E0B.toInt())
            "Diproses" -> binding.tvStatus.setTextColor(0xFF3B82F6.toInt())
            "Dikirim" -> binding.tvStatus.setTextColor(0xFF8B5CF6.toInt())
            "Selesai" -> binding.tvStatus.setTextColor(0xFF10B981.toInt())
            "Dibatalkan" -> binding.tvStatus.setTextColor(0xFFEF4444.toInt())
            else -> binding.tvStatus.setTextColor(0xFFF59E0B.toInt())
        }

        binding.tvAddressLabel.text = order.addressLabel ?: "-"
        binding.tvAddress.text = order.address ?: "-"
        binding.tvCityProvince.text = order.cityProvince ?: "-"

        order.items?.let { items ->
            orderItems.clear()
            items.forEach { itemMap ->
                val name = itemMap["name"] as? String ?: ""
                val size = itemMap["size"] as? String ?: ""
                val quantity = (itemMap["quantity"] as? Long)?.toInt() ?: 1
                val price = (itemMap["price"] as? Long) ?: 0
                orderItems.add(CartItem(name, size, quantity, price))
            }
            orderItemsAdapter.updateItems(orderItems)
        }

        binding.tvSubtotal.text = formatRupiah(order.subtotal ?: 0)
        binding.tvShipping.text = formatRupiah(order.shippingCost ?: 0)
        binding.tvDiscount.text = formatRupiahMinus(order.discount ?: 0)
        binding.tvTotal.text = formatRupiah(order.total ?: 0)
        binding.tvPaymentMethod.text = order.paymentMethod ?: "Belum dipilih"
    }

    private fun updateOrderStatus() {
        val statuses = when (currentStatus) {
            "Menunggu" -> arrayOf("Diproses", "Dibatalkan")
            "Diproses" -> arrayOf("Dikirim", "Dibatalkan")
            "Dikirim" -> arrayOf("Selesai", "Dibatalkan")
            else -> arrayOf("Diproses", "Dikirim", "Selesai", "Dibatalkan")
        }

        android.app.AlertDialog.Builder(this)
            .setTitle("Ubah Status Pesanan (Saat ini: $currentStatus)")
            .setItems(statuses) { _, which ->
                val newStatus = statuses[which]
                confirmUpdateStatus(newStatus)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun confirmUpdateStatus(newStatus: String) {
        if (orderId.isEmpty()) return

        db.collection("orders").document(orderId)
            .update("status", newStatus)
            .addOnSuccessListener {
                Toast.makeText(this, "Status berhasil diubah menjadi $newStatus", Toast.LENGTH_SHORT).show()
                currentStatus = newStatus
                binding.tvStatus.text = newStatus

                // ✅ KIRIM NOTIFIKASI KE USER
                orderData?.let { order ->
                    val message = when (newStatus) {
                        "Diproses" -> "Pesanan Anda sedang diproses oleh admin"
                        "Dikirim" -> "Pesanan Anda sedang dalam perjalanan 🚚"
                        "Selesai" -> "Pesanan Anda telah selesai. Terima kasih! 🎉"
                        "Dibatalkan" -> "Pesanan Anda telah dibatalkan"
                        else -> "Status pesanan Anda berubah menjadi $newStatus"
                    }

                    NotificationHelper.sendNotification(
                        userId = order.userId,
                        orderId = orderId,
                        title = "Status Pesanan Diperbarui",
                        message = message,
                        type = "status_changed"
                    )
                }

                when (newStatus) {
                    "Menunggu" -> binding.tvStatus.setTextColor(0xFFF59E0B.toInt())
                    "Diproses" -> binding.tvStatus.setTextColor(0xFF3B82F6.toInt())
                    "Dikirim" -> binding.tvStatus.setTextColor(0xFF8B5CF6.toInt())
                    "Selesai" -> binding.tvStatus.setTextColor(0xFF10B981.toInt())
                    "Dibatalkan" -> binding.tvStatus.setTextColor(0xFFEF4444.toInt())
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal mengubah status: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun formatRupiah(amount: Long): String {
        val rupiah = amount * 1000
        val formatted = String.format("%,d", rupiah).replace(",", ".")
        return "Rp $formatted"
    }

    private fun formatRupiahMinus(amount: Long): String {
        val rupiah = amount * 1000
        val formatted = String.format("%,d", rupiah).replace(",", ".")
        return "-Rp $formatted"
    }
}