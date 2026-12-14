package org.example

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
fun main() {
    val price : Long = 2550
    println(price.formatPrice(currency = Currency.EGP , arabic = true))
    println(price.formatPrice())



}