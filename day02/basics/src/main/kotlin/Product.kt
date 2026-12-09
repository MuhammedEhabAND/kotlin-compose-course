package org.example

data class Product(
    val id: String,
    val nameEn: String,
    val nameAr: String,
    val priceMinor: Long,
    val categoryId: String,
    val isAvailable: Boolean = true,
)
