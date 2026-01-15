package com.example.pocketscan.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketscan.domain.model.CategoryTotal
import com.example.pocketscan.domain.usecase.GetCategoryTotalsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val getCategoryTotals: GetCategoryTotalsUseCase
) : ViewModel() {

    private val _categoryTotals =
        MutableStateFlow<List<CategoryTotal>>(emptyList())

    val categoryTotals: StateFlow<List<CategoryTotal>> =
        _categoryTotals.asStateFlow()

    fun loadCategoryTotals(year: Int, month: Int) {
        viewModelScope.launch {
            _categoryTotals.value = getCategoryTotals(year, month)
        }
    }
}
