package org.example

data class CartItem(val product: Product, val quantity: Int) {
    val lineTotal: Long get() = quantity * product.priceMinor
}

data class Cart(val items: List<CartItem> = emptyList()) {
    val itemCount: Int get() = items.sumOf { it.quantity }
    val subtotal: Long get() = items.sumOf { it.lineTotal }

    fun add(product: Product, quantity: Int = 1): Cart {
        require(quantity > 0) { "quantity must be positive, was $quantity" }

        val alreadyInCart = items.any { it.product.id == product.id }

        return if (alreadyInCart) {
            copy(items = items.map { item ->
                if (item.product.id == product.id) item.copy(quantity = item.quantity + quantity)
                else item
            })
        } else {
            copy(items = items.plus(CartItem(product, quantity)))
        }
    }

    fun updateQuantity(productId: String, quantity: Int): Cart =
        if(quantity <= 0) remove(productId)
        else copy(items = items.map { item -> if(item.product.id == productId) item.copy(quantity = quantity) else item })




    fun remove(productId: String): Cart =  copy(items = items.filterNot { it.product.id == productId })
}
