package com.example.pocketscan.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketscan.domain.model.CategoryTotal
import com.example.pocketscan.domain.usecase.GetCategoryTotalsUseCase
import com.example.pocketscan.domain.usecase.GetMerchantTotalsUseCase
import com.example.pocketscan.ui.dashboard.PieGroupBy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val getCategoryTotals: GetCategoryTotalsUseCase,
    private val getMerchantTotals: GetMerchantTotalsUseCase
) : ViewModel() {

    private val _groupBy = MutableStateFlow(PieGroupBy.CATEGORY)
    val groupBy: StateFlow<PieGroupBy> = _groupBy.asStateFlow()

    private val _totals =
        MutableStateFlow<List<CategoryTotal>>(emptyList())
    val totals: StateFlow<List<CategoryTotal>> = _totals.asStateFlow()

    private var currentYear: Int = 0
    private var currentMonth: Int = 0

    fun load(year: Int, month: Int) {
        currentYear = year
        currentMonth = month
        reload()
    }

    fun setGroupBy(groupBy: PieGroupBy) {
        _groupBy.value = groupBy
        reload()
    }

    private fun reload() {
        viewModelScope.launch {
            _totals.value = when (_groupBy.value) {
                PieGroupBy.CATEGORY ->
                    getCategoryTotals(currentYear, currentMonth)

                PieGroupBy.MERCHANT ->
                    getMerchantTotals(currentYear, currentMonth)
            }
        }
    }
}

