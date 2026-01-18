package com.example.pocketscan.ui.settings

data class BudgetSettingsState(
    val amountInput: String = "",
    val alertsEnabled: Boolean = true,
    val isSaving: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)