package com.example.mobileapps2025_2401321047.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.mobileapps2025_2401321047.R

/** The 4 tabs of the bottom navigation bar. Order here = order on screen. */
enum class TopLevelDestination(
    val route: String,
    @param:StringRes val labelRes: Int,
    @param:DrawableRes val iconRes: Int,
) {
    DASHBOARD("dashboard", R.string.nav_dashboard, R.drawable.ic_dashboard),
    EXPENSES("expenses", R.string.nav_expenses, R.drawable.ic_list),
    GOAL("goal", R.string.nav_goal, R.drawable.ic_flag),
    PROFILE("profile", R.string.nav_profile, R.drawable.ic_person),
}

/** Routes that are not tabs. Navigation passes only IDs, never whole objects. */
object ExpenseFormDestination {
    const val ARG_ID = "id"

    /** Pattern registered in the NavHost. */
    const val PATTERN = "expense/{$ARG_ID}"

    /** ID used for "create a new expense". */
    const val NEW_EXPENSE_ID = 0L

    /** Builds a concrete route, e.g. "expense/5". */
    fun create(id: Long): String = "expense/$id"
}
