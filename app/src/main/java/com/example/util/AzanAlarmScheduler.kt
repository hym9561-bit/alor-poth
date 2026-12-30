package com.example.util

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.model.PrayerSchedule
import java.util.Calendar

object AzanAlarmScheduler {
    const val CHANNEL_ID = "alorpoth_azan_channel"
    private const val EXTRA_PRAYER_NAME = "prayer_name"
    private const val EXTRA_PRAYER_TIME = "prayer_time"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "আজানের সময় নোটিফিকেশন",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "পাঁচ ওয়াক্ত নামাজের সময়ের রিমাইন্ডার"
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun scheduleAll(context: Context, schedule: PrayerSchedule) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val prayers = listOf(
            "ফজর" to schedule.fajr,
            "যোহর" to schedule.dhuhr,
            "আসর" to schedule.asr,
            "মাগরিব" to schedule.maghrib,
            "এশা" to schedule.isha
        )
        prayers.forEachIndexed { idx, (name, hhmm) ->
            val parts = hhmm.split(":")
            val hour = parts.getOrNull(0)?.toIntOrNull() ?: return@forEachIndexed
            val min = parts.getOrNull(1)?.toIntOrNull() ?: return@forEachIndexed
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, min)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            val intent = Intent(context, AzanAlarmReceiver::class.java).apply {
                putExtra(EXTRA_PRAYER_NAME, name)
                putExtra(EXTRA_PRAYER_TIME, hhmm)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                1000 + idx,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            try {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
            } catch (_: SecurityException) {
                // Gracefully ignored if exact alarm restricted
            }
        }
    }

    fun cancelAll(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        for (idx in 0 until 5) {
            val intent = Intent(context, AzanAlarmReceiver::class.java)
            val pi = PendingIntent.getBroadcast(
                context,
                1000 + idx,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pi)
        }
    }

    fun showImmediateTestNotification(context: Context, prayerName: String, prayerTime: String) {
        ensureChannel(context)
        val openIntent = Intent(context, MainActivity::class.java)
        val pi = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("আজানের সময় • $prayerName")
            .setContentText("এখন $prayerName নামাজের সময় ($prayerTime)। আল্লাহু আকবার।")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        try {
            manager.notify(prayerName.hashCode(), notification)
        } catch (_: SecurityException) {
            // Permission not granted
        }
    }
}

class AzanAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra("prayer_name") ?: "নামাজ"
        val prayerTime = intent.getStringExtra("prayer_time") ?: ""
        AzanAlarmScheduler.showImmediateTestNotification(context, prayerName, prayerTime)
    }
}
