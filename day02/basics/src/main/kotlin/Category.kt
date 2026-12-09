package org.example

object MenuSeed {
    val categories = listOf(Category("hot", "Hot drinks", "مشروبات ساخنة"))
}

data class Category(val id: String, val nameEn: String, val nameAr: String) {
    companion object {
        const val ALL_ID = "all"
        val All = Category(ALL_ID, "All", "الكل")
    }
}
