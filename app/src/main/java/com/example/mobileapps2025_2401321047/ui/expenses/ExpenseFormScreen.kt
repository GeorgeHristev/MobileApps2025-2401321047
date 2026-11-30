package com.example.mobileapps2025_2401321047.ui.expenses

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mobileapps2025_2401321047.R
import com.example.mobileapps2025_2401321047.data.local.entity.Category
import com.example.mobileapps2025_2401321047.scanner.ScanReceiptContract
import com.example.mobileapps2025_2401321047.ui.components.AmountField
import com.example.mobileapps2025_2401321047.ui.components.ClickableField
import com.example.mobileapps2025_2401321047.ui.components.DropdownField
import com.example.mobileapps2025_2401321047.ui.components.toDisplayText
import java.time.LocalDate

/** Result of the last receipt scan, shown under the scan button. */
sealed interface ScanFeedback {
    data object None : ScanFeedback

    data object Cancelled : ScanFeedback

    data class Scanned(val qrText: String) : ScanFeedback
}

private const val MILLIS_PER_DAY = 24L * 60 * 60 * 1000

/** Stateful wrapper: ViewModel + ScannerActivity launcher → stateless [ExpenseFormScreen]. */
@Composable
fun ExpenseFormRoute(
    onDone: () -> Unit,
    viewModel: ExpenseFormViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // After a successful save/delete, leave the screen exactly once.
    LaunchedEffect(uiState.isFinished) {
        if (uiState.isFinished) onDone()
    }

    // Temporary until the real scanner exists; then the result will fill the form via the ViewModel.
    var scannedText by rememberSaveable { mutableStateOf<String?>(null) }
    var scanCancelled by rememberSaveable { mutableStateOf(false) }
    val scanLauncher = rememberLauncherForActivityResult(ScanReceiptContract()) { qrText ->
        scannedText = qrText
        scanCancelled = qrText == null
    }
    val scanFeedback = when {
        scannedText != null -> ScanFeedback.Scanned(scannedText.orEmpty())
        scanCancelled -> ScanFeedback.Cancelled
        else -> ScanFeedback.None
    }

    ExpenseFormScreen(
        uiState = uiState,
        scanFeedback = scanFeedback,
        onAmountChange = viewModel::onAmountChange,
        onCategorySelect = viewModel::onCategorySelect,
        onDateSelect = viewModel::onDateSelect,
        onNoteChange = viewModel::onNoteChange,
        onSave = viewModel::onSave,
        onDeleteConfirmed = viewModel::onDeleteConfirmed,
        onScanReceipt = { scanLauncher.launch(Unit) },
        onBack = onDone,
    )
}

/** Add/edit expense form. Stateless: data in, events out. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseFormScreen(
    uiState: ExpenseFormUiState,
    scanFeedback: ScanFeedback,
    onAmountChange: (String) -> Unit,
    onCategorySelect: (Category) -> Unit,
    onDateSelect: (LocalDate) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
    onDeleteConfirmed: () -> Unit,
    onScanReceipt: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Which dialog is open is pure UI state → rememberSaveable (survives rotation).
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(if (uiState.isNew) R.string.expense_new_title else R.string.expense_edit_title))
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_arrow_back), stringResource(R.string.navigate_back))
                    }
                },
                actions = {
                    if (!uiState.isNew) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(painterResource(R.drawable.ic_delete), stringResource(R.string.delete_expense))
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AmountField(
                value = uiState.amountText,
                onValueChange = onAmountChange,
                label = stringResource(R.string.field_amount_eur),
                errorText = uiState.amountError?.let { stringResource(it) },
            )
            DropdownField(
                value = uiState.selectedCategory?.name.orEmpty(),
                label = stringResource(R.string.field_category),
                options = uiState.categories,
                optionLabel = { it.name },
                onSelect = onCategorySelect,
                errorText = uiState.categoryError?.let { stringResource(it) },
                modifier = Modifier.fillMaxWidth(),
            )
            ClickableField(
                value = uiState.date.toDisplayText(),
                label = stringResource(R.string.field_date),
                onClick = { showDatePicker = true },
                trailingIcon = R.drawable.ic_calendar,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = uiState.note,
                onValueChange = onNoteChange,
                label = { Text(stringResource(R.string.field_note)) },
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedButton(onClick = onScanReceipt, modifier = Modifier.fillMaxWidth()) {
                Icon(
                    painter = painterResource(R.drawable.ic_scan),
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.IconSize),
                )
                Text(
                    text = stringResource(R.string.scan_receipt),
                    modifier = Modifier.padding(start = ButtonDefaults.IconSpacing),
                )
            }
            val feedbackText = when (scanFeedback) {
                ScanFeedback.None -> null
                ScanFeedback.Cancelled -> stringResource(R.string.scan_cancelled)
                is ScanFeedback.Scanned -> stringResource(R.string.scan_result, scanFeedback.qrText)
            }
            if (feedbackText != null) {
                Text(
                    text = feedbackText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Button(onClick = onSave, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Text(stringResource(R.string.save))
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.delete_expense_title)) },
            text = { Text(stringResource(R.string.delete_expense_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteConfirmed()
                    },
                ) {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }

    if (showDatePicker) {
        // DatePicker works with UTC milliseconds; epochDay × millis-per-day converts exactly.
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = uiState.date.toEpochDay() * MILLIS_PER_DAY)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { onDateSelect(LocalDate.ofEpochDay(it / MILLIS_PER_DAY)) }
                        showDatePicker = false
                    },
                ) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.cancel)) }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}
