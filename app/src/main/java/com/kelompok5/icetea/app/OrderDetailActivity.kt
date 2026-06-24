package com.kelompok5.icetea.app

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.kelompok5.icetea.app.databinding.ActivityOrderDetailBinding
import java.text.SimpleDateFormat
import java.util.Locale

class OrderDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrderDetailBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var orderItemsAdapter: OrderItemsAdapter
    private var orderId: String = ""
    private var orderItems = mutableListOf<CartItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderDetailBinding.inflate(layoutInflater)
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

        val status = order.status ?: "Menunggu"
        binding.tvOrderStatus.text = status
        binding.tvOrderDate.text = dateFormat.format(order.orderDate ?: System.currentTimeMillis())

        binding.tvAddressLabel.text = order.addressLabel ?: "Rumah"
        binding.tvAddress.text = order.address ?: "Jl. Ir. H. Juanda No. 15, Sidodadi"
        binding.tvCityProvince.text = order.cityProvince ?: "Kel. Samarinda Ulu, Kota. Samarinda, Kalimantan timur"
        binding.tvPhone.text = order.phone ?: "08123456789"

        // Konversi dari List<Map> ke List<CartItem>
        orderItems.clear()
        order.items?.forEach { itemMap ->
            val name = itemMap["name"] as? String ?: ""
            val size = itemMap["size"] as? String ?: ""
            val quantity = (itemMap["quantity"] as? Long)?.toInt() ?: 1
            val price = (itemMap["price"] as? Long) ?: 0
            orderItems.add(CartItem(name, size, quantity, price))
        }
        orderItemsAdapter.updateItems(orderItems)

        binding.tvSubtotal.text = formatRupiah(order.subtotal ?: 0)
        binding.tvShipping.text = formatRupiah(order.shippingCost ?: 0)
        binding.tvDiscount.text = formatRupiahMinus(order.discount ?: 0)
        binding.tvTotal.text = formatRupiah(order.total ?: 0)

        binding.tvPaymentMethod.text = order.paymentMethod ?: "QRIS"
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