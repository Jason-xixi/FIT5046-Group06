package com.example.fit5046assignment.data.eco

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class EcoPointsRepository(
    context: Context,
    private val seedValue: Int = 990
) {

    private val dao = EcoPointsDatabase.getInstance(context).ecoPointsDao()

    fun ecoPointsFlow(): Flow<Int> =
        dao.observeBalance()
            .map { balance -> balance?.points ?: seedValue }

    suspend fun ensureSeed() = withContext(Dispatchers.IO) {
        val balance = dao.getBalanceNow()
        if (balance == null) {
            dao.insert(EcoPointsBalance(points = seedValue))
        }
    }

    suspend fun adjustEcoPoints(delta: Int) = withContext(Dispatchers.IO) {
        if (delta == 0) return@withContext
        val rows = dao.incrementPoints(delta)
        if (rows == 0) {
            val current = dao.getBalanceNow()?.points ?: seedValue
            dao.insert(EcoPointsBalance(points = current + delta))
        }
    }

    suspend fun setEcoPoints(points: Int) = withContext(Dispatchers.IO) {
        val rows = dao.setPoints(points)
        if (rows == 0) {
            dao.insert(EcoPointsBalance(points = points))
        }
    }
}
