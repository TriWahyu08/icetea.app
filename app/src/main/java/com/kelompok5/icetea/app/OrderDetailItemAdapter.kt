package com.kelompok5.icetea.app

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.kelompok5.icetea.app.databinding.ItemOrderDetailItemBinding

class OrderDetailItemAdapter(
    private var items: List<CartItem>
) : RecyclerView.Adapter<OrderDetailItemAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemOrderDetailItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CartItem) {
            binding.tvItemName.text = item.name
            binding.tvItemSize.text = item.size
            val priceInRupiah = item.price * 1000
            val formatted = String.format("%,d", priceInRupiah).replace(",", ".")
            binding.tvItemPrice.text = "Rp $formatted"
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemOrderDetailItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    fun updateItems(newItems: List<CartItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}