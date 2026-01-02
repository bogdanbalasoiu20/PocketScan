package com.example.pocketscan.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketscan.storage.dao.ReceiptDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


enum class DateFilter {
    ALL,
    LAST_7_DAYS,
    LAST_30_DAYS,
    EXACT_DATE
}


class HistoryViewModel(
    private val dao: ReceiptDao
) : ViewModel() {

    private val _state = MutableStateFlow<HistoryState>(HistoryState.Loading)
    val state = _state.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()
    private val _dateFilter = MutableStateFlow(DateFilter.ALL)
    val dateFilter = _dateFilter.asStateFlow()
    private val _selectedDate = MutableStateFlow<Long?>(null)
    val selectedDate = _selectedDate.asStateFlow()

    private val _selectedMerchant = MutableStateFlow<String?>(null)
    val selectedMerchant = _selectedMerchant.asStateFlow()

    fun onMerchantSelected(merchant: String?) {
        _selectedMerchant.value = merchant
        load()
    }


    private val _merchants = MutableStateFlow<List<String>>(emptyList())
    val merchants = _merchants.asStateFlow()





    init {
        load()
    }

    fun onSearch(query: String) {
        _searchQuery.value = query
    }

    fun onDateFilterChange(filter: DateFilter) {
        _dateFilter.value = filter

        if (filter != DateFilter.EXACT_DATE) {
            _selectedDate.value = null
        }

        load()
    }


    fun onExactDateSelected(dateMillis: Long) {
        _selectedDate.value = dateMillis
        _dateFilter.value = DateFilter.EXACT_DATE
        load()
    }



    fun load() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isRefreshing.value = true

                val receipts = dao.getAllReceipts()
                    .sortedByDescending { it.createdAt }

                _merchants.value = receipts
                    .map { it.merchant }
                    .filter { it.isNotBlank() }
                    .distinct()
                    .sorted()


                val now = System.currentTimeMillis()

                val filtered = receipts
                    .filter { receipt ->
                        val merchantOk =
                            _selectedMerchant.value == null ||
                                    receipt.merchant == _selectedMerchant.value

                        val searchOk =
                            _searchQuery.value.isBlank() ||
                                    receipt.merchant.contains(_searchQuery.value, ignoreCase = true)

                        merchantOk && searchOk
                    }

                    .filter {
                        when (_dateFilter.value) {
                            DateFilter.ALL -> true

                            DateFilter.LAST_7_DAYS ->
                                it.createdAt >= now - 7L * 24 * 60 * 60 * 1000

                            DateFilter.LAST_30_DAYS ->
                                it.createdAt >= now - 30L * 24 * 60 * 60 * 1000

                            DateFilter.EXACT_DATE -> {
                                val startOfDay = _selectedDate.value ?: return@filter true
                                val endOfDay = startOfDay + 24L * 60 * 60 * 1000
                                it.createdAt in startOfDay until endOfDay
                            }
                        }
                    }



                val newState =
                    if (receipts.isEmpty()) {
                        // DB chiar nu are bonuri
                        HistoryState.Empty
                    } else {
                        // Avem DB, dar filtrarea poate da 0 rezultate
                        HistoryState.Success(
                            filtered.map { receipt ->
                                HistoryUiItem(
                                    id = receipt.id,
                                    date = receipt.createdAt,
                                    total = receipt.totalAmount,
                                    itemCount = dao.countItems(receipt.id),
                                    merchant = if (receipt.merchant.isBlank())
                                        "Merchant necunoscut"
                                    else
                                        receipt.merchant
                                )
                            }
                        )
                    }


                withContext(Dispatchers.Main) {
                    _state.value = newState
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _state.value =
                        HistoryState.Error("Eroare la încărcarea istoricului")
                }
            } finally {
                withContext(Dispatchers.Main) {
                    _isRefreshing.value = false
                }
            }
        }
    }

}
