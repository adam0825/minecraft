package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [DownloadedSkinEntity::class, DownloadedModEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CraftVaultDatabase : RoomDatabase() {
    abstract fun craftVaultDao(): CraftVaultDao

    companion object {
        @Volatile
        private var INSTANCE: CraftVaultDatabase? = null

        fun getInstance(context: Context): CraftVaultDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CraftVaultDatabase::class.java,
                    "craftvault_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
