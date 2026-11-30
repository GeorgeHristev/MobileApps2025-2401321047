package com.example.mobileapps2025_2401321047.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.mobileapps2025_2401321047.domain.model.BucketType

/**
 * Allocation order of savings. One row per [BucketType] (the type is the primary key).
 * [priority] 1 = filled first.
 */
@Entity(tableName = "savings_buckets")
data class SavingsBucket(
    @PrimaryKey val type: BucketType,
    val priority: Int,
)
