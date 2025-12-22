package com.example.basemovies

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

<<<<<<< HEAD
@Database(entities = [MovieEntity::class], version = 3, exportSchema = false)
=======
@Database(entities = [MovieEntity::class], version = 1, exportSchema = false)
>>>>>>> f83539282c8314e015dc3e0bcf638eda72005ec9
@TypeConverters(MovieConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun movieDao(): MovieDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "movie_database"
<<<<<<< HEAD
                ).fallbackToDestructiveMigration()
                    .build()
=======
                ).build()
>>>>>>> f83539282c8314e015dc3e0bcf638eda72005ec9
                INSTANCE = instance
                instance
            }
        }
    }
}