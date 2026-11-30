package com.example.mobileapps2025_2401321047.ui.goal

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mobileapps2025_2401321047.R
import com.example.mobileapps2025_2401321047.domain.model.BucketType
import com.example.mobileapps2025_2401321047.ui.components.AmountField
import com.example.mobileapps2025_2401321047.ui.components.DropdownField

@Composable
fun GoalRoute(viewModel: GoalViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    GoalScreen(
        uiState = uiState,
        onNameChange = viewModel::onNameChange,
        onAmountChange = viewModel::onAmountChange,
        onCurrencySelect = viewModel::onCurrencySelect,
        onSaveGoal = viewModel::onSaveGoal,
        onMoveBucket = viewModel::onMoveBucket,
        onMessageShown = viewModel::onMessageShown,
    )
}

@StringRes
private fun BucketType.labelRes(): Int = when (this) {
    BucketType.EMERGENCY -> R.string.bucket_emergency
    BucketType.GOAL -> R.string.bucket_goal
    BucketType.INVESTING -> R.string.bucket_investing
}

/** Цел: goal form + allocation priority list with up/down arrows. Stateless. */
@Composable
fun GoalScreen(
    uiState: GoalUiState,
    onNameChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onCurrencySelect: (String) -> Unit,
    onSaveGoal: () -> Unit,
    onMoveBucket: (index: Int, direction: Int) -> Unit,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val messageText = uiState.message?.let { stringResource(it) }
    LaunchedEffect(messageText) {
        if (messageText != null) {
            snackbarHostState.showSnackbar(messageText)
            onMessageShown()
        }
    }

    Scaffold(modifier = modifier, snackbarHost = { SnackbarHost(snackbarHostState) }) { innerPadding ->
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
            SectionTitle(R.string.goal_section)
            OutlinedTextField(
                value = uiState.name,
                onValueChange = onNameChange,
                label = { Text(stringResource(R.string.field_goal_name)) },
                isError = uiState.nameError != null,
                supportingText = uiState.nameError?.let { { Text(stringResource(it)) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            AmountField(
                value = uiState.amountText,
                onValueChange = onAmountChange,
                label = stringResource(R.string.field_goal_amount, uiState.currency),
                errorText = uiState.amountError?.let { stringResource(it) },
            )
            DropdownField(
                value = uiState.currency,
                label = stringResource(R.string.field_currency),
                options = uiState.currencies,
                optionLabel = { it },
                onSelect = onCurrencySelect,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(onClick = onSaveGoal, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.save_goal))
            }

            HorizontalDivider(Modifier.padding(vertical = 8.dp))

            SectionTitle(R.string.priority_title)
            Text(
                text = stringResource(R.string.priority_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            uiState.priorityOrder.forEachIndexed { index, bucket ->
                PriorityRow(
                    position = index + 1,
                    label = stringResource(bucket.labelRes()),
                    canMoveUp = index > 0,
                    canMoveDown = index < uiState.priorityOrder.lastIndex,
                    onMoveUp = { onMoveBucket(index, -1) },
                    onMoveDown = { onMoveBucket(index, 1) },
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(@StringRes title: Int) {
    Text(
        text = stringResource(title),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun PriorityRow(
    position: Int,
    label: String,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 16.dp, end = 4.dp),
        ) {
            Text(
                text = stringResource(R.string.priority_item, position, label),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onMoveUp, enabled = canMoveUp) {
                Icon(painterResource(R.drawable.ic_arrow_upward), stringResource(R.string.move_up))
            }
            IconButton(onClick = onMoveDown, enabled = canMoveDown) {
                Icon(painterResource(R.drawable.ic_arrow_downward), stringResource(R.string.move_down))
            }
        }
    }
}
