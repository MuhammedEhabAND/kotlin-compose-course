package org.example

import kotlin.test.Test
import kotlin.test.assertEquals

class ArabicDigitsExtTest {

    @Test
    fun `converts all western digits to arabic`() {
        assertEquals("٠١٢٣٤٥٦٧٨٩", "0123456789".toArabicDigits())
    }

    @Test
    fun `round trip gives back the original`() {
        assertEquals("0123456789", "0123456789".toArabicDigits().toWesternDigits())
    }

    @Test
    fun `leaves text that is not a digit untouched`() {
        assertEquals("Order ١٥", "Order 15".toArabicDigits())
        assertEquals("طلب 15", "طلب ١٥".toWesternDigits())
    }

    @Test
    fun `converts persian digits to western`() {
        assertEquals("0123456789", "۰۱۲۳۴۵۶۷۸۹".toWesternDigits())
    }

    @Test
    fun `empty string stays empty`() {
        assertEquals("", "".toArabicDigits())
        assertEquals("", "".toWesternDigits())
    }
}
