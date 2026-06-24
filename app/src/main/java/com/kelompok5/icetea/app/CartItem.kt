package com.kelompok5.icetea.app

import java.io.Serializable

data class CartItem(
    var name: String = "",
    var size: String = "",
    var quantity: Int = 1,
    var price: Long = 0
) : Serializable