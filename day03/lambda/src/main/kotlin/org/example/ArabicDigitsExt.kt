package org.example

private const val ARABIC_ZERO = '٠'  // U+0660, Arabic-Indic digits ٠-٩
private const val PERSIAN_ZERO = '۰' // U+06F0, Persian digits ۰-۹ (some phone keyboards type these)

/** "Order 15" -> "Order ١٥". Everything that isn't a digit is left as it is. */
fun String.toArabicDigits(): String =
    map { if (it in '0'..'9') ARABIC_ZERO + (it - '0') else it }.joinToString("")

/** Converts Arabic-Indic (٠-٩) and Persian (۰-۹) digits to 0-9. */
fun String.toWesternDigits(): String = map {
    when (it) {
        in ARABIC_ZERO..'٩' -> '0' + (it - ARABIC_ZERO)
        in PERSIAN_ZERO..'۹' -> '0' + (it - PERSIAN_ZERO)
        else -> it
    }
}.joinToString("")
