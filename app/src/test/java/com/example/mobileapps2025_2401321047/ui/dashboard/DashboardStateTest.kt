package com.example.mobileapps2025_2401321047.ui.dashboard

import com.example.mobileapps2025_2401321047.data.local.entity.ExchangeRate
import com.example.mobileapps2025_2401321047.data.local.seed.SeedData
import com.example.mobileapps2025_2401321047.domain.SpendingAlert
import com.example.mobileapps2025_2401321047.domain.model.SavingMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Runs the dashboard calculation on the real demo data, i.e. checks what the demo will show. */
class DashboardStateTest {

    private val today = LocalDate.of(2026, 11, 30)
    private val seed = SeedData(today)
    private val categories = seed.categories.toList()
    private val priority = seed.buckets.sortedBy { it.priority }.map { it.type }

    private fun state(rate: ExchangeRate?) = DashboardViewModel.buildState(
        profile = seed.profile,
        categories = categories,
        expenses = seed.expenses,
        goal = seed.goal,
        rate = rate,
        priority = priority,
        today = today,
    )

    @Test
    fun `demo shows exactly one alert - restaurants overspending`() {
        val alerts = state(rate = null).alerts
        assertEquals(1, alerts.size)
        val alert = alerts.single()
        assertTrue(alert is SpendingAlert.Overspending)
        assertEquals("Ресторанти", alert.categoryName)
    }

    @Test
    fun `without a USD rate there are no months to goal, but the savings are known`() {
        val s = state(rate = null)
        assertNull(s.goal?.amountEurCents)
        assertTrue(s.plans.all { it.monthsToGoal == null })
        assertTrue(s.plans.first { it.mode == SavingMode.STRICT }.monthlySavingsCents > 0)
    }

    @Test
    fun `with a USD rate every possible mode has a positive number of months`() {
        val s = state(rate = ExchangeRate("USD", ratePerEur = 1.08, fetchedAt = 0))
        assertTrue(s.goal?.amountEurCents != null)
        s.plans.filter { it.isPossible }.forEach { plan ->
            assertTrue("${plan.mode}: ${plan.monthsToGoal}", (plan.monthsToGoal ?: 0) > 0)
        }
    }

    @Test
    fun `pie chart totals add up to the month total`() {
        val s = state(rate = null)
        assertEquals(s.comparison.currentCents, s.categoryTotals.sumOf { it.amountCents })
    }
}
