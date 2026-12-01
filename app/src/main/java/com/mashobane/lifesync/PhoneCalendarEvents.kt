package com.mashobane.lifesync

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

internal data class PhoneCalendarEvent(
    val id: Long,
    val title: String,
    val startMillis: Long,
    val endMillis: Long,
    val isAllDay: Boolean,
    val location: String?
)

internal fun PhoneCalendarEvent.occursOn(date: LocalDate, zone: ZoneId): Boolean {
    if (isAllDay) {
        val startDate = Instant.ofEpochMilli(startMillis).atZone(ZoneOffset.UTC).toLocalDate()
        val endDate = Instant.ofEpochMilli(endMillis).atZone(ZoneOffset.UTC).toLocalDate()
        return !date.isBefore(startDate) && date.isBefore(endDate)
    }
    val dayStart = date.atStartOfDay(zone).toInstant().toEpochMilli()
    val dayEnd = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
    return startMillis < dayEnd && endMillis > dayStart
}

internal fun loadPhoneCalendarEvents(context: Context, startMillis: Long, endMillis: Long): List<PhoneCalendarEvent> {
    if (context.checkSelfPermission(Manifest.permission.READ_CALENDAR) != PackageManager.PERMISSION_GRANTED) return emptyList()
    val uri = CalendarContract.Instances.CONTENT_URI.buildUpon()
        .appendPath(startMillis.toString())
        .appendPath(endMillis.toString())
        .build()
    val projection = arrayOf(
        CalendarContract.Instances.EVENT_ID,
        CalendarContract.Events.TITLE,
        CalendarContract.Instances.BEGIN,
        CalendarContract.Instances.END,
        CalendarContract.Events.ALL_DAY,
        CalendarContract.Events.EVENT_LOCATION
    )
    return try {
        context.contentResolver.query(uri, projection, null, null, CalendarContract.Instances.BEGIN + " ASC")?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(CalendarContract.Instances.EVENT_ID)
            val titleColumn = cursor.getColumnIndexOrThrow(CalendarContract.Events.TITLE)
            val beginColumn = cursor.getColumnIndexOrThrow(CalendarContract.Instances.BEGIN)
            val endColumn = cursor.getColumnIndexOrThrow(CalendarContract.Instances.END)
            val allDayColumn = cursor.getColumnIndexOrThrow(CalendarContract.Events.ALL_DAY)
            val locationColumn = cursor.getColumnIndexOrThrow(CalendarContract.Events.EVENT_LOCATION)
            buildList {
                while (cursor.moveToNext()) {
                    add(PhoneCalendarEvent(
                        id = cursor.getLong(idColumn),
                        title = cursor.getString(titleColumn).orEmpty().ifBlank { "Calendar event" },
                        startMillis = cursor.getLong(beginColumn),
                        endMillis = cursor.getLong(endColumn),
                        isAllDay = cursor.getInt(allDayColumn) != 0,
                        location = cursor.getString(locationColumn)?.takeIf { it.isNotBlank() }
                    ))
                }
            }
        }.orEmpty()
    } catch (_: SecurityException) {
        emptyList()
    } catch (_: IllegalArgumentException) {
        emptyList()
    }
}
