package com.kelompok5.icetea.app

data class Category(
    val id: Int,
    val key: String,
    val name: String,
    var isSelected: Boolean = false
)