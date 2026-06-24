package com.kelompok5.icetea.app

object CartManager {
    val cartItems = mutableListOf<CartItem>()

    fun addItem(item: CartItem) {
        // Cek apakah item sudah ada dengan nama dan size yang sama
        val existingItem = cartItems.find {
            it.name == item.name && it.size == item.size
        }

        if (existingItem != null) {
            existingItem.quantity += item.quantity
        } else {
            cartItems.add(item)
        }
    }

    fun removeItem(item: CartItem) {
        cartItems.remove(item)
    }

    fun updateCart() {
        // Untuk notifikasi perubahan
    }

    fun clearCart() {
        cartItems.clear()
    }
}