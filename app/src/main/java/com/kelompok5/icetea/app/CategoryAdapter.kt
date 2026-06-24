package com.kelompok5.icetea.app

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.kelompok5.icetea.app.databinding.ItemKategoriBinding

class CategoryAdapter(
    private var categories: List<Category>,
    private val onItemClick: (Category, Int) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemKategoriBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(category: Category, position: Int) {
            binding.tvKategoriName.text = category.name

            // Efek selected: warna hijau tua dengan teks putih
            if (category.isSelected) {
                binding.tvKategoriName.setBackgroundColor(
                    itemView.context.getColor(R.color.figma_primary)
                )
                binding.tvKategoriName.setTextColor(
                    itemView.context.getColor(android.R.color.white)
                )
            } else {
                // Tidak selected: background putih, teks hijau gelap
                binding.tvKategoriName.setBackgroundColor(
                    itemView.context.getColor(android.R.color.white)
                )
                binding.tvKategoriName.setTextColor(
                    itemView.context.getColor(R.color.figma_text_dark)
                )
            }

            binding.root.setOnClickListener {
                onItemClick(category, position)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemKategoriBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(categories[position], position)
    }

    override fun getItemCount() = categories.size

    fun updateCategories(newCategories: List<Category>) {
        categories = newCategories
        notifyDataSetChanged()
    }
}