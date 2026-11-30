package com.example.mobileapps2025_2401321047.domain

import com.example.mobileapps2025_2401321047.domain.model.CategoryBudget
import com.example.mobileapps2025_2401321047.domain.model.CategoryTotal
import com.example.mobileapps2025_2401321047.domain.model.Spending
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class SpendingStatsTest {

    private val categories = listOf(
        CategoryBudget(1, "Наем", true, null),
        CategoryBudget(2, "Храна", true, 300_00),
    )

    @Test
    fun `totals by category for one month, largest first`() {
        val spending = listOf(
            Spending(2, 50_00, LocalDate.of(2026, 11, 3)),
            Spending(1, 500_00, LocalDate.of(2026, 11, 1)),
            Spending(2, 30_00, LocalDate.of(2026, 11, 20)),
            Spending(2, 999_00, LocalDate.of(2026, 10, 20)), // other month
        )
        assertEquals(
            listOf(CategoryTotal(1, "Наем", 500_00), CategoryTotal(2, "Храна", 80_00)),
            SpendingStats.totalsByCategory(categories, spending, YearMonth.of(2026, 11)),
        )
    }

    @Test
    fun `comparison uses the same days of the previous month`() {
        val spending = listOf(
            Spending(1, 100_00, LocalDate.of(2026, 11, 5)),
            Spending(1, 50_00, LocalDate.of(2026, 10, 5)),
            Spending(1, 70_00, LocalDate.of(2026, 10, 15)),  // after "day 10" → not counted
        )
        val comparison = SpendingStats.compareWithPreviousMonth(spending, today = LocalDate.of(2026, 11, 10))

        assertEquals(100_00L, comparison.currentCents)
        assertEquals(50_00L, comparison.previousCents)
        assertEquals(100, comparison.changePercent)
    }

    @Test
    fun `comparison on the 31st is capped to the end of a shorter previous month`() {
        val spending = listOf(Spending(1, 40_00, LocalDate.of(2026, 2, 28)))
        val comparison = SpendingStats.compareWithPreviousMonth(spending, today = LocalDate.of(2026, 3, 31))
        assertEquals(40_00L, comparison.previousCents)
    }

    @Test
    fun `no change percent without spending last month`() {
        assertNull(MonthComparison(currentCents = 100_00, previousCents = 0).changePercent)
        assertEquals(-25, MonthComparison(currentCents = 75_00, previousCents = 100_00).changePercent)
    }
}
