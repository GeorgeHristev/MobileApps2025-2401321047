package com.example.mobileapps2025_2401321047.domain

import com.example.mobileapps2025_2401321047.domain.model.CategoryBudget
import com.example.mobileapps2025_2401321047.domain.model.Spending
import java.time.YearMonth

/** A warning about spending in one category this month. */
sealed interface SpendingAlert {
    val categoryName: String
    val spentCents: Long
    val limitCents: Long
    val excessCents: Long get() = spentCents - limitCents

    /** Leisure category over its share of the leisure budget → suggest moving money to savings. */
    data class Overspending(
        override val categoryName: String,
        override val spentCents: Long,
        override val limitCents: Long,
    ) : SpendingAlert

    /** Essential category with a limit (e.g. food) over budget → neutral reminder. */
    data class OverBudget(
        override val categoryName: String,
        override val spentCents: Long,
        override val limitCents: Long,
    ) : SpendingAlert
}

/**
 * Rules (docs/design.md):
 * - leisure category with a limit, spent > limit → [SpendingAlert.Overspending]
 * - essential category with a limit, spent > limit → [SpendingAlert.OverBudget]
 * - category without a limit (e.g. rent, utilities) → never an alert
 * Spending exactly equal to the limit is still OK.
 */
object AlertDetector {

    fun detect(
        categories: List<CategoryBudget>,
        spending: List<Spending>,
        month: YearMonth,
    ): List<SpendingAlert> {
        val spentByCategory = spending
            .filter { YearMonth.from(it.date) == month }
            .groupBy { it.categoryId }
            .mapValues { (_, items) -> items.sumOf { it.amountCents } }

        return categories
            .mapNotNull { category ->
                val limit = category.monthlyLimitCents ?: return@mapNotNull null
                val spent = spentByCategory[category.id] ?: 0
                when {
                    spent <= limit -> null
                    category.isEssential -> SpendingAlert.OverBudget(category.name, spent, limit)
                    else -> SpendingAlert.Overspending(category.name, spent, limit)
                }
            }
            .sortedByDescending { it.excessCents } // biggest problem first
    }
}
