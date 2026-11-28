package com.example.mobileapps2025_2401321047.ui.goal

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.mobileapps2025_2401321047.R
import com.example.mobileapps2025_2401321047.ui.components.PlaceholderContent

/** Цел – placeholder (Checkpoint A). */
@Composable
fun GoalScreen(modifier: Modifier = Modifier) {
    PlaceholderContent(
        title = stringResource(R.string.nav_goal),
        description = stringResource(R.string.goal_placeholder),
        modifier = modifier,
    )
}
