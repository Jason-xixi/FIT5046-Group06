package com.example.fit5046assignment.calendar

import android.content.Context
import androidx.annotation.RequiresPermission
import com.google.android.gms.auth.GoogleAuthUtil
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.squareup.moshi.Json
import okhttp3.Interceptor
import okhttp3.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface CalendarApi {
    @POST("calendars/{calendarId}/events")
    suspend fun insertEvent(
        @Path("calendarId") calendarId: String = "primary",
        @Body request: CalendarEventRequest
    ): CalendarEventResponse
}

class GoogleCalendarRepository private constructor(
    private val api: CalendarApi
) {
    suspend fun createEvent(request: CalendarEventRequest): Result<CalendarEventResponse> =
        runCatching { api.insertEvent(request = request) }

    companion object {
        fun create(context: Context, credential: GoogleAccountCredential): GoogleCalendarRepository {
            val api = CalendarRetrofit.createService(context, credential)
            return GoogleCalendarRepository(api)
        }
    }
}

internal class GoogleAuthInterceptor(
    private val context: Context,
    private val credential: GoogleAccountCredential
) : Interceptor {
    @RequiresPermission("android.permission.MANAGE_ACCOUNTS")
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = credential.token

        val authed = original.newBuilder()
            .addHeader("Authorization", "Bearer $token")
            .addHeader("Accept", "application/json")
            .build()

        val response = chain.proceed(authed)
        if (response.code == 401) {
            response.close()
            GoogleAuthUtil.invalidateToken(context, token)
            val retry = original.newBuilder()
                .addHeader("Authorization", "Bearer ${credential.token}")
                .addHeader("Accept", "application/json")
                .build()
            return chain.proceed(retry)
        }
        return response
    }
}

data class CalendarEventRequest(
    val summary: String,
    val description: String?,
    val start: EventDateTime,
    val end: EventDateTime,
    val reminders: Reminders? = null
)

data class EventDateTime(
    @Json(name = "dateTime") val dateTime: String,
    @Json(name = "timeZone") val timeZone: String
)

data class Reminders(
    @Json(name = "useDefault") val useDefault: Boolean,
    @Json(name = "overrides") val overrides: List<ReminderOverride>?
)

data class ReminderOverride(
    val method: String,
    val minutes: Int
)

data class CalendarEventResponse(
    val id: String?,
    val htmlLink: String?
)
