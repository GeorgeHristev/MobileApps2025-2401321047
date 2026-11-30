package com.example.mobileapps2025_2401321047.ui.expenses

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileapps2025_2401321047.R
import com.example.mobileapps2025_2401321047.data.local.entity.Category
import com.example.mobileapps2025_2401321047.data.local.entity.Expense
import com.example.mobileapps2025_2401321047.data.repository.CategoryRepository
import com.example.mobileapps2025_2401321047.data.repository.ExpenseRepository
import com.example.mobileapps2025_2401321047.data.repository.SaveExpenseResult
import com.example.mobileapps2025_2401321047.domain.Money
import com.example.mobileapps2025_2401321047.domain.ScannedReceipt
import com.example.mobileapps2025_2401321047.ui.navigation.ExpenseFormDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

/** Error and message fields hold string resource IDs (R.string.*); null = none. */
data class ExpenseFormUiState(
    val isNew: Boolean = true,
    val isLoading: Boolean = true,
    val amountText: String = "",
    val amountError: Int? = null,
    val categories: List<Category> = emptyList(),
    val selectedCategory: Category? = null,
    val categoryError: Int? = null,
    val date: LocalDate = LocalDate.now(),
    val note: String = "",
    /** Id of the scanned receipt this expense comes from (null = entered manually). */
    val qrReceiptId: String? = null,
    /** Result of the last scan / save attempt, e.g. "receipt already saved". */
    val message: Int? = null,
    /** true after save/delete → the screen closes itself. */
    val isFinished: Boolean = false,
)

/**
 * Add / edit / delete one expense.
 *
 * Everything the user types (and the scanned receipt id) is written to [SavedStateHandle],
 * so unsaved input survives rotation AND the system killing the app in the background.
 * The UI state is then built from those saved values + the categories from Room.
 */
