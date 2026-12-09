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

    // ---------- OrderStatus (all 6) ----------
    val states = listOf(
        OrderStatus.Pending,
        OrderStatus.Accepted(10),
        OrderStatus.Preparing,
        OrderStatus.OutForDelivery("Ahmed"),
        OrderStatus.Delivered,
        OrderStatus.Cancelled("Out of milk"),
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

    // ---------- Full order timeline (EN + AR) ----------
    val timeline = listOf(
        OrderStatus.Accepted(10),
        OrderStatus.Preparing,
        OrderStatus.OutForDelivery("Ahmed"),
        OrderStatus.Delivered,
    )
    var current = Order("o2", cart.lines, OrderStatus.Pending, createdAtMillis = 0)
    println("${current.status.label(isArabic = false)} | ${current.status.label(isArabic = true)}")
    for (next in timeline) {
        current = current.withStatus(next)
        println("${current.status.label(isArabic = false)} | ${current.status.label(isArabic = true)}")
    }

    // ---------- fromMap + availableSizes ----------
    val row = mapOf(
        "id" to "p9", "name_en" to "Tea", "name_ar" to "شاي",
        "price_minor" to 3000, "category_id" to "hot",
    )
    println(Product.fromMap(row))          // Product(id=p9, ..., priceMinor=3000, ...)
    println(latte.availableSizes)          // [SMALL, MEDIUM, LARGE]

}