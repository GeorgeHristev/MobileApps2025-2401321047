package com.example.mobileapps2025_2401321047.ui.goal

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileapps2025_2401321047.R
import com.example.mobileapps2025_2401321047.data.local.entity.Goal
import com.example.mobileapps2025_2401321047.data.repository.GoalRepository
import com.example.mobileapps2025_2401321047.domain.Money
import com.example.mobileapps2025_2401321047.domain.SUPPORTED_CURRENCIES
import com.example.mobileapps2025_2401321047.domain.model.BucketType
import com.example.mobileapps2025_2401321047.domain.moveItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Error and message fields hold string resource IDs (R.string.*); null = none. */
data class GoalUiState(
    val isLoading: Boolean = true,
    val name: String = "",
    val nameError: Int? = null,
    val amountText: String = "",
    val amountError: Int? = null,
    val currency: String = "EUR",
    val currencies: List<String> = SUPPORTED_CURRENCIES,
    /** Bucket types in allocation order; index 0 = filled first. */
    val priorityOrder: List<BucketType> = emptyList(),
    val message: Int? = null,
)

/**
 * Цел: edits the goal (name, amount, currency) and the allocation order of savings.
 * The goal fields are unsaved input → SavedStateHandle. The order is saved to Room immediately
 * on every arrow click, so it is simply read from the repository.
 */
@HiltViewModel
class GoalViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val goalRepository: GoalRepository,
) : ViewModel() {

    private val message = MutableStateFlow<Int?>(null)

    private data class Input(
        val name: String,
        val amount: String,
        val currency: String,
        val loaded: Boolean,
        val showErrors: Boolean,
    )

    private val input = combine(
        savedStateHandle.getStateFlow(KEY_NAME, ""),
        savedStateHandle.getStateFlow(KEY_AMOUNT, ""),
        savedStateHandle.getStateFlow(KEY_CURRENCY, "EUR"),
        savedStateHandle.getStateFlow(KEY_LOADED, false),
        savedStateHandle.getStateFlow(KEY_SHOW_ERRORS, false),
        ::Input,
    )

    val uiState: StateFlow<GoalUiState> = combine(
        input,
        goalRepository.observePriorityOrder(),
        message,
    ) { input, order, message ->
        GoalUiState(
            isLoading = !input.loaded,
            name = input.name,
            nameError = if (input.showErrors && input.name.isBlank()) R.string.error_name_required else null,
            amountText = input.amount,
            amountError = if (input.showErrors) amountError(input.amount) else null,
            currency = input.currency,
            priorityOrder = order,
            message = message,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GoalUiState())

    init {
        if (savedStateHandle.get<Boolean>(KEY_LOADED) != true) {
            viewModelScope.launch {
                // filterNotNull: on the very first start the demo goal may still be being inserted.
                val goal = goalRepository.observeGoal().filterNotNull().first()
                savedStateHandle[KEY_GOAL_ID] = goal.id
                savedStateHandle[KEY_NAME] = goal.name
                savedStateHandle[KEY_AMOUNT] = Money.toInputText(goal.targetAmountCents)
                savedStateHandle[KEY_CURRENCY] = goal.currency
                savedStateHandle[KEY_LOADED] = true
            }
        }
    }

    fun onNameChange(text: String) {
        savedStateHandle[KEY_NAME] = text
    }

    fun onAmountChange(text: String) {
        savedStateHandle[KEY_AMOUNT] = text
    }

    fun onCurrencySelect(currency: String) {
        savedStateHandle[KEY_CURRENCY] = currency
    }

    fun onSaveGoal() {
        savedStateHandle[KEY_SHOW_ERRORS] = true
        val name = (savedStateHandle.get<String>(KEY_NAME) ?: "").trim()
        val amountCents = validAmountCents(savedStateHandle[KEY_AMOUNT] ?: "")
        if (name.isEmpty() || amountCents == null) return

        viewModelScope.launch {
            goalRepository.saveGoal(
                Goal(
                    id = savedStateHandle[KEY_GOAL_ID] ?: 0,
                    name = name,
                    targetAmountCents = amountCents,
                    currency = savedStateHandle[KEY_CURRENCY] ?: "EUR",
                ),
            )
            message.value = R.string.goal_saved
        }
    }

    /** [direction] = -1 (up) or +1 (down). The new order is saved right away. */
    fun onMoveBucket(index: Int, direction: Int) {
        viewModelScope.launch {
            val current = goalRepository.observePriorityOrder().first()
            val reordered = current.moveItem(index, direction)
            if (reordered != current) goalRepository.savePriorityOrder(reordered)
        }
    }

    fun onMessageShown() {
        message.value = null
    }

    companion object {
        private const val KEY_GOAL_ID = "goalId"
        private const val KEY_NAME = "name"
        private const val KEY_AMOUNT = "amount"
        private const val KEY_CURRENCY = "currency"
        private const val KEY_LOADED = "loaded"
        private const val KEY_SHOW_ERRORS = "showErrors"

        fun validAmountCents(text: String): Long? = Money.parseToCents(text)?.takeIf { it > 0 }

        fun amountError(text: String): Int? =
            if (validAmountCents(text) == null) R.string.error_amount_invalid else null
    }
}
