package com.example.pocketscan.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.pocketscan.navigation.Routes

@Composable
fun SettingsRoute(
    navController: NavHostController
) {
    val context = LocalContext.current

    val viewModel: BudgetSettingsViewModel = viewModel(
        factory = BudgetSettingsViewModelFactory(context)
    )

    BudgetSettingsScreen(
        viewModel = viewModel,
        onHomeClick = {
            navController.navigate(Routes.WELCOME) {
                popUpTo(Routes.WELCOME) { inclusive = false }
            }
        },
        onScanClick = {
            navController.navigate(Routes.CAMERA)
        },
        onHistoryClick = {
            navController.navigate(Routes.HISTORY)
        }
    )
}

