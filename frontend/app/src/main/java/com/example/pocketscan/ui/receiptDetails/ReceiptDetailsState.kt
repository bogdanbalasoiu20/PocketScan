package com.example.pocketscan.ui.receiptDetails

import com.example.pocketscan.storage.entity.ReceiptItemEntity

data class ReceiptDetailsUi(
    val merchant: String,
    val category: String,
    val date: Long,
    val total: Double,
    val items: List<ReceiptItemEntity>
)
