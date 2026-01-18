package com.example.pocketscan.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketscan.domain.model.BudgetUsageResult
import com.example.pocketscan.domain.usecase.BudgetUsageService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val budgetUsageService: BudgetUsageService
) : ViewModel() {

    private val _budgetUsage = MutableStateFlow<BudgetUsageResult?>(null)
    val budgetUsage = _budgetUsage.asStateFlow()

    fun loadBudgetUsage() {
        viewModelScope.launch {
            _budgetUsage.value = budgetUsageService.computeUtilization()
        }
    }
}
