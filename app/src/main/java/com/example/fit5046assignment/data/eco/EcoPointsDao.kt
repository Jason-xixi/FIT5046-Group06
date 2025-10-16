package com.example.fit5046assignment.data.eco

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EcoPointsDao {

    @Query("SELECT * FROM eco_points_balance WHERE id = 0")
    fun observeBalance(): Flow<EcoPointsBalance?>

    @Query("SELECT * FROM eco_points_balance WHERE id = 0")
    suspend fun getBalanceNow(): EcoPointsBalance?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(balance: EcoPointsBalance)

    @Query("UPDATE eco_points_balance SET points = points + :delta WHERE id = 0")
    suspend fun incrementPoints(delta: Int): Int

    @Query("UPDATE eco_points_balance SET points = :points WHERE id = 0")
    suspend fun setPoints(points: Int): Int
}
