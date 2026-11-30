package com.example.mobileapps2025_2401321047.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CurrencyConverterTest {

    @Test
    fun `EUR needs no rate`() {
        assertEquals(1_800_00L, CurrencyConverter.toEurCents(1_800_00, "EUR", null))
        assertEquals(1_800_00L, CurrencyConverter.toEurCents(1_800_00, "eur", null))
    }

    @Test
    fun `other currencies are divided by the rate and rounded to cents`() {
        // 1 EUR = 1.0850 USD → 1800 USD = 1658.99 EUR (1658.986...)
        assertEquals(1_658_99L, CurrencyConverter.toEurCents(1_800_00, "USD", 1.085))
    }

    @Test
    fun `missing or invalid rate gives null`() {
        assertNull(CurrencyConverter.toEurCents(1_800_00, "USD", null))
        assertNull(CurrencyConverter.toEurCents(1_800_00, "USD", 0.0))
    }
}
