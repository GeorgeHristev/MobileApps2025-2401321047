package com.example.mobileapps2025_2401321047.scanner

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.mobileapps2025_2401321047.R
import com.example.mobileapps2025_2401321047.ui.components.PlaceholderContent
import com.example.mobileapps2025_2401321047.ui.theme.FinanceAdvisorTheme

/**
 * Second Activity of the app: scans the QR code of a Bulgarian fiscal receipt.
 * Checkpoint A: empty placeholder. Closing it returns RESULT_CANCELED to the caller.
 * Started only through [ScanReceiptContract] (Activity Result API).
 */
class ScannerActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FinanceAdvisorTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                        PlaceholderContent(
                            title = stringResource(R.string.scanner_title),
                            description = stringResource(R.string.scanner_placeholder),
                        )
                        OutlinedButton(
                            onClick = ::closeWithoutResult,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(24.dp),
                        ) {
                            Text(stringResource(R.string.close))
                        }
                    }
                }
            }
        }
    }

    private fun closeWithoutResult() {
        setResult(Activity.RESULT_CANCELED)
        finish()
    }

    companion object {
        /** Intent extra key for the scanned QR text (used when the real scanner returns RESULT_OK). */
        const val EXTRA_QR_TEXT = "extra_qr_text"
    }
}
