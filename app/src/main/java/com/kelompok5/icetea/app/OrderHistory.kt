package com.kelompok5.icetea.app

data class OrderHistory(

    var userId: String = "",
    var total: Long = 0,
    var status: String = "",
    var orderDate: Long = 0,
    var items: List<CartItem> = listOf()
)