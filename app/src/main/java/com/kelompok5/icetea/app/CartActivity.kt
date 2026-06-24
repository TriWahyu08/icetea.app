package com.kelompok5.icetea.app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.kelompok5.icetea.app.databinding.ActivityCartBinding

class CartActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCartBinding
    private lateinit var cartAdapter: CartAdapter
    private var shippingCost: Long = 5    // 5 = Rp 5.000 (dalam ribuan)
    private var discount: Long = 2        // 2 = Rp 2.000 (dalam ribuan)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupListeners()
        updateTotal()
        setupBottomNavigation()
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(CartManager.cartItems) {
            updateTotal()
        }
        binding.recyclerCart.layoutManager = LinearLayoutManager(this)
        binding.recyclerCart.adapter = cartAdapter
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.cbSelectAll.setOnCheckedChangeListener { _, isChecked ->
            cartAdapter.selectAll(isChecked)
            updateTotal()
        }

        binding.btnApplyVoucher.setOnClickListener {
            val voucher = binding.etVoucher.text.toString()
            if (voucher.isNotEmpty()) {
                Toast.makeText(this, "Voucher $voucher diterapkan", Toast.LENGTH_SHORT).show()
                discount = 2
                updateTotal()
            } else {
                Toast.makeText(this, "Masukkan kode voucher", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnCheckout.setOnClickListener {
            val selectedItems = cartAdapter.getSelectedItems()

            if (selectedItems.isEmpty()) {
                Toast.makeText(this, "Pilih minimal satu item", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intent = Intent(this, OrderActivity::class.java)
            intent.putExtra("selected_items", ArrayList(selectedItems))
            startActivity(intent)
        }
    }

    private fun updateTotal() {
        val selectedItems = cartAdapter.getSelectedItems()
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

    private fun setupBottomNavigation() {
        resetBottomNav()

        binding.ivCart.setColorFilter(getColor(R.color.figma_primary))
        binding.tvCart.setTextColor(getColor(R.color.figma_primary))

        binding.btnHomeLayout.setOnClickListener {
            resetBottomNav()
            binding.ivHome.setColorFilter(getColor(R.color.figma_primary))
            binding.tvHome.setTextColor(getColor(R.color.figma_primary))
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        binding.btnCartLayout.setOnClickListener {
            // sudah di halaman keranjang
        }

        binding.btnOrderLayout.setOnClickListener {
            resetBottomNav()
            binding.ivOrder.setColorFilter(getColor(R.color.figma_primary))
            binding.tvOrder.setTextColor(getColor(R.color.figma_primary))
            startActivity(Intent(this, OrderHistoryActivity::class.java))
            finish()
        }

        // ✅ PERBAIKAN: Profile ke ProfileActivity
        binding.btnProfileLayout.setOnClickListener {
            resetBottomNav()
            binding.ivProfile.setColorFilter(getColor(R.color.figma_primary))
            binding.tvProfile.setTextColor(getColor(R.color.figma_primary))
            startActivity(Intent(this, ProfileActivity::class.java))
            finish()
        }
    }

    private fun resetBottomNav() {
        binding.ivHome.setColorFilter(getColor(R.color.figma_bottom_nav_inactive))
        binding.tvHome.setTextColor(getColor(R.color.figma_bottom_nav_inactive))
        binding.ivCart.setColorFilter(getColor(R.color.figma_bottom_nav_inactive))
        binding.tvCart.setTextColor(getColor(R.color.figma_bottom_nav_inactive))
        binding.ivOrder.setColorFilter(getColor(R.color.figma_bottom_nav_inactive))
        binding.tvOrder.setTextColor(getColor(R.color.figma_bottom_nav_inactive))
        binding.ivProfile.setColorFilter(getColor(R.color.figma_bottom_nav_inactive))
        binding.tvProfile.setTextColor(getColor(R.color.figma_bottom_nav_inactive))
    }
}