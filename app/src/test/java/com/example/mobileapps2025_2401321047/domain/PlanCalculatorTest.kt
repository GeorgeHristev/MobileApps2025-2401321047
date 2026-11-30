package com.example.mobileapps2025_2401321047.domain

import com.example.mobileapps2025_2401321047.domain.model.BucketType
import com.example.mobileapps2025_2401321047.domain.model.CategoryBudget
import com.example.mobileapps2025_2401321047.domain.model.SavingMode
import com.example.mobileapps2025_2401321047.domain.model.Spending
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class PlanCalculatorTest {

    private val rent = CategoryBudget(1, "Наем", isEssential = true, monthlyLimitCents = null)
    private val food = CategoryBudget(2, "Храна", isEssential = true, monthlyLimitCents = 300_00)
    private val restaurants = CategoryBudget(3, "Ресторанти", isEssential = false, monthlyLimitCents = 100_00)
    private val cinema = CategoryBudget(4, "Кино", isEssential = false, monthlyLimitCents = null)
    private val categories = listOf(rent, food, restaurants, cinema)

    private val november = YearMonth.of(2026, 11)

    private fun spend(category: CategoryBudget, cents: Long, date: LocalDate) = Spending(category.id, cents, date)

    @Test
    fun `essential average uses the 3 full months before the current one`() {
        val spending = listOf(
            spend(rent, 500_00, LocalDate.of(2026, 8, 1)),   // 4 months ago → ignored
            spend(rent, 500_00, LocalDate.of(2026, 9, 1)),
            spend(food, 100_00, LocalDate.of(2026, 9, 10)),
            spend(rent, 500_00, LocalDate.of(2026, 10, 1)),
            spend(food, 200_00, LocalDate.of(2026, 10, 10)),
            spend(rent, 600_00, LocalDate.of(2026, 7, 1)),   // too old → ignored
            spend(restaurants, 999_00, LocalDate.of(2026, 10, 5)), // leisure → ignored
            spend(rent, 900_00, LocalDate.of(2026, 11, 1)),  // current month → ignored
        )
        // Months with data: Aug, Sep, Oct. Essential total = 500 + 600 + 700 = 1800 → 600 per month
        assertEquals(600_00L, PlanCalculator.averageMonthlyEssential(categories, spending, november))
    }

    @Test
    fun `essential average is 0 without history`() {
        assertEquals(0L, PlanCalculator.averageMonthlyEssential(categories, emptyList(), november))
    }

    @Test
    fun `leisure budget is the sum of leisure limits only`() {
        assertEquals(100_00L, PlanCalculator.leisureBudget(categories)) // food limit not counted, cinema has none
    }

    @Test
    fun `monthly savings per mode follow the design formulas`() {
        val income = 1_600_00L
        val essential = 900_00L
        val leisure = 250_00L
        assertEquals(700_00L, PlanCalculator.monthlySavings(SavingMode.STRICT, income, essential, leisure))
        assertEquals(450_00L, PlanCalculator.monthlySavings(SavingMode.NORMAL, income, essential, leisure))
        assertEquals(320_00L, PlanCalculator.monthlySavings(SavingMode.LEISURE, income, essential, leisure))
    }

    @Test
    fun `a mode is impossible when it saves nothing or more than income minus essential`() {
        assertTrue(PlanCalculator.isPossible(700_00, 1_600_00, 900_00))  // exactly the maximum is OK
        assertFalse(PlanCalculator.isPossible(0, 1_600_00, 900_00))
        assertFalse(PlanCalculator.isPossible(-50_00, 1_600_00, 900_00))
        // 20% of 1000 = 200, but only 100 is left after essentials
        assertFalse(PlanCalculator.isPossible(200_00, 1_000_00, 900_00))
    }

    @Test
    fun `months to goal is rounded up`() {
        assertEquals(4, PlanCalculator.monthsToGoal(neededCents = 1_000_00, monthlySavingsCents = 300_00)) // 3.33 → 4
        assertEquals(2, PlanCalculator.monthsToGoal(neededCents = 600_00, monthlySavingsCents = 300_00))   // exact
        assertEquals(1, PlanCalculator.monthsToGoal(neededCents = 1, monthlySavingsCents = 300_00))
    }

    @Test
    fun `months to goal is 0 when reached and null when nothing is saved`() {
        assertEquals(0, PlanCalculator.monthsToGoal(neededCents = -5_00, monthlySavingsCents = 300_00))
        assertNull(PlanCalculator.monthsToGoal(neededCents = 1_000_00, monthlySavingsCents = 0))
    }

    @Test
    fun `emergency fund target is essential expenses times N`() {
        assertEquals(1_800_00L, PlanCalculator.emergencyFundTarget(600_00, 3))
        assertEquals(3_600_00L, PlanCalculator.emergencyFundTarget(600_00, 6))
    }

    @Test
    fun `emergency fund before the goal is filled first`() {
        val emergencyFirst = listOf(BucketType.EMERGENCY, BucketType.GOAL, BucketType.INVESTING)
        val goalFirst = listOf(BucketType.GOAL, BucketType.EMERGENCY, BucketType.INVESTING)
        val investingFirst = listOf(BucketType.INVESTING, BucketType.GOAL, BucketType.EMERGENCY)

        // goal 2000, savings 1500, emergency target 1800
        assertEquals(2_300_00L, PlanCalculator.amountNeededForGoal(2_000_00, 1_500_00, 1_800_00, emergencyFirst))
        assertEquals(500_00L, PlanCalculator.amountNeededForGoal(2_000_00, 1_500_00, 1_800_00, goalFirst))
        assertEquals(500_00L, PlanCalculator.amountNeededForGoal(2_000_00, 1_500_00, 1_800_00, investingFirst))
    }

    @Test
    fun `future value matches the annuity formula`() {
        // 100 €/month, 6%/year → r = 0.5%/month, 12 months: 100 × (1.005^12 − 1) / 0.005 = 1233.56
        assertEquals(1_233_56L, PlanCalculator.futureValue(100_00, 6.0, 1))
        // 0% → just the sum of payments
        assertEquals(1_200_00L, PlanCalculator.futureValue(100_00, 0.0, 1))
    }

    @Test
    fun `plan for all modes marks impossible modes and skips months for them`() {
        val plans = PlanCalculator.planAllModes(
            incomeCents = 1_000_00,
            essentialCents = 900_00,
            leisureBudgetCents = 250_00,
            neededForGoalCents = 1_000_00,
        )
        val byMode = plans.associateBy { it.mode }
        assertEquals(10, byMode.getValue(SavingMode.STRICT).monthsToGoal) // 100 €/month
        assertFalse(byMode.getValue(SavingMode.NORMAL).isPossible)        // −150 €
        assertFalse(byMode.getValue(SavingMode.LEISURE).isPossible)       // 200 € > 100 € available
        assertNull(byMode.getValue(SavingMode.LEISURE).monthsToGoal)
    }

    @Test
    fun `unknown goal amount gives no months but still the savings`() {
        val plans = PlanCalculator.planAllModes(1_600_00, 900_00, 250_00, neededForGoalCents = null)
        assertTrue(plans.all { it.monthsToGoal == null })
        assertEquals(700_00L, plans.first { it.mode == SavingMode.STRICT }.monthlySavingsCents)
    }
}
