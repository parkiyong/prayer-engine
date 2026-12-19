package dev.prayerengine.spike.alarm

import android.app.Notification
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

/**
 * Penerima pemicu alarm.
 * Mencatat TRIGGER_RECEIVED lalu mencoba memulai AlarmPlaybackService.
 * Bila OS memblokir startForegroundService (mis. pembatasan latar belakang Android 14/15+),
 * mencatat AUDIO_FAILED secara eksplisit dan menampilkan notifikasi fallback.
 */
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_ID) ?: "unknown"
        val scheduledAtMs = intent.getLongExtra(AlarmScheduler.EXTRA_SCHEDULED_AT_MS, System.currentTimeMillis())
        val scenarioTag = intent.getStringExtra(AlarmScheduler.EXTRA_SCENARIO_TAG) ?: "unspecified"

        SpikeLogger.removePendingAlarm(context, alarmId)
        SpikeLogger.record(
            context = context,
            alarmId = alarmId,
            scheduledAtEpochMs = scheduledAtMs,
            stage = AlarmStage.TRIGGER_RECEIVED,
            scenarioTag = scenarioTag,
            detail = "BroadcastReceiver.onReceive terpanggil",
        )

        val serviceIntent = Intent(context, AlarmPlaybackService::class.java).apply {
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
            putExtra(AlarmScheduler.EXTRA_SCHEDULED_AT_MS, scheduledAtMs)
            putExtra(AlarmScheduler.EXTRA_SCENARIO_TAG, scenarioTag)
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
        } catch (t: Throwable) {
            SpikeLogger.record(
                context = context,
                alarmId = alarmId,
                scheduledAtEpochMs = scheduledAtMs,
                stage = AlarmStage.AUDIO_FAILED,
                scenarioTag = scenarioTag,
                detail = "startForegroundService diblokir: ${t.javaClass.simpleName}: ${t.message}",
            )
            postFallbackNotification(context, alarmId, scenarioTag, t.javaClass.simpleName)
        }
    }

    private fun postFallbackNotification(context: Context, alarmId: String, scenarioTag: String, reason: String) {
        AlarmPlaybackService.ensureChannel(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, AlarmPlaybackService.CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
        }
        val notif = builder
            .setContentTitle("Alarm Spike Fallback ($reason)")
            .setContentText("Pemicu diterima tapi layanan audio gagal: $alarmId [$scenarioTag]")
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .build()
        runCatching { nm.notify(alarmId.hashCode(), notif) }
    }
}
