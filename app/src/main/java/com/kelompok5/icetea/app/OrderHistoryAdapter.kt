package com.kelompok5.icetea.app

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.kelompok5.icetea.app.databinding.ItemOrderHistoryBinding
import java.text.SimpleDateFormat
import java.util.Locale

class OrderHistoryAdapter(
    private var orders: List<Order>,
    private val onDetailClick: (Order) -> Unit,
    private val onReorderClick: (Order) -> Unit,
    private val onCancelClick: (Order) -> Unit,
    private val onCompleteClick: (Order) -> Unit
) : RecyclerView.Adapter<OrderHistoryAdapter.OrderViewHolder>() {

    inner class OrderViewHolder(private val binding: ItemOrderHistoryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(order: Order) {
            val dateFormat = SimpleDateFormat("dd MMM yyyy • HH.mm", Locale("id", "ID"))

            binding.tvOrderId.text = "#${order.id.take(8).uppercase()}"
            binding.tvOrderDate.text = dateFormat.format(order.orderDate)

            // Ambil item pertama dari List<Map>
            val firstItem = order.items.firstOrNull()
            val itemName = firstItem?.get("name") as? String ?: "-"
            val itemSize = firstItem?.get("size") as? String ?: "-"
            val itemQty = (firstItem?.get("quantity") as? Long)?.toInt() ?: 0
            val itemPrice = (firstItem?.get("price") as? Long) ?: 0

            binding.tvItemName.text = itemName
            binding.tvItemSize.text = "$itemSize • $itemQty item"

            val itemTotal = itemPrice * itemQty
            binding.tvItemPrice.text = formatRupiah(itemTotal)

            val status = order.status ?: "Menunggu"
            binding.tvOrderStatus.text = status

            // Warna status dengan background
            when (status) {
                "Menunggu" -> {
                    binding.tvOrderStatus.setTextColor(0xFFF59E0B.toInt())
                    binding.tvOrderStatus.setBackgroundColor(0xFFFFF3E0.toInt())
                }
                "Diproses" -> {
                    binding.tvOrderStatus.setTextColor(0xFF3B82F6.toInt())
                    binding.tvOrderStatus.setBackgroundColor(0xFFE3F2FD.toInt())
                }
                "Dikirim" -> {
                    binding.tvOrderStatus.setTextColor(0xFF8B5CF6.toInt())
                    binding.tvOrderStatus.setBackgroundColor(0xFFEDE7F6.toInt())
                }
                "Selesai" -> {
                    binding.tvOrderStatus.setTextColor(0xFF10B981.toInt())
                    binding.tvOrderStatus.setBackgroundColor(0xFFE8F5E9.toInt())
                }
                "Dibatalkan" -> {
                    binding.tvOrderStatus.setTextColor(0xFFEF4444.toInt())
                    binding.tvOrderStatus.setBackgroundColor(0xFFFFEBEE.toInt())
                }
                else -> {
                    binding.tvOrderStatus.setTextColor(0xFFF59E0B.toInt())
                    binding.tvOrderStatus.setBackgroundColor(0xFFFFF3E0.toInt())
                }
            }

            binding.tvTotal.text = formatRupiah(order.total ?: 0)

            binding.btnDetail.setOnClickListener {
                onDetailClick(order)
            }

            binding.btnReorder.setOnClickListener {
                onReorderClick(order)
            }

            // ✅ Tombol Batalkan (hanya jika status "Menunggu")
            if (status == "Menunggu") {
                binding.btnCancel.visibility = android.view.View.VISIBLE
                binding.btnCancel.setOnClickListener {
                    onCancelClick(order)
                }
            } else {
                binding.btnCancel.visibility = android.view.View.GONE
            }

            // ✅ Tombol Selesai (hanya jika status "Dikirim")
            if (status == "Dikirim") {
                binding.btnComplete.visibility = android.view.View.VISIBLE
                binding.btnComplete.setOnClickListener {
                    onCompleteClick(order)
                }
            } else {
                binding.btnComplete.visibility = android.view.View.GONE
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemOrderHistoryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return OrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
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