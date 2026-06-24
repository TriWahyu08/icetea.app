package com.kelompok5.icetea.app

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.kelompok5.icetea.app.databinding.ActivityEwalletPaymentBinding

class EWalletPaymentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEwalletPaymentBinding
    private lateinit var db: FirebaseFirestore
    private var totalAmount = ""
    private var orderId = ""
    private var selectedWallet = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEwalletPaymentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        totalAmount = intent.getStringExtra("total_amount") ?: "Rp 0"
        orderId = intent.getStringExtra("order_id") ?: ""

        Log.d("EWalletPayment", "Order ID: $orderId")

        setupUI()
        setupListeners()
        setupRadioButtons()
    }

    private fun setupUI() {
        binding.tvTotal.text = totalAmount
    }

    private fun setupRadioButtons() {
        binding.rbOVO.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                selectedWallet = "OVO"
                binding.rbGoPay.isChecked = false
                binding.rbDANA.isChecked = false
            }
        }

        binding.rbGoPay.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                selectedWallet = "GoPay"
                binding.rbOVO.isChecked = false
                binding.rbDANA.isChecked = false
            }
        }

        binding.rbDANA.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                selectedWallet = "DANA"
                binding.rbOVO.isChecked = false
                binding.rbGoPay.isChecked = false
            }
        }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.cardOVO.setOnClickListener {
            binding.rbOVO.isChecked = true
        }

        binding.cardGoPay.setOnClickListener {
            binding.rbGoPay.isChecked = true
        }

        binding.cardDANA.setOnClickListener {
            binding.rbDANA.isChecked = true
        }

        binding.btnCancel.setOnClickListener {
            finish()
        }

        binding.btnPayNow.setOnClickListener {
            if (selectedWallet.isEmpty()) {
                Toast.makeText(this, "Pilih E-Wallet terlebih dahulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            Toast.makeText(this, "Memproses pembayaran dengan $selectedWallet...", Toast.LENGTH_SHORT).show()

            // Simulasi pembayaran
            Handler(Looper.getMainLooper()).postDelayed({
                proceedToSuccess()
            }, 2000)
        }
    }

    private fun proceedToSuccess() {
        val intent = Intent(this, OrderSuccessActivity::class.java)
        intent.putExtra("total_amount", totalAmount)
        intent.putExtra("order_id", orderId)
        startActivity(intent)
        finish()
    }
}