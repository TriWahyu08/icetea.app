package com.kelompok5.icetea.app

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.kelompok5.icetea.app.databinding.ActivityDetailBinding

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding

    private var menuName: String = ""
    private var regularPrice: Long = 0
    private var largePrice: Long = 0
    private var description: String = ""

    private var selectedSize: String = "Regular"
    private var quantity: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        menuName = intent.getStringExtra("name") ?: ""
        regularPrice = intent.getLongExtra("regular_price", 0)
        largePrice = intent.getLongExtra("large_price", 0)
        description = intent.getStringExtra("description") ?: ""

        setupUI()
        setupListeners()
        updatePrice()
    }

    private fun setupUI() {
        binding.tvMenuName.text = menuName
        binding.tvAboutTitle.text = "Tentang $menuName"

        if (description.isNotEmpty()) {
            binding.tvDescription.text = description
        } else {
            binding.tvDescription.text = when {
                menuName.contains("Milk Tea", ignoreCase = true) && !menuName.contains("Thai") -> "Teh susu creamy dengan rasa yang lembut dan manis"
                menuName.contains("Original", ignoreCase = true) -> "Teh original segar dengan rasa klasik"
                menuName.contains("Lemon", ignoreCase = true) -> "Perpaduan teh dengan lemon segar yang menyegarkan"
                menuName.contains("Thai", ignoreCase = true) -> "Teh khas Thailand dengan rasa creamy dan aroma khas"
                menuName.contains("Milo", ignoreCase = true) -> "Perpaduan teh dengan milo yang nikmat"
                menuName.contains("Choco", ignoreCase = true) -> "Minuman coklat yang creamy dan nikmat"
                menuName.contains("Matcha", ignoreCase = true) -> "Matcha creamy segar dengan cita rasa khas"
                menuName.contains("Taro", ignoreCase = true) -> "Taro creamy manis yang lembut"
                else -> "Minuman segar berkualitas tinggi"
            }
        }

        // Set image berdasarkan nama menu - mapping lengkap
        val imageResId = getImageResource(menuName)
        binding.imgMenu.setImageResource(imageResId)
        binding.imgMenu.imageTintList = null

        binding.tvQuantity.text = quantity.toString()
    }

    private fun getImageResource(menuName: String): Int {
        return when {
            // Original Ice Tea
            menuName.contains("Original", ignoreCase = true) || menuName.contains("Original Ice Tea", ignoreCase = true) -> R.drawable.originalicetea
            // Milo Tea
            menuName.contains("Milo", ignoreCase = true) && menuName.contains("Tea", ignoreCase = true) -> R.drawable.milotea
            // Lemon Tea
            menuName.contains("Lemon", ignoreCase = true) && menuName.contains("Tea", ignoreCase = true) -> R.drawable.lemontea
            // Cappucino
            menuName.contains("Cappucino", ignoreCase = true) -> R.drawable.capuccino
            // Mocca Latte
            menuName.contains("Mocca", ignoreCase = true) && menuName.contains("Latte", ignoreCase = true) -> R.drawable.moccalatte
            // Es Coklat
            menuName.contains("Es Coklat", ignoreCase = true) -> R.drawable.escoklat
            // Choco Hazelnut
            menuName.contains("Choco Hazelnut", ignoreCase = true) -> R.drawable.chocohazelnut
            // Bubble Gum
            menuName.contains("Bubble Gum", ignoreCase = true) -> R.drawable.bubblegum
            // Fresh Milk
            menuName.contains("Fresh Milk", ignoreCase = true) -> R.drawable.freshmilk
            // Strawberry
            menuName.contains("Strawberry", ignoreCase = true) -> R.drawable.strawberry
            // Red Velvet
            menuName.contains("Red Velvet", ignoreCase = true) -> R.drawable.redvelvet
            // Avocado
            menuName.contains("Avocado", ignoreCase = true) -> R.drawable.avocado
            // Matcha
            menuName.contains("Matcha", ignoreCase = true) -> R.drawable.matcha
            // Choco Magnum
            menuName.contains("Choco Magnum", ignoreCase = true) -> R.drawable.chocomagnum
            // CHOCOLATE (harus tepat, bukan Choco lain)
            menuName.equals("Chocolate", ignoreCase = true) -> R.drawable.chocolate
            // Taro
            menuName.contains("Taro", ignoreCase = true) -> R.drawable.taro
            // Thai Tea
            menuName.contains("Thai Tea", ignoreCase = true) -> R.drawable.thaitea
            // Choco Milk
            menuName.contains("Choco Milk", ignoreCase = true) -> R.drawable.chocomilk
            // Choco Milo
            menuName.contains("Choco Milo", ignoreCase = true) -> R.drawable.chocomilo
            // Green Tea
            menuName.contains("Green Tea", ignoreCase = true) -> R.drawable.greentea
            // Choco Ovaltine
            menuName.contains("Choco Ovaltine", ignoreCase = true) -> R.drawable.chocoovaltine
            // Tiramisu
            menuName.contains("Tiramisu", ignoreCase = true) -> R.drawable.tiramisu
            // Milk Tea (bukan Thai Tea)
            menuName.contains("Milk Tea", ignoreCase = true) && !menuName.contains("Thai") -> R.drawable.milktea
            // Choco Oreo
            menuName.contains("Choco Oreo", ignoreCase = true) -> R.drawable.chocooreo
            // Default
            else -> R.drawable.ic_tea_placeholder
        }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.tvSizeRegular.setOnClickListener {
            selectedSize = "Regular"
            updateSizeUI()
            updatePrice()
        }

        binding.tvSizeLarge.setOnClickListener {
            selectedSize = "Large"
            updateSizeUI()
            updatePrice()
        }

        binding.btnMinus.setOnClickListener {
            if (quantity > 1) {
                quantity--
                binding.tvQuantity.text = quantity.toString()
                updatePrice()
            }
        }

        binding.btnPlus.setOnClickListener {
            quantity++
            binding.tvQuantity.text = quantity.toString()
            updatePrice()
        }

        binding.btnAddToCart.setOnClickListener {
            addToCart()
        }
    }

    private fun updateSizeUI() {
        if (selectedSize == "Regular") {
            binding.tvSizeRegular.background = getDrawable(R.drawable.bg_size_selected)
            binding.tvSizeRegular.setTextColor(getColor(android.R.color.white))
            binding.tvSizeLarge.background = getDrawable(R.drawable.bg_size_unselected)
            binding.tvSizeLarge.setTextColor(getColor(R.color.figma_text_dark))
        } else {
            binding.tvSizeRegular.background = getDrawable(R.drawable.bg_size_unselected)
            binding.tvSizeRegular.setTextColor(getColor(R.color.figma_text_dark))
            binding.tvSizeLarge.background = getDrawable(R.drawable.bg_size_selected)
            binding.tvSizeLarge.setTextColor(getColor(android.R.color.white))
        }
    }

    private fun updatePrice() {
        val price = if (selectedSize == "Regular") regularPrice else largePrice
        val totalPrice = price * quantity
        binding.tvPrice.text = "Rp $totalPrice.000"
    }

    private fun addToCart() {
        val price = if (selectedSize == "Regular") regularPrice else largePrice

        val cartItem = CartItem(
            name = menuName,
            size = selectedSize,
            quantity = quantity,
            price = price
        )

        CartManager.addItem(cartItem)

        Toast.makeText(
            this,
            "${menuName} ($selectedSize) x$quantity ditambahkan",
            Toast.LENGTH_SHORT
        ).show()

        finish()
    }
}