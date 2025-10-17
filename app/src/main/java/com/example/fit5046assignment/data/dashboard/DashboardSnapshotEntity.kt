package com.example.fit5046assignment.data.dashboard

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.fit5046assignment.sensors.LiveMetrics

@Entity(tableName = "dashboard_snapshot")
data class DashboardSnapshotEntity(
    @PrimaryKey val userId: String,
    val steps: Int,
    val distanceKm: Double,
    val heartRate: Int,
    val activeMillis: Long
) {
    fun toLiveMetrics(): LiveMetrics = LiveMetrics(
        steps = steps,
        distanceKm = distanceKm,
        heartRate = heartRate,
        activeMillis = activeMillis
    )

    companion object {
        fun from(userId: String, metrics: LiveMetrics) = DashboardSnapshotEntity(
            userId = userId,
            steps = metrics.steps,
            distanceKm = metrics.distanceKm,
            heartRate = metrics.heartRate,
            activeMillis = metrics.activeMillis
        )
    }
}

