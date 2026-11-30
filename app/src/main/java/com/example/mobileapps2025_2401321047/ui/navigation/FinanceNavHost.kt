package com.example.mobileapps2025_2401321047.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.mobileapps2025_2401321047.ui.dashboard.DashboardScreen
import com.example.mobileapps2025_2401321047.ui.expenses.ExpenseFormRoute
import com.example.mobileapps2025_2401321047.ui.expenses.ExpensesRoute
import com.example.mobileapps2025_2401321047.ui.goal.GoalRoute
import com.example.mobileapps2025_2401321047.ui.profile.ProfileRoute

/**
 * The navigation graph: maps every route to its screen.
 * Screens never see the NavController — they only get callbacks (onAddExpense, onDone, ...).
 * Each *Route composable gets its own ViewModel, scoped to its back stack entry.
 */
@Composable
fun FinanceNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = TopLevelDestination.DASHBOARD.route,
        modifier = modifier,
    ) {
        composable(TopLevelDestination.DASHBOARD.route) { DashboardScreen() }

        composable(TopLevelDestination.EXPENSES.route) {
            ExpensesRoute(
                onAddExpense = {
                    navController.navigate(ExpenseFormDestination.create(ExpenseFormDestination.NEW_EXPENSE_ID))
                },
                onOpenExpense = { id -> navController.navigate(ExpenseFormDestination.create(id)) },
            )
        }

        composable(TopLevelDestination.GOAL.route) { GoalRoute() }

        composable(TopLevelDestination.PROFILE.route) { ProfileRoute() }

        composable(
            route = ExpenseFormDestination.PATTERN,
            arguments = listOf(navArgument(ExpenseFormDestination.ARG_ID) { type = NavType.LongType }),
        ) {
            // The "id" argument reaches ExpenseFormViewModel through its SavedStateHandle.
            ExpenseFormRoute(onDone = { navController.popBackStack() })
        }
    }
}
