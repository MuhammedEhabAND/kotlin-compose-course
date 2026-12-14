package org.example

fun main() {
    val price = 2550L
    println(price.formatPrice())                                       // 25.50 EGP
    println(price.formatPrice(currency = Currency.SAR, arabic = true)) // ٢٥٫٥٠ ر.س

    println("٠١٠١٢٣٤٥٦٧٨".isValidEgyptPhone())                         // true
    println("ab".validate(required(), minLength(3)))                   // Min 3 chars
}
