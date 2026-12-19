package dev.prayerengine.spike.alarm

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Spike A (kode sekali pakai): antarmuka minimal untuk menjalankan skenario uji
 * alarm/adzan pada perangkat fisik dan mengekspor log lokal (CSV / JSON) via SAF atau Share.
 */
class MainActivity : Activity() {

    companion object {
        private const val REQ_POST_NOTIF = 1001
        private const val REQ_EXPORT_CSV = 2001
        private const val REQ_EXPORT_JSON = 2002

        private val SCENARIO_TAGS = listOf(
            "normal_overnight",
            "reboot",
            "doze_force_idle",
            "standby_bucket_rare",
            "swipe_recents",
            "battery_saver_default",
            "battery_unrestricted",
            "vendor_settings",
            "dnd_silent",
            "audio_interrupt",
            "time_tz_change",
            "airplane_mode",
            "force_stop",
            "fgs_from_receiver",
            "soak_7d",
        )
    }

    private lateinit var statusView: TextView
    private lateinit var logView: TextView
    private lateinit var scenarioSpinner: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Rekonsiliasi saat aplikasi dibuka untuk mendeteksi alarm yang terlewat (mis. setelah force-stop)
        AlarmScheduler.reconcilePendingAlarms(this, "app_launch")

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 40, 28, 28)
        }

        statusView = TextView(this).apply { textSize = 13f }
        scenarioSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, SCENARIO_TAGS)
        }

        val btnSchedule1m = Button(this).apply {
            text = "Jadwalkan 1 alarm (+1 menit)"
            setOnClickListener { scheduleOffsetMinutes(listOf(1)) }
        }
        val btnSchedule5m = Button(this).apply {
            text = "Jadwalkan 1 alarm (+5 menit)"
            setOnClickListener { scheduleOffsetMinutes(listOf(5)) }
        }
        val btnScheduleSeries = Button(this).apply {
            text = "Jadwalkan seri uji (+2m, +10m, +30m, +60m, +120m)"
            setOnClickListener { scheduleOffsetMinutes(listOf(2, 10, 30, 60, 120)) }
        }
        val btnTestTone = Button(this).apply {
            text = "Uji nada sekarang (ForegroundService)"
            setOnClickListener { triggerImmediateTone() }
        }
        val btnExactPerm = Button(this).apply {
            text = "Buka Pengaturan Izin Exact Alarm"
            setOnClickListener { openExactAlarmSettings() }
        }
        val btnBatterySettings = Button(this).apply {
            text = "Buka Pengaturan Optimasi Baterai"
            setOnClickListener { openBatterySettings() }
        }
        val btnNotifPerm = Button(this).apply {
            text = "Minta Izin Notifikasi (Android 13+)"
            setOnClickListener { requestNotificationPermission() }
        }
        val btnExportCsv = Button(this).apply {
            text = "Ekspor Log CSV (SAF)"
            setOnClickListener { launchCreateDocument("text/csv", "alarm-spike-${BuildConfig.ALARM_VARIANT}.csv", REQ_EXPORT_CSV) }
        }
        val btnExportJson = Button(this).apply {
            text = "Ekspor Log JSON (SAF)"
            setOnClickListener { launchCreateDocument("application/json", "alarm-spike-${BuildConfig.ALARM_VARIANT}.json", REQ_EXPORT_JSON) }
        }
        val btnShareCsv = Button(this).apply {
            text = "Bagikan Log CSV (Intent Share)"
            setOnClickListener { shareCsvText() }
        }
        val btnClear = Button(this).apply {
            text = "Hapus Log Lokal"
            setOnClickListener {
                SpikeLogger.clearLogs(this@MainActivity)
                refreshUi()
            }
        }

        logView = TextView(this).apply {
            textSize = 11f
            setPadding(0, 16, 0, 0)
        }

        root.addView(statusView)
        root.addView(scenarioSpinner)
        root.addView(btnSchedule1m)
        root.addView(btnSchedule5m)
        root.addView(btnScheduleSeries)
        root.addView(btnTestTone)
        root.addView(btnExactPerm)
        root.addView(btnBatterySettings)
        root.addView(btnNotifPerm)
        root.addView(btnExportCsv)
        root.addView(btnExportJson)
        root.addView(btnShareCsv)
        root.addView(btnClear)
        root.addView(logView)

        setContentView(ScrollView(this).apply { addView(root) })
        refreshUi()
    }

    override fun onResume() {
        super.onResume()
        AlarmScheduler.reconcilePendingAlarms(this, "on_resume")
        refreshUi()
    }

    private fun currentScenario(): String = scenarioSpinner.selectedItem?.toString() ?: "unspecified"

    private fun scheduleOffsetMinutes(offsetsMin: List<Int>) {
        val now = System.currentTimeMillis()
        val tag = currentScenario()
        val fmt = SimpleDateFormat("HHmmss", Locale.US)
        offsetsMin.forEach { min ->
            val target = now + min * 60_000L
            val id = "${tag}_${min}m_${fmt.format(Date(target))}"
            AlarmScheduler.schedule(this, id, target, tag)
        }
        refreshUi()
    }

    private fun triggerImmediateTone() {
        val now = System.currentTimeMillis()
        val intent = Intent(this, AlarmPlaybackService::class.java).apply {
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, "manual_test_$now")
            putExtra(AlarmScheduler.EXTRA_SCHEDULED_AT_MS, now)
            putExtra(AlarmScheduler.EXTRA_SCENARIO_TAG, "manual_test")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        refreshUi()
    }

    private fun openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:$packageName")
            }
            runCatching { startActivity(intent) }
        }
    }

    private fun openBatterySettings() {
        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        runCatching { startActivity(intent) }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQ_POST_NOTIF)
            }
        }
    }

    private fun launchCreateDocument(mimeType: String, filename: String, requestCode: Int) {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = mimeType
            putExtra(Intent.EXTRA_TITLE, filename)
        }
        startActivityForResult(intent, requestCode)
    }

    private fun shareCsvText() {
        val csv = SpikeLogger.exportCsv(this)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Alarm Spike Log (${BuildConfig.ALARM_VARIANT})")
            putExtra(Intent.EXTRA_TEXT, csv)
        }
        startActivity(Intent.createChooser(intent, "Bagikan Log CSV"))
    }

    @Deprecated("Spike minimal menggunakan Activity standar")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        val content = when (requestCode) {
            REQ_EXPORT_CSV -> SpikeLogger.exportCsv(this)
            REQ_EXPORT_JSON -> SpikeLogger.exportJson(this)
            else -> return
        }
        runCatching {
            contentResolver.openOutputStream(uri)?.use { out ->
                out.write(content.toByteArray(Charsets.UTF_8))
            }
        }
        refreshUi()
    }

    private fun refreshUi() {
        val notifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        val pendingCount = SpikeLogger.getPendingAlarms(this).size
        statusView.text = buildString {
            appendLine("Varian: ${BuildConfig.ALARM_VARIANT}")
            appendLine("Perangkat: ${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE} / API ${Build.VERSION.SDK_INT})")
            appendLine("Izin Exact Alarm: ${SpikeLogger.queryExactAlarmPermissionState(this@MainActivity)}")
            appendLine("Izin Notifikasi: ${if (notifGranted) "GRANTED" else "DENIED"}")
            appendLine("Abaikan Optimasi Baterai: ${SpikeLogger.queryBatteryOptimizationIgnored(this@MainActivity)}")
            appendLine("Standby Bucket: ${SpikeLogger.queryStandbyBucket(this@MainActivity)}")
            appendLine("Alarm tertunda: $pendingCount")
        }

        val entries = SpikeLogger.readAllJsonLines(this).takeLast(25).reversed()
        logView.text = buildString {
            appendLine("--- Log Terbaru (${entries.size} baris terakhir) ---")
            entries.forEach { o ->
                appendLine(
                    "[${o.optString("stage")}] id=${o.optString("alarmId")} " +
                        "delta=${o.optLong("deltaMs")}ms tag=${o.optString("scenarioTag")} " +
                        "${o.optString("detail")}"
                )
            }
        }
    }
}
