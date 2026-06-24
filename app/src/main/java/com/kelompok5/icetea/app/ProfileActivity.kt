package com.kelompok5.icetea.app

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.kelompok5.icetea.app.databinding.ActivityProfileBinding
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var sharedPreferences: SharedPreferences
    private var selectedImageUri: Uri? = null
    private var userId: String = ""
    private var isAdmin = false

    // Launcher untuk memilih gambar dari galeri
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data: Intent? = result.data
            selectedImageUri = data?.data
            selectedImageUri?.let { uri ->
                // Tampilkan preview
                binding.ivAvatar.setImageURI(uri)
                // Simpan ke local storage
                saveImageToLocalStorage(uri)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()
        sharedPreferences = getSharedPreferences("user_profile", Context.MODE_PRIVATE)
        userId = auth.currentUser?.uid ?: ""

        setupUI()
        setupListeners()
        setupBottomNavigation()
        loadProfileImage()
        checkAdminStatus()
    }

    private fun setupUI() {
        val user = auth.currentUser
        if (user != null) {
            binding.tvUserName.text = user.displayName ?: user.email?.split("@")?.first() ?: "User"
            binding.tvUserEmail.text = user.email ?: "user@email.com"
        }
    }

    private fun checkAdminStatus() {
        if (userId.isEmpty()) return

        db.collection("users").document(userId)
            .get()
            .addOnSuccessListener { document ->
                isAdmin = document.getBoolean("isAdmin") ?: false
                if (isAdmin) {
                    // Tampilkan tombol Admin Panel
                    binding.btnAdminPanel.visibility = android.view.View.VISIBLE
                } else {
                    binding.btnAdminPanel.visibility = android.view.View.GONE
                }
            }
            .addOnFailureListener {
                binding.btnAdminPanel.visibility = android.view.View.GONE
            }
    }

    private fun loadProfileImage() {
        // Load dari SharedPreferences (local storage)
        val imagePath = sharedPreferences.getString("profile_image_path", null)
        if (!imagePath.isNullOrEmpty()) {
            val file = File(imagePath)
            if (file.exists()) {
                Glide.with(this)
                    .load(file)
                    .circleCrop()
                    .placeholder(R.drawable.ic_profile)
                    .into(binding.ivAvatar)
            }
        }
    }

    private fun saveImageToLocalStorage(imageUri: Uri) {
        try {
            // Konversi URI ke Bitmap
            val inputStream = contentResolver.openInputStream(imageUri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()

            // Simpan ke internal storage
            val filename = "profile_${userId}.jpg"
            val file = File(filesDir, filename)
            val outputStream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
            outputStream.close()

            // Simpan path ke SharedPreferences
            sharedPreferences.edit()
                .putString("profile_image_path", file.absolutePath)
                .apply()

            Toast.makeText(this, "Foto profil berhasil disimpan!", Toast.LENGTH_SHORT).show()

            // Tampilkan gambar
            Glide.with(this)
                .load(file)
                .circleCrop()
                .into(binding.ivAvatar)

        } catch (e: Exception) {
            Log.e("ProfileActivity", "Error saving image: ${e.message}")
            Toast.makeText(this, "Gagal menyimpan foto: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        imagePickerLauncher.launch(intent)
    }

    private fun setupListeners() {
        binding.ivAvatar.setOnClickListener {
            openGallery()
        }

        binding.ivEditPhoto.setOnClickListener {
            openGallery()
        }

        // Admin Panel - hanya muncul jika user adalah admin
        binding.btnAdminPanel.setOnClickListener {
            startActivity(Intent(this, AdminOrderActivity::class.java))
        }

        binding.btnOrderHistory.setOnClickListener {
            startActivity(Intent(this, OrderHistoryActivity::class.java))
        }

        binding.btnAddress.setOnClickListener {
            startActivity(Intent(this, AddressActivity::class.java))
        }

        binding.btnPaymentMethod.setOnClickListener {
            Toast.makeText(this, "Fitur metode pembayaran segera hadir", Toast.LENGTH_SHORT).show()
        }

        binding.btnSaldo.setOnClickListener {
            Toast.makeText(this, "Fitur saldo segera hadir", Toast.LENGTH_SHORT).show()
        }

        binding.btnPoin.setOnClickListener {
            Toast.makeText(this, "Fitur poin reward segera hadir", Toast.LENGTH_SHORT).show()
        }

        binding.btnHelp.setOnClickListener {
            Toast.makeText(this, "Hubungi kami: icetea2daun@gmail.com", Toast.LENGTH_SHORT).show()
        }

        binding.btnSettings.setOnClickListener {
            Toast.makeText(this, "Fitur pengaturan segera hadir", Toast.LENGTH_SHORT).show()
        }

        binding.btnAbout.setOnClickListener {
            Toast.makeText(this, "Ice Tea 2 Daun Yaya\nVersi 1.0.0", Toast.LENGTH_SHORT).show()
        }

        binding.btnLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun setupBottomNavigation() {
        setBottomNavActive(3)

        binding.btnHomeLayout.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        binding.btnCartLayout.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
            finish()
        }

        binding.btnOrderLayout.setOnClickListener {
            startActivity(Intent(this, OrderHistoryActivity::class.java))
            finish()
        }

        binding.btnProfileLayout.setOnClickListener {
            // sudah di halaman profile
        }
    }

    private fun setBottomNavActive(position: Int) {
        val icons = listOf(binding.ivHome, binding.ivCart, binding.ivOrder, binding.ivProfile)
        val texts = listOf(binding.tvHome, binding.tvCart, binding.tvOrder, binding.tvProfile)

        icons.forEach { it.setColorFilter(getColor(R.color.figma_bottom_nav_inactive)) }
        texts.forEach { it.setTextColor(getColor(R.color.figma_bottom_nav_inactive)) }

        when (position) {
            0 -> {
                binding.ivHome.setColorFilter(getColor(R.color.figma_primary))
                binding.tvHome.setTextColor(getColor(R.color.figma_primary))
            }
            1 -> {
                binding.ivCart.setColorFilter(getColor(R.color.figma_primary))
                binding.tvCart.setTextColor(getColor(R.color.figma_primary))
            }
            2 -> {
                binding.ivOrder.setColorFilter(getColor(R.color.figma_primary))
                binding.tvOrder.setTextColor(getColor(R.color.figma_primary))
            }
            3 -> {
                binding.ivProfile.setColorFilter(getColor(R.color.figma_primary))
                binding.tvProfile.setTextColor(getColor(R.color.figma_primary))
            }
        }
    }
}