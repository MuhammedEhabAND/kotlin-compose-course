package org.example

sealed interface OrderStatus {
    data object Pending : OrderStatus
    data class Accepted(val etaMinutes: Int) : OrderStatus
    data object Preparing : OrderStatus
    data class OutForDelivery(val driverName: String) : OrderStatus
    data object Delivered : OrderStatus
    data class Cancelled(val reason: String) : OrderStatus
}
fun OrderStatus.canCancel() :Boolean =
    when(this) {
        is OrderStatus.Accepted, OrderStatus.Pending -> true
        OrderStatus.Preparing, is OrderStatus.OutForDelivery,
        OrderStatus.Delivered, is OrderStatus.Cancelled -> false
    }
fun OrderStatus.next() :OrderStatus? =
    when(this) {
        is OrderStatus.Accepted -> OrderStatus.Preparing
        is OrderStatus.Cancelled -> null
        OrderStatus.Delivered -> null
        is OrderStatus.OutForDelivery -> OrderStatus.Delivered
        OrderStatus.Pending -> OrderStatus.Accepted(10)
        OrderStatus.Preparing -> OrderStatus.OutForDelivery("driver")
    }



fun OrderStatus.label(isArabic : Boolean): String = when (this) {
    OrderStatus.Pending -> if(isArabic) "في انتظار المقهى"  else "Waiting for the café"
    is OrderStatus.Accepted -> if(isArabic) "تم القبول و سيكون جاهز في خلال $etaMinutes دقيقه "  else "Accepted, ready in $etaMinutes min"
    OrderStatus.Preparing ->if(isArabic) "يتم التحضير"  else  "Preparing"
    is OrderStatus.OutForDelivery -> if(isArabic) "في الطريق مع السائق $driverName"  else "On the way with $driverName"
    OrderStatus.Delivered ->if(isArabic) "تم التوصيل"  else  "Delivered"
    is OrderStatus.Cancelled -> if(isArabic) "تم الالغاء بسبب : $reason"  else "Cancelled: $reason"
}
