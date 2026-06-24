package com.kelompok5.icetea.app

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.kelompok5.icetea.app.databinding.ActivityQrisPaymentBinding
import java.util.UUID

class QRISPaymentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQrisPaymentBinding
    private lateinit var db: FirebaseFirestore
    private var totalAmount = ""
    private var orderId = ""
    private var orderCode = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQrisPaymentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        totalAmount = intent.getStringExtra("total_amount") ?: "Rp 0"
        orderId = intent.getStringExtra("order_id") ?: ""

        Log.d("QRISPayment", "Order ID: $orderId")

        orderCode = "#" + UUID.randomUUID().toString().take(8).uppercase()

        setupUI()
        setupListeners()
    }

    private fun setupUI() {
        binding.tvTotal.text = totalAmount
        binding.tvOrderCode.text = orderCode
        binding.ivQRCode.setImageResource(R.drawable.qr_code_payment)
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnCheckPayment.setOnClickListener {
            Toast.makeText(this, "Memeriksa pembayaran...", Toast.LENGTH_SHORT).show()

            // Simulasi cek pembayaran
            Handler(Looper.getMainLooper()).postDelayed({
                proceedToSuccess()
            }, 1500)
        }

        binding.btnCancelOrder.setOnClickListener {
            Toast.makeText(this, "Pesanan dibatalkan", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun proceedToSuccess() {
        val intent = Intent(this, OrderSuccessActivity::class.java)
        intent.putExtra("total_amount", totalAmount)
        intent.putExtra("order_id", orderId)
        intent.putExtra("order_code", orderCode)
        startActivity(intent)
        finish()
    }
}