package com.example.mobileapps2025_2401321047.ui.expenses

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileapps2025_2401321047.data.repository.CategoryRepository
import com.example.mobileapps2025_2401321047.data.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** One row of the list – already prepared for display (category name instead of categoryId). */
data class ExpenseListItem(
    val id: Long,
    val amountCents: Long,
    val categoryName: String,
    val date: LocalDate,
    val note: String?,
)

data class ExpensesUiState(
    val month: YearMonth = YearMonth.now(),
    val items: List<ExpenseListItem> = emptyList(),
    val totalCents: Long = 0,
    val canGoToNextMonth: Boolean = false,
    val isLoading: Boolean = true,
)

@HiltViewModel
class ExpensesViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    expenseRepository: ExpenseRepository,
    categoryRepository: CategoryRepository,
) : ViewModel() {

    // The selected month is "UI position" → SavedStateHandle, so it survives rotation and process death.
    // Stored as text ("2026-11") because SavedStateHandle only stores simple types.
    private val selectedMonth = savedStateHandle
        .getStateFlow(KEY_MONTH, YearMonth.now().toString())
        .map(YearMonth::parse)

    /**
     * Every time the month changes, flatMapLatest switches to the DB query for the new month
     * (and cancels the old one). combine adds the category names.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<ExpensesUiState> = selectedMonth
        .flatMapLatest { month ->
            combine(
                expenseRepository.observeExpensesIn(month),
                categoryRepository.observeCategories(),
            ) { expenses, categories ->
                val categoryNames = categories.associate { it.id to it.name }
                ExpensesUiState(
                    month = month,
                    items = expenses.map { expense ->
                        ExpenseListItem(
                            id = expense.id,
                            amountCents = expense.amountCents,
                            categoryName = categoryNames[expense.categoryId].orEmpty(),
                            date = LocalDate.ofEpochDay(expense.dateEpochDay),
                            note = expense.note,
                        )
                    },
                    totalCents = expenses.sumOf { it.amountCents },
                    canGoToNextMonth = month < YearMonth.now(),
                    isLoading = false,
                )
            }
        }
        // Keeps the DB query alive 5 s after the screen stops collecting (e.g. during rotation).
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExpensesUiState())

    fun onPreviousMonth() = changeMonth(-1)

    fun onNextMonth() = changeMonth(1)

    private fun changeMonth(delta: Long) {
        val current = YearMonth.parse(savedStateHandle[KEY_MONTH] ?: YearMonth.now().toString())
        val newMonth = current.plusMonths(delta)
        // No future months – there can be no expenses there yet.
        if (newMonth <= YearMonth.now()) {
            savedStateHandle[KEY_MONTH] = newMonth.toString()
        }
    }

    private companion object {
        const val KEY_MONTH = "selectedMonth"
    }
}
