package org.example

import kotlin.test.Test
import kotlin.test.assertEquals

class PriceExtTest {

    @Test
    fun `formats minor units with two decimals`() {
        assertEquals("25.50 EGP", 2550L.formatPrice())
    }

    @Test
    fun `amount under 10 pounds keeps the right pounds and piastres`() {
        assertEquals("9.50 EGP", 950L.formatPrice())
    }

    @Test
    fun `single-digit piastres are padded`() {
        assertEquals("0.05 EGP", 5L.formatPrice())
    }

    @Test
    fun `zero is formatted`() {
        assertEquals("0.00 EGP", 0L.formatPrice())
    }

    @Test
    fun `large amount never uses scientific notation`() {
        assertEquals("10000000.00 EGP", 1_000_000_000L.formatPrice())
    }

    @Test
    fun `negative amount keeps one leading minus`() {
        assertEquals("-25.50 EGP", (-2550L).formatPrice())
    }

    @Test
    fun `uses the currency symbol`() {
        assertEquals("25.50 SAR", 2550L.formatPrice(currency = Currency.SAR))
    }

    @Test
    fun `arabic mode uses arabic digits, decimal separator and symbol`() {
        assertEquals("٢٥٫٥٠ ج.م", 2550L.formatPrice(arabic = true))
        assertEquals("٢٥٫٥٠ ر.س", 2550L.formatPrice(currency = Currency.SAR, arabic = true))
    }
}
