package org.example

import java.time.LocalDate

enum class StatusGroup { ACTIVE, DELIVERED, CANCELLED }

fun OrderStatus.group(): StatusGroup = when(this){
    OrderStatus.Pending,OrderStatus.Preparing, is OrderStatus.Accepted, is OrderStatus.OutForDelivery -> StatusGroup.ACTIVE
    OrderStatus.Delivered -> StatusGroup.DELIVERED
    is OrderStatus.Cancelled -> StatusGroup.CANCELLED
}

fun List<Order>.countByGroup(): Map<StatusGroup, Int> = this.groupingBy { it.status.group() }.eachCount()
fun List<Order>.revenueByDay(): Map<LocalDate, Long> = this.filter { it.status == OrderStatus.Delivered  }.groupBy { it.createdDate }.mapValues { it.value.sumOf { order -> order.totalMinor } }

fun List<Order>.topProducts(n: Int): List<Pair<Product, Int>> =
    this.flatMap { it.lines}
        .groupBy { it.product.id }
        .map { (_, lines) -> lines.first().product to lines.sumOf { it.qty } }
        .sortedByDescending(Pair<Product, Int>::second)
        .take(n)
//    TODO("flatMap items → group by product id → sum quantities → sort desc → take(n)")
fun List<Order>.splitActive(): Pair<List<Order>, List<Order>> =
    partition { it.status.group() == StatusGroup.ACTIVE }

