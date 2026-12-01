package com.mashobane.lifesync

import android.content.Context
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Looper
import android.os.Bundle
import android.widget.Toast
import android.provider.Settings
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.produceState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mashobane.lifesync.ui.theme.LifeSyncTheme
import org.json.JSONArray
import org.json.JSONObject
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import java.time.LocalDate
import java.time.YearMonth
import java.time.Instant
import java.time.ZoneOffset
import java.time.LocalTime
import java.time.LocalDateTime
import java.time.DayOfWeek
import java.time.temporal.TemporalAdjusters
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.io.File
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import java.time.ZoneId

private var darkPaletteActive by mutableStateOf(false)
private val Ink get() = if (darkPaletteActive) Color(0xFFE6EEE9) else Color(0xFF20302B)
private val MutedInk get() = if (darkPaletteActive) Color(0xFFAAB7B0) else Color(0xFF78847E)
private val Forest get() = if (darkPaletteActive) Color(0xFF80C9A5) else Color(0xFF236B52)
private val ActionGreen get() = if (darkPaletteActive) Color(0xFF58A87C) else Color(0xFF197B54)
private val ForestSurface get() = if (darkPaletteActive) Color(0xFF174E3C) else Color(0xFF236B52)
private val DisabledButton get() = if (darkPaletteActive) Color(0xFF394940) else Color(0xFFDCE6E0)
private val Mint get() = if (darkPaletteActive) Color(0xFF203D31) else Color(0xFFE6F2EC)
private val Canvas get() = if (darkPaletteActive) Color(0xFF111714) else Color(0xFFF6F8F5)
private val Amber get() = if (darkPaletteActive) Color(0xFF443B22) else Color(0xFFF4E7C9)
private val CardSurface get() = if (darkPaletteActive) Color(0xFF1D2622) else Color.White
private val BottomBarSurface get() = if (darkPaletteActive) Color(0xFF202A25) else Color(0xFFDDE5E0)
private val GameTileSurface get() = if (darkPaletteActive) Color(0xFF29332E) else Color(0xFFF4F7F4)

internal enum class LifeArea(val label: String, val symbol: String) {
    Profile("Profile", "●"),
    Study("Tasks", "▤"),
    Today("Today", "☀"),
    Home("Home", "⌂"),
    Together("Circle", "♡"),
    Settings("Settings", "⚙")
}

private enum class TaskRecurrence(val label: String, val intervalDays: Int) {
    None("Does not repeat", 0),
    Daily("Daily", 1),
    Weekly("Weekly", 7),
    EveryTwoWeeks("Every 2 weeks", 14)
}

internal data class LifeTask(
    val title: String,
    val detail: String,
    val area: LifeArea,
    val time: String,
    val isComplete: Boolean = false,
    val dueDateMillis: Long? = null,
    val reminderEnabled: Boolean = false,
    val reminderTimeMinutes: Int = 9 * 60,
    val listName: String? = null,
    val repeatEveryDays: Int = 0,
    val id: Long = System.currentTimeMillis(),
    val productDetailsJson: String? = null,
    val productCount: Int = 1
)

internal const val TASKS_PREFERENCES = "lifesync_tasks"
internal const val TASKS_KEY = "tasks"
private const val TASK_LISTS_PREFERENCES = "lifesync_task_lists"
private const val VEHICLE_EVIDENCE_PREFERENCES = "lifesync_vehicle_evidence"
private const val VEHICLE_EVIDENCE_KEY = "records"

private data class VehicleEvidenceRecord(
    val id: Long = System.currentTimeMillis(),
    val photoUri: String,
    val plateNumber: String,
    val photoTakenAtMillis: Long?,
    val makeModel: String = "",
    val color: String = "",
    val identifyingNotes: String = ""
)

private fun loadVehicleEvidence(context: Context): List<VehicleEvidenceRecord> {
    val stored = context.getSharedPreferences(VEHICLE_EVIDENCE_PREFERENCES, Context.MODE_PRIVATE)
        .getString(VEHICLE_EVIDENCE_KEY, null) ?: return emptyList()
    return runCatching {
        val items = JSONArray(stored)
        List(items.length()) { index ->
            val item = items.getJSONObject(index)
            VehicleEvidenceRecord(
                id = item.optLong("id", System.currentTimeMillis() + index),
                photoUri = item.optString("photoUri"),
                plateNumber = item.optString("plateNumber"),
                photoTakenAtMillis = if (item.isNull("photoTakenAtMillis")) null else item.optLong("photoTakenAtMillis"),
                makeModel = item.optString("makeModel"),
                color = item.optString("color"),
                identifyingNotes = item.optString("identifyingNotes")
            )
        }.filter { it.photoUri.isNotBlank() }
    }.getOrDefault(emptyList())
}

private fun saveVehicleEvidence(context: Context, records: List<VehicleEvidenceRecord>) {
    val items = JSONArray()
    records.forEach { record ->
        items.put(JSONObject()
            .put("id", record.id)
            .put("photoUri", record.photoUri)
            .put("plateNumber", record.plateNumber)
            .put("photoTakenAtMillis", record.photoTakenAtMillis ?: JSONObject.NULL)
            .put("makeModel", record.makeModel)
            .put("color", record.color)
            .put("identifyingNotes", record.identifyingNotes))
    }
    context.getSharedPreferences(VEHICLE_EVIDENCE_PREFERENCES, Context.MODE_PRIVATE)
        .edit().putString(VEHICLE_EVIDENCE_KEY, items.toString()).apply()
}

private fun readPhotoTakenAt(context: Context, uri: Uri): Long? {
    val exifTime = runCatching {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val exif = ExifInterface(stream)
            val original = exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)
                ?: exif.getAttribute(ExifInterface.TAG_DATETIME)
            original?.let {
                LocalDateTime.parse(it, DateTimeFormatter.ofPattern("yyyy:MM:dd HH:mm:ss", Locale.ROOT))
                    .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            }
        }
    }.getOrNull()
    if (exifTime != null) return exifTime
    return runCatching {
        context.contentResolver.query(
            uri,
            arrayOf(MediaStore.Images.ImageColumns.DATE_TAKEN),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getLong(0).takeIf { it > 0L } else null
        }
    }.getOrNull()
}

private fun suggestPlateFromText(text: String): String? = text.lineSequence()
    .map { it.trim().replace(Regex("\\s+"), " ") }
    .firstOrNull { line ->
        val compact = line.filter(Char::isLetterOrDigit)
        val letters = compact.count(Char::isLetter)
        val digits = compact.count(Char::isDigit)
        compact.length in 5..10 && letters in 2..6 && digits in 2..7
    }

private fun loadTaskLists(context: Context, area: LifeArea): List<String> {
    val json = context.getSharedPreferences(TASK_LISTS_PREFERENCES, Context.MODE_PRIVATE)
        .getString(area.name, null) ?: return emptyList()
    return try {
        val array = JSONArray(json)
        List(array.length()) { array.getString(it) }
    } catch (_: Exception) { emptyList() }
}

private fun saveTaskLists(context: Context, area: LifeArea, names: List<String>) {
    val json = JSONArray().apply { names.forEach(::put) }
    context.getSharedPreferences(TASK_LISTS_PREFERENCES, Context.MODE_PRIVATE)
        .edit().putString(area.name, json.toString()).apply()
}

private data class GroceryProductLookup(
    val name: String,
    val barcode: String,
    val found: Boolean,
    val detailsJson: String? = null,
    val count: Int = 1,
    val photoUri: String? = null
)

private data class ProductSizeFlavor(val size: String, val flavor: String)

private fun lookupGroceryProduct(barcode: String): GroceryProductLookup {
    return try {
        val connection = java.net.URL(
            "https://world.openfoodfacts.org/api/v3/product/${Uri.encode(barcode)}?product_type=all&fields=all&cc=za&lc=en&tags_lc=en"
        ).openConnection() as java.net.HttpURLConnection
        connection.connectTimeout = 8_000
        connection.readTimeout = 8_000
        connection.instanceFollowRedirects = true
        connection.setRequestProperty("User-Agent", "LifeSync/1.0 (Android barcode product lookup)")
        try {
            val response = connection.inputStream.bufferedReader().use { it.readText() }
            val result = JSONObject(response)
            val product = result.optJSONObject("product")
            val lookupStatus = result.opt("status")?.toString().orEmpty()
            val lookupSucceeded = lookupStatus == "1" || lookupStatus.startsWith("success", ignoreCase = true)
            if (!lookupSucceeded || product == null) {
                return GroceryProductLookup(
                    "Product $barcode", barcode, false,
                    JSONObject().put("lookup_status", "not_found").put("code", barcode).toString()
                )
            }
            val productName = product.optString("product_name").trim()
            val brand = product.optString("brands").split(',').firstOrNull()?.trim().orEmpty()
            val quantity = product.optString("quantity").trim()
            val name = listOf(brand, productName).filter { it.isNotBlank() }.distinct().joinToString(" ")
                .let { base -> if (base.isNotBlank() && quantity.isNotBlank()) "$base, $quantity" else base }
            if (productName.isBlank()) GroceryProductLookup(
                "Product $barcode", barcode, false,
                product.put("lookup_status", "missing_name").toString()
            ) else GroceryProductLookup(name, barcode, true, product.toString())
        } finally {
            connection.disconnect()
        }
    } catch (_: Exception) {
        GroceryProductLookup(
            "Product $barcode", barcode, false,
            JSONObject().put("lookup_status", "unavailable").put("code", barcode).toString()
        )
    }
}

private fun productDetailsWithPhoto(detailsJson: String?, photoUri: Uri): String =
    runCatching { JSONObject(detailsJson ?: "{}") }
        .getOrElse { JSONObject() }
        .put("user_photo_uri", photoUri.toString())
        .toString()

private fun productImageSource(detailsJson: String?): String? {
    val product = runCatching { JSONObject(detailsJson ?: "{}") }.getOrNull() ?: return null
    return sequenceOf("user_photo_uri", "image_url", "image_front_url")
        .map { product.optString(it).trim() }
        .firstOrNull { it.isNotBlank() && it != "null" }
}

private fun productVariantSummary(detailsJson: String?): String? {
    val product = runCatching { JSONObject(detailsJson ?: "{}") }.getOrNull() ?: return null
    val variants = product.optJSONArray("user_variants") ?: return null
    return (0 until variants.length()).mapNotNull { index ->
        val variant = variants.optJSONObject(index) ?: return@mapNotNull null
        listOf(variant.optString("size"), variant.optString("flavor"))
            .filter { it.isNotBlank() }
            .joinToString(" · ")
            .takeIf { it.isNotBlank() }
    }.joinToString(" / ").takeIf { it.isNotBlank() }
}

private fun createGroceryProductPhotoUri(context: Context): Uri {
    val directory = File(context.filesDir, "grocery-product-photos").apply { mkdirs() }
    val photoFile = File.createTempFile("product-", ".jpg", directory)
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
}

private fun defaultTasks() = listOf(
    LifeTask("Review networking notes", "Study · 45 min", LifeArea.Study, "10:00"),
    LifeTask("Pick up groceries", "Home · On your way back", LifeArea.Home, "16:30"),
    LifeTask("Check in with someone you care about", "Together · A little moment matters", LifeArea.Together, "Tonight")
)

internal fun loadTasks(context: Context): List<LifeTask> {
    val savedTasks = context.getSharedPreferences(TASKS_PREFERENCES, Context.MODE_PRIVATE)
        .getString(TASKS_KEY, null) ?: return defaultTasks()

    return try {
        val array = JSONArray(savedTasks)
        List(array.length()) { index ->
            val item = array.getJSONObject(index)
            LifeTask(
                title = item.getString("title"),
                detail = item.getString("detail"),
                area = LifeArea.valueOf(item.getString("area")),
                time = item.getString("time"),
                isComplete = item.optBoolean("isComplete", false),
                dueDateMillis = if (item.isNull("dueDateMillis")) null else item.getLong("dueDateMillis"),
                reminderEnabled = item.optBoolean("reminderEnabled", false),
                reminderTimeMinutes = item.optInt("reminderTimeMinutes", 9 * 60).coerceIn(0, 1439),
                listName = if (item.isNull("listName")) null else item.optString("listName").takeIf { it.isNotBlank() },
                repeatEveryDays = item.optInt("repeatEveryDays", 0).coerceIn(0, 14),
                id = item.optLong("id", System.currentTimeMillis() + index),
                productDetailsJson = item.optString("productDetailsJson").takeIf { it.isNotBlank() && it != "null" },
                productCount = item.optInt("productCount", 1).coerceAtLeast(1)
            )
        }
    } catch (_: Exception) {
        defaultTasks()
    }
}

private fun saveTasks(context: Context, tasks: List<LifeTask>) {
    val array = JSONArray()
    tasks.forEach { task ->
        array.put(
            JSONObject()
                .put("title", task.title)
                .put("detail", task.detail)
                .put("area", task.area.name)
                .put("time", task.time)
                .put("isComplete", task.isComplete)
                .put("dueDateMillis", task.dueDateMillis ?: JSONObject.NULL)
                .put("reminderEnabled", task.reminderEnabled)
                .put("reminderTimeMinutes", task.reminderTimeMinutes)
                .put("listName", task.listName ?: JSONObject.NULL)
                .put("repeatEveryDays", task.repeatEveryDays)
                .put("productDetailsJson", task.productDetailsJson ?: JSONObject.NULL)
                .put("productCount", task.productCount)
                .put("id", task.id)
        )
    }
    context.getSharedPreferences(TASKS_PREFERENCES, Context.MODE_PRIVATE)
        .edit()
        .putString(TASKS_KEY, array.toString())
        .apply()
}

class MainActivity : ComponentActivity() {
    private var taskToOpen by mutableStateOf<Long?>(null)
    private var birthdayToOpen by mutableStateOf<Long?>(null)
    private var openToday by mutableStateOf(false)

