package com.example.fit5046assignment.data.eco

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.fit5046assignment.data.plan.PlanDao
import com.example.fit5046assignment.data.plan.PlanEntity

@Database(
    entities = [EcoPointsBalance::class, PlanEntity::class],
    version = 2,
    exportSchema = false
)
abstract class EcoPointsDatabase : RoomDatabase() {

    abstract fun ecoPointsDao(): EcoPointsDao
    abstract fun planDao(): PlanDao

    companion object {
        @Volatile
        private var INSTANCE: EcoPointsDatabase? = null

        fun getInstance(context: Context): EcoPointsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    EcoPointsDatabase::class.java,
                    "fit5046_app.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
