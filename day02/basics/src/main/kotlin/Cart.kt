package org.example

class Cart {
    private val _lines = mutableListOf<CartLine>()
    val lines: List<CartLine> get() = _lines.toList()
    fun add(line: CartLine) {
        val index = _lines.indexOfFirst { it.product.id == line.product.id && it.size == line.size }
        if (index == -1) {
            _lines.add(line)
        } else {
            val existing = _lines[index]
            _lines[index] = existing.copy(qty = existing.qty + line.qty)
        }
    }
    fun remove(productId: String, size: Size) {
        _lines.removeIf { m-> m.product.id == productId && m.size == size }
    }
    val totalMinor: Long get() = _lines.map { it.totalMinor }.toList().sum()
}