    override fun onStart() {
        super.onStart()
        val trackingWasEnabled = getSharedPreferences("lifesync_tracking", Context.MODE_PRIVATE)
            .getBoolean("enabled", false)
        val locationPermissionGranted = checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        // Resume only after the user has explicitly enabled Find me once. Starting from
        // the visible Activity keeps Android's foreground-service rules satisfied.
        if (trackingWasEnabled && locationPermissionGranted) {
            LocationTimelineService.start(this)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        clearExpiredBirthdayNotifications(this)
        taskToOpen = intent.getLongExtra(EXTRA_OPEN_TASK_ID, 0L).takeIf { it != 0L }
        birthdayToOpen = intent.getLongExtra(EXTRA_OPEN_BIRTHDAY_ID, 0L).takeIf { it != 0L }
        openToday = intent.getBooleanExtra(EXTRA_OPEN_TODAY, false)
        enableEdgeToEdge()
        setContent {
            var themeMode by remember { mutableStateOf(loadThemeMode(this@MainActivity)) }
            val systemDark = isSystemInDarkTheme()
            val useDarkTheme = when (themeMode) {
                LifeThemeMode.Automatic -> systemDark
                LifeThemeMode.Light -> false
                LifeThemeMode.Dark -> true
            }
            SideEffect {
                darkPaletteActive = useDarkTheme
                WindowInsetsControllerCompat(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !useDarkTheme
                    isAppearanceLightNavigationBars = !useDarkTheme
                }
            }
            LifeSyncTheme(darkTheme = useDarkTheme, dynamicColor = false) {
                LifeSyncApp(
                    targetTaskId = taskToOpen,
                    onTargetTaskOpened = { taskToOpen = null },
                    targetBirthdayId = birthdayToOpen,
                    onTargetBirthdayOpened = { birthdayToOpen = null },
                    openToday = openToday,
                    onTodayOpened = { openToday = false },
                    themeMode = themeMode,
                    onThemeModeChanged = { mode ->
                        themeMode = mode
                        saveThemeMode(this@MainActivity, mode)
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        taskToOpen = intent.getLongExtra(EXTRA_OPEN_TASK_ID, 0L).takeIf { it != 0L }
        birthdayToOpen = intent.getLongExtra(EXTRA_OPEN_BIRTHDAY_ID, 0L).takeIf { it != 0L }
        openToday = intent.getBooleanExtra(EXTRA_OPEN_TODAY, false)
    }
}

internal const val EXTRA_OPEN_TASK_ID = "open_task_id"
internal const val EXTRA_OPEN_TODAY = "open_today"

@Composable
private fun LifeSyncApp(
    targetTaskId: Long?,
    onTargetTaskOpened: () -> Unit,
    targetBirthdayId: Long?,
    onTargetBirthdayOpened: () -> Unit,
    openToday: Boolean,
    onTodayOpened: () -> Unit,
    themeMode: LifeThemeMode = LifeThemeMode.Automatic,
    onThemeModeChanged: (LifeThemeMode) -> Unit = {}
) {
    val navigationAreas = listOf(LifeArea.Profile, LifeArea.Study, LifeArea.Today, LifeArea.Together, LifeArea.Settings)
    var selectedArea by remember { mutableIntStateOf(navigationAreas.indexOf(LifeArea.Today)) }
    val context = LocalContext.current
    var profile by remember { mutableStateOf(loadProfile(context)) }
    var digestSettings by remember { mutableStateOf(loadTomorrowDigestSettings(context)) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val tasks = remember {
        mutableStateListOf<LifeTask>().apply { addAll(loadTasks(context)) }
    }
    val birthdayPeople = remember {
        mutableStateListOf<BirthdayPerson>().apply { addAll(loadBirthdays(context)) }
    }
    val locationTimeline = remember {
        mutableStateListOf<LocationTimelineEntry>().apply { addAll(loadLocationTimeline(context)) }
    }
    DisposableEffect(context) {
        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (intent.action == ACTION_TRANSPORT_MODE_CHANGED) profile = loadProfile(context)
                if (intent.action == ACTION_TIMELINE_CHANGED) {
                    locationTimeline.clear()
                    locationTimeline.addAll(loadLocationTimeline(context))
                }
            }
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            android.content.IntentFilter().apply {
                addAction(ACTION_TRANSPORT_MODE_CHANGED)
                addAction(ACTION_TIMELINE_CHANGED)
            },
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        onDispose { context.unregisterReceiver(receiver) }
    }
    LaunchedEffect(targetTaskId, targetBirthdayId, openToday) {
        if (targetTaskId != null) selectedArea = navigationAreas.indexOf(LifeArea.Today)
        if (targetBirthdayId != null) selectedArea = navigationAreas.indexOf(LifeArea.Together)
        if (openToday) {
            selectedArea = navigationAreas.indexOf(LifeArea.Today)
            onTodayOpened()
        }
    }
    fun saveBirthday(person: BirthdayPerson) {
        val index = birthdayPeople.indexOfFirst { it.id == person.id }
        if (index < 0) birthdayPeople.add(person) else birthdayPeople[index] = person
        saveBirthdays(context, birthdayPeople)
        scheduleBirthdayReminder(context, person)
    }
    fun removeBirthday(person: BirthdayPerson) {
        birthdayPeople.removeAll { it.id == person.id }
        saveBirthdays(context, birthdayPeople)
        cancelBirthdayReminders(context, person.id)
    }
    fun updateProfile(updated: LifeProfile) {
        val trackingEnabled = context.getSharedPreferences("lifesync_tracking", Context.MODE_PRIVATE).getBoolean("enabled", false)
        if (trackingEnabled && profile.autoDetectTransport != updated.autoDetectTransport) {
            if (updated.autoDetectTransport) startTransportModeDetection(context) else stopTransportModeDetection(context)
        }
        profile = updated
        saveProfile(context, updated)
    }
    fun updateDigestSettings(updated: TomorrowDigestSettings) {
        digestSettings = updated
        saveTomorrowDigestSettings(context, updated)
    }
    fun recordVisitedPlace(entry: LocationTimelineEntry) {
        locationTimeline.add(0, entry)
        while (locationTimeline.size > 10_000) locationTimeline.removeAt(locationTimeline.lastIndex)
        saveLocationTimeline(context, locationTimeline)
    }
    fun deleteVisitedPlace(id: Long) {
        locationTimeline.removeAll { it.id == id }
        saveLocationTimeline(context, locationTimeline)
    }

    fun updateVisitedPlaceMode(id: Long, mode: String) {
        val index = locationTimeline.indexOfFirst { it.id == id }
        if (index < 0) return
        locationTimeline[index] = locationTimeline[index].copy(transportMode = mode)
        saveLocationTimeline(context, locationTimeline)
    }
    fun setTaskComplete(index: Int, isComplete: Boolean) {
        val changedTask = tasks[index].copy(isComplete = isComplete)
        tasks[index] = changedTask
        if (isComplete && changedTask.repeatEveryDays > 0 && changedTask.dueDateMillis != null) {
            var nextDate = Instant.ofEpochMilli(changedTask.dueDateMillis).atZone(ZoneOffset.UTC).toLocalDate()
                .plusDays(changedTask.repeatEveryDays.toLong())
            val todayUtc = LocalDate.now(ZoneOffset.UTC)
            while (!nextDate.isAfter(todayUtc)) nextDate = nextDate.plusDays(changedTask.repeatEveryDays.toLong())
            val nextTask = changedTask.copy(
                isComplete = false,
                dueDateMillis = nextDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
                id = (tasks.maxOfOrNull { it.id } ?: 0L) + 1L
            )
            tasks.add(0, nextTask)
            scheduleTaskReminder(context, nextTask)
            coroutineScope.launch { snackbarHostState.showSnackbar("Next occurrence added") }
        }
        saveTasks(context, tasks)
        if (isComplete) cancelTaskReminderNotification(context, changedTask.id)
        scheduleTaskReminder(context, changedTask)
    }
    fun addTask(area: LifeArea, title: String, detail: String, time: String, dueDateMillis: Long?, reminderEnabled: Boolean, reminderTimeMinutes: Int, listName: String?, repeatEveryDays: Int, productDetailsJson: String? = null) {
        val task = LifeTask(
                title = title,
                detail = detail.ifBlank { area.label },
                area = area,
                time = time,
                dueDateMillis = dueDateMillis,
                reminderEnabled = reminderEnabled,
                reminderTimeMinutes = reminderTimeMinutes,
                listName = listName,
                repeatEveryDays = repeatEveryDays,
                productDetailsJson = productDetailsJson
            )
        tasks.add(0, task)
        saveTasks(context, tasks)
        scheduleTaskReminder(context, task)
        coroutineScope.launch { snackbarHostState.showSnackbar("Task saved") }
    }
    fun setTaskProductCount(index: Int, count: Int) {
        if (index !in tasks.indices) return
        tasks[index] = tasks[index].copy(productCount = count.coerceAtLeast(1))
        saveTasks(context, tasks)
    }
    fun setTaskProductDetails(index: Int, detailsJson: String) {
        if (index !in tasks.indices) return
        tasks[index] = tasks[index].copy(productDetailsJson = detailsJson)
        saveTasks(context, tasks)
    }
    fun updateTask(index: Int, title: String, detail: String, time: String, dueDateMillis: Long?, reminderEnabled: Boolean, reminderTimeMinutes: Int, listName: String?, repeatEveryDays: Int) {
        val oldTask = tasks[index]
        tasks[index] = oldTask.copy(
            title = title,
            detail = detail.ifBlank { oldTask.area.label },
            time = time,
            dueDateMillis = dueDateMillis,
            reminderEnabled = reminderEnabled,
            reminderTimeMinutes = reminderTimeMinutes,
            listName = listName,
            repeatEveryDays = repeatEveryDays
        )
        saveTasks(context, tasks)
        cancelTaskReminderNotification(context, tasks[index].id)
        scheduleTaskReminder(context, tasks[index])
        coroutineScope.launch {
            snackbarHostState.showSnackbar(
                message = "Task updated",
                withDismissAction = true,
                duration = SnackbarDuration.Long
            )
        }
    }
    fun deleteTask(index: Int) {
        val removedTask = tasks.removeAt(index)
        cancelTaskReminder(context, removedTask.id)
        cancelTaskReminderNotification(context, removedTask.id)
        saveTasks(context, tasks)
        coroutineScope.launch {
            val result = snackbarHostState.showSnackbar(
                message = "Task deleted",
                actionLabel = "UNDO",
                withDismissAction = true,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                tasks.add(index.coerceAtMost(tasks.size), removedTask)
                saveTasks(context, tasks)
                scheduleTaskReminder(context, removedTask)
            }
        }
    }

    Scaffold(
        containerColor = Canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(containerColor = BottomBarSurface, tonalElevation = 0.dp) {
                navigationAreas.forEachIndexed { index, area ->
                    val selected = selectedArea == index
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(
                                interactionSource = remember(area) { MutableInteractionSource() },
                                indication = null,
                                role = Role.Tab,
                                onClick = { selectedArea = index }
                            )
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        when (area) {
                            LifeArea.Profile -> ProfilePhoto(profile.photoUri, profile.name, Modifier.size(30.dp))
                            LifeArea.Today -> Surface(color = ForestSurface, shape = CircleShape, modifier = Modifier.size(48.dp)) {
                                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                                    Text(area.symbol, fontSize = 20.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                            else -> Text(area.symbol, fontSize = 22.sp, color = Forest)
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            area.label,
                            fontSize = if (selected) 12.sp else 11.sp,
                            color = if (selected) Forest else Ink,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        )
                        if (selected && area != LifeArea.Today) {
                            Spacer(Modifier.height(2.dp))
                            Surface(
                                color = ActionGreen,
                                shape = CircleShape,
                                modifier = Modifier.size(5.dp)
                            ) { }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        when (navigationAreas[selectedArea]) {
            LifeArea.Profile -> ProfileScreen(
                profile = profile,
                themeMode = themeMode,
                onThemeModeChanged = onThemeModeChanged,
                onSaveProfile = ::updateProfile,
                digestSettings = digestSettings,
                onDigestSettingsChanged = ::updateDigestSettings,
                locationTimeline = locationTimeline,
                onDeleteVisitedPlace = ::deleteVisitedPlace,
                onUpdateVisitedPlaceMode = ::updateVisitedPlaceMode,
                onPlaceVisited = ::recordVisitedPlace,
                modifier = Modifier.padding(innerPadding)
            )
            LifeArea.Today -> TodayScreen(
                tasks = tasks,
                ownerName = profile.name,
                ownerBirthdayMillis = profile.birthdayMillis,
                birthdayPeople = birthdayPeople,
                targetTaskId = targetTaskId,
                onTargetTaskOpened = onTargetTaskOpened,
                onTaskChecked = ::setTaskComplete,
                onEditTask = ::updateTask,
                onDeleteTask = ::deleteTask,
                showPhoneCalendarEvents = profile.showCalendarEvents,
                modifier = Modifier.padding(innerPadding)
            )
            LifeArea.Study -> TaskScreen(
                title = "Home & Study",
                subtitle = "Keep study sessions and home tasks moving.",
                tasks = tasks,
                birthdayPeople = birthdayPeople,
                ownerName = profile.name,
                ownerBirthdayMillis = profile.birthdayMillis,
                showPhoneCalendarEvents = profile.showCalendarEvents,
                area = LifeArea.Study,
                onTaskChecked = ::setTaskComplete,
                onProductCountChanged = ::setTaskProductCount,
                onProductDetailsChanged = ::setTaskProductDetails,
                onEditTask = ::updateTask,
                onDeleteTask = ::deleteTask,
                onAddTask = { title, detail, time, dueDate, reminder, reminderTime, listName, repeatEveryDays, productDetailsJson -> addTask(LifeArea.Study, title, detail, time, dueDate, reminder, reminderTime, listName, repeatEveryDays, productDetailsJson) },
                modifier = Modifier.padding(innerPadding)
            )
            LifeArea.Home -> Unit
            LifeArea.Together -> TogetherScreen(
                people = birthdayPeople,
                targetBirthdayId = targetBirthdayId,
                onTargetBirthdayOpened = onTargetBirthdayOpened,
                onSaveBirthday = ::saveBirthday,
                onDeleteBirthday = ::removeBirthday,
                modifier = Modifier.padding(innerPadding)
            )
            LifeArea.Settings -> ProfileScreen(
                profile = profile,
                themeMode = themeMode,
                onThemeModeChanged = onThemeModeChanged,
                onSaveProfile = ::updateProfile,
                digestSettings = digestSettings,
                onDigestSettingsChanged = ::updateDigestSettings,
                locationTimeline = locationTimeline,
                onDeleteVisitedPlace = ::deleteVisitedPlace,
                onUpdateVisitedPlaceMode = ::updateVisitedPlaceMode,
                modifier = Modifier.padding(innerPadding),
                settingsOnly = true
            )
        }
    }
}

@Composable
private fun TodayScreen(
    tasks: List<LifeTask>,
    ownerName: String,
    ownerBirthdayMillis: Long?,
    birthdayPeople: List<BirthdayPerson>,
    targetTaskId: Long?,
    onTargetTaskOpened: () -> Unit,
    onTaskChecked: (Int, Boolean) -> Unit,
    onEditTask: (Int, String, String, String, Long?, Boolean, Int, String?, Int) -> Unit,
    onDeleteTask: (Int) -> Unit,
    showPhoneCalendarEvents: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val greeting by produceState(initialValue = southAfricanGreeting(ownerName), ownerName) {
        while (true) {
            value = southAfricanGreeting(ownerName)
            delay(60_000L)
        }
    }
    val currentDate by produceState(initialValue = LocalDate.now()) {
        while (true) {
            val nextDayMillis = value.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            delay((nextDayMillis - System.currentTimeMillis()).coerceAtLeast(1L))
            value = LocalDate.now()
        }
    }
    var editingIndex by remember { mutableIntStateOf(-1) }
    val doneCount = tasks.count { it.isComplete }
    val today = LocalDate.now(ZoneOffset.UTC)
    val localToday = currentDate
    val phoneEvents by produceState(emptyList<PhoneCalendarEvent>(), showPhoneCalendarEvents, localToday) {
        value = if (showPhoneCalendarEvents) withContext(Dispatchers.IO) {
            val zone = ZoneId.systemDefault()
            loadPhoneCalendarEvents(context, localToday.atStartOfDay(zone).toInstant().toEpochMilli(), localToday.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli())
                .filter { it.occursOn(localToday, zone) }
        } else emptyList()
    }
    val isOwnerBirthday = ownerBirthdayMillis?.let { isBirthdayOn(it, currentDate) } == true
    val birthdaysToday = birthdayPeople.filter { isBirthdayOn(it.birthdayMillis, currentDate) }
    fun taskDate(index: Int): LocalDate? = tasks[index].dueDateMillis?.let {
        Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
    }
    val overdue = tasks.indices.filter { !tasks[it].isComplete && taskDate(it)?.isBefore(today) == true }
        .sortedBy { taskDate(it) }
    val dueToday = tasks.indices.filter { !tasks[it].isComplete && taskDate(it) == today }
        .sortedBy { tasks[it].time }
    val upcoming = tasks.indices.filter { !tasks[it].isComplete && (taskDate(it) == null || taskDate(it)!!.isAfter(today)) }
        .sortedWith(compareBy({ taskDate(it) ?: LocalDate.MAX }, { tasks[it].time }))
    val completed = tasks.indices.filter { tasks[it].isComplete }
        .sortedWith(compareBy({ taskDate(it) ?: LocalDate.MAX }, { tasks[it].time }))
    val sections = buildList {
        if (overdue.isNotEmpty()) add("Overdue" to overdue)
        add("Due today" to dueToday)
        if (upcoming.isNotEmpty()) add("Upcoming" to upcoming)
        if (completed.isNotEmpty()) add("Completed" to completed)
    }
    val taskRowPositions = mutableMapOf<Long, Int>()
    var nextLazyIndex = 2
    sections.forEach { (_, indices) ->
        nextLazyIndex++
        indices.forEach { index ->
            taskRowPositions[tasks[index].id] = nextLazyIndex
            nextLazyIndex++
        }
        if (indices.isEmpty()) nextLazyIndex++
    }
    val listState = rememberLazyListState()
    LaunchedEffect(targetTaskId, tasks.size) {
        if (targetTaskId != null) {
            val taskIndex = tasks.indexOfFirst { it.id == targetTaskId }
            if (taskIndex >= 0) {
                taskRowPositions[targetTaskId]?.let { listState.animateScrollToItem(it) }
                editingIndex = taskIndex
            }
            onTargetTaskOpened()
        }
    }
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 22.dp, top = 22.dp, end = 22.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        currentDate.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())),
                        color = MutedInk,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        greeting,
                        color = Ink,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(shape = CircleShape, color = Mint, modifier = Modifier.size(46.dp)) {
                    androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                        Text("✦", color = Forest, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item { FocusCard(doneCount = doneCount, totalCount = tasks.size, date = currentDate) }
        item { TodayChatsCard(birthdayPeople) }
        item { SafetyEvidenceCard() }
        if (isOwnerBirthday || birthdaysToday.isNotEmpty() || phoneEvents.isNotEmpty()) {
            item { DayEventsCard(currentDate, ownerName, isOwnerBirthday, birthdaysToday, phoneEvents) }
        }
        sections.forEach { (title, indices) ->
            item(key = "section-$title") {
                Text("$title${if (indices.isEmpty()) "" else " · ${indices.size}"}", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            }
            if (indices.isEmpty()) {
                item(key = "empty-$title") {
                    Text("Nothing due today. You’re all caught up.", color = MutedInk, fontSize = 14.sp)
                }
            } else {
                items(indices) { index ->
                    TaskRow(
                        task = tasks[index],
                        onCheckedChange = { onTaskChecked(index, it) },
                        onEdit = { editingIndex = index },
                        onDelete = { onDeleteTask(index) }
                    )
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(22.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(color = Amber, shape = RoundedCornerShape(14.dp), modifier = Modifier.size(42.dp)) {
                        androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) { Text("✦", color = Color(0xFF936A20), fontSize = 20.sp) }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Make room for a reset", color = Ink, fontWeight = FontWeight.SemiBold)
                        Text("A short break can help you refocus.", color = MutedInk, fontSize = 13.sp)
                    }
                }
            }
        }
    }

    val editingTask = tasks.getOrNull(editingIndex)
    if (editingTask != null) {
        AddTaskDialog(
            area = editingTask.area,
            initialTask = editingTask,
            onDismiss = { editingIndex = -1 },
            onSave = { title, detail, time, dueDate, reminder, reminderTime, listName, repeatEveryDays ->
                onEditTask(editingIndex, title, detail, time, dueDate, reminder, reminderTime, listName, repeatEveryDays)
                editingIndex = -1
            }
        )
    }
}

@Composable
private fun TodayChatsCard(people: List<BirthdayPerson>) {
    val context = LocalContext.current
    val messageablePeople = people.filter { it.phoneNumber.isNotBlank() }
    Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Chats", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            if (messageablePeople.isEmpty()) {
                Text("Add a phone number to someone in My People to start a text.", color = MutedInk, fontSize = 14.sp)
            } else {
                Text("Start a text with someone in My People.", color = MutedInk, fontSize = 13.sp)
                messageablePeople.forEach { person ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(person.name, color = Ink, fontWeight = FontWeight.Medium)
                            Text(person.phoneNumber, color = MutedInk, fontSize = 12.sp)
                        }
                        TextButton(onClick = {
                            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${Uri.encode(person.phoneNumber)}"))
                            runCatching { context.startActivity(intent) }
                        }) { Text("Message", color = ActionGreen) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SafetyEvidenceCard() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val records = remember {
        mutableStateListOf<VehicleEvidenceRecord>().apply { addAll(loadVehicleEvidence(context)) }
    }
    var status by remember { mutableStateOf("") }
    var draft by remember { mutableStateOf<VehicleEvidenceRecord?>(null) }
    var recordBeingReviewed by remember { mutableStateOf<Long?>(null) }
    var captureUri by remember { mutableStateOf<Uri?>(null) }
    var isScanning by remember { mutableStateOf(false) }

    suspend fun scanPhoto(uri: Uri, takenNowIfMissing: Boolean) {
        isScanning = true
        status = "Reading photo and looking for plate text…"
        try {
            val takenAt = withContext(Dispatchers.IO) {
                readPhotoTakenAt(context, uri) ?: if (takenNowIfMissing) System.currentTimeMillis() else null
            }
            val recognizedText = withContext(Dispatchers.IO) {
                val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                try {
                    com.google.android.gms.tasks.Tasks.await(
                        recognizer.process(InputImage.fromFilePath(context, uri))
                    ).text
                } finally {
                    recognizer.close()
                }
            }
            val suggestedPlate = suggestPlateFromText(recognizedText).orEmpty()
            draft = VehicleEvidenceRecord(
                photoUri = uri.toString(),
                plateNumber = suggestedPlate,
                photoTakenAtMillis = takenAt
            )
            recordBeingReviewed = null
            status = if (suggestedPlate.isBlank()) "Photo scanned. No likely plate text was found; you can enter it yourself." else "Photo scanned. Check the suggested plate before saving."
        } catch (_: Exception) {
            status = "Couldn’t read this photo. Try a clear, well-lit image or enter the details another way."
        } finally {
            isScanning = false
        }
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) { }
            scope.launch { scanPhoto(uri, takenNowIfMissing = false) }
        }
    }
    val cameraCapture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        val uri = captureUri
        if (saved && uri != null) {
            scope.launch { scanPhoto(uri, takenNowIfMissing = true) }
        } else {
            status = "Photo capture cancelled."
        }
    }

    Card(colors = CardDefaults.cardColors(containerColor = Mint), shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Safety & evidence", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Scan a car photo for possible number-plate text and the photo’s date and time. Review the result before saving.", color = MutedInk, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    enabled = !isScanning,
                    onClick = {
                        runCatching {
                            val directory = File(context.filesDir, "safety-evidence").apply { mkdirs() }
                            val imageFile = File.createTempFile("vehicle-", ".jpg", directory)
                            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", imageFile)
                            captureUri = uri
                            cameraCapture.launch(uri)
                        }.onFailure {
                            status = "Couldn’t open the camera. Choose an existing photo instead."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ActionGreen)
                ) { Text("Take car photo", color = Color.White) }
                TextButton(enabled = !isScanning, onClick = { photoPicker.launch(arrayOf("image/*")) }) {
                    Text("Choose photo", color = Forest)
                }
            }
            if (isScanning) androidx.compose.material3.LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            if (status.isNotBlank()) Text(status, color = MutedInk, fontSize = 12.sp)
            if (records.isNotEmpty()) {
                Spacer(Modifier.height(2.dp))
                Text("Saved on this device", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                records.sortedByDescending { it.photoTakenAtMillis ?: it.id }.forEach { record ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                listOf(record.plateNumber, record.makeModel, record.color).filter(String::isNotBlank).joinToString(" · ").ifBlank { "Car details not entered" },
                                color = Ink, fontWeight = FontWeight.Medium, fontSize = 13.sp
                            )
                            Text(
                                record.photoTakenAtMillis?.let { "Photo taken · ${formatEvidenceTime(it)}" } ?: "Photo date/time not available",
                                color = MutedInk,
                                fontSize = 12.sp
                            )
                        }
                        TextButton(onClick = { draft = record; recordBeingReviewed = record.id }) {
                            Text("View", color = Forest)
                        }
                    }
                }
            }
            Text("Text recognition can mistake characters. Check the plate yourself. No emergency call is placed by this feature.", color = MutedInk, fontSize = 11.sp)
        }
    }

    draft?.let { evidence ->
        SafetyEvidenceReviewDialog(
            evidence = evidence,
            isSavedRecord = recordBeingReviewed == evidence.id,
            onDismiss = { draft = null; recordBeingReviewed = null },
            onSave = { correctedPlate, makeModel, color, identifyingNotes ->
                val updated = evidence.copy(
                    plateNumber = correctedPlate.trim(),
                    makeModel = makeModel.trim(),
                    color = color.trim(),
                    identifyingNotes = identifyingNotes.trim()
                )
                val existingIndex = records.indexOfFirst { it.id == updated.id }
                if (existingIndex >= 0) records[existingIndex] = updated else records.add(updated)
                while (records.size > 100) records.removeAt(0)
                saveVehicleEvidence(context, records)
                status = "Evidence saved on this device."
                draft = null
                recordBeingReviewed = null
            }
        )
    }
}

@Composable
private fun SafetyEvidenceReviewDialog(
    evidence: VehicleEvidenceRecord,
    isSavedRecord: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    var plateNumber by remember(evidence.id) { mutableStateOf(evidence.plateNumber) }
    var makeModel by remember(evidence.id) { mutableStateOf(evidence.makeModel) }
    var color by remember(evidence.id) { mutableStateOf(evidence.color) }
    var identifyingNotes by remember(evidence.id) { mutableStateOf(evidence.identifyingNotes) }
    val imageBitmap by produceState<Bitmap?>(initialValue = null, evidence.photoUri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openInputStream(Uri.parse(evidence.photoUri))?.use(BitmapFactory::decodeStream)
            }.getOrNull()
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isSavedRecord) "Saved evidence" else "Review car photo", color = Ink) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                imageBitmap?.let { bitmap ->
                    Image(bitmap.asImageBitmap(), contentDescription = "Scanned car photo", modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp))
                }
                Text(
                    evidence.photoTakenAtMillis?.let { "Photo taken · ${formatEvidenceTime(it)}" }
                        ?: "The photo does not contain a readable date and time.",
                    color = MutedInk,
                    fontSize = 13.sp
                )
                OutlinedTextField(
                    value = plateNumber,
                    onValueChange = { plateNumber = it },
                    label = { Text("Number plate (check or edit)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = makeModel,
                    onValueChange = { makeModel = it },
                    label = { Text("Car make and model") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = color,
                    onValueChange = { color = it },
                    label = { Text("Car color") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = identifyingNotes,
                    onValueChange = { identifyingNotes = it },
                    label = { Text("Other identifying details") },
                    placeholder = { Text("Damage, stickers, distinguishing features…") },
                    minLines = 2
                )
                Text("The photo scanner can suggest plate text. Enter the make, model, color, and other details yourself so they can be checked against the image.", color = MutedInk, fontSize = 12.sp)
                Text("The suggested plate is a text-recognition guess, not a verified identification.", color = MutedInk, fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(plateNumber, makeModel, color, identifyingNotes) }) {
                Text(if (isSavedRecord) "Save changes" else "Save evidence", color = ActionGreen)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close", color = MutedInk) } }
    )
}

private fun formatEvidenceTime(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("d MMM yyyy · HH:mm", Locale.getDefault()))

@Composable
private fun FocusCard(doneCount: Int, totalCount: Int, date: LocalDate) {
    val message = dailyMotivation(date)
    Card(colors = CardDefaults.cardColors(containerColor = ForestSurface), shape = RoundedCornerShape(26.dp)) {
        Column(modifier = Modifier.fillMaxWidth().padding(21.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(message, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                }
                Text("✳", color = Color(0xFFD8ECDD), fontSize = 30.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.weight(1f).height(7.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.22f))
                ) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.fillMaxWidth(if (totalCount == 0) 0f else doneCount.toFloat() / totalCount)
                            .height(7.dp).clip(CircleShape).background(Color(0xFFBFE3CE))
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text("$doneCount of $totalCount done", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

private fun isBirthdayOn(birthdayMillis: Long, date: LocalDate): Boolean {
    val birthday = Instant.ofEpochMilli(birthdayMillis).atZone(ZoneOffset.UTC).toLocalDate()
    return birthday.month == date.month && birthday.dayOfMonth == date.dayOfMonth
}

@Composable
private fun BirthdayEventsCard(ownerName: String, ownerBirthday: Boolean, people: List<BirthdayPerson>) {
    Card(colors = CardDefaults.cardColors(containerColor = Amber), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Today’s celebrations", color = Ink, fontWeight = FontWeight.Bold)
            if (ownerBirthday) {
                val name = ownerName.trim().substringBefore(' ').takeIf { it.isNotBlank() }
                Text(if (name == null) "Happy birthday to you! 🎂" else "Happy birthday, $name! 🎂", color = Ink, fontSize = 14.sp)
            }
            people.forEach { person ->
                Text("🎂 ${person.name}’s birthday · ${person.relationship}", color = Ink, fontSize = 14.sp)
            }
        }
    }
}

private fun dailyMotivation(date: LocalDate): String {
    val messages = listOf(
        "Small steps still move you forward.",
        "You can do hard things, one at a time.",
        "Progress matters more than perfect.",
        "Give today your best, then let that be enough.",
        "Every focused minute is a fresh start.",
        "You are building the life you want, little by little.",
        "A calm beginning can make a strong day.",
        "Keep going. Your effort is adding up.",
        "Make space for what matters most today.",
        "You do not need to do it all at once.",
        "Your future self will thank you for starting.",
        "Take the next step. That is enough for now.",
        "There is value in showing up again today.",
        "Let today be guided by purpose, not pressure.",
        "You have made it through difficult days before."
    )
    return messages[(date.toEpochDay().mod(messages.size.toLong())).toInt()]
}

private fun southAfricanGreeting(name: String): String {
    val hour = LocalTime.now(ZoneId.of("Africa/Johannesburg")).hour
    val salutation = when (hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        else -> "Good evening"
    }
    val firstName = name.trim().substringBefore(' ').trim()
    return if (firstName.isBlank()) salutation else "$salutation, $firstName"
}

@Composable
private fun TodayWeatherCard(compact: Boolean = false) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var locationPermissionGranted by remember { mutableStateOf(hasLocationPermission(context)) }
    var weather by remember { mutableStateOf(loadCachedWeather(context)) }
    var message by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        locationPermissionGranted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    suspend fun refreshForecast() {
        isLoading = true
        message = "Getting your local forecast…"
        try {
            weather = fetchLocalWeather(context)
            message = "Updated just now"
        } catch (error: Exception) {
            message = error.message ?: "Weather is unavailable right now. Check your connection and try again."
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(locationPermissionGranted) {
        if (!locationPermissionGranted) {
            message = "Allow location to see the weather near you."
            return@LaunchedEffect
        }
        val cached = loadCachedWeather(context)
        if (cached != null) {
            weather = cached
            message = "Updated ${formatWeatherUpdateTime(cached.updatedAtMillis)}"
        } else {
            refreshForecast()
        }
    }

    Card(colors = CardDefaults.cardColors(containerColor = Mint), shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.fillMaxWidth().padding(if (compact) 12.dp else 18.dp), verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp)) {
            val weatherLocation = weather?.locationName?.let { "Weather · $it" } ?: "Weather near you"
            Text(weatherLocation, color = Ink, fontSize = if (compact) 14.sp else 17.sp, fontWeight = FontWeight.SemiBold)
            weather?.let { current ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 14.dp)) {
                    Text(weatherSymbol(current.weatherCode), fontSize = if (compact) 24.sp else 38.sp)
                    Column(Modifier.weight(1f)) {
                        Text("${current.temperatureC.toInt()}°C · ${weatherDescription(current.weatherCode)}", color = Ink, fontSize = if (compact) 14.sp else 18.sp, fontWeight = FontWeight.SemiBold)
                        if (!compact) {
                            Text("Feels like ${current.feelsLikeC.toInt()}°C · High ${current.highC.toInt()}° / Low ${current.lowC.toInt()}°", color = MutedInk, fontSize = 12.sp)
                            Text("Wind ${current.windKmh.toInt()} km/h", color = MutedInk, fontSize = 12.sp)
                        }
                    }
                }
            }
            if (!compact && message.isNotBlank()) Text(message, color = MutedInk, fontSize = 12.sp)
            if (!locationPermissionGranted) {
                TextButton(onClick = {
                    permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
                }) { Text("Allow location for weather", color = Forest) }
            } else if (weather == null && !isLoading) {
                TextButton(onClick = { scope.launch { refreshForecast() } }) {
                    Text("Try again", color = Forest)
                }
            } else if (weather != null && !isLoading) {
                TextButton(onClick = {
                    context.getSharedPreferences("lifesync_weather", Context.MODE_PRIVATE).edit().clear().apply()
                    weather = null
                    scope.launch { refreshForecast() }
                }) { Text("Refresh weather", color = Forest) }
            }
            if (!compact) Text("Approximate location · Weather by Open-Meteo", color = MutedInk, fontSize = 11.sp)
        }
    }
}

private fun formatWeatherUpdateTime(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.of("Africa/Johannesburg"))
        .format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()))

@Composable
private fun TaskRow(
    task: LifeTask,
    onCheckedChange: (Boolean) -> Unit,
    onProductCountChanged: (Int) -> Unit = {},
    onProductDetailsChanged: (String) -> Unit = {},
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    var menuExpanded by remember(task.title) { mutableStateOf(false) }
    var showProductDetails by remember(task.id) { mutableStateOf(false) }
    Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(20.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = task.isComplete, onCheckedChange = onCheckedChange)
            Spacer(Modifier.width(7.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    task.title,
                    color = if (task.isComplete) MutedInk else Ink,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(task.detail, color = MutedInk, fontSize = 12.sp)
                if (task.detail.startsWith("Barcode:", ignoreCase = true)) {
                    val productSize = remember(task.productDetailsJson) {
                        runCatching { JSONObject(task.productDetailsJson ?: "{}").optString("quantity") }
                            .getOrNull()?.takeIf { it.isNotBlank() && it != "null" }
                    }
                    val variantSummary = remember(task.productDetailsJson) { productVariantSummary(task.productDetailsJson) }
                    Text(
                        if (variantSummary != null) "Sizes / flavours · $variantSummary" else "Size · ${productSize ?: "Not listed"}",
                        color = MutedInk,
                        fontSize = 11.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    productImageSource(task.productDetailsJson)?.let { imageSource ->
                        Text(
                            if (imageSource.startsWith("content://")) "📷 Product photo saved" else "📷 Product photo available",
                            color = Forest,
                            fontSize = 11.sp
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { onProductCountChanged(task.productCount - 1) }, contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)) { Text("−", color = Forest) }
                        Text("Qty ${task.productCount}", color = Forest, fontSize = 12.sp)
                        TextButton(onClick = { onProductCountChanged(task.productCount + 1) }, contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)) { Text("＋", color = Forest) }
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                task.dueDateMillis?.let { dueDate ->
                    Text(formatDueDate(dueDate), color = MutedInk, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    if (task.time != "Anytime") Text(task.time, color = Forest, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                } ?: Text(task.time, color = MutedInk, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                TextButton(onClick = { menuExpanded = true }) { Text("More", color = Forest, fontSize = 12.sp) }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    if (task.detail.startsWith("Barcode:", ignoreCase = true)) {
                        DropdownMenuItem(
                            text = { Text("Product details") },
                            onClick = { menuExpanded = false; showProductDetails = true }
                        )
                        DropdownMenuItem(
                            text = { Text("Share product") },
                            onClick = {
                                menuExpanded = false
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "${task.title}\nQuantity: ${task.productCount}\n${task.detail}")
                                }
                                context.startActivity(Intent.createChooser(intent, "Share product"))
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Edit task") },
                        onClick = { menuExpanded = false; onEdit() }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete task") },
                        onClick = { menuExpanded = false; onDelete() }
                    )
                }
            }
        }
    }
    val isScannedProduct = task.detail.startsWith("Barcode:", ignoreCase = true)
    if (showProductDetails && isScannedProduct) {
        GroceryProductDetailsDialog(
            title = task.title,
            barcode = task.detail.removePrefix("Barcode:").trim(),
            detailsJson = task.productDetailsJson,
            onDismiss = { showProductDetails = false },
            onSaveProductDetails = onProductDetailsChanged,
            onEdit = { showProductDetails = false; onEdit() },
            onDelete = { showProductDetails = false; onDelete() }
        )
    }
}

@Composable
private fun GroceryProductDetailsDialog(
    title: String,
    barcode: String,
    detailsJson: String?,
    onDismiss: () -> Unit,
    onSaveProductDetails: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val product = remember(detailsJson) { runCatching { JSONObject(detailsJson ?: "{}") }.getOrNull() }
    val sizeFlavors = remember(detailsJson) {
        mutableStateListOf<ProductSizeFlavor>().apply {
            val savedVariants = product?.optJSONArray("user_variants")
            if (savedVariants != null && savedVariants.length() > 0) {
                for (index in 0 until savedVariants.length()) {
                    val variant = savedVariants.optJSONObject(index) ?: continue
                    add(ProductSizeFlavor(variant.optString("size"), variant.optString("flavor")))
                }
            } else {
                add(ProductSizeFlavor(
                    size = product?.optString("quantity")?.takeIf { it.isNotBlank() && it != "null" }.orEmpty(),
                    flavor = product?.optString("flavors")?.takeIf { it.isNotBlank() && it != "null" }.orEmpty()
                ))
            }
        }
    }
    val productPhotoSource = productImageSource(detailsJson)
    val productPhoto by produceState<Bitmap?>(initialValue = null, productPhotoSource) {
        value = withContext(Dispatchers.IO) {
            productPhotoSource?.let { source ->
                runCatching {
                    if (source.startsWith("https://") || source.startsWith("http://")) {
                        (java.net.URL(source).openConnection() as java.net.HttpURLConnection).run {
                            connectTimeout = 8_000
                            readTimeout = 8_000
                            inputStream.use(BitmapFactory::decodeStream).also { disconnect() }
                        }
                    } else {
                        context.contentResolver.openInputStream(Uri.parse(source))?.use(BitmapFactory::decodeStream)
                    }
                }.getOrNull()
            }
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, color = Ink) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Barcode · $barcode", color = Forest, fontWeight = FontWeight.SemiBold)
                val packSize = product?.optString("quantity")?.takeIf { it.isNotBlank() && it != "null" }
                Text("Pack size · ${packSize ?: "Not listed in the catalog"}", color = MutedInk, fontSize = 13.sp)
                Text("Sizes and flavours", color = Ink, fontWeight = FontWeight.SemiBold)
                sizeFlavors.forEachIndexed { index, variant ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Option ${index + 1}", color = MutedInk, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            if (sizeFlavors.size > 1) {
                                TextButton(onClick = { sizeFlavors.removeAt(index) }) { Text("Remove", color = MutedInk) }
                            }
                        }
                        OutlinedTextField(
                            value = variant.size,
                            onValueChange = { sizeFlavors[index] = sizeFlavors[index].copy(size = it) },
                            label = { Text("Size (for example, 500 g)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = variant.flavor,
                            onValueChange = { sizeFlavors[index] = sizeFlavors[index].copy(flavor = it) },
                            label = { Text("Flavour (optional)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }
                TextButton(onClick = { sizeFlavors.add(ProductSizeFlavor("", "")) }) {
                    Text("＋ Add another size / flavour", color = Forest)
                }
                TextButton(onClick = {
                    val updatedProduct = runCatching { JSONObject(detailsJson ?: "{}") }.getOrElse { JSONObject() }
                    val variants = JSONArray()
                    sizeFlavors.forEach { variant ->
                        if (variant.size.isNotBlank() || variant.flavor.isNotBlank()) {
                            variants.put(JSONObject().put("size", variant.size.trim()).put("flavor", variant.flavor.trim()))
                        }
                    }
                    updatedProduct.put("user_variants", variants)
                    onSaveProductDetails(updatedProduct.toString())
                    android.widget.Toast.makeText(context, "Product sizes saved", android.widget.Toast.LENGTH_SHORT).show()
                }) { Text("Save sizes and flavours", color = ActionGreen) }
                productPhoto?.let { bitmap ->
                    Image(bitmap.asImageBitmap(), contentDescription = "Product photo", modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp))
                }
                if (product == null || product.length() == 0 || product.optString("lookup_status").isNotBlank()) {
                    val status = product?.optString("lookup_status").orEmpty()
                    Text(
                        when (status) {
                            "not_found" -> "This barcode is saved, but the product is not in the current catalog. You can still edit its name or share it."
                            "unavailable" -> "This barcode is saved. Product details could not be loaded just now; try again later."
                            else -> "This barcode is saved. No product-catalog details were available when it was scanned."
                        },
                        color = MutedInk
                    )
                } else {
                    product.keys().asSequence().filterNot { it == "user_photo_uri" || it == "image_url" || it == "image_front_url" }.sorted().forEach { key ->
                        val value = product.opt(key)
                        if (value != null && value != JSONObject.NULL && value.toString().isNotBlank()) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(key.replace('_', ' ').replaceFirstChar { it.uppercase() }, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(value.toString(), color = MutedInk, fontSize = 12.sp)
                            }
                        }
                    }
                    Text("Product details come from community catalogs and may be incomplete or out of date. Store names, if listed, are not live stock information.", color = MutedInk, fontSize = 11.sp)
                }
            }
        },
        confirmButton = {
            Row {
                TextButton(onClick = onDelete) { Text("Delete", color = MutedInk) }
                TextButton(onClick = onEdit) { Text("Edit", color = Forest) }
                TextButton(onClick = onDismiss) { Text("Done", color = ActionGreen) }
            }
        }
    )
}

@Composable
private fun UnknownBarcodeProductDialog(
    barcode: String,
    onTakePhoto: (String) -> Unit,
    onAddWithoutPhoto: (String) -> Unit
) {
    var productName by remember(barcode) { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = {},
        title = { Text("Name this product", color = Ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("The catalog couldn’t identify this barcode. Enter the product name so it will appear by name in your grocery list.", color = MutedInk, fontSize = 13.sp)
                Text("Barcode · $barcode", color = Forest, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = productName,
                    onValueChange = { productName = it },
                    label = { Text("Product name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = productName.isBlank()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onTakePhoto(productName.trim()) }, enabled = productName.isNotBlank()) { Text("Take product photo", color = Forest) }
        },
        dismissButton = {
            TextButton(onClick = { onAddWithoutPhoto(productName.trim()) }, enabled = productName.isNotBlank()) { Text("Add product", color = ActionGreen) }
        }
    )
}

@Composable
private fun QuickProductShareDialog(
    onDismiss: () -> Unit,
    onSaveProducts: (List<GroceryProductLookup>) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scannedProducts = remember { mutableStateListOf<GroceryProductLookup>() }
    var status by remember { mutableStateOf("") }
    var unknownProduct by remember { mutableStateOf<GroceryProductLookup?>(null) }
    var unknownProductName by remember { mutableStateOf("") }
    var productPhotoCaptureUri by remember { mutableStateOf<Uri?>(null) }
    fun shareProductText(text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Share product"))
    }
    fun shareProduct(product: GroceryProductLookup) {
        val text = "${product.name}\nQuantity: ${product.count}\nBarcode: ${product.barcode}"
        val imageUri = product.photoUri?.let(Uri::parse)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = if (imageUri == null) "text/plain" else "image/jpeg"
            putExtra(Intent.EXTRA_TEXT, text)
            if (imageUri != null) {
                putExtra(Intent.EXTRA_STREAM, imageUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
        context.startActivity(Intent.createChooser(intent, "Share product"))
    }
    fun addQuickProduct(product: GroceryProductLookup, name: String, photoUri: Uri? = null) {
        val photoDetails = photoUri?.let { productDetailsWithPhoto(product.detailsJson, it) } ?: product.detailsJson
        scannedProducts.add(product.copy(
            name = name.trim().ifBlank { product.name },
            detailsJson = photoDetails,
            photoUri = photoUri?.toString()
        ))
        unknownProduct = null
        unknownProductName = ""
        status = "${scannedProducts.last().name} scanned and ready to share."
    }
    val productCamera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { captured ->
        val product = unknownProduct
        val uri = productPhotoCaptureUri
        if (captured && product != null && uri != null) addQuickProduct(product, unknownProductName, uri)
        else if (!captured) status = "Photo capture cancelled. The barcode is still ready to add."
    }
    fun scanProduct() {
        status = "Opening barcode scanner…"
        GmsBarcodeScanning.getClient(context).startScan()
            .addOnSuccessListener { barcode ->
                val value = barcode.rawValue?.trim().orEmpty()
                if (value.isBlank()) {
                    status = "No barcode was read. Try scanning again."
                } else {
                    status = "Looking up product…"
                    scope.launch {
                        val product = withContext(Dispatchers.IO) { lookupGroceryProduct(value) }
                        if (product.found) {
                            scannedProducts.add(product)
                            status = "${product.name} scanned. Add another product or save your list."
                        } else {
                            unknownProduct = product
                            unknownProductName = ""
                            status = "Enter a product name to add it to your scan."
                        }
                    }
                }
            }
            .addOnCanceledListener { status = "Scan cancelled. You can scan another product or save your list." }
            .addOnFailureListener { status = "Couldn’t open the scanner. Try again." }
    }
    LaunchedEffect(Unit) { scanProduct() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Quick scan & share", color = Ink) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Scan products as you shop. Add a name when a barcode is not recognized, then save the list or scan another item.", color = MutedInk, fontSize = 13.sp)
                TextButton(onClick = { scanProduct() }) { Text("＋ Add another product", color = Forest) }
                if (status.isNotBlank()) Text(status, color = MutedInk, fontSize = 12.sp)
                scannedProducts.forEachIndexed { index, product ->
                    Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(14.dp)) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(product.name, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text("Barcode · ${product.barcode}", color = MutedInk, fontSize = 11.sp)
                            }
                            TextButton(onClick = { shareProduct(product) }) { Text("Share", color = Forest) }
                        }
                        Row(Modifier.fillMaxWidth().padding(start = 12.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("Quantity", color = MutedInk, fontSize = 12.sp)
                            TextButton(onClick = {
                                scannedProducts[index] = product.copy(count = (product.count - 1).coerceAtLeast(1))
                            }) { Text("−", color = Forest) }
                            Text(product.count.toString(), color = Ink, fontWeight = FontWeight.SemiBold)
                            TextButton(onClick = { scannedProducts[index] = product.copy(count = product.count + 1) }) { Text("＋", color = Forest) }
                        }
                    }
                }
                if (scannedProducts.isNotEmpty()) {
                    TextButton(onClick = {
                        onSaveProducts(scannedProducts.toList())
                        onDismiss()
                    }) { Text("Save ${scannedProducts.size} products to Groceries", color = ActionGreen) }
                    TextButton(onClick = {
                        val body = scannedProducts.joinToString("\n") { "• ${it.name} — Qty ${it.count} — Barcode: ${it.barcode}" }
                        val images = scannedProducts.mapNotNull { it.photoUri?.let(Uri::parse) }
                        if (images.isEmpty()) {
                            shareProductText("Scanned products\n$body")
                        } else {
                            val intent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                                type = "image/jpeg"
                                putExtra(Intent.EXTRA_TEXT, "Scanned products\n$body")
                                putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(images))
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share scanned products"))
                        }
                    }) { Text("Share all ${scannedProducts.size} products", color = ActionGreen) }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done", color = ActionGreen) } }
    )
    unknownProduct?.let { product ->
        UnknownBarcodeProductDialog(
            barcode = product.barcode,
            onTakePhoto = { name ->
                unknownProductName = name
                runCatching {
                    val uri = createGroceryProductPhotoUri(context)
                    productPhotoCaptureUri = uri
                    productCamera.launch(uri)
                }.onFailure { status = "Couldn’t open the camera. Add the barcode without a photo instead." }
            },
            onAddWithoutPhoto = { name -> addQuickProduct(product, name) }
        )
    }
}

@Composable
private fun TaskScreen(
    title: String,
    subtitle: String,
    tasks: List<LifeTask>,
    birthdayPeople: List<BirthdayPerson>,
    ownerName: String,
    ownerBirthdayMillis: Long?,
    showPhoneCalendarEvents: Boolean,
    area: LifeArea,
    onTaskChecked: (Int, Boolean) -> Unit,
    onProductCountChanged: (Int, Int) -> Unit,
    onProductDetailsChanged: (Int, String) -> Unit,
    onEditTask: (Int, String, String, String, Long?, Boolean, Int, String?, Int) -> Unit,
    onDeleteTask: (Int) -> Unit,
    onAddTask: (String, String, String, Long?, Boolean, Int, String?, Int, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listNames = remember(area) {
        mutableStateListOf<String>().apply {
            addAll((if (area == LifeArea.Study) loadTaskLists(context, LifeArea.Study) + loadTaskLists(context, LifeArea.Home) + "Groceries" else loadTaskLists(context, area)).distinct())
        }
    }
    var selectedListName by remember(area) { mutableStateOf<String?>(null) }
    var listMenuExpanded by remember { mutableStateOf(false) }
    var showCreateListDialog by remember { mutableStateOf(false) }
    var showAddTaskDialog by remember { mutableStateOf(false) }
    var showQuickShareDialog by remember { mutableStateOf(false) }
    var groceryStatus by remember { mutableStateOf("") }
    var unknownScannedProduct by remember { mutableStateOf<GroceryProductLookup?>(null) }
    var unknownScannedProductName by remember { mutableStateOf("") }
    var groceryPhotoCaptureUri by remember { mutableStateOf<Uri?>(null) }
    val coroutineScope = rememberCoroutineScope()
    var calendarMode by remember(area) { mutableStateOf(false) }
    var weekOffset by remember(area) { mutableIntStateOf(0) }
    var editingIndex by remember { mutableIntStateOf(-1) }
    fun saveUnknownScannedProduct(product: GroceryProductLookup, name: String, photoUri: Uri? = null) {
        val productName = name.trim().ifBlank { product.name }
        val details = photoUri?.let { productDetailsWithPhoto(product.detailsJson, it) } ?: product.detailsJson
        onAddTask(productName, "Barcode: ${product.barcode}", "Anytime", null, false, 9 * 60, "Groceries", 0, details)
        groceryStatus = if (photoUri != null) "$productName and its photo added to Groceries." else "$productName added with its barcode."
        android.widget.Toast.makeText(context, "$productName added to Groceries", android.widget.Toast.LENGTH_SHORT).show()
        unknownScannedProduct = null
        unknownScannedProductName = ""
    }
    val groceryProductCamera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { captured ->
        val product = unknownScannedProduct
        val uri = groceryPhotoCaptureUri
        if (captured && product != null && uri != null) {
            saveUnknownScannedProduct(product, unknownScannedProductName, uri)
        } else if (!captured) {
            groceryStatus = "Photo capture cancelled. The barcode is still ready to add."
        }
    }
    val matchingAreas = if (area == LifeArea.Study) setOf(LifeArea.Study, LifeArea.Home) else setOf(area)
    val matchingTasks = tasks.indices
        .filter { tasks[it].area in matchingAreas && (selectedListName == null || tasks[it].listName == selectedListName) }
        .sortedWith(compareBy({ tasks[it].isComplete }, { tasks[it].dueDateMillis ?: Long.MAX_VALUE }))
    fun openGroceries() {
        if ("Groceries" !in listNames) listNames.add("Groceries")
        saveTaskLists(context, area, listNames)
        selectedListName = "Groceries"
        calendarMode = false
    }
    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenHeading(title = title, subtitle = subtitle)
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { listMenuExpanded = true }, modifier = Modifier.weight(1f)) {
                Text("List: ${selectedListName ?: "All tasks"} ▾", color = ActionGreen)
            }
            DropdownMenu(expanded = listMenuExpanded, onDismissRequest = { listMenuExpanded = false }) {
                DropdownMenuItem(text = { Text("All tasks") }, onClick = { selectedListName = null; listMenuExpanded = false })
                listNames.forEach { name ->
                    DropdownMenuItem(text = { Text(name) }, onClick = { selectedListName = name; listMenuExpanded = false })
                }
            }
            TextButton(onClick = { showCreateListDialog = true }) { Text("＋ New list", color = Forest) }
        }
        if (area == LifeArea.Study) {
            Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { openGroceries(); groceryStatus = "" }) { Text("🛒 Groceries", color = ActionGreen, maxLines = 1) }
                        if (selectedListName == "Groceries") {
                            TextButton(onClick = {
                        groceryStatus = "Opening barcode scanner…"
                        GmsBarcodeScanning.getClient(context).startScan()
                            .addOnSuccessListener { barcode ->
                                val value = barcode.rawValue?.trim().orEmpty()
                                if (value.isBlank()) {
                                    groceryStatus = "No barcode was read. Try scanning again or add the item manually."
                                } else {
                                    groceryStatus = "Looking up product…"
                                    coroutineScope.launch {
                                        val product = withContext(Dispatchers.IO) { lookupGroceryProduct(value) }
                                        if (product.found) {
                                            onAddTask(product.name, "Barcode: ${product.barcode}", "Anytime", null, false, 9 * 60, "Groceries", 0, product.detailsJson)
                                            groceryStatus = "${product.name} added to Groceries."
                                            android.widget.Toast.makeText(context, "${product.name} added to Groceries", android.widget.Toast.LENGTH_SHORT).show()
                                        } else {
                                            unknownScannedProduct = product
                                            unknownScannedProductName = product.name
                                            groceryStatus = "Product wasn’t found in the catalog. Add a photo to identify it."
                                        }
                                    }
                                }
                            }
                            .addOnCanceledListener { groceryStatus = "Scan cancelled." }
                            .addOnFailureListener { groceryStatus = "Couldn’t open the scanner. You can add the item manually." }
                    }) { Text("Scan product", color = Forest) }
                            TextButton(onClick = {
                                val groceryTasks = matchingTasks.map { tasks[it] }.filterNot { it.isComplete }
                                if (groceryTasks.isEmpty()) {
                                    groceryStatus = "There are no items to share yet."
                                } else {
                                    val body = buildString {
                                        appendLine("Grocery list")
                                        groceryTasks.forEach { task ->
                                            append("• ").append(task.title)
                                            task.detail.takeIf { it.isNotBlank() && !it.startsWith("Barcode:") }?.let { append(" — ").append(it) }
                                            appendLine()
                                        }
                                    }
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, body.trim())
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share grocery list"))
                                    groceryStatus = ""
                                }
                            }) { Text("Share list", color = Forest, maxLines = 1) }
                        }
                    }
                    Row {
                        TextButton(onClick = { showQuickShareDialog = true }) { Text("Quick scan & share", color = Forest, maxLines = 1) }
                    }
                    if (selectedListName == "Groceries") {
                        Text("Scan a product barcode to add it, or add grocery items manually.", color = MutedInk, fontSize = 12.sp)
                        if (groceryStatus.isNotBlank()) {
                            Text(groceryStatus, color = ActionGreen, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    } else if (groceryStatus.isNotBlank()) {
                        Text(groceryStatus, color = ActionGreen, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
        if (showQuickShareDialog) QuickProductShareDialog(
            onDismiss = { showQuickShareDialog = false },
            onSaveProducts = { products ->
                products.forEach { product ->
                    onAddTask(
                        product.name,
                        "Barcode: ${product.barcode}",
                        "Anytime",
                        null,
                        false,
                        9 * 60,
                        "Groceries",
                        product.count,
                        product.detailsJson
                    )
                }
                groceryStatus = "${products.size} ${if (products.size == 1) "product" else "products"} saved to Groceries."
            }
        )
        unknownScannedProduct?.let { product ->
            UnknownBarcodeProductDialog(
                barcode = product.barcode,
                onTakePhoto = { name ->
                    unknownScannedProductName = name
                    runCatching {
                        val uri = createGroceryProductPhotoUri(context)
                        groceryPhotoCaptureUri = uri
                        groceryProductCamera.launch(uri)
                    }.onFailure { groceryStatus = "Couldn’t open the camera. You can add the barcode without a photo." }
                },
                onAddWithoutPhoto = { name -> saveUnknownScannedProduct(product, name) }
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { calendarMode = false }) {
                Text(if (calendarMode) "List" else "✓ List", color = if (calendarMode) MutedInk else ActionGreen)
            }
            TextButton(onClick = { calendarMode = true }) {
                Text(if (calendarMode) "✓ Week calendar" else "Week calendar", color = if (calendarMode) ActionGreen else MutedInk)
            }
        }
        if (calendarMode) {
            WeeklyTaskCalendar(
                tasks = tasks,
                taskIndices = matchingTasks,
                birthdayPeople = birthdayPeople,
                ownerName = ownerName,
                ownerBirthdayMillis = ownerBirthdayMillis,
                showPhoneCalendarEvents = showPhoneCalendarEvents,
                weekOffset = weekOffset,
                onWeekOffsetChange = { weekOffset = it },
                onTaskChecked = onTaskChecked,
                onEditTask = { editingIndex = it },
                onDeleteTask = onDeleteTask,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (matchingTasks.isEmpty()) {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(22.dp)) {
                            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("A clear space to plan ahead", color = Ink, fontWeight = FontWeight.SemiBold)
                                Text("Your new tasks will show up here.", color = MutedInk, fontSize = 13.sp)
                            }
                        }
                    }
                }
                items(matchingTasks) { index ->
                    TaskRow(
                        task = tasks[index],
                        onCheckedChange = { onTaskChecked(index, it) },
                        onProductCountChanged = { onProductCountChanged(index, it) },
                        onProductDetailsChanged = { onProductDetailsChanged(index, it) },
                        onEdit = { editingIndex = index },
                        onDelete = { onDeleteTask(index) }
                    )
                }
            }
        }
        Button(
            onClick = { showAddTaskDialog = true },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ActionGreen,
                disabledContainerColor = DisabledButton,
                contentColor = Color.White,
                disabledContentColor = MutedInk
            )
        ) { Text("＋  Add a task", fontWeight = FontWeight.SemiBold) }
    }

    if (showAddTaskDialog) {
        AddTaskDialog(
            area = area,
            onDismiss = { showAddTaskDialog = false },
            listNames = listNames,
            initialListName = selectedListName,
            onSave = { title, detail, time, dueDate, reminder, reminderTime, listName, repeatEveryDays ->
                onAddTask(title, detail, time, dueDate, reminder, reminderTime, listName, repeatEveryDays, null)
                showAddTaskDialog = false
            }
        )
    }

    val editingTask = tasks.getOrNull(editingIndex)
    if (editingTask != null) {
        AddTaskDialog(
            area = editingTask.area,
            initialTask = editingTask,
            onDismiss = { editingIndex = -1 },
            listNames = listNames,
            initialListName = editingTask.listName,
            onSave = { taskTitle, detail, time, dueDate, reminder, reminderTime, listName, repeatEveryDays ->
                onEditTask(editingIndex, taskTitle, detail, time, dueDate, reminder, reminderTime, listName, repeatEveryDays)
                editingIndex = -1
            }
        )
    }
    if (showCreateListDialog) {
        CreateTaskListDialog(
            onDismiss = { showCreateListDialog = false },
            onCreate = { name ->
                if (name !in listNames) {
                    listNames.add(name)
                    saveTaskLists(context, area, listNames)
                }
                selectedListName = name
                showCreateListDialog = false
            }
        )
    }
}

@Composable
private fun WeeklyTaskCalendar(
    tasks: List<LifeTask>,
    taskIndices: List<Int>,
    birthdayPeople: List<BirthdayPerson>,
    ownerName: String,
    ownerBirthdayMillis: Long?,
    showPhoneCalendarEvents: Boolean,
    weekOffset: Int,
    onWeekOffsetChange: (Int) -> Unit,
    onTaskChecked: (Int, Boolean) -> Unit,
    onEditTask: (Int) -> Unit,
    onDeleteTask: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val weekStart = remember(weekOffset) {
        LocalDate.now(ZoneOffset.UTC)
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            .plusWeeks(weekOffset.toLong())
    }
    val weekEnd = weekStart.plusDays(6)
    val context = LocalContext.current
    val phoneEvents by produceState(emptyList<PhoneCalendarEvent>(), showPhoneCalendarEvents, weekStart) {
        value = if (showPhoneCalendarEvents) withContext(Dispatchers.IO) {
            val zone = ZoneId.systemDefault()
            loadPhoneCalendarEvents(context, weekStart.atStartOfDay(zone).toInstant().toEpochMilli(), weekEnd.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli())
        } else emptyList()
    }
    val weekLabel = "${weekStart.format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()))} – ${weekEnd.format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()))}"
    val datedTasks = taskIndices.filter { tasks[it].dueDateMillis != null }
    val undatedTasks = taskIndices.filter { tasks[it].dueDateMillis == null }

    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { onWeekOffsetChange(weekOffset - 1) }) { Text("‹ Previous", color = Forest) }
                Text(weekLabel, modifier = Modifier.weight(1f), color = Ink, fontWeight = FontWeight.SemiBold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                TextButton(onClick = { onWeekOffsetChange(weekOffset + 1) }) { Text("Next ›", color = Forest) }
            }
        }
        (0..6).forEach { dayOffset ->
            val date = weekStart.plusDays(dayOffset.toLong())
            val dayTasks = datedTasks.filter { index ->
                Instant.ofEpochMilli(tasks[index].dueDateMillis!!).atZone(ZoneOffset.UTC).toLocalDate() == date
            }.sortedBy { tasks[it].time }
            val birthdays = birthdayPeople.filter { isBirthdayOn(it.birthdayMillis, date) }
            val ownerBirthday = ownerBirthdayMillis?.let { isBirthdayOn(it, date) } == true
            val zone = ZoneId.systemDefault()
            val eventsForDay = phoneEvents.filter { it.occursOn(date, zone) }
            if (dayTasks.isNotEmpty() || birthdays.isNotEmpty() || ownerBirthday || eventsForDay.isNotEmpty()) item(key = "calendar-$date") {
                Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())),
                            color = Forest,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (ownerBirthday) {
                            val name = ownerName.trim().substringBefore(' ').takeIf { it.isNotBlank() }
                            Text(if (name == null) "🎂 Your birthday" else "🎂 $name’s birthday", color = Forest, fontWeight = FontWeight.SemiBold)
                        }
                        birthdays.forEach { person ->
                            Text("🎂 ${person.name}’s birthday · ${person.relationship}", color = Forest, fontWeight = FontWeight.SemiBold)
                        }
                        CalendarEventRows(eventsForDay)
                        if (dayTasks.isNotEmpty()) {
                            dayTasks.forEach { index ->
                                TaskRow(
                                    task = tasks[index],
                                    onCheckedChange = { onTaskChecked(index, it) },
                                    onEdit = { onEditTask(index) },
                                    onDelete = { onDeleteTask(index) }
                                )
                            }
                        }
                    }
                }
            }
        }
        if (undatedTasks.isNotEmpty()) {
            item {
                Text("No date", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    undatedTasks.forEach { index ->
                        TaskRow(
                            task = tasks[index],
                            onCheckedChange = { onTaskChecked(index, it) },
                            onEdit = { onEditTask(index) },
                            onDelete = { onDeleteTask(index) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateTaskListDialog(onDismiss: () -> Unit, onCreate: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create a task list") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("List name") },
                placeholder = { Text("e.g. School timetable or Exam timetable") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                singleLine = true
            )
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name.trim()) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ActionGreen)
            ) { Text("Create", color = Color.White) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = MutedInk) } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTaskDialog(
    area: LifeArea,
    initialTask: LifeTask? = null,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Long?, Boolean, Int, String?, Int) -> Unit,
    listNames: List<String> = emptyList(),
    initialListName: String? = initialTask?.listName
) {
    var title by remember(initialTask) { mutableStateOf(initialTask?.title.orEmpty()) }
    var details by remember(initialTask) { mutableStateOf(initialTask?.detail.orEmpty()) }
    var dueTime by remember(initialTask) { mutableStateOf(initialTask?.time.orEmpty()) }
    var dueDateMillis by remember(initialTask) { mutableStateOf(initialTask?.dueDateMillis) }
    var reminderEnabled by remember(initialTask) { mutableStateOf(initialTask?.reminderEnabled ?: false) }
    var reminderTimeMinutes by remember(initialTask) { mutableIntStateOf(initialTask?.reminderTimeMinutes ?: 9 * 60) }
    var listName by remember(initialTask, initialListName) { mutableStateOf(initialListName) }
    var listMenuExpanded by remember { mutableStateOf(false) }
    var repeatEveryDays by remember(initialTask) { mutableIntStateOf(initialTask?.repeatEveryDays ?: 0) }
    var recurrenceMenuExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var permissionDenied by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val notificationPermissionRequest = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        reminderEnabled = granted
        permissionDenied = !granted
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                when {
                    initialTask != null -> "Edit task"
                    area == LifeArea.Study -> "Add a study task"
                    else -> "Add a home task"
                }
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task name (required)") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    singleLine = true
                )
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("Details (optional)") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    singleLine = true
                )
                OutlinedTextField(
                    value = dueTime,
                    onValueChange = { dueTime = it },
                    label = { Text("Time or note (optional)") },
                    placeholder = { Text("e.g. 3:00 PM or Week 4") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    singleLine = true
                )
                if (listNames.isNotEmpty()) {
                    TextButton(onClick = { listMenuExpanded = true }) {
                        Text("Task list: ${listName ?: "No list"} ▾", color = ActionGreen)
                    }
                    DropdownMenu(expanded = listMenuExpanded, onDismissRequest = { listMenuExpanded = false }) {
                        DropdownMenuItem(text = { Text("No list") }, onClick = { listName = null; listMenuExpanded = false })
                        listNames.forEach { option ->
                            DropdownMenuItem(text = { Text(option) }, onClick = { listName = option; listMenuExpanded = false })
                        }
                    }
                }
                Text("Due date", color = MutedInk, fontSize = 13.sp)
                TextButton(onClick = { showDatePicker = true }) {
                    Text(dueDateMillis?.let(::formatDueDate) ?: "Choose a date", color = ActionGreen)
                }
                TextButton(
                    onClick = { recurrenceMenuExpanded = true },
                    enabled = dueDateMillis != null
                ) {
                    val recurrenceLabel = TaskRecurrence.entries.firstOrNull { it.intervalDays == repeatEveryDays }?.label
                        ?: TaskRecurrence.None.label
                    Text("Repeat: $recurrenceLabel ▾", color = if (dueDateMillis == null) MutedInk else ActionGreen)
                }
                DropdownMenu(expanded = recurrenceMenuExpanded, onDismissRequest = { recurrenceMenuExpanded = false }) {
                    TaskRecurrence.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.label) },
                            onClick = { repeatEveryDays = option.intervalDays; recurrenceMenuExpanded = false }
                        )
                    }
                }
                if (repeatEveryDays > 0) {
                    Text("Completing this task will add its next occurrence.", color = MutedInk, fontSize = 12.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Remind me on the due date", color = Ink, fontSize = 14.sp)
                        Text("Around 9:00 AM", color = MutedInk, fontSize = 12.sp)
                    }
                    Switch(
                        checked = reminderEnabled,
                        enabled = dueDateMillis != null,
                        onCheckedChange = { enabled ->
                            if (!enabled) {
                                reminderEnabled = false
                                permissionDenied = false
                            } else if (
                                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notificationPermissionRequest.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                reminderEnabled = true
                                permissionDenied = false
                            }
                        }
                    )
                }
                if (dueDateMillis == null) {
                    Text("Choose a due date to turn on reminders.", color = MutedInk, fontSize = 12.sp)
                }
                if (dueDateMillis != null) {
                    TextButton(
                        onClick = {
                            TimePickerDialog(
                                context,
                                { _, hour, minute -> reminderTimeMinutes = hour * 60 + minute },
                                reminderTimeMinutes / 60,
                                reminderTimeMinutes % 60,
                                true
                            ).show()
                        }
                    ) {
                        Text("Reminder time: ${formatReminderTime(reminderTimeMinutes)}", color = ActionGreen)
                    }
                }
                if (permissionDenied) {
                    Text("Allow notifications for LifeSync in phone settings to use reminders.", color = Color(0xFF9B3F35), fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        title.trim(),
                        details.trim(),
                        dueTime.trim().ifBlank { "Anytime" },
                        dueDateMillis,
                        reminderEnabled,
                        reminderTimeMinutes,
                        listName,
                        if (dueDateMillis == null) 0 else repeatEveryDays
                    )
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ActionGreen,
                    disabledContainerColor = DisabledButton,
                    contentColor = Color.White,
                    disabledContentColor = MutedInk
                )
            ) { Text(if (initialTask == null) "Save" else "Update") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = MutedInk) }
        }
    )

    if (showDatePicker) {
        val datePickerState = androidx.compose.material3.rememberDatePickerState(initialSelectedDateMillis = dueDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        dueDateMillis = datePickerState.selectedDateMillis
                        showDatePicker = false
                    },
                    enabled = datePickerState.selectedDateMillis != null
                ) { Text("Done", color = ActionGreen) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel", color = MutedInk) }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

private fun formatDueDate(millis: Long): String =
    "Due " + Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
        .format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault()))

