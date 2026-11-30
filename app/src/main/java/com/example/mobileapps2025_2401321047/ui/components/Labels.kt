package com.example.mobileapps2025_2401321047.ui.components

import androidx.annotation.StringRes
import com.example.mobileapps2025_2401321047.R
import com.example.mobileapps2025_2401321047.domain.model.SavingMode

/** Bulgarian label of a saving mode (used on Профил and Табло). */
@StringRes
fun SavingMode.labelRes(): Int = when (this) {
    SavingMode.STRICT -> R.string.saving_mode_strict
    SavingMode.NORMAL -> R.string.saving_mode_normal
    SavingMode.LEISURE -> R.string.saving_mode_leisure
}
