package com.example.fit5046assignment.data.plan

import android.content.Context
import com.example.fit5046assignment.PlannedEvent
import com.example.fit5046assignment.data.eco.EcoPointsDatabase
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class PlanRepository(context: Context) {

    private val dao = EcoPointsDatabase.getInstance(context).planDao()

    fun observePlans(userId: String): Flow<List<PlannedEvent>> =
        dao.observePlans(userId).map { entities ->
            entities.map { it.toPlannedEvent() }
        }

    suspend fun savePlan(userId: String, plan: PlannedEvent) = withContext(Dispatchers.IO) {
        dao.upsert(plan.toEntity(userId))
    }

    suspend fun updateCalendarDetails(
        userId: String,
        planId: String,
        eventId: String?,
        link: String?
    ) = withContext(Dispatchers.IO) {
        dao.updateCalendarInfo(userId, planId, eventId, link)
    }

    suspend fun getPlan(userId: String, planId: String): PlannedEvent? =
        withContext(Dispatchers.IO) {
            dao.getPlan(planId, userId)?.toPlannedEvent()
        }

    suspend fun deletePlan(userId: String, planId: String) = withContext(Dispatchers.IO) {
        dao.deletePlan(planId, userId)
    }

    private fun PlanEntity.toPlannedEvent(): PlannedEvent {
        val startZone = ZoneId.of(startZoneId)
        val endZone = ZoneId.of(endZoneId)
        return PlannedEvent(
            id = id,
            summary = summary,
            start = Instant.ofEpochMilli(startEpochMillis).atZone(startZone),
            end = Instant.ofEpochMilli(endEpochMillis).atZone(endZone),
            distanceKm = distanceKm,
            calendarEventId = calendarEventId,
            calendarLink = calendarLink
        )
    }

    private fun PlannedEvent.toEntity(userId: String): PlanEntity =
        PlanEntity(
            id = id,
            userId = userId,
            summary = summary,
            startEpochMillis = start.toInstant().toEpochMilli(),
            endEpochMillis = end.toInstant().toEpochMilli(),
            startZoneId = start.zone.id,
            endZoneId = end.zone.id,
            distanceKm = distanceKm,
            calendarEventId = calendarEventId,
            calendarLink = calendarLink
        )
}
