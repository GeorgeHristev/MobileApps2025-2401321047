package com.example.mobileapps2025_2401321047.ui.expenses

import androidx.lifecycle.SavedStateHandle
import com.example.mobileapps2025_2401321047.data.local.entity.Category
import com.example.mobileapps2025_2401321047.data.local.entity.Expense
import com.example.mobileapps2025_2401321047.testutil.FakeCategoryRepository
import com.example.mobileapps2025_2401321047.testutil.FakeExpenseRepository
import com.example.mobileapps2025_2401321047.testutil.MainDispatcherRule
import java.time.YearMonth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExpensesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val thisMonth = YearMonth.now()
    private val lastMonth = thisMonth.minusMonths(1)
    private val food = Category(id = 1, name = "Храна", isEssential = true)

    private val expenses = FakeExpenseRepository(
        listOf(
            Expense(id = 1, amountCents = 10_00, categoryId = 1, dateEpochDay = thisMonth.atDay(1).toEpochDay()),
            Expense(id = 2, amountCents = 5_50, categoryId = 1, dateEpochDay = thisMonth.atDay(1).toEpochDay()),
            Expense(id = 3, amountCents = 99_00, categoryId = 1, dateEpochDay = lastMonth.atDay(3).toEpochDay()),
        ),
    )

    private fun createViewModel() =
        ExpensesViewModel(SavedStateHandle(), expenses, FakeCategoryRepository(listOf(food)))

    @Test
    fun `shows the current month with category names and total`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        val state = viewModel.uiState.value
        assertEquals(thisMonth, state.month)
        assertEquals(listOf(1L, 2L).toSet(), state.items.map { it.id }.toSet())
        assertEquals(15_50L, state.totalCents)
        assertTrue(state.items.all { it.categoryName == "Храна" })
        assertFalse(state.canGoToNextMonth) // no future months
    }

    @Test
    fun `switching to the previous month shows its expenses and allows going back`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.onPreviousMonth()

        val state = viewModel.uiState.value
        assertEquals(lastMonth, state.month)
        assertEquals(99_00L, state.totalCents)
        assertTrue(state.canGoToNextMonth)

        viewModel.onNextMonth()
        viewModel.onNextMonth() // ignored: would be in the future
        assertEquals(thisMonth, viewModel.uiState.value.month)
    }
}
