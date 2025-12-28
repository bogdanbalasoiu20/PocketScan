package com.example.pocketscan.ui.receiptDetails

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketscan.storage.TempImageStore
import com.example.pocketscan.storage.dao.ReceiptDao
import com.example.pocketscan.storage.entity.ReceiptEntity
import com.example.pocketscan.storage.entity.ReceiptItemEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReceiptDetailsViewModel(
    private val dao: ReceiptDao,
    private val imageStore: TempImageStore,
    private val receiptId: Long
) : ViewModel() {

    private val _receipt = MutableStateFlow<ReceiptEntity?>(null)
    val receipt = _receipt.asStateFlow()

    private val _items = MutableStateFlow<List<ReceiptItemEntity>>(emptyList())
    val items = _items.asStateFlow()

    private val _image = MutableStateFlow<Bitmap?>(null)
    val image = _image.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val receiptEntity = dao.getReceiptById(receiptId)
            val receiptItems = dao.getItemsForReceipt(receiptId)

            _receipt.value = receiptEntity
            _items.value = receiptItems

            receiptEntity.imageId?.let { imageId ->
                _image.value = imageStore.read(imageId)
            }
        }
    }

    fun updateMerchant(value: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateMerchant(receiptId, value)
            _receipt.value = dao.getReceiptById(receiptId)
        }
    }
}

