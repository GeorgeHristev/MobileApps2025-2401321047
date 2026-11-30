package com.example.mobileapps2025_2401321047.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Cached exchange rate (base EUR): 1 EUR = [ratePerEur] units of [currency].
 *
 * A rate is a ratio, not an amount of money, so Double is OK here; the converted
 * amount is rounded back to Long cents. [fetchedAt] = epoch millis of the download.
 */
@Entity(tableName = "exchange_rates")
data class ExchangeRate(
    @PrimaryKey val currency: String,
    val ratePerEur: Double,
    val fetchedAt: Long,
)
