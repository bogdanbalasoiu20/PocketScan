package com.example.pocketscan.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketscan.domain.model.CategoryTotal
import com.example.pocketscan.domain.model.MonthlyTotal
import com.example.pocketscan.domain.usecase.GetCategoryTotalsUseCase
import com.example.pocketscan.domain.usecase.GetMerchantTotalsUseCase
import com.example.pocketscan.domain.usecase.GetMonthlyTotalsUseCase
import com.example.pocketscan.domain.utils.DateRangeUtils.lastNMonths
import com.example.pocketscan.domain.utils.YearMonthKey
import com.example.pocketscan.ui.dashboard.PieGroupBy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val getCategoryTotals: GetCategoryTotalsUseCase,
    private val getMerchantTotals: GetMerchantTotalsUseCase,
    private val getMonthlyTotals: GetMonthlyTotalsUseCase
) : ViewModel() {

    private val _groupBy = MutableStateFlow(PieGroupBy.CATEGORY)
    val groupBy: StateFlow<PieGroupBy> = _groupBy.asStateFlow()

    private val _totals =
        MutableStateFlow<List<CategoryTotal>>(emptyList())
    val totals: StateFlow<List<CategoryTotal>> = _totals.asStateFlow()

    private var currentYear: Int = 0
    private var currentMonth: Int = 0

    private val _monthRange = MutableStateFlow(6)
    val monthRange: StateFlow<Int> = _monthRange.asStateFlow()


    private val _monthlyTotals =
        MutableStateFlow<List<MonthlyTotal>>(emptyList())
    val monthlyTotals: StateFlow<List<MonthlyTotal>> =
        _monthlyTotals.asStateFlow()

    fun setMonthRange(months: Int) {
        _monthRange.value = months
        loadMonthlyTotals(months)
    }

    fun loadMonthlyTotals(months: Int = _monthRange.value) {
        viewModelScope.launch {
            val raw = getMonthlyTotals(months)

            raw.forEach {
                Log.d(
                    "MONTHLY_RAW",
                    "${it.year}-${it.month} → ${it.total}"
                )
            }

            val rawMap = raw.associateBy {
                YearMonthKey(it.year, it.month)
            }

            val fullTimeline = lastNMonths(months).map { key ->
                val found = rawMap[key]
                MonthlyTotal(
                    year = key.year,
                    month = key.month,
                    total = found?.total ?: 0.0
                )
            }

            _monthlyTotals.value = fullTimeline
        }
    }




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

