package org.example

data class CartLine(val product: Product, val size: Size, val qty: Int) {
    init { require(qty in 1..20) { "qty must be 1..20, was $qty" } }
    val totalMinor: Long get() = (product.priceMinor + size.extraMinor) * qty
}
