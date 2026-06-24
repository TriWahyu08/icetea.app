package com.kelompok5.icetea.app

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.kelompok5.icetea.app.databinding.ItemOrderBinding

class OrderAdapter(
    private var orderItems: MutableList<CartItem>,
    private val onItemChanged: () -> Unit
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    inner class OrderViewHolder(private val binding: ItemOrderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        val imgMenu: ImageView = binding.imgMenu
        val tvName: TextView = binding.tvName
        val tvSize: TextView = binding.tvSize
        val tvPrice: TextView = binding.tvPrice
        val tvQuantity: TextView = binding.tvQuantity
        val btnMinus: ViewGroup = binding.btnMinus
        val btnPlus: ViewGroup = binding.btnPlus

        fun bind(item: CartItem, position: Int) {
            tvName.text = item.name
            tvSize.text = item.size
            val priceInRupiah = item.price * 1000
            val formattedPrice = String.format("%,d", priceInRupiah).replace(",", ".")
            tvPrice.text = "Rp $formattedPrice"
            tvQuantity.text = item.quantity.toString()

            // Set image berdasarkan nama menu - mapping lengkap
            val imageResId = getImageResource(item.name)
            imgMenu.setImageResource(imageResId)

            btnMinus.setOnClickListener {
                if (item.quantity > 1) {
                    item.quantity--
                    tvQuantity.text = item.quantity.toString()
                    onItemChanged()
                }
            }

            btnPlus.setOnClickListener {
                item.quantity++
                tvQuantity.text = item.quantity.toString()
                onItemChanged()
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

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemOrderBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return OrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        holder.bind(orderItems[position], position)
    }

    override fun getItemCount(): Int = orderItems.size
}