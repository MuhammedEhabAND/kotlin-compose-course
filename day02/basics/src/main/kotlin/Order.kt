package org.example

import kotlin.jvm.Throws

data class Order( val id: String,
                  val lines: List<CartLine>,
                  val status: OrderStatus,
                  val createdAtMillis: Long){
    val totalMinor: Long get() = lines.map { it.totalMinor }.toList().sum()


    fun withStatus(next: OrderStatus): Order {
        if (status is OrderStatus.Delivered || status is OrderStatus.Cancelled) {
            throw Throwable("Order ${this.id} is closed")
        }
        return this.copy(status= next)
    }
}
