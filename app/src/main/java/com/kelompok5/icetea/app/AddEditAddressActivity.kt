package com.kelompok5.icetea.app

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.kelompok5.icetea.app.databinding.ActivityAddEditAddressBinding

class AddEditAddressActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditAddressBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var userId: String
    private var addressId: String? = null
    private var isEditMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditAddressBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        // Cek user login
        if (userId.isEmpty()) {
            Toast.makeText(this, "Silakan login terlebih dahulu", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        addressId = intent.getStringExtra("address_id")
        isEditMode = addressId != null

        if (isEditMode) {
            binding.tvTitle.text = "Edit Alamat"
            loadAddressData()
        } else {
            binding.tvTitle.text = "Tambah Alamat"
        }

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnCancel.setOnClickListener {
            finish()
        }

        binding.btnSave.setOnClickListener {
            saveAddress()
        }
    }

    private fun loadAddressData() {
        if (userId.isEmpty() || addressId == null) return

        db.collection("users").document(userId)
            .collection("addresses").document(addressId!!)
            .get()
            .addOnSuccessListener { document ->
                val address = document.toObject(Address::class.java)
                if (address != null) {
                    binding.etLabel.setText(address.label)
                    binding.etPhone.setText(address.phone)
                    binding.etAddress.setText(address.address)
                    binding.etProvince.setText(address.province)
                    binding.etCity.setText(address.city)
                    binding.etDistrict.setText(address.district)
                    binding.etPostalCode.setText(address.postalCode)
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal memuat data alamat", Toast.LENGTH_SHORT).show()
            }
    }

    private fun saveAddress() {
        val label = binding.etLabel.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val address = binding.etAddress.text.toString().trim()
        val province = binding.etProvince.text.toString().trim()
        val city = binding.etCity.text.toString().trim()
        val district = binding.etDistrict.text.toString().trim()
        val postalCode = binding.etPostalCode.text.toString().trim()

        // Validasi field wajib
        if (label.isEmpty()) {
            Toast.makeText(this, "Masukkan nama alamat (Rumah, Kantor, Kos)", Toast.LENGTH_SHORT).show()
            return
        }
        if (address.isEmpty()) {
            Toast.makeText(this, "Masukkan alamat lengkap", Toast.LENGTH_SHORT).show()
            return
        }
        if (province.isEmpty()) {
            Toast.makeText(this, "Masukkan provinsi", Toast.LENGTH_SHORT).show()
            return
        }
        if (city.isEmpty()) {
            Toast.makeText(this, "Masukkan kota/kabupaten", Toast.LENGTH_SHORT).show()
            return
        }
        if (district.isEmpty()) {
            Toast.makeText(this, "Masukkan kecamatan", Toast.LENGTH_SHORT).show()
            return
        }

        // Tampilkan loading
        Toast.makeText(this, "Menyimpan alamat...", Toast.LENGTH_SHORT).show()

        val addressData = hashMapOf(
            "label" to label,
            "phone" to phone,
            "address" to address,
            "province" to province,
            "city" to city,
            "district" to district,
            "postalCode" to postalCode,
            "createdAt" to System.currentTimeMillis()
        )

        val addressesRef = db.collection("users").document(userId)
            .collection("addresses")

        if (isEditMode && addressId != null) {
            addressesRef.document(addressId!!)
                .update(addressData as Map<String, Any>)
                .addOnSuccessListener {
                    Toast.makeText(this, "Alamat berhasil diupdate", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                }
                .addOnFailureListener { exception ->
                    Toast.makeText(this, "Gagal mengupdate alamat: ${exception.message}", Toast.LENGTH_LONG).show()
                }
        } else {
            addressesRef.add(addressData)
                .addOnSuccessListener {
                    Toast.makeText(this, "Alamat berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                }
                .addOnFailureListener { exception ->
                    Toast.makeText(this, "Gagal menambahkan alamat: ${exception.message}", Toast.LENGTH_LONG).show()
                }
        }
    }
}