package com.example.mobileapps2025_2401321047.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A savings goal. [targetAmountCents] is in the goal's own [currency]
 * (ISO 4217 code, e.g. "EUR", "USD"); conversion to EUR uses [ExchangeRate].
 */
@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val targetAmountCents: Long,
    val currency: String,
)
