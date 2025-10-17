package com.example.fit5046assignment.data.plant

import android.content.Context
import com.example.fit5046assignment.data.eco.EcoPointsDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

data class PlantedTreeRecord(
    val id: Long,
    val treeName: String,
    val points: Int,
    val plantedAt: Long
)

class PlantedTreeRepository(context: Context) {

    private val dao = EcoPointsDatabase.getInstance(context).plantedTreeDao()

    fun observeRecords(userId: String): Flow<List<PlantedTreeRecord>> =
        dao.observeRecords(userId).map { entities ->
            entities.map { entity ->
                PlantedTreeRecord(
                    id = entity.id,
                    treeName = entity.treeName,
                    points = entity.points,
                    plantedAt = entity.plantedAt
                )
            }
        }

    suspend fun insertRecord(userId: String, treeName: String, points: Int) = withContext(Dispatchers.IO) {
        dao.insert(
            PlantedTreeEntity(
                userId = userId,
                treeName = treeName,
                points = points,
                plantedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteRecord(userId: String, recordId: Long) = withContext(Dispatchers.IO) {
        dao.deleteRecord(recordId, userId)
    }
}
