package com.example.mobileapps2025_2401321047.scanner

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract
import com.example.mobileapps2025_2401321047.domain.FiscalReceiptParser
import com.example.mobileapps2025_2401321047.domain.ScannedReceipt

/**
 * Activity Result API contract: "start ScannerActivity, give me back the scanned receipt".
 *
 * Input:  nothing (Unit).
 * Output: the parsed receipt, or null if the user closed the scanner without a valid code.
 * ScannerActivity returns the raw QR text (a simple String travels easily in an Intent);
 * it is parsed here with the same pure parser that ScannerActivity used to validate it.
 */
class ScanReceiptContract : ActivityResultContract<Unit, ScannedReceipt?>() {

    override fun createIntent(context: Context, input: Unit): Intent =
        Intent(context, ScannerActivity::class.java)

    override fun parseResult(resultCode: Int, intent: Intent?): ScannedReceipt? =
        if (resultCode == Activity.RESULT_OK) {
            FiscalReceiptParser.parse(intent?.getStringExtra(ScannerActivity.EXTRA_QR_TEXT))
        } else {
            null
        }
}
