package com.example.mobileapps2025_2401321047.testutil

import com.example.mobileapps2025_2401321047.data.local.entity.Category
import com.example.mobileapps2025_2401321047.data.local.entity.Expense
import com.example.mobileapps2025_2401321047.data.repository.CategoryRepository
import com.example.mobileapps2025_2401321047.data.repository.ExpenseRepository
import com.example.mobileapps2025_2401321047.data.repository.SaveExpenseResult
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Fakes = small in-memory implementations of the repository interfaces.
 * They behave like the real ones (Flow re-emits on change), but without Room or Android.
 */
class FakeExpenseRepository(initial: List<Expense> = emptyList()) : ExpenseRepository {
    val expenses = MutableStateFlow(initial)

    override fun observeExpenses(): Flow<List<Expense>> = expenses

    override fun observeExpensesIn(month: YearMonth): Flow<List<Expense>> =
        expenses.map { list -> list.filter { YearMonth.from(LocalDate.ofEpochDay(it.dateEpochDay)) == month } }

    override fun observeExpense(id: Long): Flow<Expense?> = expenses.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun findExpenseIdByReceipt(qrReceiptId: String): Long? =
        expenses.value.firstOrNull { it.qrReceiptId == qrReceiptId }?.id

    /** Same rule as the UNIQUE index in Room: one receipt can belong to only one expense. */
    override suspend fun saveExpense(expense: Expense): SaveExpenseResult {
        val receiptId = expense.qrReceiptId
        if (receiptId != null) {
            val ownerId = findExpenseIdByReceipt(receiptId)
            if (ownerId != null && ownerId != expense.id) return SaveExpenseResult.DUPLICATE_RECEIPT
        }
        saveWithoutChecks(expense)
        return SaveExpenseResult.SAVED
    }

    private fun saveWithoutChecks(expense: Expense) {
        expenses.update { list ->
            if (expense.id == 0L) {
                list + expense.copy(id = (list.maxOfOrNull { it.id } ?: 0) + 1)
            } else {
                list.map { if (it.id == expense.id) expense else it }
            }
        }
    }

    override suspend fun deleteExpense(expense: Expense) {
        expenses.update { list -> list.filterNot { it.id == expense.id } }
    }
}

class FakeCategoryRepository(initial: List<Category> = emptyList()) : CategoryRepository {
    val categories = MutableStateFlow(initial)

    override fun observeCategories(): Flow<List<Category>> = categories

    override fun observeCategory(id: Long): Flow<Category?> = categories.map { list ->
        list.firstOrNull { it.id == id }
    }

    override suspend fun saveCategory(category: Category) {
        categories.update { list -> list.filterNot { it.id == category.id } + category }
    }

    override suspend fun deleteCategory(category: Category): Boolean {
        categories.update { list -> list.filterNot { it.id == category.id } }
        return true
    }
}
