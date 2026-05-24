package com.example.receiver

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.DailyPlanSlot
import java.util.Calendar

object WaterAlarmScheduler {

    fun scheduleAlarmsForSlots(context: Context, slots: List<DailyPlanSlot>) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        // First cancel any existing alarms (or we cancel by individual codes derived from times)
        slots.forEach { slot ->
            cancelAlarmForSlot(context, slot)
        }

        val currentTime = System.currentTimeMillis()

        // Only schedule for future PENDING slots
        slots.filter { it.status == "PENDING" }.forEach { slot ->
            val triggerTime = getTriggerTimeForSlot(slot.time)
            if (triggerTime > currentTime) {
                val intent = Intent(context, WaterAlarmReceiver::class.java).apply {
                    putExtra("volume", slot.recommendedVolume)
                    putExtra("time_str", slot.time)
                }

                val requestCode = slot.time.hashCode()
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    requestCode,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                try {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                } catch (e: SecurityException) {
                    // Fallback in case exact alarm scheduling fails due to Android 12+ strict rules
                    alarmManager.set(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                }
            }
        }
    }

    fun cancelAlarmForSlot(context: Context, slot: DailyPlanSlot) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, WaterAlarmReceiver::class.java)
        val requestCode = slot.time.hashCode()
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    private fun getTriggerTimeForSlot(timeStr: String): Long {
        val parts = timeStr.split(":")
        if (parts.size != 2) return 0L
        val hours = parts[0].toIntOrNull() ?: 0
        val minutes = parts[1].toIntOrNull() ?: 0

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hours)
            set(Calendar.MINUTE, minutes)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }
}
