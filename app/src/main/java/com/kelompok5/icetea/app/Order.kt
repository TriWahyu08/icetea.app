package com.kelompok5.icetea.app

data class Order(
    var id: String = "",
    var userId: String = "",
    var status: String = "Menunggu",
    var orderDate: Long = System.currentTimeMillis(),
    var subtotal: Long = 0,
    var shippingCost: Long = 0,
    var discount: Long = 0,
    var total: Long = 0,
    var paymentMethod: String = "",
    var addressLabel: String = "",
    var address: String = "",
    var cityProvince: String = "",
    var phone: String = "",
    var items: List<Map<String, Any>> = emptyList()  // ← Ubah ini
)