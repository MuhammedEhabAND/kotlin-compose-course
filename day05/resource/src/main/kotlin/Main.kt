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
    val c = Cart()
    c.add(latte, Size.SMALL)
    println(c.lines.size)                                        // guess:0

    val c2 = c.add(latte, Size.SMALL).add(latte, Size.LARGE)
    println(c2.lines.size)                                       // guess:2
    println(c.lines.size)                                        // guess:0

    println(c2.let { it.itemCount })                             // guess:2
    println(c2.also { it.itemCount } == c2)                      // guess:false

}
