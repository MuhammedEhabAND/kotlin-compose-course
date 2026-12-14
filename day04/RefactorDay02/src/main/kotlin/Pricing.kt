package org.example

data class Coupon(val code: String, val percentOff: Int)
data class PricingRules(val taxPercent: Int, val deliveryFee: Long, val freeDeliveryFrom: Long)

data class CartSummary(val subtotal: Long, val discount: Long, val deliveryFee: Long, val tax: Long) {
    val total: Long get() = subtotal - discount + deliveryFee + tax
}

fun Cart.summarize(coupon: Coupon?, rules: PricingRules): CartSummary {
    val discount = coupon?.let { subtotal * it.percentOff / 100 } ?: 0L
    val taxable = this.subtotal - discount
    return CartSummary(
        subtotal = subtotal,
        discount = discount,
        deliveryFee = if(this.subtotal >= rules.freeDeliveryFrom) 0L else rules.deliveryFee,
        tax = taxable * rules.taxPercent / 100,
    )

}
