package dev.prayerengine.spike.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

/**
 * Penjadwal alarm untuk 4 varian eksperimen Spike A:
 * - V1_USE_EXACT_ALARM: setExactAndAllowWhileIdle dengan izin USE_EXACT_ALARM
 * - V2_SCHEDULE_EXACT_ALARM: setExactAndAllowWhileIdle setelah cek canScheduleExactAlarms()
 * - V3_SET_ALARM_CLOCK: AlarmManager.setAlarmClock
 * - V4_INEXACT: setAndAllowWhileIdle (garis dasar non-exact)
 */
object AlarmScheduler {
    const val EXTRA_ALARM_ID = "extra_alarm_id"
    const val EXTRA_SCHEDULED_AT_MS = "extra_scheduled_at_ms"
    const val EXTRA_SCENARIO_TAG = "extra_scenario_tag"
    private const val MISSED_GRACE_MS = 60_000L

    fun schedule(
        context: Context,
        alarmId: String,
        triggerAtEpochMs: Long,
        scenarioTag: String,
    ): Boolean {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildAlarmPendingIntent(context, alarmId, triggerAtEpochMs, scenarioTag)

        return try {
            when (BuildConfig.ALARM_VARIANT) {
                "V1_USE_EXACT_ALARM" -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                        SpikeLogger.record(
                            context = context,
                            alarmId = alarmId,
                            scheduledAtEpochMs = triggerAtEpochMs,
                            stage = AlarmStage.PERMISSION_BLOCKED,
                            scenarioTag = scenarioTag,
                            detail = "V1: canScheduleExactAlarms() == false",
                        )
                        return false
                    }
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtEpochMs, pendingIntent)
                }

                "V2_SCHEDULE_EXACT_ALARM" -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                        SpikeLogger.record(
                            context = context,
                            alarmId = alarmId,
                            scheduledAtEpochMs = triggerAtEpochMs,
                            stage = AlarmStage.PERMISSION_BLOCKED,
                            scenarioTag = scenarioTag,
                            detail = "V2: SCHEDULE_EXACT_ALARM belum diberikan atau dicabut",
                        )
                        return false
                    }
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtEpochMs, pendingIntent)
                }

                "V3_SET_ALARM_CLOCK" -> {
                    val showIntent = PendingIntent.getActivity(
                        context,
                        alarmId.hashCode(),
                        Intent(context, MainActivity::class.java),
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                    )
                    val info = AlarmManager.AlarmClockInfo(triggerAtEpochMs, showIntent)
                    alarmManager.setAlarmClock(info, pendingIntent)
                }

                else -> {
                    // V4_INEXACT: garis dasar
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtEpochMs, pendingIntent)
                }
            }

            SpikeLogger.savePendingAlarm(context, alarmId, triggerAtEpochMs, scenarioTag)
            SpikeLogger.record(
                context = context,
                alarmId = alarmId,
                scheduledAtEpochMs = triggerAtEpochMs,
                stage = AlarmStage.SCHEDULED,
                scenarioTag = scenarioTag,
                detail = "Terdaftar lewat ${BuildConfig.ALARM_VARIANT}",
            )
            true
        } catch (se: SecurityException) {
            SpikeLogger.record(
                context = context,
                alarmId = alarmId,
                scheduledAtEpochMs = triggerAtEpochMs,
                stage = AlarmStage.PERMISSION_BLOCKED,
                scenarioTag = scenarioTag,
                detail = "SecurityException: ${se.message}",
            )
            false
        }
    }

    /**
     * Rekonsiliasi alarm tertunda (saat boot, time/timezone change, atau aplikasi dibuka kembali).
     * Alarm yang sudah lewat > 60 detik tanpa pemicu dicatat jujur sebagai UNKNOWN_AFTER_OS_RESTRICTION.
     */
    fun reconcilePendingAlarms(context: Context, reason: String) {
        val now = System.currentTimeMillis()
        val pending = SpikeLogger.getPendingAlarms(context)
        for ((alarmId, scheduledAtMs, scenarioTag) in pending) {
            if (scheduledAtMs + MISSED_GRACE_MS < now) {
                SpikeLogger.removePendingAlarm(context, alarmId)
                SpikeLogger.record(
                    context = context,
                    alarmId = alarmId,
                    scheduledAtEpochMs = scheduledAtMs,
                    stage = AlarmStage.UNKNOWN_AFTER_OS_RESTRICTION,
                    scenarioTag = scenarioTag,
                    detail = "Tidak ada bukti pemicu saat rekonsiliasi ($reason); mungkin dibatalkan OS/force-stop",
                )
            } else if (scheduledAtMs > now) {
                schedule(context, alarmId, scheduledAtMs, "$scenarioTag|reconciled:$reason")
            }
        }
    }

    private fun buildAlarmPendingIntent(
        context: Context,
        alarmId: String,
        triggerAtEpochMs: Long,
        scenarioTag: String,
    ): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "dev.prayerengine.spike.alarm.ACTION_TRIGGER"
            putExtra(EXTRA_ALARM_ID, alarmId)
            putExtra(EXTRA_SCHEDULED_AT_MS, triggerAtEpochMs)
            putExtra(EXTRA_SCENARIO_TAG, scenarioTag)
        }
        return PendingIntent.getBroadcast(
            context,
            alarmId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
