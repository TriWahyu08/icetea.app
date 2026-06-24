package com.kelompok5.icetea.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.kelompok5.icetea.app.databinding.ActivityPaymentMethodBinding

class PaymentMethodActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPaymentMethodBinding
    private lateinit var db: FirebaseFirestore
    private var totalAmount = ""
    private var orderId = ""
    private var selectedMethod = "" // COD, QRIS, EWallet

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPaymentMethodBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        totalAmount = intent.getStringExtra("total_amount") ?: "Rp 0"
        orderId = intent.getStringExtra("order_id") ?: ""

        Log.d("PaymentMethod", "Order ID: $orderId")
        Log.d("PaymentMethod", "Total Amount: $totalAmount")

        setupListeners()
        setupRadioButtons()
    }

    private fun setupRadioButtons() {
        binding.rbCOD.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                selectedMethod = "COD"
                binding.rbQRIS.isChecked = false
                binding.rbEWallet.isChecked = false
            }
        }

        binding.rbQRIS.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                selectedMethod = "QRIS"
                binding.rbCOD.isChecked = false
                binding.rbEWallet.isChecked = false
            }
        }

        binding.rbEWallet.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                selectedMethod = "EWallet"
                binding.rbCOD.isChecked = false
                binding.rbQRIS.isChecked = false
            }
        }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.cardCOD.setOnClickListener {
            binding.rbCOD.isChecked = true
        }

        binding.cardQRIS.setOnClickListener {
            binding.rbQRIS.isChecked = true
        }

        binding.cardEWallet.setOnClickListener {
            binding.rbEWallet.isChecked = true
        }

        binding.btnContinue.setOnClickListener {
            if (selectedMethod.isEmpty()) {
                Toast.makeText(this, "Pilih metode pembayaran terlebih dahulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Update payment method di Firestore
            if (orderId.isNotEmpty()) {
                db.collection("orders").document(orderId)
                    .update("paymentMethod", selectedMethod)
                    .addOnSuccessListener {
                        Log.d("PaymentMethod", "Payment method updated: $selectedMethod")
                    }
                    .addOnFailureListener { e ->
                        Log.e("PaymentMethod", "Failed to update payment method: ${e.message}")
                    }
            }

            when (selectedMethod) {
                "COD" -> {
                    // COD langsung ke sukses
                    val intent = Intent(this, OrderSuccessActivity::class.java)
                    intent.putExtra("total_amount", totalAmount)
                    intent.putExtra("order_id", orderId)
                    startActivity(intent)
                    finish()
                }
                "QRIS" -> {
                    val intent = Intent(this, QRISPaymentActivity::class.java)
                    intent.putExtra("total_amount", totalAmount)
                    intent.putExtra("order_id", orderId)
                    startActivity(intent)
                    finish()
                }
                "EWallet" -> {
                    val intent = Intent(this, EWalletPaymentActivity::class.java)
                    intent.putExtra("total_amount", totalAmount)
                    intent.putExtra("order_id", orderId)
                    startActivity(intent)
                    finish()
                }
            }
        }
    }
}