private fun formatReminderTime(minutes: Int): String =
    LocalTime.of(minutes / 60, minutes % 60)
        .format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()))

@Composable
private fun TogetherScreen(
    people: List<BirthdayPerson>,
    targetBirthdayId: Long?,
    onTargetBirthdayOpened: () -> Unit,
    onSaveBirthday: (BirthdayPerson) -> Unit,
    onDeleteBirthday: (BirthdayPerson) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var checkInPlanned by remember { mutableStateOf(false) }
    var editingPerson by remember { mutableStateOf<BirthdayPerson?>(null) }
    var showBirthdayForm by remember { mutableStateOf(false) }
    var showChats by remember { mutableStateOf(true) }
    LaunchedEffect(targetBirthdayId) {
        if (targetBirthdayId != null) {
            showChats = false
            onTargetBirthdayOpened()
        }
    }
    Column(modifier = modifier.fillMaxSize().padding(top = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Chats" to true, "People" to false).forEach { (label, isChats) ->
                val selected = showChats == isChats
                Surface(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).clickable { showChats = isChats },
                    color = if (selected) ForestSurface else CardSurface,
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text(label, modifier = Modifier.padding(vertical = 11.dp), color = if (selected) Color.White else Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
        }
        if (showChats) {
            CircleChatScreen(Modifier.weight(1f).fillMaxWidth())
        } else {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
        ScreenHeading("Your Circle", "Little moments for the people who matter.")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Birthdays", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("We’ll remind you 5 days ahead.", color = MutedInk, fontSize = 13.sp)
            }
            Button(onClick = { editingPerson = null; showBirthdayForm = true }, colors = ButtonDefaults.buttonColors(containerColor = ActionGreen)) {
                Text("Add person", color = Color.White)
            }
        }
        if (people.isEmpty()) {
            Text("Add the people you care about and LifeSync will keep their birthdays in view.", color = MutedInk, fontSize = 14.sp)
        }
        people.forEach { person ->
            val isTarget = person.id == targetBirthdayId
            Card(
                colors = CardDefaults.cardColors(containerColor = if (isTarget) Mint else CardSurface),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(person.name, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Text("${person.relationship} · ${formatBirthday(person.birthdayMillis)}", color = MutedInk, fontSize = 13.sp)
                    if (person.phoneNumber.isNotBlank()) Text(person.phoneNumber, color = MutedInk, fontSize = 13.sp)
                    if (person.priorityReminder) Text("Priority reminder on their birthday", color = Forest, fontSize = 12.sp)
                    Text("Message idea: ${birthdayMessage(person)}", color = MutedInk, fontSize = 13.sp)
                    Row {
                        TextButton(onClick = {
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, birthdayMessage(person))
                            }
                            context.startActivity(Intent.createChooser(share, "Send birthday message"))
                        }) { Text("Share message", color = Forest) }
                        if (person.phoneNumber.isNotBlank()) {
                            TextButton(onClick = {
                                val sms = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${Uri.encode(person.phoneNumber)}"))
                                    .putExtra("sms_body", birthdayMessage(person))
                                runCatching { context.startActivity(sms) }
                            }) { Text("Text", color = Forest) }
                        }
                        TextButton(onClick = { editingPerson = person; showBirthdayForm = true }) { Text("Edit", color = Forest) }
                        TextButton(onClick = { onDeleteBirthday(person) }) { Text("Delete", color = MutedInk) }
                    }
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("A gentle reminder", color = MutedInk, fontSize = 13.sp)
                Text("Reach out to someone you care about", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("A quick message can make a busy day feel closer.", color = MutedInk, fontSize = 14.sp)
                TextButton(onClick = { checkInPlanned = !checkInPlanned }) {
                    Text(if (checkInPlanned) "Check-in planned ✓" else "I’ll check in today", color = Forest, fontWeight = FontWeight.SemiBold)
                }
            }
        }
            }
    }
    }
    if (showBirthdayForm) {
        BirthdayFormDialog(
            initialPerson = editingPerson,
            onDismiss = { showBirthdayForm = false },
            onSave = { person -> onSaveBirthday(person); showBirthdayForm = false }
        )
    }
}

