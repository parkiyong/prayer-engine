package dev.prayerengine.spike.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Penerima event siklus hidup untuk rekonsiliasi alarm:
 * BOOT_COMPLETED, TIME_SET, TIMEZONE_CHANGED, MY_PACKAGE_REPLACED,
 * dan ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED.
 *
 * Sengaja TIDAK memulai ForegroundService dari BOOT_COMPLETED
 * (mematuhi pembatasan FGS dari BOOT_COMPLETED pada Android 15+).
 */
class ReconcileReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val reason = intent.action ?: "unknown_action"
        AlarmScheduler.reconcilePendingAlarms(context, reason)
    }
}
