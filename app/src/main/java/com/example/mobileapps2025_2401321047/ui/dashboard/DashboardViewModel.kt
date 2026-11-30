package com.example.mobileapps2025_2401321047.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileapps2025_2401321047.data.local.entity.Category
import com.example.mobileapps2025_2401321047.data.local.entity.ExchangeRate
import com.example.mobileapps2025_2401321047.data.local.entity.Expense
import com.example.mobileapps2025_2401321047.data.local.entity.Goal
import com.example.mobileapps2025_2401321047.data.local.entity.UserProfile
import com.example.mobileapps2025_2401321047.data.repository.CategoryRepository
import com.example.mobileapps2025_2401321047.data.repository.ExchangeRateRepository
import com.example.mobileapps2025_2401321047.data.repository.ExpenseRepository
import com.example.mobileapps2025_2401321047.data.repository.GoalRepository
import com.example.mobileapps2025_2401321047.data.repository.ProfileRepository
import com.example.mobileapps2025_2401321047.domain.AlertDetector
import com.example.mobileapps2025_2401321047.domain.CurrencyConverter
import com.example.mobileapps2025_2401321047.domain.ModePlan
import com.example.mobileapps2025_2401321047.domain.MonthComparison
import com.example.mobileapps2025_2401321047.domain.PlanCalculator
import com.example.mobileapps2025_2401321047.domain.SpendingAlert
import com.example.mobileapps2025_2401321047.domain.SpendingStats
import com.example.mobileapps2025_2401321047.domain.model.BucketType
import com.example.mobileapps2025_2401321047.domain.model.CategoryBudget
import com.example.mobileapps2025_2401321047.domain.model.CategoryTotal
import com.example.mobileapps2025_2401321047.domain.model.SavingMode
import com.example.mobileapps2025_2401321047.domain.model.Spending
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class GoalSummary(
    val name: String,
    val amountCents: Long,
    val currency: String,
    /** null = not EUR and no cached exchange rate yet. */
    val amountEurCents: Long?,
    /** Date of the exchange rate used (null for EUR goals). */
    val rateDate: LocalDate?,
)

data class FutureValueProjection(
    val monthlyCents: Long,
    val annualRatePercent: Double,
    val years: Int,
    val futureValueCents: Long,
)

/** Everything the dashboard shows. Derived values are computed here, never stored in the DB. */
data class DashboardUiState(
    val isLoading: Boolean = true,
    /** The date all values were calculated for (current month, comparison period). */
    val today: LocalDate = LocalDate.now(),
    val selectedMode: SavingMode = SavingMode.NORMAL,
    val plans: List<ModePlan> = emptyList(),
    val essentialMonthlyCents: Long = 0,
    val leisureBudgetCents: Long = 0,
    val goal: GoalSummary? = null,
    val emergencyMonths: Int = 3,
    val emergencyTargetCents: Long = 0,
    val currentSavingsCents: Long = 0,
    val alerts: List<SpendingAlert> = emptyList(),
    val comparison: MonthComparison = MonthComparison(0, 0),
    val categoryTotals: List<CategoryTotal> = emptyList(),
    val projection: FutureValueProjection? = null,
) {
    val selectedPlan: ModePlan? get() = plans.firstOrNull { it.mode == selectedMode }
}

/**
 * Табло: combines profile, categories, expenses, goal (+ its exchange rate) and the priority order,
 * and runs the pure domain calculations every time any of them changes.
 */
