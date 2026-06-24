package com.kelompok5.icetea.app

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.kelompok5.icetea.app.databinding.ItemAdminOrderBinding
import java.text.SimpleDateFormat
import java.util.Locale

class AdminOrderAdapter(
    private var orders: List<Order>,
    private val onItemClick: (Order) -> Unit
) : RecyclerView.Adapter<AdminOrderAdapter.AdminOrderViewHolder>() {

    inner class AdminOrderViewHolder(private val binding: ItemAdminOrderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(order: Order) {
            val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))

            binding.tvOrderId.text = "#${order.id.take(8).uppercase()}"
            binding.tvOrderDate.text = dateFormat.format(order.orderDate)

            // ✅ TAMPILKAN NAMA MENU PERTAMA
            val firstItem = order.items.firstOrNull()
            val itemName = firstItem?.get("name") as? String ?: "-"
            binding.tvMenuItemName.text = itemName

            // Tampilkan userId singkat
            val shortUserId = if (order.userId.length > 12) {
                order.userId.take(12) + "..."
            } else {
                order.userId
            }
            binding.tvUser.text = "User: $shortUserId"
            binding.tvTotal.text = formatRupiah(order.total ?: 0)

            // Status dengan warna
            val status = order.status ?: "Menunggu"
            binding.tvStatus.text = status

            // Set warna background dan teks
            when (status) {
                "Menunggu Pembayaran", "Menunggu" -> {
                    binding.tvStatus.setTextColor(0xFFF59E0B.toInt())
                    binding.tvStatus.setBackgroundColor(0xFFFFF3E0.toInt())
                }
                "Diproses" -> {
                    binding.tvStatus.setTextColor(0xFF3B82F6.toInt())
                    binding.tvStatus.setBackgroundColor(0xFFE3F2FD.toInt())
                }
                "Dikirim" -> {
                    binding.tvStatus.setTextColor(0xFF8B5CF6.toInt())
                    binding.tvStatus.setBackgroundColor(0xFFEDE7F6.toInt())
                }
                "Selesai" -> {
                    binding.tvStatus.setTextColor(0xFF10B981.toInt())
                    binding.tvStatus.setBackgroundColor(0xFFE8F5E9.toInt())
                }
                "Dibatalkan" -> {
                    binding.tvStatus.setTextColor(0xFFEF4444.toInt())
                    binding.tvStatus.setBackgroundColor(0xFFFFEBEE.toInt())
                }
                else -> {
                    binding.tvStatus.setTextColor(0xFFF59E0B.toInt())
                    binding.tvStatus.setBackgroundColor(0xFFFFF3E0.toInt())
                }
            }

            // Jumlah item
            val itemCount = order.items?.size ?: 0
            binding.tvItems.text = "$itemCount item"

            binding.root.setOnClickListener {
                onItemClick(order)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminOrderViewHolder {
        val binding = ItemAdminOrderBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return AdminOrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AdminOrderViewHolder, position: Int) {
        holder.bind(orders[position])
    }

    override fun getItemCount(): Int = orders.size

    fun updateOrders(newOrders: List<Order>) {
        orders = newOrders
        notifyDataSetChanged()
    }

    private fun formatRupiah(amount: Long): String {
        val rupiah = amount * 1000
        val formatted = String.format("%,d", rupiah).replace(",", ".")
        return "Rp $formatted"
    }
}