package com.example.fit5046assignment

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fit5046assignment.calendar.CalendarEventRequest
import com.example.fit5046assignment.calendar.EventDateTime
import com.example.fit5046assignment.calendar.GoogleCalendarRepository
import com.example.fit5046assignment.calendar.ReminderOverride
import com.example.fit5046assignment.calendar.Reminders
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

data class PlanUiState(
    val isSubmitting: Boolean = false,
    val statusMessage: String? = null,
    val isSuccess: Boolean = false,
    val plans: List<PlannedEvent> = emptyList()
)

data class PlanDraft(
    val summary: String,
    val description: String?,
    val start: ZonedDateTime,
    val end: ZonedDateTime,
    val reminderMinutes: Int?
)

data class PlannedEvent(
    val id: String,
    val summary: String,
    val description: String?,
    val start: ZonedDateTime,
    val end: ZonedDateTime,
    val reminderMinutes: Int?,
    val calendarEventId: String?,
    val calendarLink: String?
)

class PlanViewModel : ViewModel() {

    private var repository: GoogleCalendarRepository? = null

    var uiState by mutableStateOf(PlanUiState())
        private set

    fun initialize(repository: GoogleCalendarRepository?) {
        this.repository = repository
    }

    fun createPlan(draft: PlanDraft) {
        val normalizedSummary = draft.summary.ifBlank { "Walking Plan" }
        val isoFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX")
        val request = CalendarEventRequest(
            summary = normalizedSummary,
            description = draft.description,
            start = EventDateTime(
                dateTime = draft.start.toOffsetDateTime().format(isoFormatter),
                timeZone = draft.start.zone.id
            ),
            end = EventDateTime(
                dateTime = draft.end.toOffsetDateTime().format(isoFormatter),
                timeZone = draft.end.zone.id
            ),
            reminders = draft.reminderMinutes?.let {
                Reminders(
                    useDefault = false,
                    overrides = listOf(ReminderOverride("popup", it))
                )
            }
        )

        val existingPlans = uiState.plans
        val plannedEvent = PlannedEvent(
            id = UUID.randomUUID().toString(),
            summary = normalizedSummary,
            description = draft.description,
            start = draft.start,
            end = draft.end,
            reminderMinutes = draft.reminderMinutes,
            calendarEventId = null,
            calendarLink = null
        )

        val repo = repository ?: run {
            uiState = PlanUiState(
                isSubmitting = false,
                statusMessage = "Plan saved locally. Sign in with Google to sync to Calendar.",
                isSuccess = true,
                plans = existingPlans + plannedEvent
            )
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, statusMessage = null, isSuccess = false)
            val result = repo.createEvent(request)
            uiState = if (result.isSuccess) {
                val response = result.getOrNull()
                val syncedEvent = plannedEvent.copy(
                    calendarEventId = response?.id,
                    calendarLink = response?.htmlLink
                )
                val message = response?.htmlLink?.takeIf { it.isNotBlank() }?.let {
                    "Added to Google Calendar ($it)"
                } ?: "Added to Google Calendar"

                PlanUiState(
                    isSubmitting = false,
                    statusMessage = message,
                    isSuccess = true,
                    plans = existingPlans + syncedEvent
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
                PlanUiState(
                    isSubmitting = false,
                    statusMessage = errorMessage,
                    isSuccess = false,
                    plans = existingPlans + plannedEvent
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
}
