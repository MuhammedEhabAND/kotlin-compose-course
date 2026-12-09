package org.example

data class Product(
    val id: String,
    val nameEn: String,
    val nameAr: String,
    val priceMinor: Long,
    val categoryId: String,
    val isAvailable: Boolean = true,
    val availableSizes: List<Size> = Size.entries,   // default: all sizes
) {
    init { require(priceMinor >= 0) { "price must be >= 0, was $priceMinor" } }

    companion object {
        fun fromMap(row: Map<String, Any?>): Product = Product(
            id = row["id"] as String,
            nameEn = row["name_en"] as String,
            nameAr = row["name_ar"] as String,
            priceMinor = (row["price_minor"] as Number).toLong(),
            categoryId = row["category_id"] as String,
            isAvailable = row["is_available"] as? Boolean ?: true,
        )
    }
}