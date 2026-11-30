package com.example.mobileapps2025_2401321047.ui.profile

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileapps2025_2401321047.R
import com.example.mobileapps2025_2401321047.data.local.entity.Category
import com.example.mobileapps2025_2401321047.data.local.entity.UserProfile
import com.example.mobileapps2025_2401321047.data.repository.CategoryRepository
import com.example.mobileapps2025_2401321047.data.repository.ProfileRepository
import com.example.mobileapps2025_2401321047.domain.Money
import com.example.mobileapps2025_2401321047.domain.model.SavingMode
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Error and message fields hold string resource IDs (R.string.*); null = none. */
data class ProfileUiState(
    val isLoading: Boolean = true,
    val ageText: String = "",
    val ageError: Int? = null,
    val incomeText: String = "",
    val incomeError: Int? = null,
    val savingsText: String = "",
    val savingsError: Int? = null,
    val savingMode: SavingMode = SavingMode.NORMAL,
    val emergencyMonths: Int = 3,
    val categories: List<Category> = emptyList(),
    /** null = the category dialog is closed. */
    val categoryEditor: CategoryEditorState? = null,
    /** One-time message for the snackbar. */
    val message: Int? = null,
)

data class CategoryEditorState(
    val isNew: Boolean,
    val name: String,
    val isEssential: Boolean,
    val limitText: String,
    val nameError: Int?,
    val limitError: Int?,
)

