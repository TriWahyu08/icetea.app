package com.kelompok5.icetea.app

data class Menu(
    var name: String = "",
    var category: String = "",
    var description: String = "",
    var regular_price: Long = 0,
    var large_price: Long = 0
) {
    // Helper function untuk mendapatkan harga display
    fun getDisplayPrice(): String {
        return if (regular_price > 0) {
            "Rp ${regular_price}.000"
        } else if (large_price > 0) {
            "Rp ${large_price}.000"
        } else {
            "Rp 0"
        }
    }

    // Helper function untuk mendapatkan kategori display name
    fun getDisplayCategory(): String {
        return when (category) {
            "classic_ice_tea" -> "Classic Ice Tea"
            "classic_thailand_tea" -> "Classic Thailand Tea"
            "milky_shake_series" -> "Milky Shake"
            "chocolate_series" -> "Chocolate Series"
            "coffee_series" -> "Coffee Series"
            else -> {
                category.replace("_", " ").replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase() else it.toString()
                }
            }
        }
    }
}