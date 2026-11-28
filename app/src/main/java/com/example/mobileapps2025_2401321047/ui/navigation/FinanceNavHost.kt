package com.example.mobileapps2025_2401321047.ui.navigation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.mobileapps2025_2401321047.scanner.ScanReceiptContract
import com.example.mobileapps2025_2401321047.ui.dashboard.DashboardScreen
import com.example.mobileapps2025_2401321047.ui.expenses.ExpenseFormScreen
import com.example.mobileapps2025_2401321047.ui.expenses.ExpensesScreen
import com.example.mobileapps2025_2401321047.ui.expenses.ScanFeedback
import com.example.mobileapps2025_2401321047.ui.goal.GoalScreen
import com.example.mobileapps2025_2401321047.ui.profile.ProfileScreen

/**
 * The navigation graph: maps every route to its screen.
 * Screens never see the NavController — they only get callbacks (onAddExpense, onBack, ...).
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
            ExpensesScreen(
                onAddExpense = {
                    navController.navigate(ExpenseFormRoute.create(ExpenseFormRoute.NEW_EXPENSE_ID))
                },
            )
        }

        composable(TopLevelDestination.GOAL.route) { GoalScreen() }

        composable(TopLevelDestination.PROFILE.route) { ProfileScreen() }

        composable(
            route = ExpenseFormRoute.PATTERN,
            arguments = listOf(navArgument(ExpenseFormRoute.ARG_ID) { type = NavType.LongType }),
        ) { backStackEntry ->
            val expenseId = backStackEntry.arguments?.getLong(ExpenseFormRoute.ARG_ID)
                ?: ExpenseFormRoute.NEW_EXPENSE_ID

            // Temporary UI state; survives rotation thanks to rememberSaveable.
            // Will move to the form's ViewModel (SavedStateHandle) in a later checkpoint.
            // (Only simple types like String/Boolean can be saved without extra setup.)
            var scannedText by rememberSaveable { mutableStateOf<String?>(null) }
            var scanCancelled by rememberSaveable { mutableStateOf(false) }

            // Activity Result API: registers a callback that receives ScannerActivity's result.
            val scanLauncher = rememberLauncherForActivityResult(ScanReceiptContract()) { qrText ->
                scannedText = qrText
                scanCancelled = qrText == null
            }

            val scanFeedback = when {
                scannedText != null -> ScanFeedback.Scanned(scannedText.orEmpty())
                scanCancelled -> ScanFeedback.Cancelled
                else -> ScanFeedback.None
            }

            ExpenseFormScreen(
                expenseId = expenseId,
                scanFeedback = scanFeedback,
                onScanReceipt = { scanLauncher.launch(Unit) },
                onBack = { navController.popBackStack() },
            )
        }
    }
}
