
package com.example.fit5046assignment

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fit5046assignment.calendar.CalendarEventRequest
import com.example.fit5046assignment.calendar.EventDateTime
import com.example.fit5046assignment.calendar.GoogleCalendarRepository
import com.example.fit5046assignment.data.User
import com.example.fit5046assignment.data.plan.PlanRepository
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class PlanUiState(
    val isSubmitting: Boolean = false,
    val statusMessage: String? = null,
    val isSuccess: Boolean = false,
    val plans: List<PlannedEvent> = emptyList()
)

data class PlanDraft(
    val start: ZonedDateTime,
    val end: ZonedDateTime,
    val distanceKm: Double
)

data class PlannedEvent(
    val id: String,
    val summary: String,
    val start: ZonedDateTime,
    val end: ZonedDateTime,
    val distanceKm: Double,
    val calendarEventId: String?,
    val calendarLink: String?
)

class PlanViewModel(application: Application) : AndroidViewModel(application) {

    private val planRepository = PlanRepository(application)
    private var calendarRepository: GoogleCalendarRepository? = null
    private var currentUserId: String? = null
    private var observePlansJob: Job? = null

    var uiState by mutableStateOf(PlanUiState())
        private set

    fun setCalendarRepository(repository: GoogleCalendarRepository?) {
        calendarRepository = repository
    }

    fun onUserChanged(user: User?) {
        val newUserId = user?.uid
        if (currentUserId == newUserId) return

        currentUserId = newUserId
        observePlansJob?.cancel()

        uiState = uiState.copy(
            plans = emptyList(),
            isSubmitting = false,
            isSuccess = false,
            statusMessage = null
        )

        if (newUserId == null) {
            return
        }

        observePlansJob = viewModelScope.launch {
            planRepository.observePlans(newUserId).collect { plans ->
                uiState = uiState.copy(plans = plans)
            }
        }
    }

    fun createPlan(draft: PlanDraft) {
        val userId = currentUserId ?: run {
            uiState = uiState.copy(
                statusMessage = "Please sign in to save plans.",
                isSubmitting = false,
                isSuccess = false
            )
            return
        }

        val summary = String.format(Locale.getDefault(), "Run %.1f km", draft.distanceKm)
        val description = String.format(Locale.getDefault(), "Planned running distance: %.1f km", draft.distanceKm)
        val isoFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX")
        val request = CalendarEventRequest(
            summary = summary,
            description = description,
            start = EventDateTime(
                dateTime = draft.start.toOffsetDateTime().format(isoFormatter),
                timeZone = draft.start.zone.id
            ),
            end = EventDateTime(
                dateTime = draft.end.toOffsetDateTime().format(isoFormatter),
                timeZone = draft.end.zone.id
            )
        )

        val plannedEvent = PlannedEvent(
            id = UUID.randomUUID().toString(),
            summary = summary,
            start = draft.start,
            end = draft.end,
            distanceKm = draft.distanceKm,
            calendarEventId = null,
            calendarLink = null
        )

        val calendarRepo = calendarRepository

        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, statusMessage = null, isSuccess = false)
            planRepository.savePlan(userId, plannedEvent)

            if (calendarRepo == null) {
                uiState = uiState.copy(
                    isSubmitting = false,
                    statusMessage = "Plan saved locally. Sign in with Google to sync to Calendar.",
                    isSuccess = true
                )
                return@launch
            }

            val result = calendarRepo.createEvent(request)
            if (result.isSuccess) {
                val response = result.getOrNull()
                planRepository.updateCalendarDetails(
                    userId = userId,
                    planId = plannedEvent.id,
                    eventId = response?.id,
                    link = response?.htmlLink
                )
                val message = response?.htmlLink?.takeIf { it.isNotBlank() }?.let {
                    "Added to Google Calendar ($it)"
                } ?: "Added to Google Calendar"
                uiState = uiState.copy(
                    isSubmitting = false,
                    statusMessage = message,
                    isSuccess = true
                )
            } else {
                val error = result.exceptionOrNull()
                val errorMessage = when (error) {
                    is HttpException -> {
                        val body = error.response()?.errorBody()?.string()
                        when {
                            !body.isNullOrBlank() -> "Sync failed (${error.code()}): $body"
                            else -> "Sync failed (${error.code()}): ${error.message()}"
                        }
                    }
                    else -> error?.localizedMessage ?: "Sync failed. Plan saved locally."
                }
                uiState = uiState.copy(
                    isSubmitting = false,
                    statusMessage = errorMessage,
                    isSuccess = false
                )
            }
        }
    }

    fun showError(message: String) {
        uiState = uiState.copy(
            isSubmitting = false,
            statusMessage = message,
            isSuccess = false
        )
    }

    fun resetStatus() {
        uiState = uiState.copy(statusMessage = null, isSuccess = false)
    }

    fun getPlan(planId: String): PlannedEvent? =
        uiState.plans.find { it.id == planId }

    fun deletePlan(planId: String) {
        val userId = currentUserId ?: return
        viewModelScope.launch {
            planRepository.deletePlan(userId, planId)
        }
    }
}
