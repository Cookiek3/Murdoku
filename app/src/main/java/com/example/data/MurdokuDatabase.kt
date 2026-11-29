package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [MurdokuEntity::class], version = 3, exportSchema = false)
abstract class MurdokuDatabase : RoomDatabase() {
    abstract fun murdokuDao(): MurdokuDao

    companion object {
        @Volatile
        private var INSTANCE: MurdokuDatabase? = null

        fun getInstance(context: Context): MurdokuDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MurdokuDatabase::class.java,
                    "murdoku_nl_offline.db"
                )
                    .fallbackToDestructiveMigrationFrom(true, 1, 2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
