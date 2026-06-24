package com.kelompok5.icetea.app

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.kelompok5.icetea.app.databinding.ItemAddressBinding

class AddressAdapter(
    private var addressList: List<Address>,
    private var selectedPosition: Int = -1,
    private val onEditClick: (Address) -> Unit,
    private val onSelectClick: (Address, Int) -> Unit
) : RecyclerView.Adapter<AddressAdapter.AddressViewHolder>() {

    inner class AddressViewHolder(private val binding: ItemAddressBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(address: Address, position: Int) {
            binding.tvLabel.text = address.label
            binding.tvAddress.text = address.address
            binding.tvCity.text = address.district + ", " + address.city
            binding.tvProvince.text = address.province

            // Set radio button checked berdasarkan selected position
            binding.rbSelect.isChecked = (position == selectedPosition)

            binding.rbSelect.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    onSelectClick(address, position)
                }
            }

            binding.tvEdit.setOnClickListener {
                onEditClick(address)
            }

            // Klik pada card juga bisa memilih
            binding.root.setOnClickListener {
                onSelectClick(address, position)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AddressViewHolder {
        val binding = ItemAddressBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return AddressViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AddressViewHolder, position: Int) {
        holder.bind(addressList[position], position)
    }

    override fun getItemCount() = addressList.size

    fun updateAddresses(newList: List<Address>) {
        addressList = newList
        notifyDataSetChanged()
    }

    fun setSelected(position: Int) {
        selectedPosition = position
        notifyDataSetChanged()
    }

    fun getSelectedAddress(): Address? {
        return if (selectedPosition >= 0 && selectedPosition < addressList.size) {
            addressList[selectedPosition]
        } else null
    }
}