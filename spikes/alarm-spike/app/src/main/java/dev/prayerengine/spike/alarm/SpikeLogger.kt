package dev.prayerengine.spike.alarm

import android.app.AlarmManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Model status adzan bertahap sesuai PRD 2.1 M3.
 * Hanya mencatat tahap yang benar-benar teramati.
 */
enum class AlarmStage {
    SCHEDULED,
    TRIGGER_RECEIVED,
    AUDIO_STARTED,
    AUDIO_FAILED,
    PERMISSION_BLOCKED,
    UNKNOWN_AFTER_OS_RESTRICTION,
}

data class LogEntry(
    val alarmId: String,
    val variant: String,
    val scheduledAtEpochMs: Long,
    val stage: AlarmStage,
    val eventAtEpochMs: Long,
    val deltaMs: Long,
    val scenarioTag: String,
    val manufacturer: String,
    val model: String,
    val androidVersion: String,
    val sdkInt: Int,
    val exactAlarmPermission: String,
    val batteryOptimizationIgnored: Boolean,
    val standbyBucket: String,
    val detail: String,
)

/**
 * Penyimpanan log lokal berbasis berkas JSONL di filesDir aplikasi (tanpa jaringan).
 * Mendukung ekspor CSV dan JSON melalui Storage Access Framework (SAF) atau Intent berbagi.
 */
object SpikeLogger {
    private const val LOG_FILE_NAME = "alarm_spike_log.jsonl"
    private const val PREFS_NAME = "alarm_spike_state"
    private const val KEY_PENDING_JSON = "pending_alarms_json"

    private fun logFile(context: Context): File = File(context.filesDir, LOG_FILE_NAME)

    @Synchronized
    fun record(
        context: Context,
        alarmId: String,
        scheduledAtEpochMs: Long,
        stage: AlarmStage,
        scenarioTag: String,
        detail: String = "",
        eventAtEpochMs: Long = System.currentTimeMillis(),
    ): LogEntry {
        val entry = LogEntry(
            alarmId = alarmId,
            variant = BuildConfig.ALARM_VARIANT,
            scheduledAtEpochMs = scheduledAtEpochMs,
            stage = stage,
            eventAtEpochMs = eventAtEpochMs,
            deltaMs = eventAtEpochMs - scheduledAtEpochMs,
            scenarioTag = scenarioTag,
            manufacturer = Build.MANUFACTURER ?: "unknown",
            model = Build.MODEL ?: "unknown",
            androidVersion = Build.VERSION.RELEASE ?: "unknown",
            sdkInt = Build.VERSION.SDK_INT,
            exactAlarmPermission = queryExactAlarmPermissionState(context),
            batteryOptimizationIgnored = queryBatteryOptimizationIgnored(context),
            standbyBucket = queryStandbyBucket(context),
            detail = detail,
        )

        val json = JSONObject().apply {
            put("alarmId", entry.alarmId)
            put("variant", entry.variant)
            put("scheduledAtEpochMs", entry.scheduledAtEpochMs)
            put("scheduledAtIso", formatIso(entry.scheduledAtEpochMs))
            put("stage", entry.stage.name)
            put("eventAtEpochMs", entry.eventAtEpochMs)
            put("eventAtIso", formatIso(entry.eventAtEpochMs))
            put("deltaMs", entry.deltaMs)
            put("scenarioTag", entry.scenarioTag)
            put("manufacturer", entry.manufacturer)
            put("model", entry.model)
            put("androidVersion", entry.androidVersion)
            put("sdkInt", entry.sdkInt)
            put("exactAlarmPermission", entry.exactAlarmPermission)
            put("batteryOptimizationIgnored", entry.batteryOptimizationIgnored)
            put("standbyBucket", entry.standbyBucket)
            put("detail", entry.detail)
        }

        logFile(context).appendText(json.toString() + "\n")
        return entry
    }

    @Synchronized
    fun readAllJsonLines(context: Context): List<JSONObject> {
        val file = logFile(context)
        if (!file.exists()) return emptyList()
        return file.readLines()
            .filter { it.isNotBlank() }
            .mapNotNull { line -> runCatching { JSONObject(line) }.getOrNull() }
    }

    @Synchronized
    fun exportJson(context: Context): String {
        val array = JSONArray()
        readAllJsonLines(context).forEach { array.put(it) }
        return array.toString(2)
    }

