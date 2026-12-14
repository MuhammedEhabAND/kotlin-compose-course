package org.example

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ValidationExtTest {

    @Test
    fun `accepts egyptian mobile numbers in common formats`() {
        listOf(
            "01012345678",
            "01112345678",
            "01212345678",
            "01512345678",
            "+201012345678",
            "201012345678",
            "010-1234-5678",
            "010 1234 5678",
            "٠١٠١٢٣٤٥٦٧٨", // Arabic keyboard
        ).forEach { assertTrue(it.isValidEgyptPhone(), "expected valid: $it") }
    }

    @Test
    fun `rejects invalid phone numbers`() {
        listOf(
            "01312345678",  // no 013 operator
            "0101234567",   // too short
            "010123456789", // too long
            "0101234567a",
            "",
        ).forEach { assertFalse(it.isValidEgyptPhone(), "expected invalid: $it") }
    }

    @Test
    fun `validates emails`() {
        assertTrue("muhammed@mizaj.com".isValidEmail())
        assertTrue("  muhammed@mizaj.com ".isValidEmail())
        assertFalse("muhammed@".isValidEmail())
        assertFalse("muhammed.mizaj.com".isValidEmail())
    }

    @Test
    fun `required fails on blank input`() {
        assertEquals("Required", required()("   "))
        assertNull(required()("latte"))
    }

    @Test
    fun `minLength ignores surrounding spaces`() {
        assertEquals("Min 3 chars", minLength(3)("  a "))
        assertNull(minLength(3)("abc"))
    }

    @Test
    fun `validate returns the first error in order`() {
        assertEquals("Required", "".validate(required(), minLength(3)))
        assertEquals("Min 3 chars", "ab".validate(required(), minLength(3)))
    }

    @Test
    fun `validate returns null when every validator passes`() {
        assertNull("latte".validate(required(), minLength(3)))
    }

    @Test
    fun `custom messages are used`() {
        assertEquals("الاسم مطلوب", "".validate(required("الاسم مطلوب")))
    }
}
