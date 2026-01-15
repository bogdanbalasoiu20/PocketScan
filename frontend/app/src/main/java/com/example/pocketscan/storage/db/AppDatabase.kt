package com.example.pocketscan.storage.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.pocketscan.storage.dao.ReceiptDao
import com.example.pocketscan.storage.dao.ReceiptItemDao
import com.example.pocketscan.storage.entity.ReceiptEntity
import com.example.pocketscan.storage.entity.ReceiptItemEntity

@Database(
    entities = [
        ReceiptEntity::class,
        ReceiptItemEntity::class
    ],
    version = 2
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun receiptDao(): ReceiptDao
    abstract fun receiptItemDao(): ReceiptItemDao
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE receipts ADD COLUMN merchant TEXT NOT NULL DEFAULT ''"
        )
    }
}

