package com.kelompok5.icetea.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.kelompok5.icetea.app.databinding.ActivityOrderBinding

class OrderActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrderBinding
    private lateinit var orderAdapter: OrderAdapter
    private lateinit var db: FirebaseFirestore
    private lateinit var userId: String
    private var shippingCost: Long = 5
    private var discount: Long = 2
    private var isDelivery = true
    private var hasAddress = false
    private var selectedAddress: Address? = null
    private var selectedAddressId: String? = null
    private var isAddressSelected = false

    // List item yang dipilih untuk checkout
    private var selectedItems = mutableListOf<CartItem>()

    companion object {
        private const val REQUEST_CODE_ADDRESS = 100
        private const val REQUEST_CODE_PAYMENT = 200
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        @Suppress("UNCHECKED_CAST")
        val itemsFromIntent = intent.getSerializableExtra("selected_items") as? ArrayList<CartItem>
        selectedItems = if (itemsFromIntent != null && itemsFromIntent.isNotEmpty()) {
            itemsFromIntent.toMutableList()
        } else {
            CartManager.cartItems.toMutableList()
        }

        Log.d("OrderActivity", "=== ON CREATE ===")
        Log.d("OrderActivity", "UserId: $userId")
        Log.d("OrderActivity", "Selected items from intent: ${selectedItems.size} items")
        selectedItems.forEach {
            Log.d("OrderActivity", "Item: ${it.name}, price: ${it.price}, qty: ${it.quantity}, size: ${it.size}")
        }

        setupRecyclerView()
        setupListeners()
        updateTotal()
        setupTabs()
        checkAndLoadAddress()
    }

    private fun setupRecyclerView() {
        orderAdapter = OrderAdapter(selectedItems) {
            updateTotal()
        }
        binding.recyclerOrderItems.layoutManager = LinearLayoutManager(this)
        binding.recyclerOrderItems.adapter = orderAdapter
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnCancel.setOnClickListener {
            Toast.makeText(this, "Pesanan dibatalkan", Toast.LENGTH_SHORT).show()
            finish()
        }

        binding.cardPaymentMethod.setOnClickListener {
            Toast.makeText(this, "Pilih metode pembayaran di halaman berikutnya", Toast.LENGTH_SHORT).show()
        }

        binding.btnContinue.setOnClickListener {
            Log.d("OrderActivity", "=== TOMBOL LANJUT DI KLIK ===")
            Log.d("OrderActivity", "isDelivery: $isDelivery, hasAddress: $hasAddress")

            if (isDelivery) {
                if (!hasAddress) {
                    Toast.makeText(this, "Silakan tambah alamat terlebih dahulu", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                Log.d("OrderActivity", "Delivery - memanggil saveOrderAndGoToPayment()")
                saveOrderAndGoToPayment()
            } else {
                Log.d("OrderActivity", "Pick Up - memanggil saveOrderAndGoToPayment()")
                saveOrderAndGoToPayment()
            }
        }

        binding.cardAddress.setOnClickListener {
            if (hasAddress) {
                val intent = Intent(this, AddressActivity::class.java)
                startActivityForResult(intent, REQUEST_CODE_ADDRESS)
            } else {
                val intent = Intent(this, AddEditAddressActivity::class.java)
                startActivityForResult(intent, REQUEST_CODE_ADDRESS)
            }
        }

        binding.tvEditAddress.setOnClickListener {
            val intent = Intent(this, AddressActivity::class.java)
            startActivityForResult(intent, REQUEST_CODE_ADDRESS)
        }
    }

    private fun saveOrderAndGoToPayment() {
        Log.d("OrderActivity", "=== saveOrderAndGoToPayment() DIPANGGIL ===")

        try {
            if (userId.isEmpty()) {
                Log.e("OrderActivity", "ERROR: UserId kosong!")
                Toast.makeText(this, "Error: User tidak login", Toast.LENGTH_SHORT).show()
                return
            }

            if (selectedItems.isEmpty()) {
                Log.e("OrderActivity", "ERROR: Tidak ada item dipilih!")
                Toast.makeText(this, "Tidak ada item dipilih", Toast.LENGTH_SHORT).show()
                return
            }

            val subtotal = selectedItems.sumOf { it.price * it.quantity }
            val total = subtotal + shippingCost - discount

            Log.d("OrderActivity", "=== CHECKOUT DATA ===")
            Log.d("OrderActivity", "UserId: $userId")
            Log.d("OrderActivity", "Items: ${selectedItems.size}")
            selectedItems.forEachIndexed { index, item ->
                Log.d("OrderActivity", "Item $index: ${item.name}, size: ${item.size}, qty: ${item.quantity}, price: ${item.price}")
            }
            Log.d("OrderActivity", "Subtotal: $subtotal, Shipping: $shippingCost, Discount: $discount, Total: $total")

            val itemsList = selectedItems.map { item ->
                mapOf(
                    "name" to item.name,
                    "size" to item.size,
                    "quantity" to item.quantity,
                    "price" to item.price
                )
            }

            val orderData = hashMapOf<String, Any>(
                "userId" to userId,
                "orderDate" to System.currentTimeMillis(),
                "status" to "Menunggu",
                "subtotal" to subtotal,
                "shippingCost" to shippingCost,
                "discount" to discount,
                "total" to total,
                "items" to itemsList,
                "paymentMethod" to "Belum dipilih"
            )

            if (isDelivery && selectedAddress != null) {
                orderData["addressLabel"] = selectedAddress?.label ?: ""
                orderData["address"] = selectedAddress?.address ?: ""
                orderData["cityProvince"] = "${selectedAddress?.district ?: ""}, ${selectedAddress?.city ?: ""}, ${selectedAddress?.province ?: ""}"
                orderData["phone"] = selectedAddress?.phone ?: ""
            } else {
                orderData["addressLabel"] = "Pick Up"
                orderData["address"] = "Ambil di toko"
                orderData["cityProvince"] = "Ice Tea 2 Daun Yaya"
                orderData["phone"] = ""
            }

            Log.d("OrderActivity", "Saving order: $orderData")

            db.collection("orders").add(orderData)
                .addOnSuccessListener { docRef ->
                    Log.d("OrderActivity", "✅ Order saved! ID: ${docRef.id}")
                    selectedItems.forEach { CartManager.cartItems.remove(it) }

                    // ✅ KIRIM NOTIFIKASI KE ADMIN
                    val adminUserId = "JnkktLreKWhypTrh0DtLZ6Tju82" // Ganti dengan UID admin Anda
                    val totalAmount = formatRupiah(total)

                    NotificationHelper.sendNotification(
                        userId = adminUserId,
                        orderId = docRef.id,
                        title = "Pesanan Baru!",
                        message = "Ada pesanan baru dengan total $totalAmount",
                        type = "order_new"
                    )

                    val intent = Intent(this, PaymentMethodActivity::class.java)
                    intent.putExtra("order_id", docRef.id)
                    intent.putExtra("total_amount", formatRupiah(total))
                    startActivity(intent)
                    finish()
                }
                .addOnFailureListener { e ->
                    Log.e("OrderActivity", "❌ Gagal menyimpan: ${e.message}", e)
                    Toast.makeText(this, "Gagal membuat pesanan: ${e.message}", Toast.LENGTH_LONG).show()
                }
        } catch (e: Exception) {
            Log.e("OrderActivity", "Exception: ${e.message}", e)
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun checkAndLoadAddress() {
        if (userId.isEmpty()) return

        if (isAddressSelected) {
            return
        }

        db.collection("users").document(userId)
            .collection("addresses")
            .limit(1)
            .get()
            .addOnSuccessListener { result ->
                if (result.isEmpty) {
                    hasAddress = false
                    showNoAddressUI()
                } else {
                    val document = result.documents[0]
                    selectedAddress = document.toObject(Address::class.java)
                    selectedAddress?.id = document.id
                    hasAddress = true
                    showAddressUI()
                }
            }
            .addOnFailureListener {
                hasAddress = false
                showNoAddressUI()
            }
    }

    private fun showNoAddressUI() {
        binding.layoutHasAddress.visibility = android.view.View.GONE
        binding.layoutNoAddress.visibility = android.view.View.VISIBLE
        hasAddress = false
    }

    private fun showAddressUI() {
        binding.layoutHasAddress.visibility = android.view.View.VISIBLE
        binding.layoutNoAddress.visibility = android.view.View.GONE
        hasAddress = true

        selectedAddress?.let { address ->
            binding.tvAddressLabel.text = address.label
            binding.tvAddress.text = address.address
            binding.tvCityProvince.text = "${address.district}, ${address.city}, ${address.province}"
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_ADDRESS && resultCode == RESULT_OK) {
            val addressLabel = data?.getStringExtra("selected_address_label") ?: ""
            val addressStreet = data?.getStringExtra("selected_address_street") ?: ""
            val addressDistrict = data?.getStringExtra("selected_address_district") ?: ""
            val addressCity = data?.getStringExtra("selected_address_city") ?: ""
            val addressProvince = data?.getStringExtra("selected_address_province") ?: ""
            val addressPhone = data?.getStringExtra("selected_address_phone") ?: ""
            val addressId = data?.getStringExtra("selected_address_id") ?: ""

            if (addressStreet.isNotEmpty()) {
                binding.tvAddressLabel.text = addressLabel
                binding.tvAddress.text = addressStreet
                binding.tvCityProvince.text = "$addressDistrict, $addressCity, $addressProvince"

                selectedAddress = Address(
                    id = addressId,
                    label = addressLabel,
                    phone = addressPhone,
                    address = addressStreet,
                    province = addressProvince,
                    city = addressCity,
                    district = addressDistrict,
                    postalCode = data?.getStringExtra("selected_address_postal") ?: ""
                )
                selectedAddressId = addressId
                hasAddress = true
                isAddressSelected = true
                showAddressUI()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (!isAddressSelected) {
            checkAndLoadAddress()
        }
    }

    private fun setupTabs() {
        binding.tvDelivery.setOnClickListener {
            isDelivery = true
            updateTabUI()
            binding.cardAddress.visibility = android.view.View.VISIBLE
            shippingCost = 5
            updateTotal()
        }

        binding.tvPickUp.setOnClickListener {
            isDelivery = false
            updateTabUI()
            binding.cardAddress.visibility = android.view.View.GONE
            shippingCost = 0
            updateTotal()
        }
    }

    private fun updateTabUI() {
        if (isDelivery) {
            binding.tvDelivery.background = getDrawable(R.drawable.bg_tab_selected)
            binding.tvDelivery.setTextColor(getColor(android.R.color.white))
            binding.tvPickUp.background = getDrawable(R.drawable.bg_tab_unselected)
            binding.tvPickUp.setTextColor(getColor(R.color.figma_primary))
        } else {
            binding.tvDelivery.background = getDrawable(R.drawable.bg_tab_unselected)
            binding.tvDelivery.setTextColor(getColor(R.color.figma_primary))
            binding.tvPickUp.background = getDrawable(R.drawable.bg_tab_selected)
            binding.tvPickUp.setTextColor(getColor(android.R.color.white))
        }
    }

    private fun updateTotal() {
        val subtotal = selectedItems.sumOf { it.price * it.quantity }
        val total = subtotal + shippingCost - discount

        binding.tvSubtotal.text = formatRupiah(subtotal)
        binding.tvDiscount.text = formatRupiahMinus(discount)
        binding.tvShipping.text = formatRupiah(shippingCost)
        binding.tvTotal.text = formatRupiah(total)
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