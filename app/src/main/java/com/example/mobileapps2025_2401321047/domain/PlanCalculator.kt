package com.example.mobileapps2025_2401321047.domain

import com.example.mobileapps2025_2401321047.domain.model.BucketType
import com.example.mobileapps2025_2401321047.domain.model.CategoryBudget
import com.example.mobileapps2025_2401321047.domain.model.SavingMode
import com.example.mobileapps2025_2401321047.domain.model.Spending
import java.time.YearMonth
import kotlin.math.pow
import kotlin.math.roundToLong

/** Plan for one saving mode. [monthsToGoal] = null when the goal cannot be reached (or is unknown). */
data class ModePlan(
    val mode: SavingMode,
    val monthlySavingsCents: Long,
    /** false = the mode saves more than "income − essential expenses" (or nothing at all). */
    val isPossible: Boolean,
    val monthsToGoal: Int?,
)

/**
 * All saving-plan formulas from docs/design.md. Pure functions: same input → same output,
 * no database, no Android – which is why they are easy to unit test. All money is Long cents.
 */
object PlanCalculator {

    const val LEISURE_MODE_PERCENT = 20
    const val ESSENTIAL_AVERAGE_MONTHS = 3
    private const val PERCENT = 100
    private const val MONTHS_PER_YEAR = 12

    /**
     * Average monthly essential spending over the [monthsBack] full months BEFORE [currentMonth]
     * (the current month is not finished yet, so it would pull the average down).
     * Months without any expense are skipped, so a new user is not averaged with zeros.
     */
    fun averageMonthlyEssential(
        categories: List<CategoryBudget>,
        spending: List<Spending>,
        currentMonth: YearMonth,
        monthsBack: Int = ESSENTIAL_AVERAGE_MONTHS,
    ): Long {
        val essentialIds = categories.filter { it.isEssential }.map { it.id }.toSet()
        val months = (1..monthsBack).map { currentMonth.minusMonths(it.toLong()) }.toSet()
        val inPeriod = spending.filter { YearMonth.from(it.date) in months }
        val monthsWithData = inPeriod.map { YearMonth.from(it.date) }.distinct().size
        if (monthsWithData == 0) return 0
        val essentialTotal = inPeriod.filter { it.categoryId in essentialIds }.sumOf { it.amountCents }
        return divideRounded(essentialTotal, monthsWithData.toLong())
    }

    /** Leisure budget = sum of the monthly limits of all leisure categories (no limit counts as 0). */
    fun leisureBudget(categories: List<CategoryBudget>): Long =
        categories.filter { !it.isEssential }.sumOf { it.monthlyLimitCents ?: 0 }

    /**
     * Строг: income − essential. Нормален: strict − leisure budget. Свободен: 20% of income.
     */
    fun monthlySavings(mode: SavingMode, incomeCents: Long, essentialCents: Long, leisureBudgetCents: Long): Long =
        when (mode) {
            SavingMode.STRICT -> incomeCents - essentialCents
            SavingMode.NORMAL -> incomeCents - essentialCents - leisureBudgetCents
            SavingMode.LEISURE -> divideRounded(incomeCents * LEISURE_MODE_PERCENT, PERCENT.toLong())
        }

    /** A mode is impossible if it saves nothing, or more than what is left after essential expenses. */
    fun isPossible(monthlySavingsCents: Long, incomeCents: Long, essentialCents: Long): Boolean =
        monthlySavingsCents > 0 && monthlySavingsCents <= incomeCents - essentialCents

    /** Emergency fund target = monthly essential expenses × N (3 or 6). */
    fun emergencyFundTarget(essentialCents: Long, months: Int): Long = essentialCents * months

    /**
     * How much still has to be saved before the goal is reached.
     * Buckets ahead of the goal in the priority order are filled first, so their target is added:
     * if the emergency fund comes first, current savings go there before they count for the goal.
     * Investing has no target, so its position does not delay the goal.
     */
    fun amountNeededForGoal(
        goalCents: Long,
        currentSavingsCents: Long,
        emergencyTargetCents: Long,
        priorityOrder: List<BucketType>,
    ): Long {
        val emergencyIndex = priorityOrder.indexOf(BucketType.EMERGENCY)
        val goalIndex = priorityOrder.indexOf(BucketType.GOAL)
        val emergencyFirst = emergencyIndex != -1 && goalIndex != -1 && emergencyIndex < goalIndex
        val aheadOfGoal = if (emergencyFirst) emergencyTargetCents else 0
        return goalCents + aheadOfGoal - currentSavingsCents
    }

    /**
     * Months to goal = ceil(needed / monthly savings).
     * 0 if nothing is needed any more; null if the plan saves nothing (goal never reached).
     */
    fun monthsToGoal(neededCents: Long, monthlySavingsCents: Long): Int? = when {
        neededCents <= 0 -> 0
        monthlySavingsCents <= 0 -> null
        else -> ((neededCents + monthlySavingsCents - 1) / monthlySavingsCents).toInt() // integer ceil
    }

    /**
     * Future value of a monthly investment: FV = PMT × ((1 + r)^n − 1) / r,
     * r = monthly rate (annual / 12), n = number of months. Monthly compounding.
     * Uses Double for the power function; the result is rounded back to cents.
     * It is an illustration only, not financial advice.
     */
    fun futureValue(monthlyPaymentCents: Long, annualRatePercent: Double, years: Int): Long {
        val n = years * MONTHS_PER_YEAR
        val r = annualRatePercent / PERCENT / MONTHS_PER_YEAR
        if (r == 0.0) return monthlyPaymentCents * n
        return (monthlyPaymentCents * ((1 + r).pow(n) - 1) / r).roundToLong()
    }

    /**
     * The plan for all three modes. [neededForGoalCents] (from [amountNeededForGoal]) is null
     * when the goal is unknown, e.g. it cannot be converted to EUR without an exchange rate.
     */
    fun planAllModes(
        incomeCents: Long,
        essentialCents: Long,
        leisureBudgetCents: Long,
        neededForGoalCents: Long?,
    ): List<ModePlan> = SavingMode.entries.map { mode ->
        val savings = monthlySavings(mode, incomeCents, essentialCents, leisureBudgetCents)
        val possible = isPossible(savings, incomeCents, essentialCents)
        ModePlan(
            mode = mode,
            monthlySavingsCents = savings,
            isPossible = possible,
            monthsToGoal = if (possible &&
                neededForGoalCents != null
            ) {
                monthsToGoal(neededForGoalCents, savings)
            } else {
                null
            },
        )
    }

    /** Integer division rounded to the nearest cent (half up), for non-negative values. */
    private fun divideRounded(value: Long, divisor: Long): Long = (value + divisor / 2) / divisor
}
