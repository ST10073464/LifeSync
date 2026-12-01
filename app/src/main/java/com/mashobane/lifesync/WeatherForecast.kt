package com.mashobane.lifesync

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.coroutines.resume

internal data class WeatherSnapshot(
    val temperatureC: Double,
    val feelsLikeC: Double,
    val highC: Double,
    val lowC: Double,
    val windKmh: Double,
    val weatherCode: Int,
    val updatedAtMillis: Long,
    val locationName: String? = null
)

private const val WEATHER_PREFERENCES = "lifesync_weather"
private const val WEATHER_CACHE_KEY = "current_weather"
private const val WEATHER_CACHE_MILLIS = 30L * 60L * 1000L

internal fun hasLocationPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

internal fun loadCachedWeather(context: Context): WeatherSnapshot? {
    val raw = context.getSharedPreferences(WEATHER_PREFERENCES, Context.MODE_PRIVATE)
        .getString(WEATHER_CACHE_KEY, null) ?: return null
    return try {
        val json = JSONObject(raw)
        val snapshot = WeatherSnapshot(
            temperatureC = json.getDouble("temperatureC"),
            feelsLikeC = json.getDouble("feelsLikeC"),
            highC = json.getDouble("highC"),
            lowC = json.getDouble("lowC"),
            windKmh = json.getDouble("windKmh"),
            weatherCode = json.getInt("weatherCode"),
            updatedAtMillis = json.getLong("updatedAtMillis"),
            locationName = json.optString("locationName").takeIf { it.isNotBlank() }
        )
        snapshot.takeIf { System.currentTimeMillis() - it.updatedAtMillis < WEATHER_CACHE_MILLIS }
    } catch (_: Exception) { null }
}

internal suspend fun fetchLocalWeather(context: Context): WeatherSnapshot = withContext(Dispatchers.IO) {
    val location = getCurrentLocation(context)
        ?: throw IllegalStateException("LifeSync could not get your location. Turn on Location and try again.")
    // Approximate to about a kilometre before sending coordinates to the forecast service.
    val latitude = roundToHundredth(location.latitude)
    val longitude = roundToHundredth(location.longitude)
    val locationName = try {
        @Suppress("DEPRECATION")
        Geocoder(context, Locale.getDefault()).getFromLocation(location.latitude, location.longitude, 1)
            ?.firstOrNull()?.let { address ->
                address.locality ?: address.subAdminArea ?: address.adminArea
            }
    } catch (_: Exception) { null }
    val url = URL(
        "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$latitude&longitude=$longitude" +
            "&current=temperature_2m,apparent_temperature,weather_code,wind_speed_10m" +
            "&daily=temperature_2m_max,temperature_2m_min&forecast_days=1" +
            "&timezone=Africa%2FJohannesburg"
    )
    val connection = (url.openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 12_000
        readTimeout = 12_000
        setRequestProperty("Accept", "application/json")
        setRequestProperty("User-Agent", "LifeSync Android")
    }
    try {
        val body = connection.inputStream.bufferedReader().use { it.readText() }
        val response = JSONObject(body)
        val current = response.getJSONObject("current")
        val daily = response.getJSONObject("daily")
        val snapshot = WeatherSnapshot(
            temperatureC = current.getDouble("temperature_2m"),
            feelsLikeC = current.getDouble("apparent_temperature"),
            highC = daily.getJSONArray("temperature_2m_max").getDouble(0),
            lowC = daily.getJSONArray("temperature_2m_min").getDouble(0),
            windKmh = current.getDouble("wind_speed_10m"),
            weatherCode = current.getInt("weather_code"),
            updatedAtMillis = System.currentTimeMillis(),
            locationName = locationName
        )
        saveWeather(context, snapshot)
        snapshot
    } finally {
        connection.disconnect()
    }
}

private fun roundToHundredth(value: Double): String = String.format(Locale.US, "%.2f", value)

private suspend fun getCurrentLocation(context: Context): Location? = suspendCancellableCoroutine { continuation ->
    if (!hasLocationPermission(context)) {
        continuation.resume(null)
        return@suspendCancellableCoroutine
    }
    val tokenSource = CancellationTokenSource()
    continuation.invokeOnCancellation { tokenSource.cancel() }
    try {
        val fused = LocationServices.getFusedLocationProviderClient(context)
        fused.lastLocation.addOnCompleteListener { lastTask ->
            if (!continuation.isActive) return@addOnCompleteListener
            val last = if (lastTask.isSuccessful) lastTask.result else null
            if (last != null) {
                continuation.resume(last)
            } else {
                fused.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, tokenSource.token)
                    .addOnCompleteListener { currentTask ->
                        if (continuation.isActive) continuation.resume(if (currentTask.isSuccessful) currentTask.result else null)
                    }
            }
        }
    } catch (_: SecurityException) {
        if (continuation.isActive) continuation.resume(null)
    } catch (_: Exception) {
        if (continuation.isActive) continuation.resume(null)
    }
}

internal fun saveWeather(context: Context, snapshot: WeatherSnapshot) {
    val json = JSONObject()
        .put("temperatureC", snapshot.temperatureC)
        .put("feelsLikeC", snapshot.feelsLikeC)
        .put("highC", snapshot.highC)
        .put("lowC", snapshot.lowC)
        .put("windKmh", snapshot.windKmh)
        .put("weatherCode", snapshot.weatherCode)
        .put("updatedAtMillis", snapshot.updatedAtMillis)
        .put("locationName", snapshot.locationName)
    context.getSharedPreferences(WEATHER_PREFERENCES, Context.MODE_PRIVATE)
        .edit().putString(WEATHER_CACHE_KEY, json.toString()).apply()
}

internal fun weatherDescription(code: Int): String = when (code) {
    0 -> "Clear sky"
    1 -> "Mostly clear"
    2 -> "Partly cloudy"
    3 -> "Overcast"
    45, 48 -> "Foggy"
    51, 53, 55 -> "Drizzle"
    56, 57 -> "Freezing drizzle"
    61, 63, 65 -> "Rain"
    66, 67 -> "Freezing rain"
    71, 73, 75, 77 -> "Snow"
    80, 81, 82 -> "Rain showers"
    85, 86 -> "Snow showers"
    95, 96, 99 -> "Thunderstorms"
    else -> "Current conditions"
}

internal fun weatherSymbol(code: Int): String = when (code) {
    0 -> "☀️"
    1, 2 -> "🌤️"
    3 -> "☁️"
    45, 48 -> "🌫️"
    51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> "🌧️"
    71, 73, 75, 77, 85, 86 -> "❄️"
    95, 96, 99 -> "⛈️"
    else -> "🌤️"
}
