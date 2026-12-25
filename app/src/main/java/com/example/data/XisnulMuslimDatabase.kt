package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [FavoriteDua::class, DuaCounter::class], version = 1, exportSchema = false)
abstract class XisnulMuslimDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun counterDao(): CounterDao

    companion object {
        @Volatile
        private var INSTANCE: XisnulMuslimDatabase? = null

        fun getDatabase(context: Context): XisnulMuslimDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    XisnulMuslimDatabase::class.java,
                    "xisnul_muslim_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
