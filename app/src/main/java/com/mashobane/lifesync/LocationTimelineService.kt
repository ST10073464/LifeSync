package com.mashobane.lifesync

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.location.Geocoder
import android.os.Build
import android.os.IBinder
import android.os.Looper

internal const val ACTION_TIMELINE_CHANGED = "com.mashobane.lifesync.TIMELINE_CHANGED"
private const val TRACKING_CHANNEL_ID = "lifesync_location_tracking_silent"
internal const val LOCATION_TRACKING_CHANNEL_ID = TRACKING_CHANNEL_ID
private const val TRACKING_NOTIFICATION_ID = 7401

class LocationTimelineService : Service() {
    private var locationManager: LocationManager? = null
    private var lastSavedLocation: Location? = null
    private val locationListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            if (location.accuracy > 200f) return
            val previous = lastSavedLocation
            if (previous == null) {
                // Use the first fix as the trip anchor; only begin saving the journey
                // after the user has moved at least 250 metres from it.
                lastSavedLocation = Location(location)
                return
            }
            if (previous.distanceTo(location) < 250f) return
            lastSavedLocation = Location(location)
            val savedLocation = Location(location)
            Thread {
                val timestamp = System.currentTimeMillis()
                val place = try {
                    @Suppress("DEPRECATION")
                    Geocoder(this@LocationTimelineService, java.util.Locale.getDefault())
                        .getFromLocation(savedLocation.latitude, savedLocation.longitude, 1)
                        ?.firstOrNull()?.getAddressLine(0)
                } catch (_: Exception) { null }
                val profile = loadProfile(this@LocationTimelineService)
                val gpsMode = if (profile.autoDetectTransport && savedLocation.hasSpeed() && savedLocation.speed >= 4.5f) "Car" else null
                if (gpsMode != null && profile.transportMode != gpsMode) {
                    saveProfile(this@LocationTimelineService, profile.copy(transportMode = gpsMode))
                    sendBroadcast(Intent(ACTION_TRANSPORT_MODE_CHANGED).setPackage(packageName))
                }
                val entries = loadLocationTimeline(this@LocationTimelineService).toMutableList()
                entries.add(0, LocationTimelineEntry(
                    id = timestamp,
                    placeName = place ?: "Nearby place",
                    latitude = savedLocation.latitude,
                    longitude = savedLocation.longitude,
                    visitedAtMillis = timestamp,
                    transportMode = gpsMode ?: profile.transportMode
                ))
                saveLocationTimeline(this@LocationTimelineService, entries.take(10_000))
                sendBroadcast(Intent(ACTION_TIMELINE_CHANGED).setPackage(packageName))
            }.start()
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(TRACKING_NOTIFICATION_ID, trackingNotification())
        getSharedPreferences("lifesync_tracking", MODE_PRIVATE).edit().putBoolean("enabled", true).apply()
        requestLocationUpdates()
        if (loadProfile(this).autoDetectTransport) startTransportModeDetection(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "STOP") {
            getSharedPreferences("lifesync_tracking", MODE_PRIVATE).edit().putBoolean("enabled", false).apply()
            stopTransportModeDetection(this)
            locationManager?.removeUpdates(locationListener)
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    private fun requestLocationUpdates() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            getSharedPreferences("lifesync_tracking", MODE_PRIVATE).edit().putBoolean("enabled", false).apply()
            stopSelf()
            return
        }
        locationManager = getSystemService(LocationManager::class.java)
        try {
            listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
                .filter { locationManager?.isProviderEnabled(it) == true }
                .forEach { provider -> locationManager?.requestLocationUpdates(provider, 30_000L, 25f, locationListener, Looper.getMainLooper()) }
        } catch (_: SecurityException) {
            stopSelf()
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(TRACKING_CHANNEL_ID, "LifeSync location timeline", NotificationManager.IMPORTANCE_LOW).apply {
                    description = "Shown while LifeSync records visited places"
                    setSound(null, null)
                    enableVibration(false)
                    enableLights(false)
                }
            )
        }
    }

    private fun trackingNotification(): Notification {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Notification.Builder(this, TRACKING_CHANNEL_ID) else Notification.Builder(this)
        return builder.setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentTitle("LifeSync location timeline is on")
            .setContentText("Recording places and transport while you move")
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        locationManager?.removeUpdates(locationListener)
        stopTransportModeDetection(this)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        fun start(context: Context) {
            val intent = Intent(context, LocationTimelineService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent) else context.startService(intent)
        }
        fun stop(context: Context) {
            context.startService(Intent(context, LocationTimelineService::class.java).setAction("STOP"))
        }
    }
}
