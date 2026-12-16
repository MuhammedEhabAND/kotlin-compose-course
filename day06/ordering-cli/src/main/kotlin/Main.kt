package org.example

private val products = listOf(
    Product("p1", "Latte", "لاتيه", 4_500, "hot"),
    Product("p2", "Iced Mocha", "موكا مثلجة", 5_000, "cold"),
    Product("p3", "Croissant", "كرواسون", 2_000, "bakery"),
)

private val help = """
    menu                        show the products
    add <number> <size> [qty]   add 1 medium 2
    remove <number> <size>      remove 1 medium
    cart                        show the cart
    coupon <code>               coupon MIZAJ10
    checkout                    place the order
    next                        move the order to its next status
    cancel <reason>             cancel changed my mind
    quit                        close the app
    Sizes: small, medium, large
""".trimIndent()

fun main() {
    val repository: ProductRepository = CachingProductRepository(FakeProductRepository(products))
    var state = AppState(menu = repository.getAll().getOrNull() ?: emptyList())

    println("===== Mizaj Coffee =====")
    println(handle(state, Command.ShowMenu).output)
    println()
    println(help)

    while (true) {
        print("\n> ")
        val command = parseCommand(readlnOrNull() ?: break)
        val step = handle(state, command)
        state = step.state
        println(step.output)
        if (command == Command.Quit) break
    }


}
