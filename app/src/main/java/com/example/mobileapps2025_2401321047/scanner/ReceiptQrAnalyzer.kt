package com.example.mobileapps2025_2401321047.scanner

import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.example.mobileapps2025_2401321047.domain.FiscalReceiptParser
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.atomic.AtomicBoolean

/**
 * CameraX gives every camera frame to [analyze]; ML Kit looks for QR codes in it.
 *
 * - Only the QR format is enabled → faster and no false hits from other barcodes.
 * - [onReceiptFound] is called ONCE, for the first code that is a valid fiscal receipt;
 *   after that every frame is ignored ([done] flag), so analysis effectively stops.
 * - A QR that is not a receipt triggers [onOtherQrCode] (to show a hint) and scanning goes on.
 * - Every frame must be closed, otherwise CameraX stops delivering new ones.
 */
class ReceiptQrAnalyzer(
    private val onReceiptFound: (String) -> Unit,
    private val onOtherQrCode: () -> Unit,
) : ImageAnalysis.Analyzer {

    private val scanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build(),
    )
    private val done = AtomicBoolean(false)

    @ExperimentalGetImage
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (done.get() || mediaImage == null) {
            imageProxy.close()
            return
        }
        val input = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        scanner.process(input)
            .addOnSuccessListener { barcodes ->
                val texts = barcodes.mapNotNull { it.rawValue }
                val receiptText = texts.firstOrNull { FiscalReceiptParser.parse(it) != null }
                when {
                    receiptText != null && done.compareAndSet(false, true) -> onReceiptFound(receiptText)
                    receiptText == null && texts.isNotEmpty() -> onOtherQrCode()
                }
            }
            // Recognition errors are ignored – the next frame simply tries again.
            .addOnCompleteListener { imageProxy.close() }
    }

    /** Releases the ML Kit model. */
    fun close() = scanner.close()
}
