package com.example.mobileapps2025_2401321047.domain

/**
 * Converting between what the user types ("12,50") and what we store (1250 cents).
 * Pure Kotlin – no Double anywhere, so there are no rounding errors (0.1 + 0.2 problem).
 */
object Money {

    /** Up to 7 whole digits (max 9 999 999,99) and up to 2 decimals. */
    private val AMOUNT_PATTERN = Regex("""^(\d{1,7})(?:\.(\d{1,2}))?$""")

    /**
     * "12" → 1200, "12,5" → 1250, "1 234.56" → 123456.
     * Accepts comma or dot as decimal separator and ignores spaces.
     * Returns null for empty or invalid text (letters, negative, 3+ decimals, too large).
     */
    fun parseToCents(text: String): Long? {
        val normalized = text.trim()
            .replace(" ", "")
            .replace(" ", "") // non-breaking space
            .replace(',', '.')
        val match = AMOUNT_PATTERN.matchEntire(normalized) ?: return null
        val whole = match.groupValues[1].toLong()
        // "" → "00", "5" → "50" (12,5 means 12 euro 50 cents), "05" → "05"
        val fraction = match.groupValues[2].padEnd(2, '0').toLong()
        return whole * 100 + fraction
    }

    /** 123456 → "1 234,56" (Bulgarian style: space between thousands, comma before cents). */
    fun format(cents: Long): String {
        val sign = if (cents < 0) "-" else ""
        val abs = kotlin.math.abs(cents)
        val whole = (abs / 100).toString()
            .reversed().chunked(3).joinToString(" ").reversed()
        val fraction = (abs % 100).toString().padStart(2, '0')
        return "$sign$whole,$fraction"
    }

    /** 123456 → "1234,56" – the value put back into a text field for editing (no grouping). */
    fun toInputText(cents: Long): String =
        "${cents / 100},${(cents % 100).toString().padStart(2, '0')}"
}
