package com.example.mobileapps2025_2401321047.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.mobileapps2025_2401321047.domain.model.SavingMode

/**
 * The user's financial profile. The table always has exactly ONE row with id = 1
 * (single user app), so it is saved with "upsert" instead of insert.
 */
@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = SINGLE_ROW_ID,
    val age: Int,
    val monthlyIncomeCents: Long,
    val currentSavingsCents: Long,
    val savingMode: SavingMode,
    /** Emergency fund size in months of essential expenses: 3 or 6. */
    val emergencyMonths: Int,
) {
    companion object {
        const val SINGLE_ROW_ID = 1
        val ALLOWED_EMERGENCY_MONTHS = setOf(3, 6)
    }
}
