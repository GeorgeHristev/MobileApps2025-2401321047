package com.example.mobileapps2025_2401321047.data.local.seed

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

/** Checks that the demo data really shows what the demo needs (pure JVM test, no Android). */
class SeedDataTest {

    private val today = LocalDate.of(2026, 11, 29)
    private val seed = SeedData(today)

    private fun spentIn(month: YearMonth, categoryId: Long): Long =
        seed.expenses
            .filter { it.categoryId == categoryId && YearMonth.from(LocalDate.ofEpochDay(it.dateEpochDay)) == month }
            .sumOf { it.amountCents }

    @Test
    fun `restaurants exceed their limit only in the current month`() {
        val limit = seed.categories.first { it.id == SeedData.RESTAURANTS }.monthlyLimitCents!!
        val current = YearMonth.from(today)

        assertTrue(spentIn(current, SeedData.RESTAURANTS) > limit)
        for (monthsAgo in 1L..3L) {
            assertTrue(spentIn(current.minusMonths(monthsAgo), SeedData.RESTAURANTS) <= limit)
        }
    }

    @Test
    fun `no other category is over its limit in the current month`() {
        val current = YearMonth.from(today)
        seed.categories
            .filter { it.id != SeedData.RESTAURANTS && it.monthlyLimitCents != null }
            .forEach { category ->
                assertTrue(category.name, spentIn(current, category.id) <= category.monthlyLimitCents!!)
            }
    }

    @Test
    fun `expenses cover exactly the last 4 months and none is in the future`() {
        val months = seed.expenses.map { YearMonth.from(LocalDate.ofEpochDay(it.dateEpochDay)) }.toSet()
        val current = YearMonth.from(today)

        assertEquals((0L..3L).map { current.minusMonths(it) }.toSet(), months)
        assertTrue(seed.expenses.all { it.dateEpochDay <= today.toEpochDay() })
    }

    @Test
    fun `early in the month current expenses are capped at today`() {
        val firstDay = LocalDate.of(2026, 12, 1)
        val early = SeedData(firstDay)

        assertTrue(early.expenses.all { it.dateEpochDay <= firstDay.toEpochDay() })
    }

    @Test
    fun `every expense points to an existing category`() {
        val categoryIds = seed.categories.map { it.id }.toSet()
        assertTrue(seed.expenses.all { it.categoryId in categoryIds })
    }
}
