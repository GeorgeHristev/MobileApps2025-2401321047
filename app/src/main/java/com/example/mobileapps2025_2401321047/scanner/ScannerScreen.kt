package com.example.mobileapps2025_2401321047.scanner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mobileapps2025_2401321047.R
import com.example.mobileapps2025_2401321047.domain.FiscalReceiptParser

/** Scanner UI: camera (or the permission explanation) on top, manual entry below. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(
    permission: CameraPermission,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onCodeAccepted: (String) -> Unit,
    onClose: () -> Unit,
) {
    // Screen-only state; survives rotation.
    var cameraUnavailable by rememberSaveable { mutableStateOf(false) }
    var showNotReceiptHint by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.scanner_title)) },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(painterResource(R.drawable.ic_arrow_back), stringResource(R.string.close))
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when {
                permission != CameraPermission.GRANTED -> PermissionMessage(
                    permission,
                    onRequestPermission,
                    onOpenSettings,
                )
                cameraUnavailable -> InfoText(stringResource(R.string.camera_unavailable))
                else -> {
                    CameraPreview(
                        onReceiptFound = onCodeAccepted,
                        onOtherQrCode = { showNotReceiptHint = true },
                        onCameraUnavailable = { cameraUnavailable = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp)
                            .clip(RoundedCornerShape(16.dp)),
                    )
                    InfoText(
                        stringResource(if (showNotReceiptHint) R.string.scanner_not_receipt else R.string.scanner_hint),
                    )
                }
            }

            HorizontalDivider()
            ManualEntry(onCodeAccepted = onCodeAccepted)
        }
    }
}

@Composable
private fun PermissionMessage(
    permission: CameraPermission,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val permanentlyDenied = permission == CameraPermission.PERMANENTLY_DENIED
            val messageRes = if (permanentlyDenied) {
                R.string.camera_permission_permanent
            } else {
                R.string.camera_permission_rationale
            }
            Text(stringResource(messageRes))
            if (permanentlyDenied) {
                Button(onClick = onOpenSettings) { Text(stringResource(R.string.open_settings)) }
            } else {
                Button(onClick = onRequestPermission) { Text(stringResource(R.string.camera_permission_retry)) }
            }
        }
    }
}

/**
 * Fallback without a camera (emulator, broken camera, permission denied):
 * the user types the QR text; it is accepted only if it parses as a fiscal receipt.
 */
@Composable
private fun ManualEntry(onCodeAccepted: (String) -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    var showError by rememberSaveable { mutableStateOf(false) }

    Text(stringResource(R.string.manual_entry_title), style = MaterialTheme.typography.titleMedium)
    OutlinedTextField(
        value = text,
        onValueChange = {
            text = it
            showError = false
        },
        label = { Text(stringResource(R.string.manual_entry_label)) },
        isError = showError,
        supportingText = {
            Text(stringResource(if (showError) R.string.manual_entry_error else R.string.manual_entry_example))
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    OutlinedButton(
        onClick = {
            if (FiscalReceiptParser.parse(text) != null) onCodeAccepted(text.trim()) else showError = true
        },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(stringResource(R.string.manual_entry_submit))
    }
}

@Composable
private fun InfoText(text: String) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
