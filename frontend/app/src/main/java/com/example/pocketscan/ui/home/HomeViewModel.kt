package com.example.pocketscan.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketscan.domain.model.BudgetUsageResult
import com.example.pocketscan.domain.usecase.BudgetUsageService
import com.example.pocketscan.domain.usecase.GetDashboardPreviewUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val budgetUsageService: BudgetUsageService,
    private val getDashboardPreview: GetDashboardPreviewUseCase
) : ViewModel() {

    private val _budgetUsage = MutableStateFlow<BudgetUsageResult?>(null)
    val budgetUsage = _budgetUsage.asStateFlow()

    private val _dashboardPreview = MutableStateFlow<DashboardPreviewState?>(null)
    val dashboardPreview = _dashboardPreview.asStateFlow()

    fun loadHomeData() {
        viewModelScope.launch {
            _budgetUsage.value = budgetUsageService.computeUtilization()
            _dashboardPreview.value = getDashboardPreview.execute()
        }
    }
}

