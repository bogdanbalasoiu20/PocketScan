package com.example.pocketscan.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketscan.storage.repository.BudgetRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BudgetSettingsViewModel(
    private val budgetRepository: BudgetRepository
) : ViewModel() {

    private val _state = MutableStateFlow(BudgetSettingsState())
    val state: StateFlow<BudgetSettingsState> = _state

    init {
        loadExistingBudget()
    }

    private fun loadExistingBudget() {
        viewModelScope.launch {
            val budget = budgetRepository.getCurrentMonthBudget()
            if (budget != null) {
                _state.value = _state.value.copy(
                    amountInput = budget.amount.toString(),
                    alertsEnabled = budget.alertsEnabled
                )
            }
        }
    }

    fun onAmountChanged(value: String) {
        _state.value = _state.value.copy(amountInput = value, error = null)
    }

    fun onAlertsToggle(value: Boolean) {
        _state.value = _state.value.copy(alertsEnabled = value)
    }

    fun onSaveClicked() {
        val amount = _state.value.amountInput.toDoubleOrNull()

        if (amount == null || amount <= 0) {
            _state.value = _state.value.copy(
                error = "Please enter a valid positive amount"
            )
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isSaving = true, error = null)

            try {
                budgetRepository.saveBudget(
                    amount = amount,
                    alertsEnabled = _state.value.alertsEnabled
                )

                _state.value = _state.value.copy(
                    isSaving = false,
                    success = true
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isSaving = false,
                    error = e.message
                )
            }
        }
    }
}
