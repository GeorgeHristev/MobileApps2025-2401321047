package com.example.mobileapps2025_2401321047.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {

    @Test
    fun `parses whole euros and decimals with comma or dot`() {
        assertEquals(1200L, Money.parseToCents("12"))
        assertEquals(1250L, Money.parseToCents("12,5"))
        assertEquals(1250L, Money.parseToCents("12.50"))
        assertEquals(1205L, Money.parseToCents("12,05"))
        assertEquals(0L, Money.parseToCents("0"))
    }

    @Test
    fun `ignores spaces used as thousands separators`() {
        assertEquals(123456L, Money.parseToCents(" 1 234,56 "))
        assertEquals(123456L, Money.parseToCents("1 234,56"))
    }

    @Test
    fun `rejects invalid input`() {
        listOf("", "   ", "abc", "-5", "12,345", "1,2,3", "12,", ",50", "12345678").forEach { text ->
            assertNull("\"$text\" should be invalid", Money.parseToCents(text))
        }
    }

    @Test
    fun `formats cents for display with grouping`() {
        assertEquals("0,05", Money.format(5))
        assertEquals("12,50", Money.format(1250))
        assertEquals("1 234,56", Money.format(123456))
        assertEquals("-3,00", Money.format(-300))
    }

    @Test
    fun `input text round-trips back to the same cents`() {
        listOf(0L, 5L, 1250L, 123456L, 999_999_999L).forEach { cents ->
            assertEquals(cents, Money.parseToCents(Money.toInputText(cents)))
        }
    }
}
