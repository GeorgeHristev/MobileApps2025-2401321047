package com.example.mobileapps2025_2401321047.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mobileapps2025_2401321047.R
import com.example.mobileapps2025_2401321047.domain.ModePlan
import com.example.mobileapps2025_2401321047.domain.Money
import com.example.mobileapps2025_2401321047.domain.MonthComparison
import com.example.mobileapps2025_2401321047.domain.SpendingAlert
import com.example.mobileapps2025_2401321047.domain.model.CategoryTotal
import com.example.mobileapps2025_2401321047.ui.components.AlertBanner
import com.example.mobileapps2025_2401321047.ui.components.BannerKind
import com.example.mobileapps2025_2401321047.ui.components.PieChart
import com.example.mobileapps2025_2401321047.ui.components.PieSlice
import com.example.mobileapps2025_2401321047.ui.components.chartColors
import com.example.mobileapps2025_2401321047.ui.components.labelRes
import com.example.mobileapps2025_2401321047.ui.components.monthTitle
import com.example.mobileapps2025_2401321047.ui.components.toDisplayText
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun DashboardRoute(viewModel: DashboardViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DashboardScreen(uiState = uiState)
}

/** Табло. Read-only overview, so it has no callbacks. Stateless. */
@Composable
fun DashboardScreen(uiState: DashboardUiState, modifier: Modifier = Modifier) {
    if (uiState.isLoading) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Alerts first – they need attention.
        val selected = uiState.selectedPlan
        if (selected != null && !selected.isPossible) {
            item {
                AlertBanner(
                    text = stringResource(R.string.alert_mode_impossible, stringResource(selected.mode.labelRes())),
                    kind = BannerKind.WARNING,
                )
            }
        }
        uiState.alerts.forEach { alert -> item { SpendingAlertBanner(alert) } }

        item { PlanCard(uiState) }
        item { EmergencyFundCard(uiState) }
        item { ComparisonCard(uiState.comparison, uiState.today) }
        item { CategoryChartCard(uiState.categoryTotals, YearMonth.from(uiState.today)) }
        uiState.projection?.let { projection ->
            item {
                DashboardCard(title = stringResource(R.string.projection_title)) {
                    Text(
                        stringResource(
                            R.string.projection_text,
                            Money.format(projection.monthlyCents),
                            projection.years,
                            projection.annualRatePercent.toInt(),
                            Money.format(projection.futureValueCents),
                        ),
                    )
                    SecondaryText(stringResource(R.string.projection_disclaimer))
                }
            }
        }
    }
}

@Composable
private fun SpendingAlertBanner(alert: SpendingAlert) {
    val args = arrayOf(
        alert.categoryName,
        Money.format(alert.spentCents),
        Money.format(alert.limitCents),
        Money.format(alert.excessCents),
    )
    when (alert) {
        is SpendingAlert.Overspending ->
            AlertBanner(stringResource(R.string.alert_overspending, *args), BannerKind.WARNING)
        is SpendingAlert.OverBudget ->
            AlertBanner(stringResource(R.string.alert_over_budget, *args), BannerKind.INFO)
    }
}

@Composable
private fun DashboardCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            content()
        }
    }
}

