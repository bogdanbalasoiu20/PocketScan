package com.example.pocketscan.ui.receiptDetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketscan.storage.dao.ReceiptDao
import com.example.pocketscan.storage.entity.ReceiptEntity
import com.example.pocketscan.storage.entity.ReceiptItemEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReceiptDetailsViewModel(
    private val dao: ReceiptDao,
    private val receiptId: Long
) : ViewModel() {

    private val _receipt = MutableStateFlow<ReceiptEntity?>(null)
    val receipt = _receipt.asStateFlow()

    private val _items = MutableStateFlow<List<ReceiptItemEntity>>(emptyList())
    val items = _items.asStateFlow()

    init {
        viewModelScope.launch {
            _receipt.value = dao.getReceiptById(receiptId)
            _items.value = dao.getItemsForReceipt(receiptId)
        }
    }

    fun updateMerchant(value: String) {
        viewModelScope.launch {
            dao.updateMerchant(receiptId, value)
            _receipt.value = dao.getReceiptById(receiptId)
        }
    }
}
