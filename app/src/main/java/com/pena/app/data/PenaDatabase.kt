package com.pena.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ItemPena::class], version = 1, exportSchema = false)
abstract class PenaDatabase : RoomDatabase() {

    abstract fun penaDao(): PenaDao

    companion object {
        @Volatile
        private var INSTANCE: PenaDatabase? = null

        fun getDatabase(context: Context): PenaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PenaDatabase::class.java,
                    "pena_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