@Composable
private fun LiveLocationCard(
    transportMode: String,
    autoDetectTransport: Boolean,
    onPlaceVisited: (LocationTimelineEntry) -> Unit
) {
    val context = LocalContext.current
    val locationManager = remember { context.getSystemService(LocationManager::class.java) }
    val lifecycleOwner = context as? LifecycleOwner
    val coroutineScope = rememberCoroutineScope()
    val latestTransportMode by rememberUpdatedState(transportMode)
    val latestOnPlaceVisited by rememberUpdatedState(onPlaceVisited)
    var currentLocation by remember { mutableStateOf<Location?>(null) }
    var currentPlaceName by remember { mutableStateOf<String?>(null) }
    var isLookingUpPlace by remember { mutableStateOf(false) }
    var showLocationShareMessages by remember { mutableStateOf(false) }
    var isTracking by remember { mutableStateOf(context.getSharedPreferences("lifesync_tracking", Context.MODE_PRIVATE).getBoolean("enabled", false)) }
    var status by remember { mutableStateOf("Location is off until you start it.") }

    val listener = remember {
        object : LocationListener {
            override fun onLocationChanged(location: Location) {
                currentLocation = location
                status = "Location tracking is active, including in the background."
            }
        }
    }
    val trackingNotificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            status = "Finding your location…"
            isTracking = true
        } else {
            status = "Allow notifications so Android can show the active background tracking notice."
        }
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        val locationGranted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true || grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (locationGranted) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                trackingNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                status = "Finding your location…"
                isTracking = true
            }
        } else {
            status = "Location permission was not granted. You can enable it in phone settings."
        }
    }
    DisposableEffect(isTracking, autoDetectTransport, lifecycleOwner, locationManager) {
        fun startUpdates() {
            val hasPermission = context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
            if (!isTracking || !hasPermission) return
            try {
                val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
                    .filter { provider -> locationManager?.isProviderEnabled(provider) == true }
                if (providers.isEmpty()) {
                    status = "Turn on Location in your phone settings to find your position."
                    return
                }
                if (currentLocation == null) {
                    currentLocation = providers.mapNotNull { provider ->
                        try { locationManager?.getLastKnownLocation(provider) } catch (_: SecurityException) { null }
                    }.maxByOrNull { it.time }
                }
                providers.forEach { provider ->
                    locationManager?.requestLocationUpdates(provider, 5_000L, 5f, listener, Looper.getMainLooper())
                }
                LocationTimelineService.start(context)
                status = if (currentLocation == null) "Finding your location…" else "Location tracking is active, including in the background."
            } catch (_: SecurityException) {
                status = "Allow LifeSync to use your location, then try again."
                isTracking = false
            }
        }

        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) startUpdates()
            if (event == Lifecycle.Event.ON_STOP) {
                locationManager?.removeUpdates(listener)
            }
        }
        if (isTracking) {
            if (lifecycleOwner != null) {
                lifecycleOwner.lifecycle.addObserver(observer)
                if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) startUpdates()
            } else {
                startUpdates()
            }
        }
        onDispose {
            lifecycleOwner?.lifecycle?.removeObserver(observer)
            locationManager?.removeUpdates(listener)
        }
    }

    LaunchedEffect(currentLocation?.latitude, currentLocation?.longitude) {
        val location = currentLocation ?: return@LaunchedEffect
        isLookingUpPlace = true
        currentPlaceName = null
        currentPlaceName = withContext(Dispatchers.IO) {
            reverseGeocode(context, location.latitude, location.longitude)
        }
        isLookingUpPlace = false
    }

    Card(colors = CardDefaults.cardColors(containerColor = Mint), shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Find me · Live location", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Turn Find me on once to allow tracking. LifeSync keeps recording places and transport in the background until you tap Stop. If Android stops it or your phone restarts, open LifeSync to resume.", color = MutedInk, fontSize = 13.sp)
            if (isTracking) {
                Text("Android requires an ongoing notice for background location. You can hide this notice in its notification settings; Android may still show LifeSync under Active apps.", color = MutedInk, fontSize = 12.sp)
                TextButton(onClick = {
                    val channelSettings = Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        .putExtra(Settings.EXTRA_CHANNEL_ID, LOCATION_TRACKING_CHANNEL_ID)
                    try {
                        context.startActivity(channelSettings)
                    } catch (_: Exception) {
                        context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
                    }
                }) { Text("Location notification settings", color = Forest) }
            }
            Text(
                if (autoDetectTransport) "Auto-detected mode: $transportMode" else "Recording mode: $transportMode",
                color = Forest,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Text(status, color = MutedInk, fontSize = 13.sp)
            currentLocation?.let { location ->
                Text(
                    currentPlaceName ?: if (isLookingUpPlace) "Finding the place you’re at…" else "Place name unavailable",
                    color = Ink,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(String.format(Locale.getDefault(), "Location accuracy ±%.0f m", location.accuracy), color = MutedInk, fontSize = 12.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val hasPermission = context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                            context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        if (hasPermission) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                                trackingNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                status = "Finding your location…"
                                isTracking = true
                            }
                        } else {
                            permissionLauncher.launch(arrayOf(
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            ))
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ActionGreen)
                ) { Text(if (isTracking) "Updating" else "Find me", color = Color.White) }
                if (isTracking) {
                    TextButton(onClick = { LocationTimelineService.stop(context); isTracking = false; status = "Location updates stopped." }) {
                        Text("Stop", color = Forest)
                    }
                }
            }
            currentLocation?.let { location ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = {
                        val coordinates = "${location.latitude},${location.longitude}"
                        val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:$coordinates?q=$coordinates"))
                        try {
                            context.startActivity(mapIntent)
                        } catch (_: android.content.ActivityNotFoundException) {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=$coordinates")))
                        }
                    }) { Text("Open map", color = Forest) }
                    TextButton(onClick = { showLocationShareMessages = true }) { Text("Share location", color = Forest) }
                }
                if (showLocationShareMessages) {
                    LocationShareMessageDialog(
                        location = location,
                        onDismiss = { showLocationShareMessages = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun LocationShareMessageDialog(location: Location, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val presets = listOf(
        "Emergency" to "I need help. Please check on me.",
        "General" to "Here is my current location.",
        "Check-in" to "I’m checking in and sharing where I am."
    )
    var selectedMessage by remember { mutableStateOf("General") }
    var customMessage by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add a message to your location", color = Ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Choose a message to send with your location, or write your own.", color = MutedInk, fontSize = 13.sp)
                presets.forEach { (label, message) ->
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selectedMessage == label) Mint else Color.Transparent)
                            .clickable { selectedMessage = label }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(label, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(message, color = MutedInk, fontSize = 12.sp)
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selectedMessage == "Custom") Mint else Color.Transparent)
                        .clickable { selectedMessage = "Custom" }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Custom message", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
                if (selectedMessage == "Custom") {
                    OutlinedTextField(
                        value = customMessage,
                        onValueChange = { customMessage = it },
                        label = { Text("Your message") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }
                Text("The message and location link will be shared together with a blank line between them.", color = MutedInk, fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(
                enabled = selectedMessage != "Custom" || customMessage.isNotBlank(),
                onClick = {
                    val message = if (selectedMessage == "Custom") customMessage.trim()
                    else presets.first { it.first == selectedMessage }.second
                    val coordinates = "${location.latitude},${location.longitude}"
                    val mapLink = "https://maps.google.com/?q=$coordinates"
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "$message\n\nMy current location: $mapLink")
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share current location"))
                    onDismiss()
                }
            ) { Text("Share", color = ActionGreen) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = MutedInk) } }
    )
}

