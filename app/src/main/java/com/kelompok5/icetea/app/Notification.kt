package com.kelompok5.icetea.app

data class Notification(
    var id: String = "",
    var userId: String = "",        // ID user yang menerima notifikasi
    var orderId: String = "",       // ID order terkait
    var title: String = "",
    var message: String = "",
    var timestamp: Long = System.currentTimeMillis(),
    var isRead: Boolean = false,
    var type: String = ""           // "order_new", "status_changed", "promo"
) {
    fun getTimeAgo(): String {
        val diff = System.currentTimeMillis() - timestamp
        return when {
            diff < 60_000 -> "Baru saja"
            diff < 3_600_000 -> "${diff / 60_000} Menit yang lalu"
            diff < 86_400_000 -> "${diff / 3_600_000} Jam yang lalu"
            diff < 2_592_000_000 -> "${diff / 86_400_000} Hari yang lalu"
            else -> "${diff / 2_592_000_000} Bulan yang lalu"
        }
    }
}