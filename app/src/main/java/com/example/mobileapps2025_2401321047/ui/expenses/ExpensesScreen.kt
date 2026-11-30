package com.example.mobileapps2025_2401321047.ui.expenses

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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mobileapps2025_2401321047.R
import com.example.mobileapps2025_2401321047.domain.Money
import com.example.mobileapps2025_2401321047.ui.components.euroText
import com.example.mobileapps2025_2401321047.ui.components.monthTitle
import com.example.mobileapps2025_2401321047.ui.components.toDisplayText

/**
 * Stateful wrapper: gets the ViewModel from Hilt and connects it to the stateless [ExpensesScreen].
 * collectAsStateWithLifecycle stops collecting when the app is in the background.
 */
@Composable
fun ExpensesRoute(
    onAddExpense: () -> Unit,
    onOpenExpense: (Long) -> Unit,
    viewModel: ExpensesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ExpensesScreen(
        uiState = uiState,
        onPreviousMonth = viewModel::onPreviousMonth,
        onNextMonth = viewModel::onNextMonth,
        onAddExpense = onAddExpense,
        onOpenExpense = onOpenExpense,
    )
}

/** Разходи: expenses of one month, newest first, with month switching and a "+" button. */
@Composable
fun ExpensesScreen(
    uiState: ExpensesUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onAddExpense: () -> Unit,
    onOpenExpense: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    // LazyColumn keeps the rows that were visible in place when a new row is inserted above them,
    // so a just-added expense (newest = first) would be hidden above the screen. When the first row
    // changes (new expense or another month), jump back to the top so the user sees it.
    val firstItemId = uiState.items.firstOrNull()?.id
    LaunchedEffect(firstItemId) {
        if (firstItemId != null) listState.scrollToItem(0)
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            MonthSwitcher(
                title = monthTitle(uiState.month),
                canGoNext = uiState.canGoToNextMonth,
                onPrevious = onPreviousMonth,
                onNext = onNextMonth,
            )
            Text(
                text = stringResource(R.string.expenses_total, Money.format(uiState.totalCents)),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            HorizontalDivider()

            when {
                uiState.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                uiState.items.isEmpty() -> Text(
                    text = stringResource(R.string.expenses_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                )
                else -> LazyColumn(
                    state = listState,
                    // Extra space at the bottom so the "+" button does not cover the last row.
                    contentPadding = PaddingValues(bottom = 88.dp),
                ) {
                    items(uiState.items, key = { it.id }) { item ->
                        ExpenseRow(item = item, onClick = { onOpenExpense(item.id) })
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddExpense,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_add),
                contentDescription = stringResource(R.string.add_expense),
            )
        }
    }
}

@Composable
private fun MonthSwitcher(title: String, canGoNext: Boolean, onPrevious: () -> Unit, onNext: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(onClick = onPrevious) {
            Icon(painterResource(R.drawable.ic_chevron_left), stringResource(R.string.previous_month))
        }
        Text(text = title, style = MaterialTheme.typography.titleLarge)
        IconButton(onClick = onNext, enabled = canGoNext) {
            Icon(painterResource(R.drawable.ic_chevron_right), stringResource(R.string.next_month))
        }
    }
}

@Composable
private fun ExpenseRow(item: ExpenseListItem, onClick: () -> Unit) {
    val dateAndNote = listOfNotNull(item.date.toDisplayText(), item.note).joinToString(" · ")
    ListItem(
        headlineContent = { Text(item.categoryName) },
        supportingContent = { Text(dateAndNote) },
        trailingContent = {
            Text(text = euroText(item.amountCents), style = MaterialTheme.typography.titleMedium)
        },
        modifier = Modifier.clickable(onClick = onClick),
    )
}
