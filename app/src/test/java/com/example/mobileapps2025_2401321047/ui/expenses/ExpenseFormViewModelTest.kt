package com.example.mobileapps2025_2401321047.ui.expenses

import androidx.lifecycle.SavedStateHandle
import com.example.mobileapps2025_2401321047.R
import com.example.mobileapps2025_2401321047.data.local.entity.Category
import com.example.mobileapps2025_2401321047.data.local.entity.Expense
import com.example.mobileapps2025_2401321047.domain.ScannedReceipt
import com.example.mobileapps2025_2401321047.testutil.FakeCategoryRepository
import com.example.mobileapps2025_2401321047.testutil.FakeExpenseRepository
import com.example.mobileapps2025_2401321047.testutil.MainDispatcherRule
import com.example.mobileapps2025_2401321047.ui.navigation.ExpenseFormDestination
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseFormViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val food = Category(id = 3, name = "Храна", isEssential = true, monthlyLimitCents = 300_00)
    private val existing = Expense(id = 7, amountCents = 12_50, categoryId = 3, dateEpochDay = 20_000, note = "Пазар")

    private val expenseRepository = FakeExpenseRepository(listOf(existing))
    private val categoryRepository = FakeCategoryRepository(listOf(food))

    private fun createViewModel(id: Long) = ExpenseFormViewModel(
        savedStateHandle = SavedStateHandle(mapOf(ExpenseFormDestination.ARG_ID to id)),
        expenseRepository = expenseRepository,
        categoryRepository = categoryRepository,
    )

    /** uiState is only computed while someone collects it (WhileSubscribed), like the screen does. */
    private fun TestScope.collect(viewModel: ExpenseFormViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
    }

    @Test
    fun `errors are hidden until the first save attempt`() = runTest {
        val viewModel = createViewModel(ExpenseFormDestination.NEW_EXPENSE_ID)
        collect(viewModel)

        assertNull(viewModel.uiState.value.amountError)
        assertNull(viewModel.uiState.value.categoryError)

        viewModel.onSave()

        assertEquals(R.string.error_amount_invalid, viewModel.uiState.value.amountError)
        assertEquals(R.string.error_category_required, viewModel.uiState.value.categoryError)
        assertFalse(viewModel.uiState.value.isFinished)
        assertEquals(1, expenseRepository.expenses.value.size) // nothing new saved
    }

    @Test
    fun `valid new expense is saved in cents and the screen finishes`() = runTest {
        val viewModel = createViewModel(ExpenseFormDestination.NEW_EXPENSE_ID)
        collect(viewModel)

        viewModel.onAmountChange("23,40")
        viewModel.onCategorySelect(food)
        viewModel.onDateSelect(LocalDate.of(2026, 11, 30))
        viewModel.onNoteChange("  ")
        viewModel.onSave()

        val saved = expenseRepository.expenses.value.last()
        assertEquals(23_40L, saved.amountCents)
        assertEquals(food.id, saved.categoryId)
        assertEquals(LocalDate.of(2026, 11, 30).toEpochDay(), saved.dateEpochDay)
        assertNull(saved.note) // blank note is stored as null
        assertTrue(viewModel.uiState.value.isFinished)
    }

    @Test
    fun `editing loads the existing expense into the fields`() = runTest {
        val viewModel = createViewModel(existing.id)
        collect(viewModel)

        val state = viewModel.uiState.value
        assertFalse(state.isNew)
        assertEquals("12,50", state.amountText)
        assertEquals(food, state.selectedCategory)
        assertEquals("Пазар", state.note)
    }

    @Test
    fun `editing updates the same row instead of creating a new one`() = runTest {
        val viewModel = createViewModel(existing.id)
        collect(viewModel)

        viewModel.onAmountChange("15")
        viewModel.onSave()

        assertEquals(1, expenseRepository.expenses.value.size)
        assertEquals(15_00L, expenseRepository.expenses.value.single().amountCents)
    }

    @Test
    fun `unsaved input survives recreation through SavedStateHandle`() = runTest {
        val handle = SavedStateHandle(mapOf(ExpenseFormDestination.ARG_ID to ExpenseFormDestination.NEW_EXPENSE_ID))
        ExpenseFormViewModel(handle, expenseRepository, categoryRepository).onAmountChange("9,99")

        // A new ViewModel with the same handle = what happens after the system kills the process.
        val recreated = ExpenseFormViewModel(handle, expenseRepository, categoryRepository)
        collect(recreated)

        assertEquals("9,99", recreated.uiState.value.amountText)
    }

    private val receipt = ScannedReceipt(
        fiscalDeviceNumber = "DT123456",
        receiptNumber = "0001234",
        date = LocalDate.of(2026, 11, 28),
        time = LocalTime.of(14, 35, 12),
        amountCents = 23_40,
    )

    @Test
    fun `scanned receipt fills amount and date and is saved with its id`() = runTest {
        val viewModel = createViewModel(ExpenseFormDestination.NEW_EXPENSE_ID)
        collect(viewModel)

        viewModel.onReceiptScanned(receipt)

        val state = viewModel.uiState.value
        assertEquals("23,40", state.amountText)
        assertEquals(LocalDate.of(2026, 11, 28), state.date)
        assertEquals("DT123456-0001234", state.qrReceiptId)
        assertEquals(R.string.scan_filled, state.message)
        assertNull(state.selectedCategory) // the user still chooses the category

        viewModel.onCategorySelect(food)
        viewModel.onSave()

        assertEquals("DT123456-0001234", expenseRepository.expenses.value.last().qrReceiptId)
        assertTrue(viewModel.uiState.value.isFinished)
    }

    @Test
    fun `an already saved receipt is rejected with a message, not saved twice`() = runTest {
        expenseRepository.expenses.value += existing.copy(id = 8, qrReceiptId = receipt.qrReceiptId)
        val viewModel = createViewModel(ExpenseFormDestination.NEW_EXPENSE_ID)
        collect(viewModel)

        viewModel.onReceiptScanned(receipt)

        assertEquals(R.string.receipt_duplicate, viewModel.uiState.value.message)
        assertEquals("", viewModel.uiState.value.amountText) // form not filled
        assertNull(viewModel.uiState.value.qrReceiptId)
    }

    @Test
    fun `duplicate receipt at save time shows a message instead of crashing`() = runTest {
        val viewModel = createViewModel(ExpenseFormDestination.NEW_EXPENSE_ID)
        collect(viewModel)
        viewModel.onReceiptScanned(receipt)
        viewModel.onCategorySelect(food)

        // Meanwhile the same receipt gets saved somewhere else.
        expenseRepository.expenses.value += existing.copy(id = 8, qrReceiptId = receipt.qrReceiptId)
        viewModel.onSave()

        assertEquals(R.string.receipt_duplicate, viewModel.uiState.value.message)
        assertFalse(viewModel.uiState.value.isFinished)
        assertEquals(2, expenseRepository.expenses.value.size)
    }

    @Test
    fun `closing the scanner shows a neutral message`() = runTest {
        val viewModel = createViewModel(ExpenseFormDestination.NEW_EXPENSE_ID)
        collect(viewModel)

        viewModel.onReceiptScanned(null)

        assertEquals(R.string.scan_cancelled, viewModel.uiState.value.message)
    }

    @Test
    fun `confirmed delete removes the expense`() = runTest {
        val viewModel = createViewModel(existing.id)
        collect(viewModel)

        viewModel.onDeleteConfirmed()

        assertTrue(expenseRepository.expenses.value.isEmpty())
        assertTrue(viewModel.uiState.value.isFinished)
    }
}
