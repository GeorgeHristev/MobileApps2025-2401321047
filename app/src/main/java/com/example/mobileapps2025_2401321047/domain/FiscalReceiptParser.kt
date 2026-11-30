package com.example.mobileapps2025_2401321047.domain

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

/** Data read from the QR code of a Bulgarian fiscal receipt. */
data class ScannedReceipt(
    /** Fiscal device (ФУ) number, e.g. "DT123456". */
    val fiscalDeviceNumber: String,
    /** Receipt number printed by that device, e.g. "0001234". */
    val receiptNumber: String,
    val date: LocalDate,
    val time: LocalTime,
    val amountCents: Long,
) {
    /**
     * Identifies the receipt: a receipt number is unique only within one fiscal device,
     * so both are combined. Stored in Expense.qrReceiptId (UNIQUE) to prevent saving it twice.
     */
    val qrReceiptId: String get() = "$fiscalDeviceNumber-$receiptNumber"
}

/**
 * Parses the QR text of a Bulgarian fiscal receipt:
 * "ФУ номер*номер на бон*YYYY-MM-DD*HH:MM:SS*сума", e.g. "DT123456*0001234*2026-11-30*14:35:12*23.40".
 *
 * Tolerant: spaces around parts are ignored, letters are made upper case, the amount may use
 * a comma or a dot. Returns null for anything that is not a valid receipt (wrong number of
 * parts, impossible date/time, amount ≤ 0, ...) – never throws.
 */
object FiscalReceiptParser {

    private const val PART_COUNT = 5
    private val DEVICE_NUMBER = Regex("^[A-Z0-9]{2,20}$")
    private val RECEIPT_NUMBER = Regex("^\\d{1,20}$")
    // STRICT: by default java.time silently "fixes" 2026-02-30 to 2026-02-28; we want it rejected.
    // (STRICT needs "uuuu" for the year, not "yyyy".)
    private val DATE_FORMAT: DateTimeFormatter =
        DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT)
    private val TIME_FORMAT: DateTimeFormatter =
        DateTimeFormatter.ofPattern("HH:mm:ss").withResolverStyle(ResolverStyle.STRICT)

    fun parse(text: String?): ScannedReceipt? {
        if (text.isNullOrBlank()) return null
        val parts = text.trim().split('*').map { it.trim() }
        if (parts.size != PART_COUNT) return null

        val device = parts[0].uppercase()
        val receiptNumber = parts[1]
        if (!DEVICE_NUMBER.matches(device) || !RECEIPT_NUMBER.matches(receiptNumber)) return null

        val date = parseOrNull { LocalDate.parse(parts[2], DATE_FORMAT) } ?: return null
        val time = parseOrNull { LocalTime.parse(parts[3], TIME_FORMAT) } ?: return null
        val amount = Money.parseToCents(parts[4])?.takeIf { it > 0 } ?: return null

        return ScannedReceipt(device, receiptNumber, date, time, amount)
    }

    /** java.time throws on invalid dates such as 2026-02-30; we turn that into null. */
    private inline fun <T> parseOrNull(block: () -> T): T? =
        try {
            block()
        } catch (e: DateTimeParseException) {
            null
        }
}
