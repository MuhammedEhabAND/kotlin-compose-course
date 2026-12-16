package org.example

data class Cart(val lines: List<CartLine> = emptyList()) {
    val itemCount: Int get() = lines.sumOf { it.qty }
    val subtotal: Long get() = lines.sumOf { it.totalMinor }

    /** Same product + same size = one line. A different size gets its own line. */
    fun add(product: Product, size: Size, qty: Int = 1): Cart {
        require(qty > 0) { "qty must be positive, was $qty" }

        val alreadyInCart = lines.any { it.matches(product.id, size) }

        return if (alreadyInCart) {
            copy(lines = lines.map { line ->
                if (line.matches(product.id, size)) line.copy(qty = line.qty + qty)
                else line
            })
        } else {
            copy(lines = lines + CartLine(product, size, qty))
        }
    }

    fun updateQuantity(productId: String, size: Size, qty: Int): Cart =
        if (qty <= 0) remove(productId, size)
        else copy(lines = lines.map { line ->
            if (line.matches(productId, size)) line.copy(qty = qty) else line
        })

    fun remove(productId: String, size: Size): Cart =
        copy(lines = lines.filterNot { it.matches(productId, size) })

    private fun CartLine.matches(productId: String, size: Size): Boolean =
        product.id == productId && this.size == size
}