@Suppress("DEPRECATION")
private fun reverseGeocode(context: Context, latitude: Double, longitude: Double): String? {
    return try {
        Geocoder(context, Locale.getDefault())
            .getFromLocation(latitude, longitude, 1)
            ?.firstOrNull()
            ?.getAddressLine(0)
    } catch (_: Exception) {
        null
    }
}

private fun openLocationInMaps(context: Context, latitude: Double, longitude: Double) {
    val coordinates = "$latitude,$longitude"
    val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:$coordinates?q=$coordinates"))
    try {
        context.startActivity(mapIntent)
    } catch (_: android.content.ActivityNotFoundException) {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=$coordinates")))
    }
}

private fun navigateToAddress(context: Context, address: String) {
    val destination = Uri.encode(address)
    val navigationIntent = Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=$destination&mode=d"))
        .setPackage("com.google.android.apps.maps")
    try {
        context.startActivity(navigationIntent)
    } catch (_: android.content.ActivityNotFoundException) {
        val mapsUrl = "https://www.google.com/maps/dir/?api=1&destination=$destination&travelmode=driving"
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(mapsUrl)))
    }
}

private fun shareSavedPlace(context: Context, place: SavedPlace) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, place.address)
    }
    context.startActivity(Intent.createChooser(shareIntent, "Share address"))
}

