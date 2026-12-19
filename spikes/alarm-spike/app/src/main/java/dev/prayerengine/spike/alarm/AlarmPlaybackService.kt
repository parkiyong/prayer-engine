package dev.prayerengine.spike.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder

/**
 * Layanan latar depan (foregroundServiceType="mediaPlayback") HANYA untuk pemutaran audio saat pemicu alarm.
 * Bukan layanan persisten; otomatis berhenti segera setelah nada selesai atau gagal.
 */
class AlarmPlaybackService : Service() {

    companion object {
        const val CHANNEL_ID = "alarm_spike_playback"
        private const val NOTIFICATION_ID = 4101

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                    val ch = NotificationChannel(
                        CHANNEL_ID,
                        "Alarm Spike Playback",
                        NotificationManager.IMPORTANCE_HIGH,
                    )
                    nm.createNotificationChannel(ch)
                }
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val alarmId = intent?.getStringExtra(AlarmScheduler.EXTRA_ALARM_ID) ?: "manual"
        val scheduledAtMs = intent?.getLongExtra(AlarmScheduler.EXTRA_SCHEDULED_AT_MS, System.currentTimeMillis())
            ?: System.currentTimeMillis()
        val scenarioTag = intent?.getStringExtra(AlarmScheduler.EXTRA_SCENARIO_TAG) ?: "manual"

        ensureChannel(this)
        val notification = buildNotification(alarmId, scenarioTag)

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK,
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (t: Throwable) {
            SpikeLogger.record(
                context = this,
                alarmId = alarmId,
                scheduledAtEpochMs = scheduledAtMs,
                stage = AlarmStage.AUDIO_FAILED,
                scenarioTag = scenarioTag,
                detail = "startForeground gagal: ${t.javaClass.simpleName}: ${t.message}",
            )
            stopSelf(startId)
            return START_NOT_STICKY
        }

        Thread {
            SyntheticTonePlayer.playTestChime(
                context = applicationContext,
                onStarted = {
                    SpikeLogger.record(
                        context = applicationContext,
                        alarmId = alarmId,
                        scheduledAtEpochMs = scheduledAtMs,
                        stage = AlarmStage.AUDIO_STARTED,
                        scenarioTag = scenarioTag,
                        detail = "AudioTrack.play() dimulai (nada sintetis)",
                    )
                },
                onFinished = {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf(startId)
                },
                onFailed = { err ->
                    SpikeLogger.record(
                        context = applicationContext,
                        alarmId = alarmId,
                        scheduledAtEpochMs = scheduledAtMs,
                        stage = AlarmStage.AUDIO_FAILED,
                        scenarioTag = scenarioTag,
                        detail = "AudioTrack gagal: ${err.javaClass.simpleName}: ${err.message}",
                    )
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf(startId)
                },
            )
        }.start()

        return START_NOT_STICKY
    }

    private fun buildNotification(alarmId: String, scenarioTag: String): Notification {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder
            .setContentTitle("Alarm Spike (${BuildConfig.ALARM_VARIANT})")
            .setContentText("Memutar nada uji — id=$alarmId [$scenarioTag]")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setOngoing(true)
            .build()
    }
}
