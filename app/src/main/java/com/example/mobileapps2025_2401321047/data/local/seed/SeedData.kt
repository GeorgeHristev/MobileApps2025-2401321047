package com.example.mobileapps2025_2401321047.data.local.seed

import com.example.mobileapps2025_2401321047.data.local.entity.Category
import com.example.mobileapps2025_2401321047.data.local.entity.Expense
import com.example.mobileapps2025_2401321047.data.local.entity.Goal
import com.example.mobileapps2025_2401321047.data.local.entity.SavingsBucket
import com.example.mobileapps2025_2401321047.data.local.entity.UserProfile
import com.example.mobileapps2025_2401321047.domain.model.BucketType
import com.example.mobileapps2025_2401321047.domain.model.SavingMode
import java.time.LocalDate
import java.time.YearMonth

/**
 * Demo data inserted on the first app start, so comparisons and alerts are visible right away.
 *
 * Category names are DATA stored in the DB (the user can rename them later), not UI labels,
 * which is why they are here and not in strings.xml.
 *
 * Expenses cover the current month + the 3 previous ones. Dates are relative to [today],
 * so the demo always looks "fresh". In the current month "Ресторанти" is deliberately
 * over its limit (135,50 € of 100,00 €) to trigger the overspending alert.
 * All amounts are in euro cents (Bulgaria uses EUR since 2026).
 */
class SeedData(private val today: LocalDate) {

    val profile = UserProfile(
        age = 24,
        monthlyIncomeCents = 1_600_00,
        currentSavingsCents = 2_400_00,
        savingMode = SavingMode.NORMAL,
        emergencyMonths = 3,
    )

    val categories = listOf(
        // Essential (основни)
        Category(id = RENT, name = "Наем", isEssential = true),
        Category(id = UTILITIES, name = "Ток и вода", isEssential = true),
        Category(id = FOOD, name = "Храна", isEssential = true, monthlyLimitCents = 300_00),
        Category(id = TRANSPORT, name = "Транспорт", isEssential = true),
        // Leisure (за забавления) – limits = their share of the leisure budget
        Category(id = RESTAURANTS, name = "Ресторанти", isEssential = false, monthlyLimitCents = 100_00),
        Category(id = ENTERTAINMENT, name = "Развлечения", isEssential = false, monthlyLimitCents = 60_00),
        Category(id = SHOPPING, name = "Пазаруване", isEssential = false, monthlyLimitCents = 90_00),
    )

    /** One goal in USD, to demonstrate conversion to EUR with exchange rates. */
    val goal = Goal(name = "Нов лаптоп", targetAmountCents = 1_800_00, currency = "USD")

    /** Default order: emergency fund → goal → investing. */
    val buckets = listOf(
        SavingsBucket(BucketType.EMERGENCY, priority = 1),
        SavingsBucket(BucketType.GOAL, priority = 2),
        SavingsBucket(BucketType.INVESTING, priority = 3),
    )

    val expenses: List<Expense> = buildList {
        val currentMonth = YearMonth.from(today)
        // i = 0 → 3 months ago, ..., i = 3 → current month
        for (i in 0..3) {
            val month = currentMonth.minusMonths((3 - i).toLong())
            val isCurrent = month == currentMonth

            fun add(day: Int, categoryId: Long, amountCents: Long, note: String? = null) {
                add(
                    Expense(
                        amountCents = amountCents,
                        categoryId = categoryId,
                        dateEpochDay = dayOf(month, day),
                        note = note,
                    ),
                )
            }

            // Essential
            add(1, RENT, 500_00, "Наем за месеца")
            add(12, UTILITIES, listOf(118_40L, 104_75L, 96_20L, 112_60L)[i], "Ток и вода")
            listOf(72_30L, 64_80L, 81_15L, 58_90L).forEachIndexed { week, cents ->
                // small monthly growth; current month total 289,15 € – under the 300 € limit
                add(3 + week * 7, FOOD, cents + i * 1_00L)
            }
            add(2, TRANSPORT, 30_00, "Месечна карта")
            add(20, TRANSPORT, 18_50)

            // Leisure
            if (isCurrent) {
                add(5, RESTAURANTS, 45_00)
                add(13, RESTAURANTS, 38_50)
                add(21, RESTAURANTS, 52_00, "Рожден ден")
            } else {
                add(8, RESTAURANTS, 38_50)
                add(22, RESTAURANTS, 42_00)
            }
            add(14, ENTERTAINMENT, 25_00, "Кино")
            add(27, ENTERTAINMENT, 18_00)
            add(19, SHOPPING, listOf(65_90L, 84_99L, 49_50L, 72_40L)[i])
        }
    }

    /** Day of [month]; in the current month it is capped at today, so no expense is in the future. */
    private fun dayOf(month: YearMonth, day: Int): Long {
        val lastAllowedDay = if (month == YearMonth.from(today)) today.dayOfMonth else month.lengthOfMonth()
        return month.atDay(day.coerceAtMost(lastAllowedDay)).toEpochDay()
    }

    companion object {
        // Fixed IDs so seeded expenses can reference their category.
        const val RENT = 1L
        const val UTILITIES = 2L
        const val FOOD = 3L
        const val TRANSPORT = 4L
        const val RESTAURANTS = 5L
        const val ENTERTAINMENT = 6L
        const val SHOPPING = 7L
    }
}
