package com.example.mobileapps2025_2401321047.scanner

import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors

/**
 * Live camera preview + QR analysis.
 *
 * bindToLifecycle ties the camera to the Activity's lifecycle: CameraX opens it when the
 * screen is visible and releases it automatically in the background – no manual open/close.
 * PreviewView is a classic Android View, so it is embedded in Compose with AndroidView.
 */
@Composable
fun CameraPreview(
    onReceiptFound: (String) -> Unit,
    onOtherQrCode: () -> Unit,
    onCameraUnavailable: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }

    // Always call the latest callbacks, even though the camera is set up only once.
    val currentOnReceiptFound by rememberUpdatedState(onReceiptFound)
    val currentOnOtherQrCode by rememberUpdatedState(onOtherQrCode)
    val currentOnCameraUnavailable by rememberUpdatedState(onCameraUnavailable)

    DisposableEffect(lifecycleOwner) {
        // Frames are analysed on one background thread, never on the main thread.
        val analysisExecutor = Executors.newSingleThreadExecutor()
        val analyzer = ReceiptQrAnalyzer(
            onReceiptFound = { currentOnReceiptFound(it) },
            onOtherQrCode = { currentOnOtherQrCode() },
        )
        val providerFuture = ProcessCameraProvider.getInstance(context)

        providerFuture.addListener(
            {
                try {
                    val provider = providerFuture.get()
                    val camera = when {
                        provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
                        provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) -> CameraSelector.DEFAULT_FRONT_CAMERA
                        else -> null
                    }
                    if (camera == null) {
                        currentOnCameraUnavailable()
                        return@addListener
                    }
                    val preview = Preview.Builder().build()
                    preview.setSurfaceProvider(previewView.surfaceProvider)
                    val analysis = ImageAnalysis.Builder()
                        // If analysis is slower than the camera, skip old frames instead of queueing them.
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                    analysis.setAnalyzer(analysisExecutor, analyzer)

                    provider.unbindAll()
                    provider.bindToLifecycle(lifecycleOwner, camera, preview, analysis)
                } catch (e: ExecutionException) {
                    currentOnCameraUnavailable()
                } catch (e: IllegalStateException) {
                    currentOnCameraUnavailable()
                } catch (e: IllegalArgumentException) {
                    currentOnCameraUnavailable()
                }
            },
            ContextCompat.getMainExecutor(context),
        )

        onDispose {
            if (providerFuture.isDone) {
                runCatching { providerFuture.get().unbindAll() }
            }
            analyzer.close()
            analysisExecutor.shutdown()
        }
    }

    AndroidView(factory = { previewView }, modifier = modifier)
}
