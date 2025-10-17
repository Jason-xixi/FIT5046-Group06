package com.example.fit5046assignment.data.eco

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EcoPointsDao {

    @Query("SELECT * FROM eco_points_balance WHERE userId = :userId")
    fun observeBalance(userId: String): Flow<EcoPointsBalance?>

    @Query("SELECT * FROM eco_points_balance WHERE userId = :userId")
    suspend fun getBalanceNow(userId: String): EcoPointsBalance?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(balance: EcoPointsBalance)

    @Query("UPDATE eco_points_balance SET points = points + :delta WHERE userId = :userId")
    suspend fun incrementPoints(userId: String, delta: Int): Int

    @Query("UPDATE eco_points_balance SET points = :points WHERE userId = :userId")
    suspend fun setPoints(userId: String, points: Int): Int
}
