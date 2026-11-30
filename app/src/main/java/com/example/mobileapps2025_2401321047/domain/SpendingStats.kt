package com.example.mobileapps2025_2401321047.domain

import com.example.mobileapps2025_2401321047.domain.model.CategoryBudget
import com.example.mobileapps2025_2401321047.domain.model.CategoryTotal
import com.example.mobileapps2025_2401321047.domain.model.Spending
import java.time.LocalDate
import java.time.YearMonth

/**
 * This month so far vs. the SAME days of last month (1st – today's day).
 * Comparing a half month with a full month would always look like "less spending".
 */
data class MonthComparison(
    val currentCents: Long,
    val previousCents: Long,
) {
    /** +12 = 12% more than last month; null when last month had no spending (no base to compare). */
    val changePercent: Int?
        get() = if (previousCents == 0L) null else ((currentCents - previousCents) * 100 / previousCents).toInt()
}

object SpendingStats {

    /** Spending per category in [month], largest first; categories with nothing spent are left out. */
    fun totalsByCategory(
        categories: List<CategoryBudget>,
        spending: List<Spending>,
        month: YearMonth,
    ): List<CategoryTotal> {
        val names = categories.associate { it.id to it.name }
        return spending
            .filter { YearMonth.from(it.date) == month }
            .groupBy { it.categoryId }
            .map { (categoryId, items) ->
                CategoryTotal(categoryId, names[categoryId].orEmpty(), items.sumOf { it.amountCents })
            }
            .filter { it.amountCents > 0 }
            .sortedByDescending { it.amountCents }
    }

    fun compareWithPreviousMonth(spending: List<Spending>, today: LocalDate): MonthComparison {
        val currentStart = today.withDayOfMonth(1)
        val previousMonth = YearMonth.from(today).minusMonths(1)
        val previousStart = previousMonth.atDay(1)
        // Same day in the previous month; capped (e.g. 31 March → 28/29 February).
        val previousEnd = previousMonth.atDay(minOf(today.dayOfMonth, previousMonth.lengthOfMonth()))

        fun sumBetween(from: LocalDate, to: LocalDate) =
            spending.filter { !it.date.isBefore(from) && !it.date.isAfter(to) }.sumOf { it.amountCents }

        return MonthComparison(
            currentCents = sumBetween(currentStart, today),
            previousCents = sumBetween(previousStart, previousEnd),
        )
    }
}
