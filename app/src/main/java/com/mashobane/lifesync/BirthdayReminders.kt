package com.mashobane.lifesync

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.DateTimeException
import java.time.LocalDate
import java.time.LocalTime
import java.time.MonthDay
import java.time.ZoneId
import java.time.ZoneOffset

internal const val BIRTHDAYS_PREFERENCES = "lifesync_birthdays"
internal const val BIRTHDAYS_KEY = "people"
internal const val EXTRA_OPEN_BIRTHDAY_ID = "open_birthday_id"
private const val EXTRA_BIRTHDAY_ID = "birthday_id"
private const val EXTRA_IS_BIRTHDAY_DAY = "is_birthday_day"
private const val BIRTHDAY_CHANNEL_ID = "birthday_reminders_silent"
private const val PRIORITY_BIRTHDAY_CHANNEL_ID = "priority_birthday_reminders_silent"

internal data class BirthdayPerson(
    val id: Long = System.currentTimeMillis(),
    val name: String,
    val relationship: String,
    val birthdayMillis: Long,
    val priorityReminder: Boolean = false,
    val phoneNumber: String = ""
)

internal fun loadBirthdays(context: Context): List<BirthdayPerson> {
    val json = context.getSharedPreferences(BIRTHDAYS_PREFERENCES, Context.MODE_PRIVATE)
        .getString(BIRTHDAYS_KEY, null) ?: return emptyList()
    return try {
        val array = JSONArray(json)
        List(array.length()) { index ->
            val item = array.getJSONObject(index)
            BirthdayPerson(
                id = item.optLong("id", System.currentTimeMillis() + index),
                name = item.getString("name"),
                relationship = item.getString("relationship"),
                birthdayMillis = item.getLong("birthdayMillis"),
                priorityReminder = item.optBoolean("priorityReminder", false),
                phoneNumber = item.optString("phoneNumber", "")
            )
        }
    } catch (_: Exception) {
        emptyList()
    }
}

internal fun saveBirthdays(context: Context, people: List<BirthdayPerson>) {
    val json = JSONArray()
    people.forEach { person ->
        json.put(
            JSONObject()
                .put("id", person.id)
                .put("name", person.name)
                .put("relationship", person.relationship)
                .put("birthdayMillis", person.birthdayMillis)
                .put("priorityReminder", person.priorityReminder)
                .put("phoneNumber", person.phoneNumber)
        )
    }
    context.getSharedPreferences(BIRTHDAYS_PREFERENCES, Context.MODE_PRIVATE)
        .edit().putString(BIRTHDAYS_KEY, json.toString()).apply()
}

internal fun birthdayMessage(person: BirthdayPerson): String = when (person.relationship.lowercase()) {
    "partner", "girlfriend", "boyfriend", "spouse" -> "Happy birthday, my love! I hope your day is as wonderful as you are."
    "parent", "mother", "father" -> "Happy birthday! Thank you for all your love and support. I hope you feel celebrated today."
    "sister" -> "Happy birthday to the best sister! I’m grateful to have you in my life. Have an amazing day."
    "brother" -> "Happy birthday, bro! Hope your day is full of good times and everything you enjoy."
    "sibling" -> "Happy birthday! I’m lucky to have you as my sibling. Hope your day is full of good things."
    "male friend" -> "Happy birthday, man! Hope you have a great day and an even better year ahead."
    "female friend" -> "Happy birthday! Hope your day is full of laughter, good company, and everything you enjoy."
    "friend" -> "Happy birthday! I hope your day is full of laughter, good company, and everything you enjoy."
    "child", "son", "daughter" -> "Happy birthday! I’m so proud of you and hope your day is full of joy."
    "nephew" -> "Happy birthday to an awesome nephew! Hope your day is full of fun and surprises."
    "niece" -> "Happy birthday to a wonderful niece! Hope your day is full of fun and everything you love."
    else -> "Happy birthday, ${person.name}! Wishing you a joyful day and a wonderful year ahead."
}

internal fun scheduleBirthdayReminder(context: Context, person: BirthdayPerson) {
    cancelBirthdayReminders(context, person.id)
    val monthDay = Instant.ofEpochMilli(person.birthdayMillis).atZone(ZoneOffset.UTC).toLocalDate().let {
        MonthDay.of(it.month, it.dayOfMonth)
    }
    val today = LocalDate.now()
    var birthdayYear = today.year
    if (birthdayDate(monthDay, birthdayYear).minusDays(5).let(::birthdayAt) <= System.currentTimeMillis()) birthdayYear++
    scheduleBirthdayAlarm(context, person, monthDay, birthdayYear, daysBefore = 5, birthdayDay = false)
    if (person.priorityReminder) {
        var priorityYear = today.year
        if (birthdayAt(birthdayDate(monthDay, priorityYear)) <= System.currentTimeMillis()) priorityYear++
        scheduleBirthdayAlarm(context, person, monthDay, priorityYear, daysBefore = 0, birthdayDay = true)
    }
}

