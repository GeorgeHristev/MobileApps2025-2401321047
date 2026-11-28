package com.example.mobileapps2025_2401321047.ui.profile

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.mobileapps2025_2401321047.R
import com.example.mobileapps2025_2401321047.ui.components.PlaceholderContent

/** Профил – placeholder (Checkpoint A). */
@Composable
fun ProfileScreen(modifier: Modifier = Modifier) {
    PlaceholderContent(
        title = stringResource(R.string.nav_profile),
        description = stringResource(R.string.profile_placeholder),
        modifier = modifier,
    )
}
