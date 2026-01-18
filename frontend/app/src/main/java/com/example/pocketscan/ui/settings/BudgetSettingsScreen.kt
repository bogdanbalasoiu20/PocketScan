package com.example.pocketscan.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun BudgetSettingsScreen(
    viewModel: BudgetSettingsViewModel
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Monthly Budget",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = state.amountInput,
            onValueChange = viewModel::onAmountChanged,
            label = { Text("Amount") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Enable alerts")
            Switch(
                checked = state.alertsEnabled,
                onCheckedChange = viewModel::onAlertsToggle
            )
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = viewModel::onSaveClicked,
            enabled = !state.isSaving,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save")
        }

        state.error?.let { errorMessage ->
            Spacer(Modifier.height(12.dp))
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error
            )
        }


        if (state.success) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Budget saved successfully",
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
