package org.example

enum class Currency(val symbolEn: String, val symbolAr: String) {
    EGP("EGP", "ج.م"), SAR("SAR", "ر.س")
}
/** 2550 minor units -> "25.50 EGP" (en) or "٢٥٫٥٠ ج.م" (ar) */
fun Long.formatPrice(currency: Currency = Currency.EGP, arabic: Boolean = false): String {
    val number : Double = if(this.toDouble() >= 1000) this.toDouble()/100 else this.toDouble() % 100
    val symbolLang : String = if(arabic) currency.symbolAr else currency.symbolEn
    val numberLanguage : String = if(arabic) "$number".toArabicDigits() else "$number".toWesternDigits()
    return "$numberLanguage $symbolLang"
}
