package com.example.pocketscan.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketscan.storage.dao.ReceiptDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HistoryViewModel(
    private val dao: ReceiptDao
) : ViewModel() {

    private val _state = MutableStateFlow<HistoryState>(HistoryState.Loading)
    val state = _state.asStateFlow()

    private val _searchQuery = MutableStateFlow("")

    init {
        load()
    }

    fun onSearch(query: String) {
        _searchQuery.value = query
        load()
    }

    fun load() {
        viewModelScope.launch {
            try {
                val receipts = dao.getAllReceipts()
                    .sortedByDescending { it.createdAt }

                val filtered = receipts.filter {
                    it.merchant.contains(_searchQuery.value, ignoreCase = true)
                }

                if (filtered.isEmpty()) {
                    _state.value = HistoryState.Empty
                } else {
                    _state.value = HistoryState.Success(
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
            } catch (e: Exception) {
                _state.value = HistoryState.Error("Eroare la încărcarea istoricului")
            }
        }
    }
}

