package org.example
fun main() {
    // ---------- Products ----------
    val latte = Product(id = "p1", nameEn = "Latte", nameAr = "لاتيه", priceMinor = 6_500, categoryId = "hot")
    val mocha = Product(id = "p2", nameEn = "Mocha", nameAr = "موكا", priceMinor = 7_000, categoryId = "hot")
    println(latte)                                   // Product(id=p1, nameEn=Latte, ...)

    // ---------- copy + equality ----------
    val soldOut = latte.copy(isAvailable = false)
    println(soldOut)                                 // same as latte but isAvailable=false
    println(soldOut == latte)                        // false
    println(soldOut.copy(isAvailable = true) == latte) // true

    // ---------- Category ----------
    println(Category.All)                            // Category(id=all, nameEn=All, nameAr=الكل)

    // ---------- Size enum ----------
    println(Size.entries)                            // [SMALL, MEDIUM, LARGE]
    println(Size.LARGE.extraMinor)                   // 2000

    // ---------- CartLine ----------
    val line = CartLine(latte, Size.LARGE, 2)
    println(line.totalMinor)                         // 17000  ((6500 + 2000) × 2)

    // ---------- Cart ----------
    val cart = Cart()
    cart.add(CartLine(latte, Size.LARGE, 2))
    cart.add(CartLine(latte, Size.LARGE, 1))         // same product + size, should merge
    cart.add(CartLine(mocha, Size.SMALL, 1))
    println(cart.lines.size)                         // 2  (not 3)
    println(cart.lines)                              // the latte line should have qty=3
    println(cart.totalMinor)                         // 32500  (8500×3 + 7000×1)

    cart.remove("p2", Size.SMALL)
    println(cart.lines.size)                         // 1

    // ---------- OrderStatus ----------
    val states = listOf(
        OrderStatus.Pending,
        OrderStatus.Accepted(10),
        OrderStatus.Preparing,
        // add the rest of your states here
    )
    for (s in states) {
        println("${s.label(isArabic = false)} | ${s.label(isArabic = true)} | canCancel = ${s.canCancel()}")
    }

    // ---------- Order ----------
    val order = Order("o1", cart.lines, OrderStatus.Pending, createdAtMillis = 0)
    println(order.totalMinor)                        // same as cart.totalMinor

    val accepted = order.withStatus(OrderStatus.Accepted(10))
    println(accepted.status)                         // Accepted(etaMinutes=10)
    println(order.status)                            // Pending (original didn't change)

    val delivered = accepted.withStatus(OrderStatus.Delivered)
    println(delivered.status)                        // Delivered

    // ---------- these should CRASH: test them one at a time, then comment them out ----------
    // CartLine(latte, Size.SMALL, 0)                // IllegalArgumentException: qty...
    // delivered.withStatus(OrderStatus.Preparing)   // IllegalStateException: Order o1 is closed
}