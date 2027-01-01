package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        GameProfileEntity::class,
        MachineEntity::class,
        OreStockEntity::class,
        MissionEntity::class,
        LedgerEntryEntity::class,
        QuarryBlockEntity::class,
        WorkerEntity::class,
        ExplorationSiteEntity::class,
    ],
    version = 4,
    exportSchema = false,
)
abstract class SultanMineDatabase : RoomDatabase() {
    abstract fun sultanMineDao(): SultanMineDao

    companion object {
        @Volatile
        private var INSTANCE: SultanMineDatabase? = null

        fun getInstance(context: Context): SultanMineDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SultanMineDatabase::class.java,
                    "sultan_mine.db",
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
