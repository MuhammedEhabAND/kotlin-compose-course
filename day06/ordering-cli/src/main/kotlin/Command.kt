package org.example

import org.example.Command.Cancel
import java.util.Locale
import java.util.Locale.getDefault

sealed interface Command {
    data object ShowMenu : Command
    data class Add(val number: Int, val size: Size, val qty: Int) : Command
    data class Remove(val number: Int, val size: Size) : Command
    data object ShowCart : Command
    data class ApplyCoupon(val code: String) : Command
    data object Checkout : Command
    data object NextStatus : Command
    data class Cancel(val reason: String) : Command
    data object Quit : Command
    data class Invalid(val message: String) : Command
}

/** "add 1 medium 2" -> Add(1, MEDIUM, 2). Bad input -> Invalid("Usage: ..."), never an exception. */
fun parseCommand(input: String): Command {
    val parts = input.trim().lowercase(getDefault()).split(" ")

    return when(parts.first()){
        "menu" -> Command.ShowMenu
        "cart" -> Command.ShowCart
        "checkout" -> Command.Checkout
        "next" -> Command.NextStatus
        "quit" -> Command.Quit
        "add" -> {
            val number = parts.getOrNull(1)?.toInt()
            val qty = parts.getOrNull(3)?.toInt() ?: 1
            val size = Size.entries.find { it.name.equals(parts.getOrNull(2), ignoreCase = true) }
            if(number != null && size != null ) Command.Add(number = number, size = size, qty = qty)
            else Command.Invalid("number , size and quantity cannot be null ")
        }
        "remove" -> {
            val number = parts.getOrNull(1)?.toInt()

            val size = Size.entries.find { it.name.equals(parts.getOrNull(2), ignoreCase = true) }
            if(number != null &&  size != null ) Command.Remove(number, size)
            else Command.Invalid("number and size cannot be null ")
        }
        "coupon" -> {
            val code = parts.getOrNull(1)
            if (code == null) Command.Invalid("Usage: coupon <code>")
            else Command.ApplyCoupon(code)
        }
        "cancel" -> {
            val reason =  parts.drop(1).joinToString(" ")
            if(reason.isNotEmpty()) Cancel(reason)
            else Command.Invalid("reason is required input to cancel")
        }
        else -> Command.Invalid("Unknown command : $input")
    }
}