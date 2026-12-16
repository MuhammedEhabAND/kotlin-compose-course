package org.example

import java.time.Instant

val rules = PricingRules(taxPercent = 14, deliveryFee = 1_500, freeDeliveryFrom = 20_000)

/** Empty cart -> Failure(EmptyCart). Otherwise Success(order), status Pending. */
fun placeOrder(
    cart: Cart,
    coupon: Coupon?,
    rules: PricingRules,
    id: String,
    nowMillis: Long,
): Resource<Order> {
    if (cart.lines.isEmpty()) return Resource.Failure(AppError.EmptyCart)
    return Resource.Success(
        Order(
            id = id,
            lines = cart.lines,
            status = OrderStatus.Pending,
            createdAtMillis = nowMillis,
            summary = cart.summarize(coupon, rules),
        )
    )
}
