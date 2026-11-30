package com.example.mobileapps2025_2401321047.ui.profile

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mobileapps2025_2401321047.R
import com.example.mobileapps2025_2401321047.data.local.entity.Category
import com.example.mobileapps2025_2401321047.data.local.entity.UserProfile
import com.example.mobileapps2025_2401321047.domain.Money
import com.example.mobileapps2025_2401321047.domain.model.SavingMode
import com.example.mobileapps2025_2401321047.ui.components.AmountField

@Composable
fun ProfileRoute(viewModel: ProfileViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ProfileScreen(
        uiState = uiState,
        actions = ProfileActions(
            onAgeChange = viewModel::onAgeChange,
            onIncomeChange = viewModel::onIncomeChange,
            onSavingsChange = viewModel::onSavingsChange,
            onSavingModeSelect = viewModel::onSavingModeSelect,
            onEmergencyMonthsSelect = viewModel::onEmergencyMonthsSelect,
            onSaveProfile = viewModel::onSaveProfile,
            onAddCategory = viewModel::onAddCategory,
            onEditCategory = viewModel::onEditCategory,
            onEditorNameChange = viewModel::onEditorNameChange,
            onEditorEssentialChange = viewModel::onEditorEssentialChange,
            onEditorLimitChange = viewModel::onEditorLimitChange,
            onEditorSave = viewModel::onEditorSave,
            onEditorDelete = viewModel::onEditorDelete,
            onEditorDismiss = viewModel::onEditorDismiss,
            onMessageShown = viewModel::onMessageShown,
        ),
    )
}

/** All callbacks of the screen grouped in one object, so the function does not take 15 parameters. */
data class ProfileActions(
    val onAgeChange: (String) -> Unit,
    val onIncomeChange: (String) -> Unit,
    val onSavingsChange: (String) -> Unit,
    val onSavingModeSelect: (SavingMode) -> Unit,
    val onEmergencyMonthsSelect: (Int) -> Unit,
    val onSaveProfile: () -> Unit,
    val onAddCategory: () -> Unit,
    val onEditCategory: (Category) -> Unit,
    val onEditorNameChange: (String) -> Unit,
    val onEditorEssentialChange: (Boolean) -> Unit,
    val onEditorLimitChange: (String) -> Unit,
    val onEditorSave: () -> Unit,
    val onEditorDelete: () -> Unit,
    val onEditorDismiss: () -> Unit,
    val onMessageShown: () -> Unit,
)

@StringRes
private fun SavingMode.labelRes(): Int = when (this) {
    SavingMode.STRICT -> R.string.saving_mode_strict
    SavingMode.NORMAL -> R.string.saving_mode_normal
    SavingMode.LEISURE -> R.string.saving_mode_leisure
}

@StringRes
private fun SavingMode.descriptionRes(): Int = when (this) {
    SavingMode.STRICT -> R.string.saving_mode_strict_description
    SavingMode.NORMAL -> R.string.saving_mode_normal_description
    SavingMode.LEISURE -> R.string.saving_mode_leisure_description
}

/** Профил: personal data + list of categories. Stateless. */
@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    actions: ProfileActions,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val messageText = uiState.message?.let { stringResource(it) }
    LaunchedEffect(messageText) {
        if (messageText != null) {
            snackbarHostState.showSnackbar(messageText)
            actions.onMessageShown()
        }
    }

    Scaffold(modifier = modifier, snackbarHost = { SnackbarHost(snackbarHostState) }) { innerPadding ->
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item { PersonalDataSection(uiState, actions) }
            item { HorizontalDivider(Modifier.padding(vertical = 8.dp)) }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SectionTitle(R.string.categories_title, Modifier.weight(1f))
                    TextButton(onClick = actions.onAddCategory) { Text(stringResource(R.string.add_category)) }
                }
            }
            items(uiState.categories, key = { it.id }) { category ->
                CategoryRow(category = category, onClick = { actions.onEditCategory(category) })
            }
        }
    }

    uiState.categoryEditor?.let { editor -> CategoryEditorDialog(editor, actions) }
}

