package org.example
private fun Long.egp(): String = "${this / 100}.${(this % 100).toString().padStart(2, '0')} EGP"
val coupons = listOf(
    Coupon(code = "MIZAJ10", percentOff = 10),
    Coupon(code = "WELCOME20", percentOff = 20),
)
data class AppState(
    val menu: List<Product>,
    val cart: Cart = Cart(),
    val coupon: Coupon? = null,
    val order: Order? = null,
)

data class Step(val state: AppState, val output: String)

/** Pure function: no println, no var. */
fun handle(state: AppState, command: Command,nowMillis: Long = System.currentTimeMillis(),id : String = "o$nowMillis" ): Step = when (command) {
    Command.Quit -> Step(state, "Bye")
    is Command.Invalid -> Step(state, command.message)
    is Command.Add -> {
        val product = state.menu.getOrNull(command.number - 1)
        if (product == null) {
            Step(state, "There is no item number ${command.number}")
        } else {
            runCatching { state.cart.add(product, command.size, command.qty) }.fold(
                onSuccess = { newCart -> Step(state.copy(cart = newCart), "Added ${product.nameEn}") },
                onFailure = { error -> Step(state, error.message ?: "Could not add it") },
            )
        }
    }
    is Command.ApplyCoupon -> {
        val coupon = coupons.find { it.code.equals(command.code, ignoreCase = true) }
        if (coupon == null) Step(state, "Coupon ${command.code} is not valid")
        else Step(state.copy(coupon = coupon), "Coupon ${coupon.code} applied: ${coupon.percentOff}% off")
    }
    is Command.Cancel -> {
        val order = state.order
        when {
            order == null -> Step(state , "There is no order to cancel")
            !order.status.canCancel() -> Step(state , "This order either cancelled or delivered")
            else -> Step(state.copy(order = order.copy(status = OrderStatus.Cancelled(command.reason))) , "Cancelled : ${command.reason}")
        }
    }
    Command.Checkout -> {
        val result =  placeOrder(cart = state.cart ,coupon=state.coupon ,rules = rules , id = id ,nowMillis= nowMillis)
        when(result){
            Resource.Loading -> Step(state , "loading")
            is Resource.Success -> Step(state.copy(order = result.data, cart = Cart(), coupon = null),   "Order placed: ${result.data.totalMinor.egp()}")
            is Resource.Failure -> Step(state , "Failure : ${result.error}")
        }
    }
    Command.NextStatus -> {
        val order = state.order
        val next = order?.status?.next()
        when {
            order == null -> Step(state, "There is no order yet")
            next == null -> Step(state , "There are no next status of this step")
            else -> Step(state.copy(order = order.withStatus(next)) ,"The next status is $next" )    // withStatus(next), and show next, not order.status
        }
    }
    is Command.Remove -> {
        val productToRemove = state.menu.getOrNull(command.number - 1)
        if(productToRemove == null) {
            Step(state, "There is no item number ${command.number}")
        }else {
            val newCart = state.cart.remove(productId = productToRemove.id, size = command.size)
            Step(state.copy(cart = newCart), "removed ${productToRemove.nameEn}")
        }
    }
    Command.ShowCart -> {
        val cartSummary = state.cart.summarize(state.coupon ,rules)
        Step(state, "Cart Summary : $cartSummary \n total : ${cartSummary.total} \n lines :" +
                state.cart.lines
                    .mapIndexed { index , line -> "${line.qty} ${line.product.nameEn} ${line.totalMinor.egp()}" }
                    .joinToString("\n") )
    }
    Command.ShowMenu -> Step(
        state,
        state.menu
            .mapIndexed { index, product -> "${index + 1}. ${product.nameEn}  ${product.priceMinor.egp()}" }
            .joinToString("\n"),
    )
}
