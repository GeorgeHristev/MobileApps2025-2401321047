package com.example.mobileapps2025_2401321047.data.repository

import android.database.sqlite.SQLiteConstraintException
import com.example.mobileapps2025_2401321047.data.local.dao.ExpenseDao
import com.example.mobileapps2025_2401321047.data.local.entity.Expense
import kotlinx.coroutines.flow.Flow
import java.time.YearMonth
import javax.inject.Inject

/** Result of saving an expense – a duplicate receipt is a normal outcome, not a crash. */
enum class SaveExpenseResult { SAVED, DUPLICATE_RECEIPT }

interface ExpenseRepository {
    fun observeExpenses(): Flow<List<Expense>>
    fun observeExpensesIn(month: YearMonth): Flow<List<Expense>>
    fun observeExpense(id: Long): Flow<Expense?>

    /** Id of the expense that already uses this scanned receipt, or null. */
    suspend fun findExpenseIdByReceipt(qrReceiptId: String): Long?

    suspend fun saveExpense(expense: Expense): SaveExpenseResult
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

    override suspend fun findExpenseIdByReceipt(qrReceiptId: String): Long? = dao.findIdByQrReceiptId(qrReceiptId)

    override suspend fun saveExpense(expense: Expense): SaveExpenseResult {
        require(expense.amountCents > 0) { "Expense amount must be positive" }
        val receiptId = expense.qrReceiptId
        // Check first, so the user gets a clear message instead of a database error.
        if (receiptId != null) {
            val ownerId = dao.findIdByQrReceiptId(receiptId)
            if (ownerId != null && ownerId != expense.id) return SaveExpenseResult.DUPLICATE_RECEIPT
        }
        return try {
            dao.upsert(expense)
            SaveExpenseResult.SAVED
        } catch (e: SQLiteConstraintException) {
            // The UNIQUE index is the final guarantee (e.g. two saves at the same moment).
            SaveExpenseResult.DUPLICATE_RECEIPT
        }
    }

    override suspend fun deleteExpense(expense: Expense) = dao.delete(expense)
}