internal fun cancelBirthdayReminders(context: Context, personId: Long) {
    cancelBirthdayAlarm(context, personId, birthdayDay = false)
    cancelBirthdayAlarm(context, personId, birthdayDay = true)
    context.getSystemService(NotificationManager::class.java)?.apply {
        cancel(birthdayRequestCode(personId, birthdayDay = false))
        cancel(birthdayRequestCode(personId, birthdayDay = true))
    }
}

internal fun clearExpiredBirthdayNotifications(context: Context) {
    val today = LocalDate.now()
    val todayMonthDay = MonthDay.from(today)
    val notificationManager = context.getSystemService(NotificationManager::class.java) ?: return
    loadBirthdays(context).forEach { person ->
        val birthday = Instant.ofEpochMilli(person.birthdayMillis).atZone(ZoneOffset.UTC).toLocalDate()
        val monthDay = MonthDay.of(birthday.month, birthday.dayOfMonth)
        if (monthDay != todayMonthDay) {
            notificationManager.cancel(birthdayRequestCode(person.id, birthdayDay = true))
        }
        if (MonthDay.from(today.plusDays(5)) != monthDay) {
            notificationManager.cancel(birthdayRequestCode(person.id, birthdayDay = false))
        }
    }
}

private fun birthdayDate(monthDay: MonthDay, year: Int): LocalDate = try {
    monthDay.atYear(year)
} catch (_: DateTimeException) {
    LocalDate.of(year, 2, 28)
}

private fun scheduleBirthdayAlarm(context: Context, person: BirthdayPerson, monthDay: MonthDay, year: Int, daysBefore: Long, birthdayDay: Boolean) {
    val birthday = birthdayDate(monthDay, year)
    val alertDate = birthday.minusDays(daysBefore)
    val triggerAt = birthdayAt(alertDate)

    val intent = Intent(context, BirthdayReminderReceiver::class.java)
        .putExtra(EXTRA_BIRTHDAY_ID, person.id)
        .putExtra(EXTRA_IS_BIRTHDAY_DAY, birthdayDay)
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        birthdayRequestCode(person.id, birthdayDay),
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    context.getSystemService(AlarmManager::class.java)
        ?.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
}

private fun birthdayAt(date: LocalDate): Long =
    date.atTime(LocalTime.of(9, 0)).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

private fun birthdayRequestCode(id: Long, birthdayDay: Boolean): Int = id.hashCode() * 2 + if (birthdayDay) 1 else 0

private fun cancelBirthdayAlarm(context: Context, id: Long, birthdayDay: Boolean) {
    val intent = Intent(context, BirthdayReminderReceiver::class.java)
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        birthdayRequestCode(id, birthdayDay),
        intent,
        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
    ) ?: return
    context.getSystemService(AlarmManager::class.java)?.cancel(pendingIntent)
    pendingIntent.cancel()
}

private fun ensureBirthdayChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(
            NotificationChannel(BIRTHDAY_CHANNEL_ID, "Birthday reminders", NotificationManager.IMPORTANCE_LOW)
                .apply {
                    description = "Birthday reminders for people you care about"
                    setSound(null, null)
                    enableVibration(false)
                    enableLights(false)
                }
        )
        context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(
            NotificationChannel(PRIORITY_BIRTHDAY_CHANNEL_ID, "Priority birthday reminders", NotificationManager.IMPORTANCE_LOW)
                .apply {
                    description = "High priority reminders on birthdays you marked important"
                    setSound(null, null)
                    enableVibration(false)
                    enableLights(false)
                }
        )
    }
}

class BirthdayReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(EXTRA_BIRTHDAY_ID, 0L)
        val person = loadBirthdays(context).firstOrNull { it.id == id } ?: return
        val birthdayDay = intent.getBooleanExtra(EXTRA_IS_BIRTHDAY_DAY, false)
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        ensureBirthdayChannel(context)
        val channelId = if (birthdayDay) PRIORITY_BIRTHDAY_CHANNEL_ID else BIRTHDAY_CHANNEL_ID
        val openIntent = Intent(context, MainActivity::class.java)
            .putExtra(EXTRA_OPEN_BIRTHDAY_ID, id)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val notification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, channelId)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
        }
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(if (birthdayDay) "It's ${person.name}'s birthday!" else "${person.name}'s birthday is in 5 days")
            .setContentText(if (birthdayDay) birthdayMessage(person) else "There's still time to plan a thoughtful birthday.")
            .setAutoCancel(true)
            .setContentIntent(
                PendingIntent.getActivity(
                    context,
                    person.id.hashCode(),
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            .build()
        context.getSystemService(NotificationManager::class.java)
            ?.notify(birthdayRequestCode(id, birthdayDay), notification)

        val monthDay = Instant.ofEpochMilli(person.birthdayMillis).atZone(ZoneOffset.UTC).toLocalDate().let {
            MonthDay.of(it.month, it.dayOfMonth)
        }
        scheduleBirthdayAlarm(
            context,
            person,
            monthDay,
            LocalDate.now().year + 1,
            daysBefore = if (birthdayDay) 0 else 5,
            birthdayDay = birthdayDay
        )
    }
}
