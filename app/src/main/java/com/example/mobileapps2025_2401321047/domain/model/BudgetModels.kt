package com.example.mobileapps2025_2401321047.domain.model

import java.time.LocalDate

/**
 * The domain's own simple models. The calculations use these instead of the Room entities,
 * so domain/ does not depend on the database at all (only plain Kotlin + java.time).
 * The ViewModel converts entities → these models.
 */
data class CategoryBudget(
    val id: Long,
    val name: String,
    val isEssential: Boolean,
    val monthlyLimitCents: Long?,
)

data class Spending(
    val categoryId: Long,
    val amountCents: Long,
    val date: LocalDate,
)

/** Total spent in one category in one month. */
data class CategoryTotal(
    val categoryId: Long,
    val name: String,
    val amountCents: Long,
)