@HiltViewModel
class DashboardViewModel @Inject constructor(
    profileRepository: ProfileRepository,
    categoryRepository: CategoryRepository,
    expenseRepository: ExpenseRepository,
    goalRepository: GoalRepository,
    exchangeRateRepository: ExchangeRateRepository,
) : ViewModel() {

    /** The goal together with the cached rate of its currency (only looked up if it is not EUR). */
    @OptIn(ExperimentalCoroutinesApi::class)
    private val goalWithRate = goalRepository.observeGoal().flatMapLatest { goal ->
        if (goal == null || goal.currency == CurrencyConverter.EUR) {
            flowOf(goal to null)
        } else {
            exchangeRateRepository.observeRate(goal.currency).map { rate -> goal to rate }
        }
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        profileRepository.observeProfile(),
        categoryRepository.observeCategories(),
        expenseRepository.observeExpenses(),
        goalWithRate,
        goalRepository.observePriorityOrder(),
    ) { profile, categories, expenses, (goal, rate), priority ->
        if (profile == null) {
            DashboardUiState(isLoading = true) // first start: demo data is still being inserted
        } else {
            buildState(profile, categories, expenses, goal, rate, priority, LocalDate.now())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    companion object {
        /** Illustrative assumptions for the investment projection (shown with a disclaimer). */
        const val PROJECTION_ANNUAL_RATE_PERCENT = 5.0
        const val PROJECTION_YEARS = 10

        /** Maps entities → domain models and runs the domain calculations. */
        fun buildState(
            profile: UserProfile,
            categories: List<Category>,
            expenses: List<Expense>,
            goal: Goal?,
            rate: ExchangeRate?,
            priority: List<BucketType>,
            today: LocalDate,
        ): DashboardUiState {
            val budgets = categories.map { CategoryBudget(it.id, it.name, it.isEssential, it.monthlyLimitCents) }
            val spending = expenses.map {
                Spending(it.categoryId, it.amountCents, LocalDate.ofEpochDay(it.dateEpochDay))
            }
            val month = YearMonth.from(today)

            val essential = PlanCalculator.averageMonthlyEssential(budgets, spending, month)
            val leisureBudget = PlanCalculator.leisureBudget(budgets)
            val emergencyTarget = PlanCalculator.emergencyFundTarget(essential, profile.emergencyMonths)

            val goalEur = goal?.let {
                CurrencyConverter.toEurCents(it.targetAmountCents, it.currency, rate?.ratePerEur)
            }
            val needed = goalEur?.let {
                PlanCalculator.amountNeededForGoal(it, profile.currentSavingsCents, emergencyTarget, priority)
            }
            val plans = PlanCalculator.planAllModes(profile.monthlyIncomeCents, essential, leisureBudget, needed)
            val selected = plans.first { it.mode == profile.savingMode }
            val monthlyInvestment = if (selected.isPossible) selected.monthlySavingsCents else 0

            return DashboardUiState(
                isLoading = false,
                today = today,
                selectedMode = profile.savingMode,
                plans = plans,
                essentialMonthlyCents = essential,
                leisureBudgetCents = leisureBudget,
                goal = goal?.let {
                    GoalSummary(
                        name = it.name,
                        amountCents = it.targetAmountCents,
                        currency = it.currency,
                        amountEurCents = goalEur,
                        rateDate = rate?.let { r ->
                            Instant.ofEpochMilli(r.fetchedAt).atZone(ZoneId.systemDefault()).toLocalDate()
                        },
                    )
                },
                emergencyMonths = profile.emergencyMonths,
                emergencyTargetCents = emergencyTarget,
                currentSavingsCents = profile.currentSavingsCents,
                alerts = AlertDetector.detect(budgets, spending, month),
                comparison = SpendingStats.compareWithPreviousMonth(spending, today),
                categoryTotals = SpendingStats.totalsByCategory(budgets, spending, month),
                projection = FutureValueProjection(
                    monthlyCents = monthlyInvestment,
                    annualRatePercent = PROJECTION_ANNUAL_RATE_PERCENT,
                    years = PROJECTION_YEARS,
                    futureValueCents = PlanCalculator.futureValue(
                        monthlyInvestment,
                        PROJECTION_ANNUAL_RATE_PERCENT,
                        PROJECTION_YEARS,
                    ),
                ),
            )
        }
    }
}
