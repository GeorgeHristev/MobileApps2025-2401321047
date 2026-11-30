package com.example.mobileapps2025_2401321047.scanner

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.example.mobileapps2025_2401321047.ui.theme.FinanceAdvisorTheme

/** State of the camera permission as the screen sees it. */
enum class CameraPermission { GRANTED, DENIED, PERMANENTLY_DENIED }

/**
 * Second Activity of the app: scans the QR code of a Bulgarian fiscal receipt.
 * Started only through [ScanReceiptContract] (Activity Result API). Returns the QR text with
 * RESULT_OK, or RESULT_CANCELED when closed without a code.
 */
class ScannerActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FinanceAdvisorTheme {
                ScannerRoute(
                    shouldShowRationale = { shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) },
                    onCodeAccepted = ::finishWithCode,
                    onOpenSettings = ::openAppSettings,
                    onClose = ::closeWithoutResult,
                )
            }
        }
    }

    private fun finishWithCode(qrText: String) {
        setResult(Activity.RESULT_OK, Intent().putExtra(EXTRA_QR_TEXT, qrText))
        finish()
    }

    private fun closeWithoutResult() {
        setResult(Activity.RESULT_CANCELED)
        finish()
    }

    /** After a permanent denial, the only way back is the app's page in system settings. */
    private fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            // Very unusual device without that settings screen – the manual entry is still available.
            Log.w(TAG, "App settings screen not found", e)
        }
    }

    companion object {
        private const val TAG = "ScannerActivity"

        /** Intent extra key for the scanned QR text. */
        const val EXTRA_QR_TEXT = "extra_qr_text"
    }
}

/**
 * Handles the CAMERA runtime permission, then shows [ScannerScreen].
 *
 * - Asked automatically once when the scanner opens.
 * - Denied, but Android may ask again (shouldShowRationale = true) → explanation + "Опитай пак".
 * - Denied and Android will not ask again → button to the app settings.
 * - On returning from settings (onResume) the permission is checked again.
 */
@Composable
private fun ScannerRoute(
    shouldShowRationale: () -> Boolean,
    onCodeAccepted: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    fun isGranted() =
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    var permission by rememberSaveable {
        mutableStateOf(if (isGranted()) CameraPermission.GRANTED else CameraPermission.DENIED)
    }
    var askedOnce by rememberSaveable { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permission = when {
            granted -> CameraPermission.GRANTED
            shouldShowRationale() -> CameraPermission.DENIED
            else -> CameraPermission.PERMANENTLY_DENIED
        }
    }

    LaunchedEffect(Unit) {
        if (permission != CameraPermission.GRANTED && !askedOnce) {
            askedOnce = true
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LifecycleResumeEffect(Unit) {
        if (isGranted()) permission = CameraPermission.GRANTED
        onPauseOrDispose { }
    }

    ScannerScreen(
        permission = permission,
        onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
        onOpenSettings = onOpenSettings,
        onCodeAccepted = onCodeAccepted,
        onClose = onClose,
    )
}
