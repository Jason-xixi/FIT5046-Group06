package com.example.fit5046assignment.data.plant

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlantedTreeDao {

    @Query("SELECT * FROM planted_trees WHERE userId = :userId ORDER BY plantedAt DESC")
    fun observeRecords(userId: String): Flow<List<PlantedTreeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: PlantedTreeEntity)

    @Query("DELETE FROM planted_trees WHERE id = :recordId AND userId = :userId")
    suspend fun deleteRecord(recordId: Long, userId: String)

    @Query("DELETE FROM planted_trees WHERE userId = :userId")
    suspend fun clearForUser(userId: String)
}
