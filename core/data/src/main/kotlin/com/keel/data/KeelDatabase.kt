package com.keel.data

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(entities = [EventEntity::class], version = 1, exportSchema = true)
abstract class KeelDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao

    companion object {
        const val NAME = "keel.db"
    }
}
