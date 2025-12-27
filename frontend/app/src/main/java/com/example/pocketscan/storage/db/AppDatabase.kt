package com.example.pocketscan.storage.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.pocketscan.storage.dao.ReceiptDao
import com.example.pocketscan.storage.entity.ReceiptEntity
import com.example.pocketscan.storage.entity.ReceiptItemEntity

@Database(
    entities = [
        ReceiptEntity::class,
        ReceiptItemEntity::class
    ],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun receiptDao(): ReceiptDao
}