    @Synchronized
    fun exportCsv(context: Context): String {
        val header = listOf(
            "alarm_id",
            "variant",
            "scheduled_at_epoch_ms",
            "scheduled_at_iso",
            "stage",
            "event_at_epoch_ms",
            "event_at_iso",
            "delta_ms",
            "scenario_tag",
            "manufacturer",
            "model",
            "android_version",
            "sdk_int",
            "exact_alarm_permission",
            "battery_optimization_ignored",
            "standby_bucket",
            "detail",
        ).joinToString(",")

        val rows = readAllJsonLines(context).map { o ->
            listOf(
                o.optString("alarmId"),
                o.optString("variant"),
                o.optLong("scheduledAtEpochMs").toString(),
                o.optString("scheduledAtIso"),
                o.optString("stage"),
                o.optLong("eventAtEpochMs").toString(),
                o.optString("eventAtIso"),
                o.optLong("deltaMs").toString(),
                o.optString("scenarioTag"),
                o.optString("manufacturer"),
                o.optString("model"),
                o.optString("androidVersion"),
                o.optInt("sdkInt").toString(),
                o.optString("exactAlarmPermission"),
                o.optBoolean("batteryOptimizationIgnored").toString(),
                o.optString("standbyBucket"),
                o.optString("detail"),
            ).joinToString(",") { csvEscape(it) }
        }
        return (listOf(header) + rows).joinToString("\n") + "\n"
    }

    @Synchronized
    fun clearLogs(context: Context) {
        logFile(context).delete()
    }

    /**
     * Simpan daftar alarm yang dijadwalkan untuk rekonsiliasi setelah reboot/time-change
     * dan deteksi jujur alarm terlewat (UNKNOWN_AFTER_OS_RESTRICTION) setelah force-stop.
     */
    @Synchronized
    fun savePendingAlarm(context: Context, alarmId: String, scheduledAtEpochMs: Long, scenarioTag: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val arr = JSONArray(prefs.getString(KEY_PENDING_JSON, "[]") ?: "[]")
        val updated = JSONArray()
        for (i in 0 until arr.length()) {
            val item = arr.getJSONObject(i)
            if (item.optString("alarmId") != alarmId) updated.put(item)
        }
        updated.put(
            JSONObject().apply {
                put("alarmId", alarmId)
                put("scheduledAtEpochMs", scheduledAtEpochMs)
                put("scenarioTag", scenarioTag)
            }
        )
        prefs.edit().putString(KEY_PENDING_JSON, updated.toString()).apply()
    }

    @Synchronized
    fun removePendingAlarm(context: Context, alarmId: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val arr = JSONArray(prefs.getString(KEY_PENDING_JSON, "[]") ?: "[]")
        val updated = JSONArray()
        for (i in 0 until arr.length()) {
            val item = arr.getJSONObject(i)
            if (item.optString("alarmId") != alarmId) updated.put(item)
        }
        prefs.edit().putString(KEY_PENDING_JSON, updated.toString()).apply()
    }

    @Synchronized
    fun getPendingAlarms(context: Context): List<Triple<String, Long, String>> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val arr = JSONArray(prefs.getString(KEY_PENDING_JSON, "[]") ?: "[]")
        val result = mutableListOf<Triple<String, Long, String>>()
        for (i in 0 until arr.length()) {
            val item = arr.getJSONObject(i)
            result += Triple(
                item.optString("alarmId"),
                item.optLong("scheduledAtEpochMs"),
                item.optString("scenarioTag"),
            )
        }
        return result
    }

    fun queryExactAlarmPermissionState(context: Context): String {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return "NOT_REQUIRED_PRE_API31"
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return if (am.canScheduleExactAlarms()) "GRANTED" else "DENIED"
    }

    fun queryBatteryOptimizationIgnored(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun queryStandbyBucket(context: Context): String {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return "UNAVAILABLE_PRE_API28"
        return runCatching {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            when (usm.appStandbyBucket) {
                UsageStatsManager.STANDBY_BUCKET_ACTIVE -> "ACTIVE(10)"
                UsageStatsManager.STANDBY_BUCKET_WORKING_SET -> "WORKING_SET(20)"
                UsageStatsManager.STANDBY_BUCKET_FREQUENT -> "FREQUENT(30)"
                UsageStatsManager.STANDBY_BUCKET_RARE -> "RARE(40)"
                UsageStatsManager.STANDBY_BUCKET_RESTRICTED -> "RESTRICTED(45)"
                else -> "OTHER(${usm.appStandbyBucket})"
            }
        }.getOrElse { "UNAVAILABLE" }
    }

    private fun formatIso(epochMs: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ", Locale.US)
        sdf.timeZone = TimeZone.getDefault()
        return sdf.format(Date(epochMs))
    }

    private fun csvEscape(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }
}
