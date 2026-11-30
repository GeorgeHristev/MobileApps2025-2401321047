package com.example.mobileapps2025_2401321047.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import com.example.mobileapps2025_2401321047.R

/**
 * Text field for an amount in euro. Shows the decimal keyboard and an error under the field.
 * The text is kept as typed ("12,5"); the ViewModel converts it to cents.
 */
@Composable
fun AmountField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    errorText: String?,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = errorText != null,
        supportingText = errorText?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = modifier.fillMaxWidth(),
    )
}

/** A read-only field that reacts to a click (used for the date picker and the dropdowns). */
@Composable
fun ClickableField(
    value: String,
    label: String,
    onClick: () -> Unit,
    @DrawableRes trailingIcon: Int,
    modifier: Modifier = Modifier,
    errorText: String? = null,
) {
    Box(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            isError = errorText != null,
            supportingText = errorText?.let { { Text(it) } },
            trailingIcon = { Icon(painterResource(trailingIcon), contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
        )
        // Transparent layer on top: a read-only text field would otherwise swallow the click.
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(onClick = onClick),
        )
    }
}

/** Field that opens a list of [options] to choose from. */
@Composable
fun <T> DropdownField(
    value: String,
    label: String,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    errorText: String? = null,
) {
    // Whether the menu is open is pure UI state, so it stays in the composable.
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        ClickableField(
            value = value,
            label = label,
            onClick = { expanded = true },
            trailingIcon = R.drawable.ic_arrow_drop_down,
            errorText = errorText,
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    },
                )
            }
        }
    }
}
