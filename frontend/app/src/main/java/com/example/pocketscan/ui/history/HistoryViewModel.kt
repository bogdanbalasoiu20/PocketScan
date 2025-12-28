package com.example.pocketscan.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketscan.storage.dao.ReceiptDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HistoryViewModel(
    private val dao: ReceiptDao
) : ViewModel() {

    private val _state = MutableStateFlow<HistoryState>(HistoryState.Loading)
    val state = _state.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()


    init {
        load()
    }

    fun onSearch(query: String) {
        _searchQuery.value = query
    }

    fun load() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isRefreshing.value = true

                val receipts = dao.getAllReceipts()
                    .sortedByDescending { it.createdAt }

                val filtered = receipts.filter {
                    it.merchant.contains(_searchQuery.value, ignoreCase = true)
                }

                val newState =
                    if (filtered.isEmpty()) {
                        HistoryState.Empty
                    } else {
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
