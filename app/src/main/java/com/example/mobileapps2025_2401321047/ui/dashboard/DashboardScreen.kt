package com.example.mobileapps2025_2401321047.ui.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.mobileapps2025_2401321047.R
import com.example.mobileapps2025_2401321047.ui.components.PlaceholderContent

/** Табло – placeholder (Checkpoint A). */
@Composable
fun DashboardScreen(modifier: Modifier = Modifier) {
    PlaceholderContent(
        title = stringResource(R.string.nav_dashboard),
        description = stringResource(R.string.dashboard_placeholder),
        modifier = modifier,
    )
}
