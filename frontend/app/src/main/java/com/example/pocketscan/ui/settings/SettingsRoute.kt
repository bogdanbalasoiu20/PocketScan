package com.example.pocketscan.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SettingsRoute() {
    val context = LocalContext.current

    val viewModel: BudgetSettingsViewModel = viewModel(
        factory = BudgetSettingsViewModelFactory(context)
    )

    BudgetSettingsScreen(viewModel)
}
