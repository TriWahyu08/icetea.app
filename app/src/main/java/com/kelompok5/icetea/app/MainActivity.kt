package com.kelompok5.icetea.app

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.Toast
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.kelompok5.icetea.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var menuAdapter: MenuAdapter
    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var db: FirebaseFirestore
    private lateinit var drawerLayout: DrawerLayout

    private var allMenus = mutableListOf<Menu>()
    private var filteredMenus = mutableListOf<Menu>()
    private var categories = mutableListOf<Category>()
    private var currentCategory = "all"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupCategories()
        setupRecyclerViews()
        setupSearchView()
        setupBottomNavigation()
        setupSidebar()
        setupNotification()

        db = FirebaseFirestore.getInstance()
        getMenuData()
    }

    override fun onResume() {
        super.onResume()
        setBottomNavActive(0)
        updateSidebarProfile() // Refresh profil di sidebar saat kembali
    }

    private fun setupSidebar() {
        drawerLayout = findViewById(R.id.drawerLayout)
        val btnMenu = findViewById<android.widget.ImageButton>(R.id.btnMenu)
        val navigationView = findViewById<NavigationView>(R.id.navigationView)

        // Update profil di sidebar
        updateSidebarProfile()

        btnMenu.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        navigationView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> {
                    drawerLayout.closeDrawers()
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    drawerLayout.closeDrawers()
                    true
                }
                R.id.nav_order_history -> {
                    startActivity(Intent(this, OrderHistoryActivity::class.java))
                    drawerLayout.closeDrawers()
                    true
                }
                R.id.nav_address -> {
                    startActivity(Intent(this, AddressActivity::class.java))
                    drawerLayout.closeDrawers()
                    true
                }
                R.id.nav_logout -> {
                    FirebaseAuth.getInstance().signOut()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                    drawerLayout.closeDrawers()
                    true
                }
                else -> false
            }
        }
    }

    private fun updateSidebarProfile() {
        try {
            val navigationView = findViewById<NavigationView>(R.id.navigationView)
            val headerView = navigationView.getHeaderView(0)

            val tvUsername = headerView.findViewById<TextView>(R.id.tvSidebarUsername)
            val ivAvatar = headerView.findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.ivSidebarAvatar)

            // Ambil user dari FirebaseAuth
            val user = FirebaseAuth.getInstance().currentUser
            if (user != null) {
                // Ambil dari email (admin@gmail.com -> admin)
                val email = user.email ?: "User"
                val username = email.split("@").first()
                tvUsername.text = username
            } else {
                tvUsername.text = "User"
            }

            // Load foto profil dari SharedPreferences
            val sharedPreferences = getSharedPreferences("user_profile", MODE_PRIVATE)
            val imagePath = sharedPreferences.getString("profile_image_path", null)
            if (!imagePath.isNullOrEmpty()) {
                val file = java.io.File(imagePath)
                if (file.exists()) {
                    try {
                        val bitmap = android.graphics.BitmapFactory.decodeFile(file.absolutePath)
                        ivAvatar.setImageBitmap(bitmap)
                    } catch (e: Exception) {
                        ivAvatar.setImageResource(R.drawable.ic_profile)
                    }
                }
            } else {
                ivAvatar.setImageResource(R.drawable.ic_profile)
            }
        } catch (e: Exception) {
            Log.e("Sidebar", "Error updating profile: ${e.message}")
        }
    }

    private fun setupNotification() {
        val btnNotification = findViewById<android.widget.ImageButton>(R.id.btnNotification)
        btnNotification.setOnClickListener {
            startActivity(Intent(this, NotificationActivity::class.java))
        }
    }

    private fun setupCategories() {
        categories.addAll(listOf(
            Category(0, "all", "Semua", true),
            Category(1, "classic_ice_tea", "Classic Ice Tea"),
            Category(2, "classic_thailand_tea", "Classic Thailand Tea"),
            Category(3, "milky_shake_series", "Milky Shake"),
            Category(4, "chocolate_series", "Chocolate Series"),
            Category(5, "coffee_series", "Coffee Series")
        ))
    }

    private fun setupRecyclerViews() {
        categoryAdapter = CategoryAdapter(categories) { category, position ->
            categories.forEach { it.isSelected = false }
            categories[position].isSelected = true
            categoryAdapter.updateCategories(categories)

            currentCategory = category.key
            filterMenus()
        }

        binding.rvKategori.apply {
            layoutManager = GridLayoutManager(this@MainActivity, 2)
            adapter = categoryAdapter
        }

        menuAdapter = MenuAdapter(filteredMenus) { menu ->
            startActivity(Intent(this, CartActivity::class.java))
        }

        binding.recyclerViewMenu.apply {
            layoutManager = GridLayoutManager(this@MainActivity, 2)
            adapter = menuAdapter
        }
    }

    private fun setupSearchView() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                filterMenus()
            }
        })
    }

    private fun setupBottomNavigation() {
        setBottomNavActive(0)

        binding.btnHomeLayout.setOnClickListener {
            setBottomNavActive(0)
            currentCategory = "all"
            categories.forEach { it.isSelected = false }
            categories[0].isSelected = true
            categoryAdapter.updateCategories(categories)
            binding.etSearch.setText("")
            filterMenus()
        }

        binding.btnCartLayout.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        binding.btnOrderLayout.setOnClickListener {
            startActivity(Intent(this, OrderHistoryActivity::class.java))
        }

        binding.btnProfileLayout.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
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

    private fun getMenuData() {
        db.collection("menu")
            .get()
            .addOnSuccessListener { result ->
                allMenus.clear()

                for (document in result) {
                    val menu = document.toObject(Menu::class.java)
                    allMenus.add(menu)
                    Log.d("MENU_DOC", "Added: ${menu.name} - ${menu.category}")
                }

                if (allMenus.isEmpty()) {
                    addDummyMenus()
                }

                filterMenus()
            }
            .addOnFailureListener { exception ->
                Log.e("FIRESTORE_ERROR", exception.message.toString())
                addDummyMenus()
                filterMenus()
            }
    }

    private fun addDummyMenus() {
        val dummyMenus = listOf(
            Menu("Choco Oreo", "chocolate_series", "Coklat dengan oreo", 12, 15),
            Menu("Milk Tea", "classic_ice_tea", "Teh susu creamy", 8, 10),
            Menu("Tiramisu", "milky_shake_series", "Tiramisu creamy", 12, 15),
            Menu("Original Ice Tea", "classic_ice_tea", "Teh original segar", 4, 5),
            Menu("Green Tea", "classic_thailand_tea", "Green tea creamy", 0, 14),
            Menu("Thai Tea", "classic_thailand_tea", "Thai tea creamy", 0, 14),
            Menu("Milo Tea", "classic_ice_tea", "Teh dengan campuran milo", 8, 10),
            Menu("Lemon Tea", "classic_ice_tea", "Teh lemon segar", 8, 10),
            Menu("Cappucino", "coffee_series", "Cappucino creamy", 12, 15),
            Menu("Taro", "milky_shake_series", "Taro creamy manis", 12, 15),
            Menu("Chocolate", "chocolate_series", "Minuman coklat manis", 12, 15),
            Menu("Matcha", "milky_shake_series", "Matcha creamy segar", 12, 15)
        )
        allMenus.addAll(dummyMenus)
    }

    private fun filterMenus() {
        val searchQuery = binding.etSearch.text.toString().lowercase()

        filteredMenus = allMenus.filter { menu ->
            val categoryMatch = if (currentCategory == "all") {
                true
            } else {
                menu.category == currentCategory
            }

            val searchMatch = if (searchQuery.isNotEmpty()) {
                menu.name.lowercase().contains(searchQuery) ||
                        menu.description.lowercase().contains(searchQuery)
            } else {
                true
            }

            categoryMatch && searchMatch
        }.toMutableList()

        menuAdapter.updateMenus(filteredMenus)
        Log.d("FILTER", "Total: ${filteredMenus.size} menus for category: $currentCategory")
    }
}