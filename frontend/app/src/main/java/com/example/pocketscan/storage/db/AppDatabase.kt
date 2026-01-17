package com.example.pocketscan.storage.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.pocketscan.storage.dao.BudgetDao
import com.example.pocketscan.storage.dao.ReceiptDao
import com.example.pocketscan.storage.dao.ReceiptItemDao
import com.example.pocketscan.storage.entity.ReceiptEntity
import com.example.pocketscan.storage.entity.ReceiptItemEntity
import com.example.pocketscan.storage.entity.BudgetEntity


@Database(
    entities = [
        ReceiptEntity::class,
        ReceiptItemEntity::class,
        BudgetEntity::class
    ],
    version = 3
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun receiptDao(): ReceiptDao
    abstract fun receiptItemDao(): ReceiptItemDao
    abstract fun budgetDao(): BudgetDao
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE receipts ADD COLUMN merchant TEXT NOT NULL DEFAULT ''"
        )
    }
}


val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS budgets (
                month TEXT NOT NULL PRIMARY KEY,
                amount REAL NOT NULL,
                currency TEXT NOT NULL,
                alertsEnabled INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }
}


