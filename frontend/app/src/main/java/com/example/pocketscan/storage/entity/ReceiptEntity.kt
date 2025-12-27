package com.example.pocketscan.storage.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "receipts")
data class ReceiptEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val createdAt: Long,
    val totalAmount: Double,

    // referință către TempImageStore (id-ul imaginii)
    val imageId: String?
)