/**
 * Профил: edits the profile and creates/edits/deletes categories.
 * Unsaved input (profile fields and the open category dialog) lives in SavedStateHandle.
 */
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val profileRepository: ProfileRepository,
    private val categoryRepository: CategoryRepository,
) : ViewModel() {

    private val message = MutableStateFlow<Int?>(null)

    private data class ProfileInput(
        val age: String,
        val income: String,
        val savings: String,
        val mode: String,
        val emergencyMonths: Int,
    )

    private val profileInput = combine(
        savedStateHandle.getStateFlow(KEY_AGE, ""),
        savedStateHandle.getStateFlow(KEY_INCOME, ""),
        savedStateHandle.getStateFlow(KEY_SAVINGS, ""),
        savedStateHandle.getStateFlow(KEY_MODE, SavingMode.NORMAL.name), // enum stored by name
        savedStateHandle.getStateFlow(KEY_EMERGENCY, 3),
        ::ProfileInput,
    )

    private val categoryEditor = combine(
        savedStateHandle.getStateFlow(KEY_EDIT_ID, EDITOR_CLOSED),
        savedStateHandle.getStateFlow(KEY_EDIT_NAME, ""),
        savedStateHandle.getStateFlow(KEY_EDIT_ESSENTIAL, false),
        savedStateHandle.getStateFlow(KEY_EDIT_LIMIT, ""),
        savedStateHandle.getStateFlow(KEY_EDIT_SHOW_ERRORS, false),
    ) { id, name, essential, limit, showErrors ->
        if (id == EDITOR_CLOSED) {
            null
        } else {
            CategoryEditorState(
                isNew = id == NEW_CATEGORY,
                name = name,
                isEssential = essential,
                limitText = limit,
                nameError = if (showErrors) nameError(name) else null,
                limitError = if (showErrors) limitError(limit) else null,
            )
        }
    }

    private val loadedAndErrors = combine(
        savedStateHandle.getStateFlow(KEY_LOADED, false),
        savedStateHandle.getStateFlow(KEY_SHOW_ERRORS, false),
    ) { loaded, showErrors -> loaded to showErrors }

    val uiState: StateFlow<ProfileUiState> = combine(
        profileInput,
        loadedAndErrors,
        categoryEditor,
        categoryRepository.observeCategories(),
        message,
    ) { input, (loaded, showErrors), editor, categories, message ->
        ProfileUiState(
            isLoading = !loaded,
            ageText = input.age,
            ageError = if (showErrors) ageError(input.age) else null,
            incomeText = input.income,
            incomeError = if (showErrors) incomeError(input.income) else null,
            savingsText = input.savings,
            savingsError = if (showErrors) savingsError(input.savings) else null,
            savingMode = SavingMode.valueOf(input.mode),
            emergencyMonths = input.emergencyMonths,
            categories = categories,
            categoryEditor = editor,
            message = message,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    init {
        // Fill the fields from the DB only once (not again after process death – see ExpenseFormViewModel).
        if (savedStateHandle.get<Boolean>(KEY_LOADED) != true) {
            viewModelScope.launch {
                // filterNotNull: on the very first start the demo data may still be being inserted.
                val profile = profileRepository.observeProfile().filterNotNull().first()
                savedStateHandle[KEY_AGE] = profile.age.toString()
                savedStateHandle[KEY_INCOME] = Money.toInputText(profile.monthlyIncomeCents)
                savedStateHandle[KEY_SAVINGS] = Money.toInputText(profile.currentSavingsCents)
                savedStateHandle[KEY_MODE] = profile.savingMode.name
                savedStateHandle[KEY_EMERGENCY] = profile.emergencyMonths
                savedStateHandle[KEY_LOADED] = true
            }
        }
    }

    // ---------- Profile ----------

    fun onAgeChange(text: String) {
        savedStateHandle[KEY_AGE] = text
    }

    fun onIncomeChange(text: String) {
        savedStateHandle[KEY_INCOME] = text
    }

    fun onSavingsChange(text: String) {
        savedStateHandle[KEY_SAVINGS] = text
    }

    fun onSavingModeSelect(mode: SavingMode) {
        savedStateHandle[KEY_MODE] = mode.name
    }

    fun onEmergencyMonthsSelect(months: Int) {
        savedStateHandle[KEY_EMERGENCY] = months
    }

    fun onSaveProfile() {
        savedStateHandle[KEY_SHOW_ERRORS] = true
        val age = validAge(savedStateHandle[KEY_AGE] ?: "")
        val income = validIncomeCents(savedStateHandle[KEY_INCOME] ?: "")
        val savings = Money.parseToCents(savedStateHandle[KEY_SAVINGS] ?: "")
        // Any invalid field → stop; the errors are now visible under the fields.
        if (age == null || income == null || savings == null) return

        viewModelScope.launch {
            profileRepository.saveProfile(
                UserProfile(
                    age = age,
                    monthlyIncomeCents = income,
                    currentSavingsCents = savings,
                    savingMode = SavingMode.valueOf(savedStateHandle[KEY_MODE] ?: SavingMode.NORMAL.name),
                    emergencyMonths = savedStateHandle[KEY_EMERGENCY] ?: 3,
                ),
            )
            message.value = R.string.profile_saved
        }
    }

    // ---------- Categories ----------

    fun onAddCategory() = openEditor(NEW_CATEGORY, name = "", isEssential = false, limitText = "")

    fun onEditCategory(category: Category) = openEditor(
        id = category.id,
        name = category.name,
        isEssential = category.isEssential,
        limitText = category.monthlyLimitCents?.let(Money::toInputText).orEmpty(),
    )

    private fun openEditor(id: Long, name: String, isEssential: Boolean, limitText: String) {
        savedStateHandle[KEY_EDIT_NAME] = name
        savedStateHandle[KEY_EDIT_ESSENTIAL] = isEssential
        savedStateHandle[KEY_EDIT_LIMIT] = limitText
        savedStateHandle[KEY_EDIT_SHOW_ERRORS] = false
        savedStateHandle[KEY_EDIT_ID] = id // last: opens the dialog with the values above already set
    }

    fun onEditorNameChange(text: String) {
        savedStateHandle[KEY_EDIT_NAME] = text
    }

    fun onEditorEssentialChange(isEssential: Boolean) {
        savedStateHandle[KEY_EDIT_ESSENTIAL] = isEssential
    }

    fun onEditorLimitChange(text: String) {
        savedStateHandle[KEY_EDIT_LIMIT] = text
    }

    fun onEditorDismiss() {
        savedStateHandle[KEY_EDIT_ID] = EDITOR_CLOSED
    }

    fun onEditorSave() {
        savedStateHandle[KEY_EDIT_SHOW_ERRORS] = true
        val name = (savedStateHandle.get<String>(KEY_EDIT_NAME) ?: "").trim()
        val limitText = savedStateHandle.get<String>(KEY_EDIT_LIMIT) ?: ""
        if (nameError(name) != null || limitError(limitText) != null) return

        val category = Category(
            id = savedStateHandle[KEY_EDIT_ID] ?: NEW_CATEGORY,
            name = name,
            isEssential = savedStateHandle[KEY_EDIT_ESSENTIAL] ?: false,
            monthlyLimitCents = Money.parseToCents(limitText), // blank → null = no limit
        )
        viewModelScope.launch {
            categoryRepository.saveCategory(category)
            onEditorDismiss()
            message.value = R.string.category_saved
        }
    }

    fun onEditorDelete() {
        val id: Long = savedStateHandle[KEY_EDIT_ID] ?: return
        viewModelScope.launch {
            val category = categoryRepository.observeCategory(id).first() ?: return@launch
            val deleted = categoryRepository.deleteCategory(category)
            // Close the dialog either way, otherwise it would hide the snackbar message.
            onEditorDismiss()
            message.value = if (deleted) R.string.category_deleted else R.string.category_in_use
        }
    }

    fun onMessageShown() {
        message.value = null
    }

    companion object {
        private const val KEY_AGE = "age"
        private const val KEY_INCOME = "income"
        private const val KEY_SAVINGS = "savings"
        private const val KEY_MODE = "savingMode"
        private const val KEY_EMERGENCY = "emergencyMonths"
        private const val KEY_LOADED = "loaded"
        private const val KEY_SHOW_ERRORS = "showErrors"
        private const val KEY_EDIT_ID = "editCategoryId"
        private const val KEY_EDIT_NAME = "editCategoryName"
        private const val KEY_EDIT_ESSENTIAL = "editCategoryEssential"
        private const val KEY_EDIT_LIMIT = "editCategoryLimit"
        private const val KEY_EDIT_SHOW_ERRORS = "editCategoryShowErrors"

        private const val EDITOR_CLOSED = -1L
        private const val NEW_CATEGORY = 0L
        private val AGE_RANGE = 14..120

        fun validAge(text: String): Int? = text.trim().toIntOrNull()?.takeIf { it in AGE_RANGE }

        fun validIncomeCents(text: String): Long? = Money.parseToCents(text)?.takeIf { it > 0 }

        fun ageError(text: String): Int? = if (validAge(text) == null) R.string.error_age else null

        fun incomeError(text: String): Int? =
            if (validIncomeCents(text) == null) R.string.error_amount_invalid else null

        fun savingsError(text: String): Int? = if (Money.parseToCents(text) == null) R.string.error_savings else null

        fun nameError(text: String): Int? = if (text.isBlank()) R.string.error_name_required else null

        /** The limit is optional: empty is OK, otherwise it must be a valid amount. */
        fun limitError(text: String): Int? =
            if (text.isNotBlank() && Money.parseToCents(text) == null) R.string.error_limit_invalid else null
    }
}
