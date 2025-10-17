package com.example.fit5046assignment.data.dashboard

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface DashboardSnapshotDao {

    @Query("SELECT * FROM dashboard_snapshot WHERE userId = :userId LIMIT 1")
    suspend fun getSnapshot(userId: String): DashboardSnapshotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(snapshot: DashboardSnapshotEntity)
}
