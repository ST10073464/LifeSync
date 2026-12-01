package com.mashobane.lifesync

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.app.PendingIntent
import android.os.Build
import com.google.android.gms.location.ActivityRecognition
import com.google.android.gms.location.ActivityTransition
import com.google.android.gms.location.ActivityTransitionRequest
import com.google.android.gms.location.ActivityTransitionResult
import com.google.android.gms.location.DetectedActivity

internal const val ACTION_TRANSPORT_MODE_CHANGED = "com.mashobane.lifesync.TRANSPORT_MODE_CHANGED"
private const val ACTION_ACTIVITY_TRANSITION = "com.mashobane.lifesync.ACTIVITY_TRANSITION"
private const val ACTION_ACTIVITY_SAMPLE = "com.mashobane.lifesync.ACTIVITY_SAMPLE"
private const val ACTIVITY_TRANSITION_REQUEST_CODE = 83_930
private const val ACTIVITY_SAMPLE_REQUEST_CODE = 83_931

internal fun startTransportModeDetection(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
        context.checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED
    ) return

    val activityTypes = listOf(
        DetectedActivity.IN_VEHICLE,
        DetectedActivity.ON_BICYCLE,
        DetectedActivity.WALKING,
        DetectedActivity.RUNNING
    )
    val transitions = activityTypes.map { activity ->
        ActivityTransition.Builder()
            .setActivityType(activity)
            .setActivityTransition(ActivityTransition.ACTIVITY_TRANSITION_ENTER)
            .build()
    }
    val client = ActivityRecognition.getClient(context)
    client.requestActivityTransitionUpdates(
        ActivityTransitionRequest(transitions),
        transportModePendingIntent(context)
    )
    // Transitions only report when a new activity begins. Sampling also gives us
    // the current activity when tracking starts mid-walk or mid-drive.
    client.requestActivityUpdates(60_000L, transportModeSamplePendingIntent(context))
}

internal fun stopTransportModeDetection(context: Context) {
    val client = ActivityRecognition.getClient(context)
    client.removeActivityTransitionUpdates(transportModePendingIntent(context))
    client.removeActivityUpdates(transportModeSamplePendingIntent(context))
}

private fun transportModePendingIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
    context,
    ACTIVITY_TRANSITION_REQUEST_CODE,
    Intent(context, TransportModeReceiver::class.java).setAction(ACTION_ACTIVITY_TRANSITION),
    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
)

private fun transportModeSamplePendingIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
    context,
    ACTIVITY_SAMPLE_REQUEST_CODE,
    Intent(context, TransportModeReceiver::class.java).setAction(ACTION_ACTIVITY_SAMPLE),
    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
)

class TransportModeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val detectedMode = if (intent.action == ACTION_ACTIVITY_SAMPLE) {
            val result = com.google.android.gms.location.ActivityRecognitionResult.extractResult(intent) ?: return
            val activity = result.probableActivities.maxByOrNull { it.confidence } ?: return
            if (activity.confidence < 60) return
            modeForActivity(activity.type) ?: return
        } else {
            val result = ActivityTransitionResult.extractResult(intent) ?: return
            val activityType = result.transitionEvents
                .lastOrNull { it.transitionType == ActivityTransition.ACTIVITY_TRANSITION_ENTER }
                ?.activityType ?: return
            modeForActivity(activityType) ?: return
        }
        val profile = loadProfile(context)
        if (!profile.autoDetectTransport) return
        if (profile.transportMode != detectedMode) {
            saveProfile(context, profile.copy(transportMode = detectedMode))
            context.sendBroadcast(Intent(ACTION_TRANSPORT_MODE_CHANGED).setPackage(context.packageName))
        }
    }

    private fun modeForActivity(activityType: Int): String? = when (activityType) {
            DetectedActivity.IN_VEHICLE -> "Car"
            DetectedActivity.ON_BICYCLE -> "Bicycle"
            DetectedActivity.ON_FOOT, DetectedActivity.WALKING, DetectedActivity.RUNNING -> "Walking"
            else -> null
        }
}
