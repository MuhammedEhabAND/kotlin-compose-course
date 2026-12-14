package org.example

import kotlin.math.abs

enum class Currency(val symbolEn: String, val symbolAr: String) {
    EGP("EGP", "ج.م"), SAR("SAR", "ر.س")
}

private const val ARABIC_DECIMAL_SEPARATOR = '٫' // U+066B

/**
 * Formats an amount in minor units (piastres/halalas).
 * 2550 -> "25.50 EGP" (en) or "٢٥٫٥٠ ج.م" (ar). Negative amounts (refunds) keep a leading "-".
 */
fun Long.formatPrice(currency: Currency = Currency.EGP, arabic: Boolean = false): String {
    val sign = if (this < 0) "-" else ""
    val pounds = abs(this) / 100
    val piastres = (abs(this) % 100).toString().padStart(2, '0')

    return if (arabic) {
        "$sign${pounds.toString().toArabicDigits()}$ARABIC_DECIMAL_SEPARATOR${piastres.toArabicDigits()} ${currency.symbolAr}"
    } else {
        "$sign$pounds.$piastres ${currency.symbolEn}"
    }
}
