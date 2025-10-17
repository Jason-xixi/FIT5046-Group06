package com.example.fit5046assignment.data.dashboard

import android.content.Context
import com.example.fit5046assignment.data.eco.EcoPointsDatabase
import com.example.fit5046assignment.sensors.LiveMetrics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class DashboardSnapshotRepository(context: Context) {

    private val dao = EcoPointsDatabase.getInstance(context).dashboardSnapshotDao()

    suspend fun load(userId: String): LiveMetrics? = withContext(Dispatchers.IO) {
        dao.getSnapshot(userId)?.toLiveMetrics()
    }

    fun snapshotFlow(userId: String): Flow<LiveMetrics?> =
        dao.observeSnapshot(userId).map { it?.toLiveMetrics() }

    suspend fun save(userId: String, metrics: LiveMetrics) = withContext(Dispatchers.IO) {
        dao.upsert(DashboardSnapshotEntity.from(userId, metrics))
    }
}
