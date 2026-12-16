package org.example

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
private val cairo = ZoneId.of("Africa/Cairo")

data class Order( val id: String,
                  val lines: List<CartLine>,
                  val status: OrderStatus,
                  val createdAtMillis: Long,
                  val summary : CartSummary
                ){
    val totalMinor: Long get() = summary.total


    fun withStatus(next: OrderStatus): Order {
        check(status !is OrderStatus.Delivered && status !is OrderStatus.Cancelled) { "Order $id is closed" }
        return copy(status= next)
    }


     val createdDate: LocalDate
        get() = Instant.ofEpochMilli(createdAtMillis).atZone(cairo).toLocalDate()
}
