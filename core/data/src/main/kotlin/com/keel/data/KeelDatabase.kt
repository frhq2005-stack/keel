package com.keel.data

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver

@Database(entities = [EventEntity::class], version = 1, exportSchema = true)
abstract class KeelDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao

    companion object {
        const val NAME = "keel.db"

        /** Opens the on-device database. The file survives process death and app restarts. */
        fun open(context: Context): KeelDatabase =
            Room.databaseBuilder<KeelDatabase>(context.applicationContext, NAME)
                .setDriver(AndroidSQLiteDriver())
                .build()
    }
}
