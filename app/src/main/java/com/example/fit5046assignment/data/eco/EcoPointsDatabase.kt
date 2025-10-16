package com.example.fit5046assignment.data.eco

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [EcoPointsBalance::class],
    version = 1,
    exportSchema = false
)
abstract class EcoPointsDatabase : RoomDatabase() {

    abstract fun ecoPointsDao(): EcoPointsDao

    companion object {
        @Volatile
        private var INSTANCE: EcoPointsDatabase? = null

        fun getInstance(context: Context): EcoPointsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    EcoPointsDatabase::class.java,
                    "eco_points.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
