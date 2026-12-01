package com.mashobane.lifesync

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

private const val REMINDER_CHANNEL_ID = "task_reminders_silent"
private const val EXTRA_TASK_ID = "task_id"
private const val EXTRA_TASK_TITLE = "task_title"

internal fun scheduleTaskReminder(context: Context, task: LifeTask) {
    cancelTaskReminder(context, task.id)
    val dueDateMillis = task.dueDateMillis ?: return
    if (!task.reminderEnabled || task.isComplete) return

    val dueDate = Instant.ofEpochMilli(dueDateMillis).atZone(ZoneOffset.UTC).toLocalDate()
    val today = LocalDate.now()
    if (dueDate.isBefore(today)) return

    val reminderMinutes = task.reminderTimeMinutes.coerceIn(0, 1439)
    val reminderTime = LocalTime.of(reminderMinutes / 60, reminderMinutes % 60)
    val reminderAt = dueDate.atTime(reminderTime).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val triggerAt = if (reminderAt <= System.currentTimeMillis() && dueDate == today) {
        System.currentTimeMillis() + 60_000L
    } else {
        reminderAt
    }

    val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
    val requestCode = task.id.hashCode()
    val intent = Intent(context, TaskReminderReceiver::class.java)
        .putExtra(EXTRA_TASK_ID, task.id)
        .putExtra(EXTRA_TASK_TITLE, task.title)
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        requestCode,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
}

internal fun cancelTaskReminder(context: Context, taskId: Long) {
    val requestCode = taskId.hashCode()
    val intent = Intent(context, TaskReminderReceiver::class.java)
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        requestCode,
        intent,
        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
    ) ?: return
    context.getSystemService(AlarmManager::class.java)?.cancel(pendingIntent)
    pendingIntent.cancel()
}

internal fun cancelTaskReminderNotification(context: Context, taskId: Long) {
    context.getSystemService(NotificationManager::class.java)?.cancel(taskId.hashCode())
}

private fun ensureReminderChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            REMINDER_CHANNEL_ID,
            "Task reminders",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Optional reminders for LifeSync tasks"
            setSound(null, null)
            enableVibration(false)
            enableLights(false)
        }
        manager.createNotificationChannel(channel)
    }
}

class TaskReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        ensureReminderChannel(context)
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, 0L)
        val title = intent.getStringExtra(EXTRA_TASK_TITLE) ?: "Your task"
        val notification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, REMINDER_CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
        }
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("LifeSync reminder")
            .setContentText("$title is due today.")
            .setOngoing(false)
            .setAutoCancel(true)
            .setContentIntent(
                PendingIntent.getActivity(
                    context,
                    taskId.hashCode(),
                    Intent(context, MainActivity::class.java)
                        .putExtra(EXTRA_OPEN_TASK_ID, taskId)
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            .build()

        context.getSystemService(NotificationManager::class.java)
            ?.notify(taskId.hashCode(), notification)
    }
}

class ReminderRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            context.getSystemService(NotificationManager::class.java)?.cancelAll()
        }
        loadTasks(context)
            .filter { it.reminderEnabled && !it.isComplete }
            .forEach { scheduleTaskReminder(context, it) }
        loadBirthdays(context).forEach { scheduleBirthdayReminder(context, it) }
        rescheduleTomorrowDigest(context)
    }
}

internal data class TomorrowDigestSettings(val enabled: Boolean = false, val timeMinutes: Int = 17 * 60)

private const val DIGEST_PREFERENCES = "lifesync_tomorrow_digest"
private const val DIGEST_ENABLED_KEY = "enabled"
private const val DIGEST_TIME_KEY = "time_minutes"
private const val DIGEST_ACTION = "com.mashobane.lifesync.TOMORROW_TASK_DIGEST"
private const val DIGEST_REQUEST_CODE = 83_720
private const val DIGEST_NOTIFICATION_ID = 83_721
private const val DIGEST_CHANNEL_ID = "tomorrow_task_digest_silent"

