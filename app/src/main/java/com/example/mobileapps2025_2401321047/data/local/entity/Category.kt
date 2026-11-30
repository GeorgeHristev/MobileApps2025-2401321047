package com.example.mobileapps2025_2401321047.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Expense category, e.g. "Наем" or "Ресторанти".
 *
 * @property isEssential true = essential (основна), false = leisure (за забавления). Editable by the user.
 * @property monthlyLimitCents optional monthly budget; null = no limit (e.g. rent is never flagged).
 */
@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val isEssential: Boolean,
    val monthlyLimitCents: Long? = null,
)
