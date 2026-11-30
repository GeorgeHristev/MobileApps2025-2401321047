package com.example.mobileapps2025_2401321047.data.repository

import com.example.mobileapps2025_2401321047.data.local.dao.ExpenseDao
import com.example.mobileapps2025_2401321047.data.local.entity.Expense
import kotlinx.coroutines.flow.Flow
import java.time.YearMonth
import javax.inject.Inject

interface ExpenseRepository {
    fun observeExpenses(): Flow<List<Expense>>
    fun observeExpensesIn(month: YearMonth): Flow<List<Expense>>
    fun observeExpense(id: Long): Flow<Expense?>
    suspend fun saveExpense(expense: Expense)
    suspend fun deleteExpense(expense: Expense)
}

class RoomExpenseRepository @Inject constructor(
    private val dao: ExpenseDao,
) : ExpenseRepository {

    override fun observeExpenses(): Flow<List<Expense>> = dao.observeAll()

    /** Translates "a month" into the first and last epoch day, which the DAO understands. */
    override fun observeExpensesIn(month: YearMonth): Flow<List<Expense>> =
        dao.observeBetween(
            fromEpochDay = month.atDay(1).toEpochDay(),
            toEpochDay = month.atEndOfMonth().toEpochDay(),
        )

    override fun observeExpense(id: Long): Flow<Expense?> = dao.observeById(id)

    override suspend fun saveExpense(expense: Expense) {
        require(expense.amountCents > 0) { "Expense amount must be positive" }
        dao.upsert(expense)
    }

    override suspend fun deleteExpense(expense: Expense) = dao.delete(expense)
}