@Composable
private fun SectionTitle(@StringRes title: Int, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(title),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier,
    )
}

@Composable
private fun PersonalDataSection(uiState: ProfileUiState, actions: ProfileActions) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(R.string.profile_personal_section)
        OutlinedTextField(
            value = uiState.ageText,
            onValueChange = actions.onAgeChange,
            label = { Text(stringResource(R.string.field_age)) },
            isError = uiState.ageError != null,
            supportingText = uiState.ageError?.let { { Text(stringResource(it)) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        AmountField(
            value = uiState.incomeText,
            onValueChange = actions.onIncomeChange,
            label = stringResource(R.string.field_income),
            errorText = uiState.incomeError?.let { stringResource(it) },
        )
        AmountField(
            value = uiState.savingsText,
            onValueChange = actions.onSavingsChange,
            label = stringResource(R.string.field_savings),
            errorText = uiState.savingsError?.let { stringResource(it) },
        )

        Text(stringResource(R.string.saving_mode_title), style = MaterialTheme.typography.titleMedium)
        SavingMode.entries.forEach { mode ->
            RadioRow(
                selected = uiState.savingMode == mode,
                title = stringResource(mode.labelRes()),
                description = stringResource(mode.descriptionRes()),
                onClick = { actions.onSavingModeSelect(mode) },
            )
        }

        Text(stringResource(R.string.emergency_title), style = MaterialTheme.typography.titleMedium)
        UserProfile.ALLOWED_EMERGENCY_MONTHS.sorted().forEach { months ->
            RadioRow(
                selected = uiState.emergencyMonths == months,
                title = stringResource(R.string.emergency_months, months),
                description = null,
                onClick = { actions.onEmergencyMonthsSelect(months) },
            )
        }

        Button(onClick = actions.onSaveProfile, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.save_profile))
        }
    }
}

/** A radio button with a label; the whole row is clickable (bigger touch target). */
@Composable
private fun RadioRow(selected: Boolean, title: String, description: String?, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
    ) {
        RadioButton(selected = selected, onClick = null) // click handled by the row
        Column(Modifier.padding(start = 8.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (description != null) {
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun CategoryRow(category: Category, onClick: () -> Unit) {
    val type = stringResource(if (category.isEssential) R.string.category_essential else R.string.category_leisure)
    val limit = category.monthlyLimitCents
        ?.let { stringResource(R.string.category_limit, Money.format(it)) }
        ?: stringResource(R.string.category_no_limit)
    ListItem(
        headlineContent = { Text(category.name) },
        supportingContent = { Text("$type · $limit") },
        modifier = Modifier.clickable(onClick = onClick),
    )
}

@Composable
private fun CategoryEditorDialog(editor: CategoryEditorState, actions: ProfileActions) {
    AlertDialog(
        onDismissRequest = actions.onEditorDismiss,
        title = {
            Text(stringResource(if (editor.isNew) R.string.category_new_title else R.string.category_edit_title))
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = editor.name,
                    onValueChange = actions.onEditorNameChange,
                    label = { Text(stringResource(R.string.field_category_name)) },
                    isError = editor.nameError != null,
                    supportingText = editor.nameError?.let { { Text(stringResource(it)) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.field_category_essential), Modifier.weight(1f))
                    Switch(checked = editor.isEssential, onCheckedChange = actions.onEditorEssentialChange)
                }
                AmountField(
                    value = editor.limitText,
                    onValueChange = actions.onEditorLimitChange,
                    label = stringResource(R.string.field_category_limit),
                    errorText = editor.limitError?.let { stringResource(it) },
                )
            }
        },
        confirmButton = {
            TextButton(onClick = actions.onEditorSave) { Text(stringResource(R.string.save)) }
        },
        dismissButton = {
            Row {
                if (!editor.isNew) {
                    TextButton(onClick = actions.onEditorDelete) {
                        Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = actions.onEditorDismiss) { Text(stringResource(R.string.cancel)) }
            }
        },
    )
}
