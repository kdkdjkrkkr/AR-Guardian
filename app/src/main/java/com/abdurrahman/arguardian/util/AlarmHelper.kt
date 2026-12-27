package com.abdurrahman.arguardian.util

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.abdurrahman.arguardian.R
import com.abdurrahman.arguardian.data.AlarmEntity
import com.abdurrahman.arguardian.data.GuardianDatabase
import java.util.Calendar

object AlarmHelper {
    const val CHANNEL_ID = "ar_guardian_alarms"

    fun ensureChannel(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel(CHANNEL_ID, "AR Guardian Alarms", NotificationManager.IMPORTANCE_HIGH).apply { enableVibration(true) })
    }

    fun scheduleAlarm(context: Context, alarm: AlarmEntity) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("alarm_id", alarm.id); putExtra("label", alarm.label); putExtra("skip_friday", alarm.skipFriday)
        }
        val pi = PendingIntent.getBroadcast(context, alarm.id.toInt(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        if (!alarm.enabled) { am.cancel(pi); return }
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, alarm.hour); set(Calendar.MINUTE, alarm.minute); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
            if (alarm.skipFriday && get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY) add(Calendar.DAY_OF_YEAR, 1)
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
            else am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
        } catch (_: SecurityException) { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi) }
    }

    fun cancelAlarm(context: Context, alarmId: Long) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(context, alarmId.toInt(), Intent(context, AlarmReceiver::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        am.cancel(pi)
    }

    fun rescheduleAll(context: Context) { GuardianDatabase(context).getAlarms().forEach { scheduleAlarm(context, it) } }
}

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        AlarmHelper.ensureChannel(context)
        val id = intent.getLongExtra("alarm_id", 1L)
        val label = intent.getStringExtra("label") ?: "AR Guardian Reminder"
        val skipFriday = intent.getBooleanExtra("skip_friday", false)
        val isFriday = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
        if (!(skipFriday && isFriday)) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            nm.notify(id.toInt(), NotificationCompat.Builder(context, AlarmHelper.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_placeholder)
                .setContentTitle("AR Guardian").setContentText(label)
                .setPriority(NotificationCompat.PRIORITY_HIGH).setAutoCancel(true).setSound(sound).build())
        }
        GuardianDatabase(context).getAlarms().find { it.id == id }?.let { AlarmHelper.scheduleAlarm(context, it) }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) AlarmHelper.rescheduleAll(context)
    }
}
