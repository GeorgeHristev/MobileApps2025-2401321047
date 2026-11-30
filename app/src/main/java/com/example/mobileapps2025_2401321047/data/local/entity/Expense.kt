package com.example.mobileapps2025_2401321047.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * One expense.
 *
 * - [categoryId] is a foreign key to [Category] (NOT NULL). RESTRICT: a category that still
 *   has expenses cannot be deleted. Indexed, because we group/filter by category.
 * - [dateEpochDay] = days since 1970-01-01 (LocalDate.toEpochDay()). Indexed for month queries.
 * - [qrReceiptId] identifies a scanned fiscal receipt. UNIQUE, so the same receipt cannot be saved
 *   twice. SQLite allows many NULLs in a UNIQUE column, so manual expenses (null) are fine.
 */
@Entity(
    tableName = "expenses",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index("categoryId"),
        Index("dateEpochDay"),
        Index(value = ["qrReceiptId"], unique = true),
    ],
)
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amountCents: Long,
    val categoryId: Long,
    val dateEpochDay: Long,
    val note: String? = null,
    val qrReceiptId: String? = null,
    val photoPath: String? = null,
)
