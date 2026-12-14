package org.example

import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.system.measureTimeMillis

private val cairo: ZoneId = ZoneId.of("Africa/Cairo")

/** 11000 -> "110.00 EGP" (a local copy, so day04 doesn't depend on day03). */
private fun Long.egp(): String = "${this / 100}.${(this % 100).toString().padStart(2, '0')} EGP"

/** "2026-12-14T09:30" in Cairo time -> epoch millis, for building test orders. */
private fun cairoMillis(dateTime: String): Long =
    LocalDateTime.parse(dateTime).atZone(cairo).toInstant().toEpochMilli()

fun main() {
    // ---------- Menu ----------
    val latte = Product(id = "p1", nameEn = "Latte", nameAr = "لاتيه", priceMinor = 4_500, categoryId = "hot")
    val mocha = Product(id = "p2", nameEn = "Iced Mocha", nameAr = "موكا مثلجة", priceMinor = 5_000, categoryId = "cold")
    val croissant = Product(id = "p3", nameEn = "Croissant", nameAr = "كرواسون", priceMinor = 2_000, categoryId = "bakery")

    // ==================== STEP 4: scope functions, each where it fits ====================

    // also: a side effect (logging) in the middle of a chain. The cart itself passes through unchanged,
    // so `cart` is still the Cart. `let` would return println's Unit instead.
    val cart = Cart()
        .add(latte, 2)
        .add(croissant)
        .also { println("Cart: ${it.itemCount} items, ${it.items.size} lines, subtotal ${it.subtotal.egp()}") }

    // let: run a block only when the coupon is not null (`it` is the non-null Coupon inside).
    // An if would work too; let is shorter when the nullable value comes from an expression.
    val coupon: Coupon? = listOf(Coupon("MIZAJ10", 10)).firstOrNull { it.code == "MIZAJ10" }
    coupon?.let { println("Coupon ${it.code} applied: ${it.percentOff}% off") }

    // run: compute one value from the receiver's members, without repeating `cart.` on every line.
    val rules = PricingRules(taxPercent = 14, deliveryFee = 1_500, freeDeliveryFrom = 20_000)

    val summary: CartSummary = cart.run { summarize(coupon, rules) }
    // with + buildString: several reads from one object to build a result.
    // with is not an extension, so it reads as "with this summary, build the receipt".
    val receipt: String = with(summary) {
        buildString {
            appendLine("------ Mizaj Coffee ------")
            cart.items.forEach { appendLine("${it.quantity} × ${it.product.nameEn}  ${it.lineTotal.egp()}") }
            appendLine("Subtotal   ${subtotal.egp()}")
            appendLine("Discount  -${discount.egp()}")
            appendLine("Delivery  +${deliveryFee.egp()}")
            appendLine("Tax       +${tax.egp()}")
            append("Total      ${total.egp()}")
        }
    }
    println(receipt)
    // Expected with correct pricing: discount 11.00, delivery 15.00, tax 13.86, total 127.86 EGP

    // ---------- Order stats ----------
    val orders = listOf(
        Order("o1", listOf(CartLine(latte, Size.SMALL, 2), CartLine(croissant, Size.SMALL, 1)), OrderStatus.Delivered, cairoMillis("2026-12-13T10:00")),
        Order("o2", listOf(CartLine(latte, Size.SMALL, 1)), OrderStatus.Delivered, cairoMillis("2026-12-14T09:30")),
        Order("o3", listOf(CartLine(mocha, Size.SMALL, 3)), OrderStatus.Delivered, cairoMillis("2026-12-14T00:30")), // after midnight in Cairo
        Order("o4", listOf(CartLine(mocha, Size.SMALL, 1)), OrderStatus.Cancelled("Out of milk"), cairoMillis("2026-12-14T11:00")),
        Order("o5", listOf(CartLine(latte, Size.SMALL, 1)), OrderStatus.Cancelled("Changed mind"), cairoMillis("2026-12-14T11:10")),
        Order("o6", listOf(CartLine(croissant, Size.SMALL, 2)), OrderStatus.Preparing, cairoMillis("2026-12-14T11:20")),
    )

    // apply: configure a MUTABLE object (a StringBuilder) and get that same object back (Dart's cascade ..).
    // Our models are immutable, so apply is for builder-type objects like this, not for Cart or Order.
    val report = StringBuilder().apply {
        appendLine("Orders by group:  ${orders.countByGroup()}")          // both cancel reasons in one CANCELLED bucket
        appendLine("Revenue by day:   ${orders.revenueByDay().mapValues { it.value.egp() }}")
        appendLine("Top 2 products:   ${orders.topProducts(2).map { (product, qty) -> "${product.nameEn}×$qty" }}")
        val (active, finished) = orders.splitActive()
        append("Active / finished: ${active.map { it.id }} / ${finished.map { it.id }}")
    }
    println(report)

    // ==================== STEP 5: List vs Sequence on 200,000 orders ====================
    val bigOrders: List<Order> = List(200_000) { i ->
        Order(
            id = "big$i",
            lines = listOf(CartLine(latte, Size.LARGE, qty = i % 20 + 1)),
            status = if (i % 37 == 0) OrderStatus.Cancelled("reason $i") else OrderStatus.Delivered,
            createdAtMillis = 0,
        )
    }
    val minTotal = 50_000L

    fun eager(): List<Order> = bigOrders
        .filter { it.status is OrderStatus.Cancelled }   // builds a list of ~5,400 orders
        .filter { it.totalMinor > minTotal }            // builds another list
        .take(5)

    fun lazy(): List<Order> = bigOrders.asSequence()
        .filter { it.status is OrderStatus.Cancelled }
        .filter { it.totalMinor > minTotal }
        .take(5)                                        // stops after the 5th match
        .toList()

    // Run each a few times first: the JVM's JIT compiler speeds code up after warm-up,
    // so the first measurement is always unfair.
    repeat(5) { eager(); lazy() }
    var eagerResult: List<Order> = emptyList()
    var lazyResult: List<Order> = emptyList()
    val eagerMs = measureTimeMillis { repeat(20) { eagerResult = eager() } }
    val lazyMs = measureTimeMillis { repeat(20) { lazyResult = lazy() } }

    println("Same result: ${eagerResult == lazyResult} -> ${lazyResult.map { it.id }}")
    println("List:     $eagerMs ms for 20 runs")
    println("Sequence: $lazyMs ms for 20 runs")

    /*
     * Measured on the instructor's machine (your numbers will differ, but the ratio should look similar):
     *   List:     38 ms for 20 runs
     *   Sequence:  0 ms for 20 runs
     *
     * Conclusion: the List version runs BOTH filters over every order and allocates two intermediate lists,
     * even though we only want 5 results. The Sequence pushes one order at a time through the whole chain
     * and stops as soon as take(5) is satisfied: the 5 matches are found in the first few hundred orders,
     * so the other ~199,000 are never touched. Sequences win when the list is big AND an early-exit step
     * (take / first / any) comes before anything that needs every element (groupBy / sorted).
     * For small lists like a café menu, plain List operators are simpler and just as fast.
     */
}
