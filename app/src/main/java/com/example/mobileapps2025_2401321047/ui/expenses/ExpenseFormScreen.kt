package com.example.mobileapps2025_2401321047.ui.expenses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mobileapps2025_2401321047.R

/** Result of the last receipt scan, shown under the scan button. */
sealed interface ScanFeedback {
    data object None : ScanFeedback

    data object Cancelled : ScanFeedback

    data class Scanned(val qrText: String) : ScanFeedback
}

/**
 * Add/edit expense form – placeholder (Checkpoint A).
 * Stateless: receives the data + callbacks, knows nothing about navigation or ScannerActivity.
 *
 * @param expenseId 0 = new expense, otherwise the ID of the expense being edited.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseFormScreen(
    expenseId: Long,
    scanFeedback: ScanFeedback,
    onScanReceipt: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = if (expenseId == 0L) {
        stringResource(R.string.expense_new_title)
    } else {
        stringResource(R.string.expense_edit_title)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.navigate_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.expense_form_placeholder),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Button(onClick = onScanReceipt) {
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
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
