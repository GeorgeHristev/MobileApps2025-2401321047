package com.example.mobileapps2025_2401321047.scanner

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract

/**
 * Activity Result API contract: "start ScannerActivity, give me back the scanned QR text".
 *
 * Input:  nothing (Unit).
 * Output: the raw QR text, or null if the user closed the scanner without scanning.
 * (Later the QR text will be parsed into amount + date of the fiscal receipt.)
 */
class ScanReceiptContract : ActivityResultContract<Unit, String?>() {

    override fun createIntent(context: Context, input: Unit): Intent =
        Intent(context, ScannerActivity::class.java)

    override fun parseResult(resultCode: Int, intent: Intent?): String? =
        if (resultCode == Activity.RESULT_OK) {
            intent?.getStringExtra(ScannerActivity.EXTRA_QR_TEXT)
        } else {
            null
        }
}
