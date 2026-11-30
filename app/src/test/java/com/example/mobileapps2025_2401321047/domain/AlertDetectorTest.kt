package com.example.mobileapps2025_2401321047.domain

import com.example.mobileapps2025_2401321047.domain.model.CategoryBudget
import com.example.mobileapps2025_2401321047.domain.model.Spending
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AlertDetectorTest {

    private val rent = CategoryBudget(1, "Наем", isEssential = true, monthlyLimitCents = null)
    private val food = CategoryBudget(2, "Храна", isEssential = true, monthlyLimitCents = 300_00)
    private val restaurants = CategoryBudget(3, "Ресторанти", isEssential = false, monthlyLimitCents = 100_00)
    private val shopping = CategoryBudget(4, "Пазаруване", isEssential = false, monthlyLimitCents = 90_00)
    private val hobby = CategoryBudget(5, "Хоби", isEssential = false, monthlyLimitCents = null)
    private val categories = listOf(rent, food, restaurants, shopping, hobby)

    private val month = YearMonth.of(2026, 11)
    private fun spend(category: CategoryBudget, cents: Long, day: Int = 10, month: YearMonth = this.month) =
        Spending(category.id, cents, month.atDay(day))

    @Test
    fun `leisure category over its limit is overspending`() {
        val alerts = AlertDetector.detect(
            categories,
            listOf(spend(restaurants, 60_00), spend(restaurants, 75_50)),
            month,
        )

        assertEquals(listOf(SpendingAlert.Overspending("Ресторанти", 135_50, 100_00)), alerts)
        assertEquals(35_50L, alerts.single().excessCents)
    }

    @Test
    fun `essential category with a limit over budget is a neutral reminder`() {
        val alerts = AlertDetector.detect(categories, listOf(spend(food, 320_00)), month)
        assertEquals(listOf(SpendingAlert.OverBudget("Храна", 320_00, 300_00)), alerts)
    }

    @Test
    fun `categories without a limit are never flagged`() {
        val alerts = AlertDetector.detect(categories, listOf(spend(rent, 5_000_00), spend(hobby, 1_000_00)), month)
        assertTrue(alerts.isEmpty())
    }

    @Test
    fun `spending exactly at the limit is not an alert`() {
        assertTrue(AlertDetector.detect(categories, listOf(spend(restaurants, 100_00)), month).isEmpty())
    }

    @Test
    fun `only the given month counts`() {
        val lastMonth = month.minusMonths(1)
        val alerts = AlertDetector.detect(categories, listOf(spend(restaurants, 500_00, month = lastMonth)), month)
        assertTrue(alerts.isEmpty())
    }

    @Test
    fun `alerts are sorted by the biggest excess first`() {
        val alerts = AlertDetector.detect(
            categories,
            listOf(spend(restaurants, 110_00), spend(shopping, 190_00), spend(food, 305_00)),
            month,
        )
        assertEquals(listOf("Пазаруване", "Ресторанти", "Храна"), alerts.map { it.categoryName })
    }
}