private fun normalizedPlaceAddress(address: String): String =
    address.trim().lowercase(Locale.ROOT).replace(Regex("\\s+"), " ")

private fun formatTimelineDay(day: LocalDate): String = when (day) {
    LocalDate.now(ZoneId.systemDefault()) -> "Today · ${day.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.getDefault()))}"
    LocalDate.now(ZoneId.systemDefault()).minusDays(1) -> "Yesterday · ${day.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.getDefault()))}"
    else -> day.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.getDefault()))
}

private fun formatTimelineTime(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()))

private fun recordedDistanceKm(entries: List<LocationTimelineEntry>): Double {
    if (entries.size < 2) return 0.0
    val ordered = entries.sortedBy { it.visitedAtMillis }
    return ordered.zipWithNext().sumOf { (from, to) -> distanceBetweenKm(from, to) }
}

private fun distanceBetweenKm(first: LocationTimelineEntry, second: LocationTimelineEntry): Double {
    val results = FloatArray(1)
    android.location.Location.distanceBetween(
        first.latitude, first.longitude, second.latitude, second.longitude, results
    )
    return results[0].toDouble() / 1000.0
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun TravelTimelineEntryRow(
    entry: LocationTimelineEntry,
    showDate: Boolean,
    connectToNext: Boolean = false,
    distanceLabel: String? = null,
    isSaved: Boolean,
    onOpenMap: () -> Unit,
    onNavigate: () -> Unit,
    onSaveAddress: () -> Unit,
    onModeChanged: (String) -> Unit,
    onRemove: () -> Unit
) {
    var modeMenuExpanded by remember(entry.id) { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), verticalAlignment = Alignment.Top) {
        Box(Modifier.width(22.dp).fillMaxHeight()) {
            if (connectToNext) {
                Canvas(Modifier.fillMaxSize()) {
                    drawLine(
                        color = Forest.copy(alpha = 0.45f),
                        start = androidx.compose.ui.geometry.Offset(size.width / 2f, 10.dp.toPx()),
                        end = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height),
                        strokeWidth = 2.dp.toPx()
                    )
                }
            }
            Box(
                Modifier.align(Alignment.TopCenter).padding(top = 5.dp)
                    .size(11.dp).background(Forest, CircleShape)
            )
        }
        Column(
            Modifier.weight(1f).padding(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                entry.placeName,
                modifier = Modifier.combinedClickable(
                    onClick = {},
                    onLongClick = { if (!isSaved) onSaveAddress() }
                ),
                color = Ink,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            val dayAndTime = if (showDate) {
                val date = Instant.ofEpochMilli(entry.visitedAtMillis).atZone(ZoneId.systemDefault()).toLocalDate()
                "${formatTimelineDay(date)} · ${formatTimelineTime(entry.visitedAtMillis)}"
            } else formatTimelineTime(entry.visitedAtMillis)
            Text("$dayAndTime · ${entry.transportMode}", color = MutedInk, fontSize = 12.sp)
            distanceLabel?.let { Text(it, color = Forest, fontSize = 12.sp, fontWeight = FontWeight.Medium) }
            Row {
                TextButton(onClick = onOpenMap) { Text("Open map", color = Forest) }
                TextButton(onClick = onNavigate) { Text("Drive there", color = Forest) }
            }
            Row {
                TextButton(onClick = onSaveAddress, enabled = !isSaved) {
                    Text(if (isSaved) "Saved" else "Save address", color = if (isSaved) MutedInk else Forest)
                }
                Box {
                    TextButton(onClick = { modeMenuExpanded = true }) { Text("Edit mode", color = Forest) }
                    DropdownMenu(expanded = modeMenuExpanded, onDismissRequest = { modeMenuExpanded = false }) {
                        listOf("Walking", "Bicycle", "Car", "Bus", "Train", "Taxi", "Vehicle", "Other").forEach { mode ->
                            DropdownMenuItem(text = { Text(mode) }, onClick = { onModeChanged(mode); modeMenuExpanded = false })
                        }
                    }
                }
                TextButton(onClick = onRemove) { Text("Remove", color = MutedInk) }
            }
        }
    }
}

