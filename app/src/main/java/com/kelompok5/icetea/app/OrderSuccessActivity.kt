package com.kelompok5.icetea.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.kelompok5.icetea.app.databinding.ActivityOrderSuccessBinding

class OrderSuccessActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrderSuccessBinding
    private var totalAmount = ""
    private var orderId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderSuccessBinding.inflate(layoutInflater)
        setContentView(binding.root)

        totalAmount = intent.getStringExtra("total_amount") ?: "Rp 0"
        orderId = intent.getStringExtra("order_id") ?: ""

        Log.d("OrderSuccess", "Order ID: $orderId")
        Log.d("OrderSuccess", "Total: $totalAmount")

        setupUI()
        setupListeners()
    }

    private fun setupUI() {
        binding.tvOrderId.text = if (orderId.isNotEmpty()) {
            "#${orderId.take(8).uppercase()}"
        } else {
            "#" + System.currentTimeMillis().toString().takeLast(6)
        }
        binding.tvTotal.text = totalAmount
    }

    private fun setupListeners() {
        binding.btnViewOrder.setOnClickListener {
            startActivity(Intent(this, OrderHistoryActivity::class.java))
            finish()
        }

        binding.btnBackToHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }
}