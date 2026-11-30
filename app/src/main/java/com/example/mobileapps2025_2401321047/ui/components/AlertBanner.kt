package com.example.mobileapps2025_2401321047.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

enum class BannerKind { WARNING, INFO }

/**
 * Colored message box. WARNING uses errorContainer (overspending, impossible plan),
 * INFO uses tertiaryContainer (neutral reminder). Text uses the matching on*Container color,
 * so contrast is correct in both light and dark theme.
 */
@Composable
fun AlertBanner(text: String, kind: BannerKind, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (kind) {
        BannerKind.WARNING -> colors.errorContainer to colors.onErrorContainer
        BannerKind.INFO -> colors.tertiaryContainer to colors.onTertiaryContainer
    }
    Surface(
        color = container,
        contentColor = content,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(text = text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(16.dp))
    }
}
