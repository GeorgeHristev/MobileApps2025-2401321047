package com.example.mobileapps2025_2401321047.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class FiscalReceiptParserTest {

    @Test
    fun `parses a standard receipt QR`() {
        val receipt = FiscalReceiptParser.parse("DT123456*0001234*2026-11-30*14:35:12*23.40")

        assertEquals(
            ScannedReceipt(
                fiscalDeviceNumber = "DT123456",
                receiptNumber = "0001234",
                date = LocalDate.of(2026, 11, 30),
                time = LocalTime.of(14, 35, 12),
                amountCents = 23_40,
            ),
            receipt,
        )
        assertEquals("DT123456-0001234", receipt?.qrReceiptId)
    }

    @Test
    fun `is tolerant to spaces, comma, lower case and whole amounts`() {
        val expected = FiscalReceiptParser.parse("DT123456*0001234*2026-11-30*14:35:12*23.40")

        assertEquals(expected, FiscalReceiptParser.parse("  DT123456 * 0001234 * 2026-11-30 * 14:35:12 * 23,40 \n"))
        assertEquals(expected, FiscalReceiptParser.parse("dt123456*0001234*2026-11-30*14:35:12*23.4"))
        assertEquals(15_00L, FiscalReceiptParser.parse("DT123456*1*2026-11-30*09:00:00*15")?.amountCents)
    }

    @Test
    fun `rejects invalid input`() {
        listOf(
            null,
            "",
            "   ",
            "https://example.com",                                // a normal QR link
            "DT123456*0001234*2026-11-30*14:35:12",                // 4 parts
            "DT123456*0001234*2026-11-30*14:35:12*23.40*extra",    // 6 parts
            "*0001234*2026-11-30*14:35:12*23.40",                  // no device number
            "DT-12*0001234*2026-11-30*14:35:12*23.40",             // invalid device number
            "DT123456*12A*2026-11-30*14:35:12*23.40",              // receipt number not digits
            "DT123456*0001234*2026-02-30*14:35:12*23.40",          // 30 February
            "DT123456*0001234*30.11.2026*14:35:12*23.40",          // wrong date format
            "DT123456*0001234*2026-11-30*25:00:00*23.40",          // hour 25
            "DT123456*0001234*2026-11-30*14:35*23.40",             // no seconds
            "DT123456*0001234*2026-11-30*14:35:12*0",              // zero amount
            "DT123456*0001234*2026-11-30*14:35:12*-5.00",          // negative amount
            "DT123456*0001234*2026-11-30*14:35:12*12.345",         // 3 decimals
            "DT123456*0001234*2026-11-30*14:35:12*abc",            // not a number
        ).forEach { text ->
            assertNull("\"$text\" should be rejected", FiscalReceiptParser.parse(text))
        }
    }
}
