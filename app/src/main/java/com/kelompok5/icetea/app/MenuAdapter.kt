package com.kelompok5.icetea.app

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.kelompok5.icetea.app.databinding.ItemMenuBinding

class MenuAdapter(
    private var menuList: List<Menu>,
    private val onAddToCart: (Menu) -> Unit
) : RecyclerView.Adapter<MenuAdapter.MenuViewHolder>() {

    inner class MenuViewHolder(private val binding: ItemMenuBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(menu: Menu) {
            binding.tvName.text = menu.name
            binding.tvCategory.text = menu.getDisplayCategory()
            binding.tvPrice.text = menu.getDisplayPrice()

            // Set image berdasarkan nama menu - mapping lengkap
            val imageResId = getImageResource(menu.name)
            binding.imgMenu.setImageResource(imageResId)

            // Tombol + bulat
            binding.btnAdd.setOnClickListener {
                val intent = Intent(binding.root.context, DetailActivity::class.java).apply {
                    putExtra("name", menu.name)
                    putExtra("regular_price", menu.regular_price)
                    putExtra("large_price", menu.large_price)
                    putExtra("description", menu.description)
                }
                binding.root.context.startActivity(intent)
            }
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
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val binding = ItemMenuBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MenuViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        holder.bind(menuList[position])
    }

    override fun getItemCount() = menuList.size

    fun updateMenus(newMenuList: List<Menu>) {
        menuList = newMenuList
        notifyDataSetChanged()
    }
}