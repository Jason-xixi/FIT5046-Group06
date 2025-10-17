package com.example.fit5046assignment.data.plan

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlanDao {

    @Query("SELECT * FROM user_plans WHERE userId = :userId ORDER BY startEpochMillis ASC")
    fun observePlans(userId: String): Flow<List<PlanEntity>>

    @Query("SELECT * FROM user_plans WHERE id = :planId AND userId = :userId LIMIT 1")
    suspend fun getPlan(planId: String, userId: String): PlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(plan: PlanEntity)

    @Query("UPDATE user_plans SET calendarEventId = :eventId, calendarLink = :calendarLink WHERE id = :planId AND userId = :userId")
    suspend fun updateCalendarInfo(userId: String, planId: String, eventId: String?, calendarLink: String?)

    @Query("DELETE FROM user_plans WHERE id = :planId AND userId = :userId")
    suspend fun deletePlan(planId: String, userId: String)
}
