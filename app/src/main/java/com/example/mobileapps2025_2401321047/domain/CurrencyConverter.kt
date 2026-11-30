package com.example.mobileapps2025_2401321047.domain

import kotlin.math.roundToLong

object CurrencyConverter {

    const val EUR = "EUR"

    /**
     * Converts an amount in [currency] to euro cents. Rates are "1 EUR = ratePerEur units",
     * so EUR = amount / rate. Returns null when the currency is not EUR and no rate is known.
     */
    fun toEurCents(amountCents: Long, currency: String, ratePerEur: Double?): Long? = when {
        currency.equals(EUR, ignoreCase = true) -> amountCents
        ratePerEur == null || ratePerEur <= 0.0 -> null
        else -> (amountCents / ratePerEur).roundToLong()
    }
}
