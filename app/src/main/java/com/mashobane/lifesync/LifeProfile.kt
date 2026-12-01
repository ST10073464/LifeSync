package com.mashobane.lifesync

import android.content.Context
import org.json.JSONObject

internal const val PROFILE_PREFERENCES = "lifesync_profile"
internal const val PROFILE_KEY = "profile"
internal const val TIMELINE_PREFERENCES = "lifesync_location_timeline"
internal const val TIMELINE_KEY = "places"
private const val THEME_PREFERENCES = "lifesync_appearance"
private const val THEME_MODE_KEY = "theme_mode"

internal enum class LifeThemeMode(val label: String) {
    Automatic("Automatic"),
    Light("Light"),
    Dark("Dark")
}

internal fun loadThemeMode(context: Context): LifeThemeMode {
    val name = context.getSharedPreferences(THEME_PREFERENCES, Context.MODE_PRIVATE)
        .getString(THEME_MODE_KEY, LifeThemeMode.Automatic.name)
    return LifeThemeMode.entries.firstOrNull { it.name == name } ?: LifeThemeMode.Automatic
}

internal fun saveThemeMode(context: Context, mode: LifeThemeMode) {
    context.getSharedPreferences(THEME_PREFERENCES, Context.MODE_PRIVATE)
        .edit().putString(THEME_MODE_KEY, mode.name).apply()
}

internal data class LifeProfile(
    val name: String = "",
    val birthdayMillis: Long? = null,
    val photoUri: String? = null,
    val about: String = "",
    val transportMode: String = "Walking",
    val autoDetectTransport: Boolean = false,
    val showCalendarEvents: Boolean = false,
    val homeAddress: String = "",
    val workAddress: String = "",
    val sisterAddress: String = "",
    val savedPlaces: List<SavedPlace> = emptyList()
)

internal data class SavedPlace(
    val id: String = java.util.UUID.randomUUID().toString(),
    val label: String,
    val address: String
)

internal fun loadProfile(context: Context): LifeProfile {
    val value = context.getSharedPreferences(PROFILE_PREFERENCES, Context.MODE_PRIVATE)
        .getString(PROFILE_KEY, null) ?: return LifeProfile()
    return try {
        val json = JSONObject(value)
        val homeAddress = json.optString("homeAddress")
        val workAddress = json.optString("workAddress")
        val sisterAddress = json.optString("sisterAddress")
        val savedPlacesJson = json.optJSONArray("savedPlaces")
        val savedPlaces = if (savedPlacesJson != null) {
            List(savedPlacesJson.length()) { index ->
                val place = savedPlacesJson.getJSONObject(index)
                SavedPlace(
                    id = place.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
                    label = place.optString("label"),
                    address = place.optString("address")
                )
            }.filter { it.label.isNotBlank() && it.address.isNotBlank() }
        } else {
            listOfNotNull(
                homeAddress.takeIf { it.isNotBlank() }?.let { SavedPlace(label = "Home", address = it) },
                workAddress.takeIf { it.isNotBlank() }?.let { SavedPlace(label = "Work", address = it) },
                sisterAddress.takeIf { it.isNotBlank() }?.let { SavedPlace(label = "Sister", address = it) }
            )
        }
        LifeProfile(
            name = json.optString("name"),
            birthdayMillis = if (json.isNull("birthdayMillis")) null else json.optLong("birthdayMillis"),
            photoUri = json.optString("photoUri").takeIf { it.isNotBlank() && it != "null" },
            about = json.optString("about"),
            transportMode = json.optString("transportMode", "Walking"),
            autoDetectTransport = json.optBoolean("autoDetectTransport", false),
            showCalendarEvents = json.optBoolean("showCalendarEvents", false),
            homeAddress = homeAddress,
            workAddress = workAddress,
            sisterAddress = sisterAddress,
            savedPlaces = savedPlaces
        )
    } catch (_: Exception) {
        LifeProfile()
    }
}

internal fun saveProfile(context: Context, profile: LifeProfile) {
    val savedPlaces = org.json.JSONArray()
    profile.savedPlaces.forEach { place ->
        savedPlaces.put(JSONObject().put("id", place.id).put("label", place.label).put("address", place.address))
    }
    val value = JSONObject()
        .put("name", profile.name)
        .put("birthdayMillis", profile.birthdayMillis ?: JSONObject.NULL)
        .put("photoUri", profile.photoUri ?: JSONObject.NULL)
        .put("about", profile.about)
        .put("transportMode", profile.transportMode)
        .put("autoDetectTransport", profile.autoDetectTransport)
        .put("showCalendarEvents", profile.showCalendarEvents)
        .put("homeAddress", profile.homeAddress)
        .put("workAddress", profile.workAddress)
        .put("sisterAddress", profile.sisterAddress)
        .put("savedPlaces", savedPlaces)
    context.getSharedPreferences(PROFILE_PREFERENCES, Context.MODE_PRIVATE)
        .edit().putString(PROFILE_KEY, value.toString()).apply()
}

internal data class LocationTimelineEntry(
    val id: Long = System.currentTimeMillis(),
    val placeName: String,
    val latitude: Double,
    val longitude: Double,
    val visitedAtMillis: Long = System.currentTimeMillis(),
    val transportMode: String
)

internal fun loadLocationTimeline(context: Context): List<LocationTimelineEntry> {
    val value = context.getSharedPreferences(TIMELINE_PREFERENCES, Context.MODE_PRIVATE)
        .getString(TIMELINE_KEY, null) ?: return emptyList()
    return try {
        val items = org.json.JSONArray(value)
        List(items.length()) { index ->
            val item = items.getJSONObject(index)
            LocationTimelineEntry(
                id = item.optLong("id", System.currentTimeMillis() + index),
                placeName = item.optString("placeName"),
                latitude = item.optDouble("latitude"),
                longitude = item.optDouble("longitude"),
                visitedAtMillis = item.optLong("visitedAtMillis"),
                transportMode = item.optString("transportMode", "Walking")
            )
        }
    } catch (_: Exception) { emptyList() }
}

internal fun saveLocationTimeline(context: Context, entries: List<LocationTimelineEntry>) {
    val items = org.json.JSONArray()
    entries.forEach { entry ->
        items.put(
            JSONObject()
                .put("id", entry.id)
                .put("placeName", entry.placeName)
                .put("latitude", entry.latitude)
                .put("longitude", entry.longitude)
                .put("visitedAtMillis", entry.visitedAtMillis)
                .put("transportMode", entry.transportMode)
        )
    }
    context.getSharedPreferences(TIMELINE_PREFERENCES, Context.MODE_PRIVATE)
        .edit().putString(TIMELINE_KEY, items.toString()).apply()
}
