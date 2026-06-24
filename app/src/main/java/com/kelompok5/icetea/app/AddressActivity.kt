package com.kelompok5.icetea.app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.kelompok5.icetea.app.databinding.ActivityAddressBinding

class AddressActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddressBinding
    private lateinit var addressAdapter: AddressAdapter
    private lateinit var db: FirebaseFirestore
    private lateinit var userId: String
    private var addressList = mutableListOf<Address>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddressBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        setupRecyclerView()
        setupListeners()
        loadAddresses()
    }

    private fun setupRecyclerView() {
        addressAdapter = AddressAdapter(
            addressList,
            selectedPosition = -1,
            onEditClick = { address ->
                val intent = Intent(this, AddEditAddressActivity::class.java)
                intent.putExtra("address_id", address.id)
                startActivity(intent)
            },
            onSelectClick = { address, position ->
                addressAdapter.setSelected(position)
            }
        )
        binding.recyclerAddress.layoutManager = LinearLayoutManager(this)
        binding.recyclerAddress.adapter = addressAdapter
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.layoutAddNew.setOnClickListener {
            startActivity(Intent(this, AddEditAddressActivity::class.java))
        }

        binding.btnUseAddress.setOnClickListener {
            val selectedAddress = addressAdapter.getSelectedAddress()
            if (selectedAddress != null) {
                // Kirim data alamat lengkap
                val intent = Intent()
                intent.putExtra("selected_address_id", selectedAddress.id)
                intent.putExtra("selected_address_label", selectedAddress.label)
                intent.putExtra("selected_address_street", selectedAddress.address)
                intent.putExtra("selected_address_district", selectedAddress.district)
                intent.putExtra("selected_address_city", selectedAddress.city)
                intent.putExtra("selected_address_province", selectedAddress.province)
                intent.putExtra("selected_address_phone", selectedAddress.phone)
                intent.putExtra("selected_address_postal", selectedAddress.postalCode)

                // Format alamat lengkap untuk ditampilkan
                val fullAddress = "${selectedAddress.address}, ${selectedAddress.district}, ${selectedAddress.city}, ${selectedAddress.province}"
                intent.putExtra("selected_address_full", fullAddress)

                setResult(RESULT_OK, intent)
                finish()
            } else {
                Toast.makeText(this, "Pilih alamat terlebih dahulu", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadAddresses() {
        if (userId.isEmpty()) return

        db.collection("users").document(userId)
            .collection("addresses")
            .get()
            .addOnSuccessListener { result ->
                addressList.clear()
                for (document in result) {
                    val address = document.toObject(Address::class.java)
                    address.id = document.id
                    addressList.add(address)
                }
                addressAdapter.updateAddresses(addressList)

                if (addressList.isEmpty()) {
                    Toast.makeText(this, "Belum ada alamat. Tambah alamat baru", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal memuat alamat", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onResume() {
        super.onResume()
        loadAddresses()
    }
}