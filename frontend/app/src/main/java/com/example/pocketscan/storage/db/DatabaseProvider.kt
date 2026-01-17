package com.example.pocketscan.storage.db

import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun get(context: Context): AppDatabase =
        INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "pocketscan.db"
            ).addMigrations(MIGRATION_1_2,
                MIGRATION_2_3)
                .build().also { INSTANCE = it }
        }
}