internal fun loadTomorrowDigestSettings(context: Context): TomorrowDigestSettings {
    val prefs = context.getSharedPreferences(DIGEST_PREFERENCES, Context.MODE_PRIVATE)
    return TomorrowDigestSettings(
        enabled = prefs.getBoolean(DIGEST_ENABLED_KEY, false),
        timeMinutes = prefs.getInt(DIGEST_TIME_KEY, 17 * 60).coerceIn(0, 1439)
    )
}

internal fun saveTomorrowDigestSettings(context: Context, settings: TomorrowDigestSettings) {
    context.getSharedPreferences(DIGEST_PREFERENCES, Context.MODE_PRIVATE).edit()
        .putBoolean(DIGEST_ENABLED_KEY, settings.enabled)
        .putInt(DIGEST_TIME_KEY, settings.timeMinutes.coerceIn(0, 1439))
        .apply()
    scheduleTomorrowDigest(context, settings)
}

internal fun rescheduleTomorrowDigest(context: Context) {
    scheduleTomorrowDigest(context, loadTomorrowDigestSettings(context))
}

private fun scheduleTomorrowDigest(context: Context, settings: TomorrowDigestSettings) {
    val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
    val intent = Intent(context, TomorrowDigestReceiver::class.java).setAction(DIGEST_ACTION)
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        DIGEST_REQUEST_CODE,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    if (!settings.enabled) {
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
        context.getSystemService(NotificationManager::class.java)?.cancel(DIGEST_NOTIFICATION_ID)
        return
    }

    val now = java.time.ZonedDateTime.now()
    var trigger = LocalDate.now().atTime(settings.timeMinutes / 60, settings.timeMinutes % 60)
        .atZone(ZoneId.systemDefault())
    if (!trigger.isAfter(now)) trigger = trigger.plusDays(1)
    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger.toInstant().toEpochMilli(), pendingIntent)
}

class TomorrowDigestReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val settings = loadTomorrowDigestSettings(context)
        if (!settings.enabled) return

        val tomorrow = LocalDate.now(ZoneOffset.UTC).plusDays(1)
        val dueTomorrow = loadTasks(context)
            .filter { task ->
                !task.isComplete && task.dueDateMillis?.let {
                    Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate() == tomorrow
                } == true
            }
            .sortedBy { it.time }

        if (dueTomorrow.isNotEmpty() &&
            (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(
                    NotificationChannel(DIGEST_CHANNEL_ID, "Tomorrow's tasks", NotificationManager.IMPORTANCE_LOW)
                        .apply {
                            description = "A daily list of your tasks due tomorrow"
                            setSound(null, null)
                            enableVibration(false)
                            enableLights(false)
                        }
                )
            }
            val lines = dueTomorrow.map { task ->
                val group = task.listName?.let { " · $it" }.orEmpty()
                "${task.time}  ${task.title}$group"
            }
            val contentIntent = Intent(context, MainActivity::class.java)
                .putExtra(EXTRA_OPEN_TODAY, true)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            val notificationBuilder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Notification.Builder(context, DIGEST_CHANNEL_ID)
            } else {
                @Suppress("DEPRECATION")
                Notification.Builder(context)
            }
            val notification = notificationBuilder
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("${dueTomorrow.size} ${if (dueTomorrow.size == 1) "task" else "tasks"} due tomorrow")
                .setContentText(lines.first())
                .setStyle(Notification.BigTextStyle().bigText(lines.joinToString("\n")))
                .setAutoCancel(true)
                .setContentIntent(
                    PendingIntent.getActivity(
                        context,
                        DIGEST_REQUEST_CODE,
                        contentIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )
                .build()
            context.getSystemService(NotificationManager::class.java)?.notify(DIGEST_NOTIFICATION_ID, notification)
        } else {
            context.getSystemService(NotificationManager::class.java)?.cancel(DIGEST_NOTIFICATION_ID)
        }

        scheduleTomorrowDigest(context, settings)
    }
}
