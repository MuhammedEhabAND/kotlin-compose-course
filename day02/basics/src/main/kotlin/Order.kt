package org.example


data class Order( val id: String,
                  val lines: List<CartLine>,
                  val status: OrderStatus,
                  val createdAtMillis: Long){
    val totalMinor: Long get() = lines.sumOf { it.totalMinor }


    fun withStatus(next: OrderStatus): Order {
        check(status !is OrderStatus.Delivered && status !is OrderStatus.Cancelled) { "Order $id is closed" }
        return copy(status= next)
    }
}
