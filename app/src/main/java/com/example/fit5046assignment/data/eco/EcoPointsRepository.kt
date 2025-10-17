package com.example.fit5046assignment.data.eco

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class EcoPointsRepository(
    context: Context
) {

    private val dao = EcoPointsDatabase.getInstance(context).ecoPointsDao()

    fun ecoPointsFlow(userId: String): Flow<Int> =
        dao.observeBalance(userId)
            .map { balance -> balance?.points ?: 0 }

    suspend fun ensureSeed(userId: String) = withContext(Dispatchers.IO) {
        val balance = dao.getBalanceNow(userId)
        if (balance == null) {
            dao.insert(EcoPointsBalance(userId = userId, points = 0))
        }
    }

    suspend fun adjustEcoPoints(userId: String, delta: Int) = withContext(Dispatchers.IO) {
        if (delta == 0) return@withContext
        val rows = dao.incrementPoints(userId, delta)
        if (rows == 0) {
            val current = dao.getBalanceNow(userId)?.points ?: 0
            dao.insert(EcoPointsBalance(userId = userId, points = current + delta))
        }
    }

    suspend fun setEcoPoints(userId: String, points: Int) = withContext(Dispatchers.IO) {
        val rows = dao.setPoints(userId, points)
        if (rows == 0) {
            dao.insert(EcoPointsBalance(userId = userId, points = points))
        }
    }
}
