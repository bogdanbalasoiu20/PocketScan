package com.example.pocketscan.ui.history

sealed class HistoryState {
    object Loading : HistoryState()
    object Empty : HistoryState()
    data class Success(val items: List<HistoryUiItem>) : HistoryState()
    data class Error(val message: String) : HistoryState()
}


data class HistoryUiItem(
    val id: Long,
    val date: Long,
    val total: Double,
    val itemCount: Long,
    val merchant: String
)


