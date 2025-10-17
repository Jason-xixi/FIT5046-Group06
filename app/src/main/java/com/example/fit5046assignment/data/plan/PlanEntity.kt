package com.example.fit5046assignment.data.plan

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_plans")
data class PlanEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val summary: String,
    val startEpochMillis: Long,
    val endEpochMillis: Long,
    val startZoneId: String,
    val endZoneId: String,
    val distanceKm: Double,
    val calendarEventId: String?,
    val calendarLink: String?
)
