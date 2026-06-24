package com.kelompok5.icetea.app

data class Address(
    var id: String = "",
    var label: String = "",      // Rumah, Kantor, Kos
    var phone: String = "",
    var address: String = "",    // alamat lengkap jalan
    var province: String = "",
    var city: String = "",
    var district: String = "",
    var postalCode: String = ""
) {
    fun getFullAddress(): String {
        return "$address, $district, $city, $province"
    }
}