@HiltViewModel
class ExpenseFormViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository,
) : ViewModel() {

    // Navigation puts the route argument "id" into the SavedStateHandle automatically.
    private val expenseId: Long =
        savedStateHandle[ExpenseFormDestination.ARG_ID] ?: ExpenseFormDestination.NEW_EXPENSE_ID
    private val isNew = expenseId == ExpenseFormDestination.NEW_EXPENSE_ID

    private val isFinished = MutableStateFlow(false)
    private val message = MutableStateFlow<Int?>(null)

    private data class Input(val amountText: String, val categoryId: Long, val dateEpochDay: Long, val note: String)

    private data class Extras(val qrReceiptId: String?, val message: Int?, val finished: Boolean)

    private val input = combine(
        savedStateHandle.getStateFlow(KEY_AMOUNT, ""),
        savedStateHandle.getStateFlow(KEY_CATEGORY_ID, NO_CATEGORY),
        savedStateHandle.getStateFlow(KEY_DATE, LocalDate.now().toEpochDay()),
        savedStateHandle.getStateFlow(KEY_NOTE, ""),
        ::Input,
    )

    private val extras = combine(
        savedStateHandle.getStateFlow<String?>(KEY_QR_ID, null),
        message,
        isFinished,
        ::Extras,
    )

    val uiState: StateFlow<ExpenseFormUiState> = combine(
        input,
        savedStateHandle.getStateFlow(KEY_LOADED, false),
        savedStateHandle.getStateFlow(KEY_SHOW_ERRORS, false),
        categoryRepository.observeCategories(),
        extras,
    ) { input, loaded, showErrors, categories, extras ->
        val selected = categories.firstOrNull { it.id == input.categoryId }
        ExpenseFormUiState(
            isNew = isNew,
            isLoading = !loaded,
            amountText = input.amountText,
            // Errors appear only after the first "Save" click, not while the user is still typing.
            amountError = if (showErrors) amountError(input.amountText) else null,
            categories = categories,
            selectedCategory = selected,
            categoryError = if (showErrors && selected == null) R.string.error_category_required else null,
            date = LocalDate.ofEpochDay(input.dateEpochDay),
            note = input.note,
            qrReceiptId = extras.qrReceiptId,
            message = extras.message,
            isFinished = extras.finished,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExpenseFormUiState(isNew = isNew))

    init {
        // Load the existing expense only once. After process death KEY_LOADED is already true
        // and the user's unsaved edits are restored instead of being overwritten from the DB.
        if (savedStateHandle.get<Boolean>(KEY_LOADED) != true) {
            if (isNew) {
                savedStateHandle[KEY_LOADED] = true
            } else {
                viewModelScope.launch { loadExpense() }
            }
        }
    }

    private suspend fun loadExpense() {
        val expense = expenseRepository.observeExpense(expenseId).first()
        if (expense == null) { // e.g. deleted meanwhile
            isFinished.value = true
            return
        }
        savedStateHandle[KEY_AMOUNT] = Money.toInputText(expense.amountCents)
        savedStateHandle[KEY_CATEGORY_ID] = expense.categoryId
        savedStateHandle[KEY_DATE] = expense.dateEpochDay
        savedStateHandle[KEY_NOTE] = expense.note.orEmpty()
        savedStateHandle[KEY_QR_ID] = expense.qrReceiptId
        savedStateHandle[KEY_LOADED] = true
    }

    fun onAmountChange(text: String) {
        savedStateHandle[KEY_AMOUNT] = text
    }

    fun onCategorySelect(category: Category) {
        savedStateHandle[KEY_CATEGORY_ID] = category.id
    }

    fun onDateSelect(date: LocalDate) {
        savedStateHandle[KEY_DATE] = date.toEpochDay()
    }

    fun onNoteChange(text: String) {
        savedStateHandle[KEY_NOTE] = text
    }

    /**
     * Result from ScannerActivity. null = the user closed the scanner.
     * A receipt that is already saved (as another expense) is rejected with a message;
     * otherwise amount and date are filled in and the user only picks the category.
     */
    fun onReceiptScanned(receipt: ScannedReceipt?) {
        if (receipt == null) {
            message.value = R.string.scan_cancelled
            return
        }
        viewModelScope.launch {
            val ownerId = expenseRepository.findExpenseIdByReceipt(receipt.qrReceiptId)
            if (ownerId != null && ownerId != expenseId) {
                message.value = R.string.receipt_duplicate
                return@launch
            }
            savedStateHandle[KEY_AMOUNT] = Money.toInputText(receipt.amountCents)
            savedStateHandle[KEY_DATE] = receipt.date.toEpochDay()
            savedStateHandle[KEY_QR_ID] = receipt.qrReceiptId
            message.value = R.string.scan_filled
        }
    }

    fun onSave() {
        savedStateHandle[KEY_SHOW_ERRORS] = true
        val amountCents = validAmountCents(savedStateHandle[KEY_AMOUNT] ?: "") ?: return
        val categoryId: Long = savedStateHandle[KEY_CATEGORY_ID] ?: NO_CATEGORY

        viewModelScope.launch {
            val categoryExists = categoryRepository.observeCategories().first().any { it.id == categoryId }
            if (!categoryExists) return@launch

            // Keep the photo, which this form does not edit.
            val existing = if (isNew) null else expenseRepository.observeExpense(expenseId).first()
            val result = expenseRepository.saveExpense(
                Expense(
                    id = existing?.id ?: 0,
                    amountCents = amountCents,
                    categoryId = categoryId,
                    dateEpochDay = savedStateHandle[KEY_DATE] ?: LocalDate.now().toEpochDay(),
                    note = savedStateHandle.get<String>(KEY_NOTE)?.trim()?.ifEmpty { null },
                    qrReceiptId = savedStateHandle[KEY_QR_ID],
                    photoPath = existing?.photoPath,
                ),
            )
            when (result) {
                SaveExpenseResult.SAVED -> isFinished.value = true
                SaveExpenseResult.DUPLICATE_RECEIPT -> message.value = R.string.receipt_duplicate
            }
        }
    }

    /** Called after the user confirmed the deletion in the dialog. */
    fun onDeleteConfirmed() {
        if (isNew) return
        viewModelScope.launch {
            expenseRepository.observeExpense(expenseId).first()?.let { expenseRepository.deleteExpense(it) }
            isFinished.value = true
        }
    }

    companion object {
        private const val KEY_AMOUNT = "amount"
        private const val KEY_CATEGORY_ID = "categoryId"
        private const val KEY_DATE = "dateEpochDay"
        private const val KEY_NOTE = "note"
        private const val KEY_QR_ID = "qrReceiptId"
        private const val KEY_LOADED = "loaded"
        private const val KEY_SHOW_ERRORS = "showErrors"
        private const val NO_CATEGORY = 0L

        /** Amount must be a valid number greater than 0; returns cents or null. */
        fun validAmountCents(text: String): Long? = Money.parseToCents(text)?.takeIf { it > 0 }

        fun amountError(text: String): Int? =
            if (validAmountCents(text) == null) R.string.error_amount_invalid else null
    }
}
