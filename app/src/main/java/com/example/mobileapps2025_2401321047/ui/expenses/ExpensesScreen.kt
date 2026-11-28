package com.example.mobileapps2025_2401321047.ui.expenses

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.mobileapps2025_2401321047.R
import com.example.mobileapps2025_2401321047.ui.components.PlaceholderContent

/** Разходи – placeholder list (Checkpoint A) with a "+" button that opens the form for a new expense. */
@Composable
fun ExpensesScreen(
    onAddExpense: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        PlaceholderContent(
            title = stringResource(R.string.nav_expenses),
            description = stringResource(R.string.expenses_placeholder),
        )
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