@Composable
private fun TimelineMonthCalendar(
    month: YearMonth,
    daysWithHistory: Set<LocalDate>,
    selectedDay: LocalDate,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDay: (LocalDate) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = onPreviousMonth) { Text("‹", color = ActionGreen, fontSize = 22.sp) }
            Text(month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())), color = Ink, fontWeight = FontWeight.SemiBold)
            TextButton(onClick = onNextMonth) { Text("›", color = ActionGreen, fontSize = 22.sp) }
        }
        Text("Days with a dot have travel history. Select a date to view it.", color = MutedInk, fontSize = 12.sp)
        Row(Modifier.fillMaxWidth()) {
            listOf("M", "T", "W", "T", "F", "S", "S").forEach { weekday ->
                Text(weekday, modifier = Modifier.weight(1f), color = MutedInk, fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
        val firstOffset = month.atDay(1).dayOfWeek.value - 1
        val cells = (0 until 42).map { index ->
            val dayNumber = index - firstOffset + 1
            if (dayNumber in 1..month.lengthOfMonth()) month.atDay(dayNumber) else null
        }
        cells.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                week.forEach { date ->
                    if (date == null) {
                        Spacer(Modifier.weight(1f).height(40.dp))
                    } else {
                        val isSelected = date == selectedDay
                        Box(
                            modifier = Modifier.weight(1f).height(40.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) ActionGreen.copy(alpha = 0.22f) else Color.Transparent)
                                .clickable { onSelectDay(date) },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(date.dayOfMonth.toString(), color = if (date in daysWithHistory) Ink else MutedInk, fontSize = 13.sp)
                                Box(Modifier.size(4.dp).background(if (date in daysWithHistory) ActionGreen else Color.Transparent, CircleShape))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayEventsCard(
    date: LocalDate,
    ownerName: String,
    ownerBirthday: Boolean,
    people: List<BirthdayPerson>,
    events: List<PhoneCalendarEvent>
) {
    Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Events · ${date.format(DateTimeFormatter.ofPattern("d MMMM", Locale.getDefault()))}", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            if (ownerBirthday) Text("🎂 ${if (ownerName.isBlank()) "Your birthday" else "$ownerName’s birthday"}", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            people.forEach { person ->
                Text("🎂 ${person.name}’s birthday · ${person.relationship}", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
            CalendarEventRows(events)
        }
    }
}

@Composable
private fun CalendarEventRows(events: List<PhoneCalendarEvent>) {
    events.forEach { event ->
        val start = Instant.ofEpochMilli(event.startMillis).atZone(ZoneId.systemDefault())
        Text(
            (if (event.isAllDay) "All day · ${start.format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()))} · " else "${start.format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()))} · ") + event.title,
            color = Ink,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        event.location?.let { Text(it, color = MutedInk, fontSize = 12.sp) }
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun ProfileScreen(
    profile: LifeProfile,
    themeMode: LifeThemeMode,
    onThemeModeChanged: (LifeThemeMode) -> Unit,
    onSaveProfile: (LifeProfile) -> Unit,
    digestSettings: TomorrowDigestSettings,
    onDigestSettingsChanged: (TomorrowDigestSettings) -> Unit,
    locationTimeline: List<LocationTimelineEntry>,
    onDeleteVisitedPlace: (Long) -> Unit,
    onUpdateVisitedPlaceMode: (Long, String) -> Unit,
    onPlaceVisited: (LocationTimelineEntry) -> Unit = {},
    modifier: Modifier = Modifier,
    settingsOnly: Boolean = false
) {
    val context = LocalContext.current
    var showProfileForm by remember { mutableStateOf(false) }
    var showSavedPlaces by remember { mutableStateOf(false) }
    var showSudoku by remember { mutableStateOf(false) }
    var showTileMatch by remember { mutableStateOf(false) }
    var savedPlaceConfirmation by remember { mutableStateOf<SavedPlace?>(null) }
    var placeBeingEdited by remember { mutableStateOf<SavedPlace?>(null) }
    var editedPlaceLabel by remember { mutableStateOf("") }
    var themeMenuExpanded by remember { mutableStateOf(false) }
    var transportMenuExpanded by remember { mutableStateOf(false) }
    var timelineTab by remember { mutableStateOf("Today") }
    var timelineAscending by remember { mutableStateOf(false) }
    var timelineLocationQuery by remember { mutableStateOf("") }
    var timelineDateFilter by remember { mutableStateOf<LocalDate?>(null) }
    var showTimelineDatePicker by remember { mutableStateOf(false) }
    var calendarMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedTimelineDate by remember { mutableStateOf(LocalDate.now()) }
    var currentTimelineDay by remember { mutableStateOf(LocalDate.now(ZoneId.systemDefault())) }
    val expandedTimelineDays = remember { mutableStateListOf<LocalDate>() }
    val collapsedTimelineDays = remember { mutableStateListOf<LocalDate>() }
    fun saveVisitedAddress(entry: LocationTimelineEntry): SavedPlace {
        val existing = profile.savedPlaces.firstOrNull {
            normalizedPlaceAddress(it.address) == normalizedPlaceAddress(entry.placeName)
        }
        if (existing != null) return existing
        val saved = SavedPlace(
            label = entry.placeName.substringBefore(",").ifBlank { "Visited place" },
            address = entry.placeName
        )
        onSaveProfile(profile.copy(savedPlaces = profile.savedPlaces + saved))
        return saved
    }
    LaunchedEffect(Unit) {
        while (true) {
            val newDay = LocalDate.now(ZoneId.systemDefault())
            if (newDay != currentTimelineDay) {
                if (selectedTimelineDate == currentTimelineDay) selectedTimelineDate = newDay
                if (calendarMonth == YearMonth.from(currentTimelineDay)) calendarMonth = YearMonth.from(newDay)
                currentTimelineDay = newDay
            }
            delay(60_000)
        }
    }
    var transportPermissionMessage by remember { mutableStateOf("") }
    var calendarPermissionMessage by remember { mutableStateOf("") }
    val calendarPermissionRequest = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) onSaveProfile(profile.copy(showCalendarEvents = true))
        else calendarPermissionMessage = "Calendar access was not granted. You can still use LifeSync without it."
    }
    val notificationPermissionRequest = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) onDigestSettingsChanged(digestSettings.copy(enabled = true))
    }
    val activityRecognitionPermissionRequest = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            onSaveProfile(profile.copy(autoDetectTransport = true))
            transportPermissionMessage = "Automatic mode detection is ready. It starts when Find me runs."
        } else {
            transportPermissionMessage = "Activity permission was not granted. Choose a transport mode manually."
        }
    }
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        if (settingsOnly) ScreenHeading("Settings", "Manage how LifeSync works for you.")
        else ScreenHeading("Your profile", "Make LifeSync feel like yours.")
        if (!settingsOnly) Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(22.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProfilePhoto(profile.photoUri, profile.name, Modifier.size(104.dp))
                Text(profile.name.ifBlank { "Your name" }, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(
                    profile.birthdayMillis?.let { "Birthday · ${formatBirthday(it)}" } ?: "Your birthday has not been added yet.",
                    color = MutedInk,
                    fontSize = 14.sp
                )
                Text("About", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(profile.about.ifBlank { "Add a little about yourself to make LifeSync yours." }, color = MutedInk, fontSize = 14.sp)
                Button(onClick = { showProfileForm = true }, colors = ButtonDefaults.buttonColors(containerColor = ActionGreen)) {
                    Text("Edit profile", color = Color.White)
                }
            }
        }
        if (!settingsOnly) LiveLocationCard(
            transportMode = profile.transportMode,
            autoDetectTransport = profile.autoDetectTransport,
            onPlaceVisited = onPlaceVisited
        )
        if (settingsOnly) Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Appearance", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text("Automatic follows your phone’s day and night schedule. You can also choose a theme yourself.", color = MutedInk, fontSize = 13.sp)
                TextButton(onClick = { themeMenuExpanded = true }) {
                    Text("Theme: ${themeMode.label} ▾", color = ActionGreen)
                }
                DropdownMenu(expanded = themeMenuExpanded, onDismissRequest = { themeMenuExpanded = false }) {
                    LifeThemeMode.entries.forEach { mode ->
                        DropdownMenuItem(
                            text = { Text(mode.label) },
                            onClick = { onThemeModeChanged(mode); themeMenuExpanded = false }
                        )
                    }
                }
            }
        }
        if (!settingsOnly) Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Offline games", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text("Pick a game and difficulty. Your games work without internet.", color = MutedInk, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = { showSudoku = true }) { Text("Sudoku", color = ActionGreen) }
                    TextButton(onClick = { showTileMatch = true }) { Text("Nature Shift", color = ActionGreen) }
                }
            }
        }
        if (settingsOnly) Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Phone calendar", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text("Show events from your phone calendar in Today and the week view. LifeSync can read events but will not change them.", color = MutedInk, fontSize = 13.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Show calendar events", modifier = Modifier.weight(1f), color = Ink)
                    Switch(checked = profile.showCalendarEvents, onCheckedChange = { enabled ->
                        calendarPermissionMessage = ""
                        if (!enabled) onSaveProfile(profile.copy(showCalendarEvents = false))
                        else if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED) onSaveProfile(profile.copy(showCalendarEvents = true))
                        else calendarPermissionRequest.launch(Manifest.permission.READ_CALENDAR)
                    })
                }
                if (calendarPermissionMessage.isNotBlank()) Text(calendarPermissionMessage, color = MutedInk, fontSize = 12.sp)
            }
        }
        if (settingsOnly) Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Mode of transport", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text("This mode is saved with places recorded during Live Location.", color = MutedInk, fontSize = 13.sp)
                TextButton(onClick = { transportMenuExpanded = true }) {
                    Text("Current mode: ${if (profile.autoDetectTransport) "Automatic · ${profile.transportMode}" else profile.transportMode} ▾", color = ActionGreen)
                }
                DropdownMenu(expanded = transportMenuExpanded, onDismissRequest = { transportMenuExpanded = false }) {
                    listOf("Automatic", "Walking", "Bicycle", "Car", "Bus", "Train", "Taxi", "Other").forEach { mode ->
                        DropdownMenuItem(
                            text = { Text(mode) },
                            onClick = {
                                transportMenuExpanded = false
                                transportPermissionMessage = ""
                                if (mode == "Automatic") {
                                    if (
                                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                                        context.checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        activityRecognitionPermissionRequest.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                                    } else {
                                        onSaveProfile(profile.copy(autoDetectTransport = true))
                                    }
                                } else {
                                    onSaveProfile(profile.copy(transportMode = mode, autoDetectTransport = false))
                                }
                            }
                        )
                    }
                }
                if (profile.autoDetectTransport) {
                    Text("Android detects walking, cycling, or vehicle travel while Find me is running.", color = MutedInk, fontSize = 12.sp)
                }
                if (transportPermissionMessage.isNotBlank()) {
                    Text(transportPermissionMessage, color = MutedInk, fontSize = 12.sp)
                }
            }
        }
        if (!settingsOnly) Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Saved places", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text("Save any address with your own label, then open it for driving directions.", color = MutedInk, fontSize = 13.sp)
                if (profile.savedPlaces.isEmpty()) {
                    Text("No saved addresses yet.", color = MutedInk, fontSize = 13.sp)
                }
                profile.savedPlaces.forEach { place ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(place.label, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                place.address,
                                modifier = Modifier.combinedClickable(
                                    onClick = {},
                                    onLongClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("Address", place.address))
                                        Toast.makeText(context, "Address copied", Toast.LENGTH_SHORT).show()
                                    }
                                ),
                                color = MutedInk,
                                fontSize = 12.sp
                            )
                        }
                        TextButton(onClick = { shareSavedPlace(context, place) }) {
                            Text("Share", color = ActionGreen)
                        }
                        TextButton(onClick = { navigateToAddress(context, place.address) }) {
                            Text("Drive", color = ActionGreen)
                        }
                    }
                }
                Button(onClick = { showSavedPlaces = true }, colors = ButtonDefaults.buttonColors(containerColor = ActionGreen)) {
                    Text("Manage addresses", color = Color.White)
                }
            }
        }
        val entriesByDay = locationTimeline
            .groupBy { Instant.ofEpochMilli(it.visitedAtMillis).atZone(ZoneId.systemDefault()).toLocalDate() }
            .toSortedMap(compareByDescending { it })
        if (!settingsOnly) Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Travel timeline", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text("Your day-by-day travel history stays on this phone. A location is saved after you move at least 250 metres. Distances between recorded places are direct-line estimates.", color = MutedInk, fontSize = 13.sp)
                Text("Tap and hold a visit address to save it.", color = MutedInk, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Today", "Calendar", "All visits").forEach { tab ->
                        TextButton(onClick = { timelineTab = tab }) {
                            Text(tab, color = if (timelineTab == tab) ActionGreen else MutedInk, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                if (timelineTab != "Calendar") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(false to "Newest first", true to "Oldest first").forEach { (ascending, label) ->
                            TextButton(onClick = { timelineAscending = ascending }) {
                                Text(label, color = if (timelineAscending == ascending) ActionGreen else MutedInk, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
                if (timelineTab == "Calendar") {
                    TimelineMonthCalendar(
                        month = calendarMonth,
                        daysWithHistory = entriesByDay.keys,
                        selectedDay = selectedTimelineDate,
                        onPreviousMonth = {
                            val month = calendarMonth.minusMonths(1)
                            calendarMonth = month
                            selectedTimelineDate = month.atDay(selectedTimelineDate.dayOfMonth.coerceAtMost(month.lengthOfMonth()))
                        },
                        onNextMonth = {
                            val month = calendarMonth.plusMonths(1)
                            calendarMonth = month
                            selectedTimelineDate = month.atDay(selectedTimelineDate.dayOfMonth.coerceAtMost(month.lengthOfMonth()))
                        },
                        onSelectDay = { selectedTimelineDate = it }
                    )
                }
                if (timelineTab == "All visits") {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = timelineLocationQuery, onValueChange = { timelineLocationQuery = it }, modifier = Modifier.weight(1f), label = { Text("Filter by location") }, singleLine = true)
                        TextButton(onClick = { showTimelineDatePicker = true }) {
                            Text(timelineDateFilter?.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())) ?: "Filter by date", color = ActionGreen)
                        }
                    }
                    if (timelineDateFilter != null) TextButton(onClick = { timelineDateFilter = null }) { Text("Clear date filter", color = MutedInk) }
                    val filteredVisits = locationTimeline.filter { entry ->
                        val date = Instant.ofEpochMilli(entry.visitedAtMillis).atZone(ZoneId.systemDefault()).toLocalDate()
                        (timelineDateFilter == null || date == timelineDateFilter) && entry.placeName.contains(timelineLocationQuery.trim(), ignoreCase = true)
                    }
                    if (filteredVisits.isEmpty()) Text(if (locationTimeline.isEmpty()) "No visits recorded yet. Start Find me, then move at least 250 metres." else "No visits match these filters.", color = MutedInk, fontSize = 13.sp)
                    val chronologicalVisits = filteredVisits.sortedBy { it.visitedAtMillis }
                    val distanceLabels = chronologicalVisits.mapIndexedNotNull { index, entry ->
                        val neighbor = chronologicalVisits.getOrNull(if (timelineAscending) index - 1 else index + 1)
                            ?: return@mapIndexedNotNull null
                        val distanceKm = distanceBetweenKm(entry, neighbor)
                        entry.id to "Direct distance between this place and ${neighbor.placeName} · ${String.format(Locale.getDefault(), "%.2f", distanceKm)} km"
                    }.toMap()
                    Column(
                        Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        (if (timelineAscending) chronologicalVisits else chronologicalVisits.asReversed()).forEach { entry ->
                            TravelTimelineEntryRow(
                                entry = entry,
                                showDate = true,
                                distanceLabel = distanceLabels[entry.id],
                                isSaved = profile.savedPlaces.any { normalizedPlaceAddress(it.address) == normalizedPlaceAddress(entry.placeName) },
                                onOpenMap = { openLocationInMaps(context, entry.latitude, entry.longitude) },
                                onNavigate = { navigateToAddress(context, "${entry.latitude},${entry.longitude}") },
                                onSaveAddress = { savedPlaceConfirmation = saveVisitedAddress(entry) },
                                onModeChanged = { onUpdateVisitedPlaceMode(entry.id, it) },
                                onRemove = { onDeleteVisitedPlace(entry.id) }
                            )
                        }
                    }
                } else {
                    val day = if (timelineTab == "Today") currentTimelineDay else selectedTimelineDate
                    val dayEntries = entriesByDay[day].orEmpty()
                    if (timelineTab == "Today") {
                        Text(formatTimelineDay(day), color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    } else {
                        Text("Visits · ${formatTimelineDay(day)}", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                    if (dayEntries.isEmpty()) {
                        Text(
                            if (timelineTab == "Today") "No travel recorded today yet. Your past days are in All visits or marked on Calendar."
                            else "No travel history for this date.",
                            color = MutedInk,
                            fontSize = 13.sp
                        )
                    }
                    if (dayEntries.isNotEmpty()) {
                    val orderedEntries = if (timelineAscending) dayEntries.sortedBy { it.visitedAtMillis } else dayEntries.sortedByDescending { it.visitedAtMillis }
                    val chronologicalEntries = orderedEntries.sortedBy { it.visitedAtMillis }
                    val firstEntry = chronologicalEntries.first()
                    val destination = chronologicalEntries.last()
                    val isExpanded = orderedEntries.size == 1 || when {
                        day in expandedTimelineDays -> true
                        day in collapsedTimelineDays -> false
                        else -> true
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${formatTimelineTime(firstEntry.visitedAtMillis)} – ${formatTimelineTime(destination.visitedAtMillis)} · ${orderedEntries.size} activities", color = MutedInk, fontSize = 12.sp)
                            if (orderedEntries.size > 1) {
                                TextButton(onClick = {
                                    if (isExpanded) {
                                        expandedTimelineDays.remove(day)
                                        if (day !in collapsedTimelineDays) collapsedTimelineDays.add(day)
                                    } else {
                                        collapsedTimelineDays.remove(day)
                                        if (day !in expandedTimelineDays) expandedTimelineDays.add(day)
                                    }
                                }) {
                                    Text(if (isExpanded) "Hide visits" else "Show visits", color = ActionGreen, fontSize = 12.sp)
                                }
                            }
                        }
                        val distanceKm = recordedDistanceKm(orderedEntries)
                        val isToday = day == currentTimelineDay
                        Text(
                            "${if (isToday) "Distance so far" else "Total distance"} · ${String.format(Locale.getDefault(), "%.1f", distanceKm)} km",
                            color = Forest,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text("Last recorded place · ${destination.placeName}", color = Ink, fontSize = 13.sp)
                        if (isExpanded) {
                            Column(
                                Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                orderedEntries.forEachIndexed { index, entry ->
                                    val neighborIndex = if (timelineAscending) index - 1 else index + 1
                                    val neighbor = orderedEntries.getOrNull(neighborIndex)
                                    val legDistanceLabel = neighbor?.let {
                                        "Direct distance between this place and ${it.placeName} · ${String.format(Locale.getDefault(), "%.2f", distanceBetweenKm(entry, it))} km"
                                    }
                                    TravelTimelineEntryRow(
                                        entry = entry,
                                        showDate = false,
                                        connectToNext = index < orderedEntries.lastIndex,
                                        distanceLabel = legDistanceLabel,
                                        isSaved = profile.savedPlaces.any { normalizedPlaceAddress(it.address) == normalizedPlaceAddress(entry.placeName) },
                                        onOpenMap = { openLocationInMaps(context, entry.latitude, entry.longitude) },
                                        onNavigate = { navigateToAddress(context, "${entry.latitude},${entry.longitude}") },
                                        onSaveAddress = { savedPlaceConfirmation = saveVisitedAddress(entry) },
                                        onModeChanged = { onUpdateVisitedPlaceMode(entry.id, it) },
                                        onRemove = { onDeleteVisitedPlace(entry.id) }
                                    )
                                }
                            }
                        }
                    }
                }
                }
            }
        }
        if (settingsOnly) Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Tomorrow’s task reminder", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text("Once a day, see incomplete tasks due tomorrow and their scheduled times.", color = MutedInk, fontSize = 13.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Daily reminder", modifier = Modifier.weight(1f), color = Ink)
                    Switch(
                        checked = digestSettings.enabled,
                        onCheckedChange = { enabled ->
                            if (!enabled) {
                                onDigestSettingsChanged(digestSettings.copy(enabled = false))
                            } else if (
                                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notificationPermissionRequest.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onDigestSettingsChanged(digestSettings.copy(enabled = true))
                            }
                        }
                    )
                }
                TextButton(onClick = {
                    TimePickerDialog(
                        context,
                        { _, hour, minute -> onDigestSettingsChanged(digestSettings.copy(timeMinutes = hour * 60 + minute)) },
                        digestSettings.timeMinutes / 60,
                        digestSettings.timeMinutes % 60,
                        true
                    ).show()
                }) {
                    Text("Reminder time: ${formatReminderTime(digestSettings.timeMinutes)}", color = ActionGreen)
                }
            }
        }
        if (!settingsOnly) Text("Your profile details and picture are saved on this phone.", color = MutedInk, fontSize = 13.sp)
    }
    if (showTimelineDatePicker) {
        val initialMillis = timelineDateFilter?.atStartOfDay(ZoneId.of("UTC"))?.toInstant()?.toEpochMilli()
        val pickerState = androidx.compose.material3.rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showTimelineDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    timelineDateFilter = pickerState.selectedDateMillis?.let { Instant.ofEpochMilli(it).atZone(ZoneId.of("UTC")).toLocalDate() }
                    showTimelineDatePicker = false
                }) { Text("Apply", color = ActionGreen) }
            },
            dismissButton = { TextButton(onClick = { showTimelineDatePicker = false }) { Text("Cancel", color = MutedInk) } }
        ) { DatePicker(state = pickerState) }
    }
    if (showProfileForm) {
        ProfileFormDialog(
            profile = profile,
            onDismiss = { showProfileForm = false },
            onSave = { updated -> onSaveProfile(updated); showProfileForm = false }
        )
    }
    savedPlaceConfirmation?.let { savedPlace ->
        AlertDialog(
            onDismissRequest = { savedPlaceConfirmation = null },
            title = { Text("Address saved") },
            text = { Text("${savedPlace.label}\n${savedPlace.address}") },
            confirmButton = {
                TextButton(onClick = {
                    editedPlaceLabel = savedPlace.label
                    placeBeingEdited = savedPlace
                    savedPlaceConfirmation = null
                }) { Text("Edit label") }
            },
            dismissButton = { TextButton(onClick = { savedPlaceConfirmation = null }) { Text("Done") } }
        )
    }
    placeBeingEdited?.let { savedPlace ->
        AlertDialog(
            onDismissRequest = { placeBeingEdited = null },
            title = { Text("Edit address label") },
            text = {
                OutlinedTextField(
                    value = editedPlaceLabel,
                    onValueChange = { editedPlaceLabel = it },
                    label = { Text("Label") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val updatedPlaces = profile.savedPlaces.map { place ->
                        if (place.id == savedPlace.id) place.copy(label = editedPlaceLabel.trim().ifBlank { place.label }) else place
                    }
                    onSaveProfile(profile.copy(savedPlaces = updatedPlaces))
                    placeBeingEdited = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { placeBeingEdited = null }) { Text("Cancel") } }
        )
    }
    if (showSavedPlaces) {
        SavedPlacesDialog(
            profile = profile,
            onDismiss = { showSavedPlaces = false },
            onSave = { updated -> onSaveProfile(updated); showSavedPlaces = false }
        )
    }
    if (showSudoku) SudokuDialog(onDismiss = { showSudoku = false })
    if (showTileMatch) TripleMatchDialog(onDismiss = { showTileMatch = false })
}

