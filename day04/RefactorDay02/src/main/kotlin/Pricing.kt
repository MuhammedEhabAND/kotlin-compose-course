package org.example

data class Coupon(val code: String, val percentOff: Int)
data class PricingRules(val taxPercent: Int, val deliveryFee: Long, val freeDeliveryFrom: Long)

data class CartSummary(val subtotal: Long, val discount: Long, val deliveryFee: Long, val tax: Long) {
    val total: Long get() = subtotal - discount + deliveryFee + tax
}

fun Cart.summarize(coupon: Coupon?, rules: PricingRules): CartSummary {
    val newSubTotal = coupon?.let { this.subtotal * it.percentOff / 100} ?: this.subtotal
    val isDeliveryFree = this.subtotal >= rules.freeDeliveryFrom
    val tax = newSubTotal * rules.taxPercent / 100
    return CartSummary(
        subtotal = subtotal,
        discount = subtotal- newSubTotal,
        deliveryFee = if(isDeliveryFree) 0L else rules.deliveryFee,
        tax = tax,
    )

}