@Composable
private fun SecondaryText(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun PlanCard(uiState: DashboardUiState) {
    DashboardCard(title = stringResource(R.string.plan_title)) {
        val goal = uiState.goal
        if (goal == null) {
            Text(stringResource(R.string.plan_no_goal))
        } else {
            Text(
                stringResource(R.string.plan_goal, goal.name, Money.format(goal.amountCents), goal.currency),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
            )
            when {
                goal.amountEurCents == null -> SecondaryText(stringResource(R.string.plan_no_rate, goal.currency))
                goal.rateDate != null -> SecondaryText(
                    stringResource(
                        R.string.plan_goal_eur,
                        Money.format(goal.amountEurCents),
                        goal.rateDate.toDisplayText(),
                    ),
                )
            }
        }
        uiState.plans.forEach { plan -> PlanRow(plan, isSelected = plan.mode == uiState.selectedMode) }
        SecondaryText(
            stringResource(
                R.string.plan_basis,
                Money.format(uiState.essentialMonthlyCents),
                Money.format(uiState.leisureBudgetCents),
            ),
        )
    }
}

@Composable
private fun PlanRow(plan: ModePlan, isSelected: Boolean) {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.weight(1f)) {
            val name = stringResource(plan.mode.labelRes())
            Text(
                text = if (isSelected) "$name (${stringResource(R.string.plan_selected)})" else name,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            )
            val status = when {
                !plan.isPossible -> stringResource(R.string.plan_impossible)
                plan.monthsToGoal == 0 -> stringResource(R.string.plan_goal_reached)
                plan.monthsToGoal != null -> pluralStringResource(
                    R.plurals.months_to_goal,
                    plan.monthsToGoal,
                    plan.monthsToGoal,
                )
                else -> null
            }
            if (status != null) {
                Text(
                    status,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (plan.isPossible) colors.onSurfaceVariant else colors.error,
                )
            }
        }
        Text(
            stringResource(R.string.plan_per_month, Money.format(plan.monthlySavingsCents)),
            color = if (plan.isPossible) colors.onSurface else colors.error,
        )
    }
}

@Composable
private fun EmergencyFundCard(uiState: DashboardUiState) {
    DashboardCard(title = stringResource(R.string.emergency_card_title, uiState.emergencyMonths)) {
        val target = uiState.emergencyTargetCents
        val fraction = if (target > 0) (uiState.currentSavingsCents.toFloat() / target).coerceIn(0f, 1f) else 1f
        LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth())
        Text(
            stringResource(
                R.string.emergency_progress,
                Money.format(uiState.currentSavingsCents),
                Money.format(target),
            ),
        )
    }
}

@Composable
private fun ComparisonCard(comparison: MonthComparison, today: LocalDate) {
    DashboardCard(title = stringResource(R.string.comparison_title)) {
        SecondaryText(stringResource(R.string.comparison_period, today.dayOfMonth))
        Text(stringResource(R.string.comparison_current, Money.format(comparison.currentCents)))
        Text(stringResource(R.string.comparison_previous, Money.format(comparison.previousCents)))
        val change = comparison.changePercent
        val (text, color) = when {
            change == null -> stringResource(R.string.comparison_no_previous) to
                MaterialTheme.colorScheme.onSurfaceVariant
            change > 0 -> stringResource(R.string.comparison_more, change) to MaterialTheme.colorScheme.error
            change < 0 -> stringResource(R.string.comparison_less, -change) to MaterialTheme.colorScheme.primary
            else -> stringResource(R.string.comparison_same) to MaterialTheme.colorScheme.onSurfaceVariant
        }
        Text(text, color = color, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun CategoryChartCard(totals: List<CategoryTotal>, month: YearMonth) {
    DashboardCard(title = stringResource(R.string.pie_title, monthTitle(month))) {
        if (totals.isEmpty()) {
            SecondaryText(stringResource(R.string.pie_empty))
            return@DashboardCard
        }
        val palette = chartColors()
        val colorOf = { index: Int -> palette[index % palette.size] }
        val sum = totals.sumOf { it.amountCents }

        PieChart(
            slices = totals.mapIndexed { i, total -> PieSlice(total.amountCents, colorOf(i)) },
            description = stringResource(R.string.pie_description),
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.CenterHorizontally),
        )
        // Legend: same color as the slice, name, amount and percent.
        totals.forEachIndexed { i, total ->
            LegendRow(
                color = colorOf(i),
                name = total.name,
                value = stringResource(
                    R.string.pie_legend_value,
                    Money.format(total.amountCents),
                    ((total.amountCents * 100 + sum / 2) / sum).toInt(),
                ),
            )
        }
    }
}

@Composable
private fun LegendRow(color: Color, name: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(12.dp).background(color, CircleShape))
        Text(name, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