@Composable
private fun SavedPlacesDialog(
    profile: LifeProfile,
    onDismiss: () -> Unit,
    onSave: (LifeProfile) -> Unit
) {
    val places = remember(profile) { mutableStateListOf<SavedPlace>().apply { addAll(profile.savedPlaces) } }
    var editingId by remember { mutableStateOf<String?>(null) }
    var editingLabel by remember { mutableStateOf("") }
    var editingAddress by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Your addresses") },
        text = {
            Column(
                Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                places.forEachIndexed { index, place ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(place.label, color = Ink, fontWeight = FontWeight.SemiBold)
                                Text(place.address, color = MutedInk, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                            TextButton(onClick = {
                                editingId = place.id
                                editingLabel = place.label
                                editingAddress = place.address
                            }) { Text("Edit", color = ActionGreen) }
                        }
                        if (editingId == place.id) {
                            OutlinedTextField(value = editingLabel, onValueChange = { editingLabel = it }, label = { Text("Label") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            OutlinedTextField(value = editingAddress, onValueChange = { editingAddress = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth(), maxLines = 3)
                            Row {
                                TextButton(onClick = {
                                    places[index] = place.copy(label = editingLabel, address = editingAddress)
                                    editingId = null
                                }) { Text("Save edit", color = ActionGreen) }
                                TextButton(onClick = { places.removeAt(index); editingId = null }) { Text("Remove", color = MutedInk) }
                                TextButton(onClick = { editingId = null }) { Text("Cancel", color = MutedInk) }
                            }
                        }
                    }
                }
                OutlinedButton(onClick = {
                    val newPlace = SavedPlace(label = "", address = "")
                    places.add(newPlace)
                    editingId = newPlace.id
                    editingLabel = ""
                    editingAddress = ""
                }) {
                    Text("+ Add address", color = ActionGreen)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val saved = places.map { it.copy(label = it.label.trim(), address = it.address.trim()) }
                    .filter { it.label.isNotBlank() && it.address.isNotBlank() }
                onSave(profile.copy(savedPlaces = saved))
            }) {
                Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

private data class FruitStackTile(val visibleFruit: String?)
private data class FruitRound(val board: List<FruitStackTile>, val hiddenFruit: String)

private fun createFruitRound(fruits: List<String>, rows: Int, columns: Int): FruitRound {
    val hiddenFruit = fruits.random()
    val visibleFruits = fruits.flatMap { fruit -> List(rows) { fruit } }.toMutableList()
    visibleFruits.remove(hiddenFruit)
    visibleFruits.shuffle()

    val hiddenRow = (0 until rows).random()
    val hiddenColumn = (0 until columns).random()
    var fruitIndex = 0
    val board = List(rows * columns) { index ->
        val row = index / columns
        val column = index % columns
        if (row == hiddenRow && column == hiddenColumn) {
            FruitStackTile(null)
        } else {
            FruitStackTile(visibleFruits[fruitIndex++])
        }
    }
    return FruitRound(board, hiddenFruit)
}

@Composable
private fun TripleMatchDialog(onDismiss: () -> Unit) {
    val fruitCycle = listOf("🫐", "🌻", "🥕", "🐥", "🍎", "🍓", "🐴", "🍊")
    val columns = 8
    val rows = 7
    var resetKey by remember { mutableIntStateOf(0) }
    val round = remember(resetKey) { createFruitRound(fruitCycle, rows, columns) }
    var board by remember(resetKey) { mutableStateOf(round.board) }
    var bottomFruit by remember(resetKey) { mutableStateOf(fruitCycle.random()) }
    var hiddenFruitRevealed by remember(resetKey) { mutableStateOf(false) }
    var elapsedSeconds by remember(resetKey) { mutableIntStateOf(0) }
    var completedTime by remember(resetKey) { mutableStateOf<String?>(null) }
    var message by remember(resetKey) { mutableStateOf("Tap a tile in a line. The bottom tile goes to its top; the line shifts down into the bottom slot.") }
    val screenHeightDp = LocalConfiguration.current.screenHeightDp
    val contentHeight = (screenHeightDp - 220).coerceIn(420, 680).dp
    val boardHeight = (contentHeight.value * 0.52f).dp
    val completedColumns = (0 until columns).filter { column ->
        val line = (0 until rows).map { row -> board[row * columns + column].visibleFruit }
        line.first() != null && line.all { it == line.first() }
    }.toSet()
    val gameComplete = completedColumns.size == columns

    LaunchedEffect(round, gameComplete) {
        while (!gameComplete) {
            delay(1_000)
            elapsedSeconds++
        }
    }

    val elapsedLabel = "%02d:%02d".format(elapsedSeconds / 60, elapsedSeconds % 60)

    fun pushTileDownLine(column: Int) {
        if (gameComplete) return
        if (column in completedColumns) {
            message = "That line is already complete ✓"
            return
        }
        val outgoingFruit = board[(rows - 1) * columns + column].visibleFruit
        val changedBoard = board.toMutableList()
        for (row in rows - 1 downTo 1) {
            changedBoard[row * columns + column] = board[(row - 1) * columns + column]
        }
        changedBoard[column] = FruitStackTile(bottomFruit)
        board = changedBoard
        if (outgoingFruit == null) {
            bottomFruit = round.hiddenFruit
            hiddenFruitRevealed = true
        } else {
            bottomFruit = outgoingFruit
        }
        val updatedCompleted = (0 until columns).count { currentColumn ->
            val line = (0 until rows).map { row -> changedBoard[row * columns + currentColumn].visibleFruit }
            line.first() != null && line.all { it == line.first() }
        }
        message = if (updatedCompleted == columns) {
            completedTime = elapsedLabel
            "Congratulations! You completed the game!"
        } else if (updatedCompleted > completedColumns.size) {
            "Line complete ✓  ${updatedCompleted} of $columns lines checked."
        } else {
            "${updatedCompleted} of $columns lines checked. Choose a line to push the bottom tile into."
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nature Shift") },
        text = {
            Column(Modifier.fillMaxWidth().height(contentHeight), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Tap a tile in a line. The bottom tile goes to the top, all seven tiles shift down, and the last tile goes into the bottom slot.", color = MutedInk, fontSize = 10.sp, maxLines = 2)
                Text("Completed lines · ${completedColumns.size} / $columns", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text("Time · $elapsedLabel", color = ActionGreen, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(columns) { column ->
                        Surface(
                            modifier = Modifier.weight(1f).height(22.dp),
                            shape = RoundedCornerShape(5.dp),
                            color = if (column in completedColumns) ActionGreen.copy(alpha = 0.3f) else CardSurface
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(if (column in completedColumns) "✓" else "·", color = if (column in completedColumns) Forest else MutedInk, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    modifier = Modifier.fillMaxWidth().height(boardHeight),
                    userScrollEnabled = false,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    itemsIndexed(board) { index, tile ->
                        val columnDone = index % columns in completedColumns
                        Surface(
                            modifier = Modifier.fillMaxWidth().aspectRatio(1f).clickable(enabled = !gameComplete && !columnDone) { pushTileDownLine(index % columns) },
                            shape = RoundedCornerShape(7.dp),
                            color = if (columnDone) ActionGreen.copy(alpha = 0.18f) else CardSurface,
                            shadowElevation = 1.dp
                        ) {
                            Box {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text(tile.visibleFruit ?: "❔", fontSize = 18.sp)
                                }
                            }
                        }
                    }
                }
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(if (gameComplete) "Extra fruit" else "Bottom tile · receives the line’s last fruit", color = if (gameComplete) Forest else MutedInk, fontSize = 11.sp)
                    Surface(shape = RoundedCornerShape(8.dp), color = CardSurface, modifier = Modifier.size(48.dp), shadowElevation = 3.dp) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(bottomFruit, fontSize = 24.sp) }
                    }
                }
                if (hiddenFruitRevealed) {
                    Text("Hidden fruit revealed!", color = MutedInk, fontSize = 10.sp)
                }
                Text(message, color = if (gameComplete) Forest else MutedInk, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 2)
                if (completedTime != null) {
                    Text("Completed in ${completedTime!!}", color = Forest, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { resetKey++ }) { Text(if (gameComplete) "New game" else "Restart") }
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        }
    )
}

@Composable
private fun SudokuDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    var difficulty by remember { mutableStateOf(loadSudokuDifficulty(context)) }
    var level by remember { mutableIntStateOf(loadSudokuLevel(context, difficulty)) }
    var puzzle by remember { mutableStateOf<SudokuPuzzle?>(null) }
    val values = remember { mutableStateListOf<Int>() }
    var selectedCell by remember { mutableIntStateOf(-1) }
    var errors by remember { mutableStateOf(emptySet<Int>()) }
    var message by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(true) }
    var difficultyMenuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(difficulty, level) {
        isGenerating = true
        puzzle = null
        message = ""
        val generated = withContext(Dispatchers.Default) { generateSudoku(difficulty, level) }
        puzzle = generated
        values.clear()
        values.addAll(generated.givens)
        selectedCell = -1
        errors = emptySet()
        isGenerating = false
    }

    val game = puzzle
    val solved = game != null && values.size == 81 && values.toList() == game.solution
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Sudoku", color = Ink, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Level $level", color = MutedInk, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = { difficultyMenuExpanded = true }) {
                        Text("${difficulty.label} ▾", color = ActionGreen)
                    }
                    DropdownMenu(expanded = difficultyMenuExpanded, onDismissRequest = { difficultyMenuExpanded = false }) {
                        SudokuDifficulty.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    difficulty = option
                                    saveSudokuDifficulty(context, option)
                                    level = loadSudokuLevel(context, option)
                                    difficultyMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        text = {
            Column(
                Modifier.fillMaxWidth().height(470.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    when {
                        isGenerating -> "Preparing an offline puzzle…"
                        solved -> "Puzzle solved! Continue to the next level."
                        else -> "Fill each row, column, and 3×3 square with numbers 1–9."
                    },
                    color = if (solved) Forest else MutedInk,
                    fontSize = 13.sp
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(9),
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f).drawWithContent {
                        drawContent()
                        val regularLine = if (darkPaletteActive) Color(0xFF59675E) else Color(0xFF9AA99F)
                        val blockLine = if (darkPaletteActive) Color(0xFF9AB9A6) else Color(0xFF426B55)
                        val cellWidth = size.width / 9f
                        val cellHeight = size.height / 9f
                        for (line in 0..9) {
                            val thickness = if (line % 3 == 0) 2.4.dp.toPx() else 0.9.dp.toPx()
                            val color = if (line % 3 == 0) blockLine else regularLine
                            val x = (line * cellWidth).coerceIn(thickness / 2f, size.width - thickness / 2f)
                            val y = (line * cellHeight).coerceIn(thickness / 2f, size.height - thickness / 2f)
                            drawLine(color, androidx.compose.ui.geometry.Offset(x, 0f), androidx.compose.ui.geometry.Offset(x, size.height), thickness)
                            drawLine(color, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), thickness)
                        }
                    },
                    userScrollEnabled = false,
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    itemsIndexed(values) { index, value ->
                        val row = index / 9
                        val column = index % 9
                        val isGiven = game?.givens?.getOrNull(index)?.let { it != 0 } == true
                        val selectedValue = values.getOrNull(selectedCell) ?: 0
                        val sharesGroup = selectedCell >= 0 && (
                            row == selectedCell / 9 || column == selectedCell % 9 ||
                                (row / 3 == (selectedCell / 9) / 3 && column / 3 == (selectedCell % 9) / 3)
                            )
                        val cellColor = when {
                            index in errors -> if (darkPaletteActive) Color(0xFF633632) else Color(0xFFFFDAD6)
                            index == selectedCell -> if (darkPaletteActive) Color(0xFF185D40) else Color(0xFFD2E8D9)
                            value != 0 && value == selectedValue -> if (darkPaletteActive) Color(0xFF35483B) else Color(0xFFDDEBE0)
                            sharesGroup -> if (darkPaletteActive) Color(0xFF2C3730) else Color(0xFFEDF3EE)
                            isGiven -> if (darkPaletteActive) Color(0xFF34433A) else Color(0xFFE7EFE8)
                            darkPaletteActive -> Color(0xFF202824)
                            else -> Color.White
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                                .clickable(enabled = game != null) { selectedCell = index },
                            shape = RoundedCornerShape(0.dp),
                            color = cellColor
                        ) {
                            androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                                if (value != 0) {
                                    Text(
                                        value.toString(),
                                        color = if (isGiven) (if (darkPaletteActive) Color.White else Color(0xFF24342B))
                                            else if (darkPaletteActive) Color(0xFFB8E5CA) else Color(0xFF126847),
                                        fontSize = 15.sp,
                                        fontWeight = if (isGiven) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                    (1..9).forEach { number ->
                        Surface(
                            modifier = Modifier.weight(1f).height(38.dp).clickable(
                                enabled = selectedCell >= 0 && game?.givens?.getOrNull(selectedCell) == 0 && !solved
                            ) {
                                values[selectedCell] = number
                                errors = emptySet()
                                message = ""
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = when {
                                number == values.getOrNull(selectedCell) -> if (darkPaletteActive) Color(0xFF185D40) else Color(0xFFD2E8D9)
                                darkPaletteActive -> Color(0xFF202824)
                                else -> Color.White
                            },
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (darkPaletteActive) Color(0xFF59675E) else Color(0xFF9AA99F)
                            )
                        ) {
                            androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                                Text(number.toString(), color = if (darkPaletteActive) Color.White else Color(0xFF24342B), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        enabled = selectedCell >= 0 && game?.givens?.getOrNull(selectedCell) == 0 && !solved,
                        onClick = { values[selectedCell] = 0; errors = emptySet(); message = "" }
                    ) { Text("Erase", color = Forest) }
                    TextButton(
                        enabled = game != null && !isGenerating && !solved,
                        onClick = {
                            errors = values.indices.filter { values[it] != 0 && values[it] != game?.solution?.get(it) }.toSet()
                            message = if (errors.isEmpty()) "No mistakes so far. Keep going!" else "Check the highlighted numbers."
                        }
                    ) { Text("Check", color = Forest) }
                }
                if (message.isNotBlank() && !isGenerating && !solved) Text(message, color = MutedInk, fontSize = 12.sp)
            }
        },
        confirmButton = {
            if (solved) {
                Button(
                    onClick = {
                        level += 1
                        saveSudokuLevel(context, difficulty, level)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ActionGreen)
                ) { Text("Next level", color = Color.White) }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close", color = MutedInk) } }
    )
}

@Composable
private fun BirthdayFormDialog(
    initialPerson: BirthdayPerson?,
    onDismiss: () -> Unit,
    onSave: (BirthdayPerson) -> Unit
) {
    val context = LocalContext.current
    var name by remember(initialPerson) { mutableStateOf(initialPerson?.name.orEmpty()) }
    var relationship by remember(initialPerson) { mutableStateOf(initialPerson?.relationship ?: "Friend") }
    var phoneNumber by remember(initialPerson) { mutableStateOf(initialPerson?.phoneNumber.orEmpty()) }
    var birthdayMillis by remember(initialPerson) { mutableStateOf(initialPerson?.birthdayMillis) }
    var priorityReminder by remember(initialPerson) { mutableStateOf(initialPerson?.priorityReminder ?: false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showRelationshipMenu by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialPerson == null) "Add a birthday" else "Edit birthday") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words))
                TextButton(onClick = { showRelationshipMenu = true }) { Text("Relationship: $relationship", color = ActionGreen) }
                DropdownMenu(expanded = showRelationshipMenu, onDismissRequest = { showRelationshipMenu = false }) {
                    listOf(
                        "Friend", "Partner", "Parent", "Sister", "Brother",
                        "Nephew", "Niece", "Child", "Family", "Other"
                    ).forEach { option ->
                        DropdownMenuItem(text = { Text(option) }, onClick = { relationship = option; showRelationshipMenu = false })
                    }
                }
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text("Phone number (optional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone)
                )
                TextButton(onClick = { showDatePicker = true }) {
                    Text(birthdayMillis?.let(::formatBirthday) ?: "Choose birthday", color = ActionGreen)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Priority reminder on birthday", color = Ink, modifier = Modifier.weight(1f), fontSize = 13.sp)
                    Switch(checked = priorityReminder, onCheckedChange = { priorityReminder = it })
                }
                Text("A personalized message idea will appear on their birthday. You can share it yourself.", color = MutedInk, fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                    ) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    val millis = birthdayMillis
                    if (millis != null && name.isNotBlank()) {
                        onSave(BirthdayPerson(
                            id = initialPerson?.id ?: System.currentTimeMillis(),
                            name = name.trim(),
                            relationship = relationship,
                            birthdayMillis = millis,
                            priorityReminder = priorityReminder,
                            phoneNumber = phoneNumber.trim()
                        ))
                    }
                },
                enabled = name.isNotBlank() && birthdayMillis != null
            ) { Text("Save", color = ActionGreen) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = MutedInk) } }
    )
    if (showDatePicker) {
        val state = androidx.compose.material3.rememberDatePickerState(initialSelectedDateMillis = birthdayMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = { birthdayMillis = state.selectedDateMillis; showDatePicker = false }, enabled = state.selectedDateMillis != null) {
                    Text("Done", color = ActionGreen)
                }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel", color = MutedInk) } }
        ) { DatePicker(state = state) }
    }
}

@Composable
private fun ProfilePhoto(uriString: String?, name: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = uriString) {
        value = withContext(Dispatchers.IO) {
            try {
                uriString?.let { value ->
                    context.contentResolver.openInputStream(Uri.parse(value))?.use(BitmapFactory::decodeStream)
                }
            } catch (_: Exception) { null }
        }
    }
    Surface(modifier = modifier, color = Mint, shape = CircleShape) {
        if (bitmap != null) {
            Image(bitmap!!.asImageBitmap(), contentDescription = "Profile picture", modifier = Modifier.fillMaxSize().clip(CircleShape))
        } else if (name.isBlank()) {
            androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                androidx.compose.foundation.Canvas(modifier = Modifier.size(24.dp)) {
                    val headRadius = size.minDimension * 0.17f
                    drawCircle(color = Forest, radius = headRadius, center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height * 0.31f))
                    drawOval(
                        color = Forest,
                        topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.17f, size.height * 0.55f),
                        size = androidx.compose.ui.geometry.Size(size.width * 0.66f, size.height * 0.36f)
                    )
                }
            }
        } else {
            androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                Text(name.firstOrNull()?.uppercase().orEmpty(), color = Forest, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ProfileFormDialog(
    profile: LifeProfile,
    onDismiss: () -> Unit,
    onSave: (LifeProfile) -> Unit
) {
    val context = LocalContext.current
    var name by remember(profile) { mutableStateOf(profile.name) }
    var photoUri by remember(profile) { mutableStateOf(profile.photoUri) }
    var birthdayMillis by remember(profile) { mutableStateOf(profile.birthdayMillis) }
    var about by remember(profile) { mutableStateOf(profile.about) }
    var showDatePicker by remember { mutableStateOf(false) }
    var scanStatus by remember { mutableStateOf("") }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) { }
            photoUri = uri.toString()
            scanStatus = "Photo added. If it shows your date of birth, scan it below."
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Your LifeSync profile") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ProfilePhoto(photoUri, name, Modifier.size(92.dp))
                TextButton(onClick = { photoPicker.launch(arrayOf("image/*")) }) { Text("Choose a profile picture", color = ActionGreen) }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Your name") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    singleLine = true
                )
                OutlinedTextField(
                    value = about,
                    onValueChange = { about = it },
                    label = { Text("About me (optional)") },
                    placeholder = { Text("What matters to you? What are you working toward?") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    minLines = 3,
                    maxLines = 5
                )
                TextButton(onClick = { showDatePicker = true }) {
                    Text(birthdayMillis?.let { "Your birthday · ${formatBirthday(it)}" } ?: "Add your birthday", color = ActionGreen)
                }
                TextButton(
                    enabled = photoUri != null,
                    onClick = {
                        val uri = photoUri?.let(Uri::parse) ?: return@TextButton
                        scanStatus = "Looking for a printed date of birth…"
                        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                        try {
                            recognizer.process(InputImage.fromFilePath(context, uri))
                                .addOnSuccessListener { result ->
                                    val extracted = parsePrintedBirthday(result.text)
                                    if (extracted == null) {
                                        scanStatus = "No clearly labelled birth date found. You can enter it manually."
                                    } else {
                                        birthdayMillis = extracted
                                        scanStatus = "Found ${formatBirthday(extracted)}. Check the date before saving."
                                    }
                                }
                                .addOnFailureListener { scanStatus = "Couldn’t read this image. Please enter your birthday manually." }
                                .addOnCompleteListener { recognizer.close() }
                        } catch (_: Exception) {
                            recognizer.close()
                            scanStatus = "Couldn’t open this image. Please enter your birthday manually."
                        }
                    }
                ) { Text("Find birthday in photo", color = ActionGreen) }
                if (scanStatus.isNotBlank()) Text(scanStatus, color = MutedInk, fontSize = 12.sp)
                Text("Only dates printed and clearly labelled in the photo can be detected. Please check the result.", color = MutedInk, fontSize = 11.sp)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        profile.copy(
                            name = name.trim(),
                            birthdayMillis = birthdayMillis,
                            photoUri = photoUri,
                            about = about.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ActionGreen)
            ) {
                Text("Save profile", color = Color.White)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = MutedInk) } }
    )
    if (showDatePicker) {
        val state = androidx.compose.material3.rememberDatePickerState(initialSelectedDateMillis = birthdayMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = { birthdayMillis = state.selectedDateMillis; showDatePicker = false }, enabled = state.selectedDateMillis != null) {
                    Text("Done", color = ActionGreen)
                }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel", color = MutedInk) } }
        ) { DatePicker(state = state) }
    }
}

private fun parsePrintedBirthday(text: String): Long? {
    val match = Regex(
        "(?i)(?:date\\s+of\\s+birth|dob|birthday|born\\s+on)\\s*[:\\-]?\\s*(\\d{1,4}[./-]\\d{1,2}[./-]\\d{2,4}|\\d{1,2}\\s+[A-Za-z]+\\s+\\d{4})"
    ).find(text) ?: return null
    val value = match.groupValues[1].trim()
    val patterns = listOf("d/M/uuuu", "dd/MM/uuuu", "d-M-uuuu", "dd-MM-uuuu", "uuuu-MM-dd", "d MMM uuuu", "d MMMM uuuu")
    val date = patterns.firstNotNullOfOrNull { pattern ->
        try { LocalDate.parse(value, DateTimeFormatter.ofPattern(pattern, Locale.getDefault())) } catch (_: Exception) { null }
    } ?: return null
    return date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
}

private fun formatBirthday(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
        .format(DateTimeFormatter.ofPattern("d MMMM", Locale.getDefault()))

@Composable
private fun ScreenHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = MutedInk, fontSize = 14.sp)
    }
}

@Preview(showBackground = true)
@Composable
private fun LifeSyncPreview() {
    LifeSyncTheme(dynamicColor = false) {
    LifeSyncApp(
        targetTaskId = null,
        onTargetTaskOpened = {},
        targetBirthdayId = null,
        onTargetBirthdayOpened = {},
        openToday = false,
        onTodayOpened = {}
    )
    }
}
