package com.abdurrahman.arguardian.util

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.abdurrahman.arguardian.R
import com.abdurrahman.arguardian.data.AlarmEntity
import com.abdurrahman.arguardian.data.GuardianDatabase
import com.abdurrahman.arguardian.data.GuardianPreferences
import com.abdurrahman.arguardian.data.GuardianSettings
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.io.File
import java.time.LocalDate
import java.util.Calendar

object AlarmAudioPlayer {
    private var player: MediaPlayer? = null

    fun stop() {
        try {
            player?.stop()
            player?.release()
        } catch (_: Exception) {
        } finally {
            player = null
        }
    }

    fun playCustomAdhan(context: Context): Boolean {
        val f = File(context.filesDir, "adhan.mp3")
        if (!f.exists() || f.length() < 1000L) return false
        return try {
            stop()
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(f.absolutePath)
                setOnCompletionListener { stop() }
                prepare()
                start()
            }
            player = mp
            true
        } catch (_: Exception) {
            false
        }
    }

    fun playRawVoice(context: Context, resId: Int, onDone: (() -> Unit)? = null) {
        try {
            stop()
            val afd = context.resources.openRawResourceFd(resId) ?: return
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setOnCompletionListener {
                    stop()
                    onDone?.invoke()
                }
                prepare()
                start()
            }
            player = mp
        } catch (_: Exception) {
            stop()
        }
    }
}

object AlarmHelper {
    const val CHANNEL_ID = "ar_guardian_alarms_v2"
    const val ACTION_STOP = "com.abdurrahman.arguardian.STOP_ALARM"

    fun adhanFile(context: Context): File = File(context.filesDir, "adhan.mp3")
    fun hasCustomAdhan(context: Context): Boolean {
        val f = adhanFile(context)
        return f.exists() && f.length() > 1000L
    }

    fun copyAdhanMp3(context: Context, uri: Uri): Boolean {
        return try {
            val out = adhanFile(context)
            context.contentResolver.openInputStream(uri)?.use { input ->
                out.outputStream().use { output -> input.copyTo(output) }
            } ?: return false
            out.length() > 1000L
        } catch (_: Exception) {
            false
        }
    }

    fun ensureChannel(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val ch = NotificationChannel(
            CHANNEL_ID,
            "AR Guardian Adhan & Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            enableVibration(true)
            setSound(null, null) // Audio is handled directly by AlarmAudioPlayer for Stop control
        }
        nm.createNotificationChannel(ch)
    }

    private fun setExact(am: AlarmManager, triggerMillis: Long, pi: PendingIntent) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
            }
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
        }
    }

    fun scheduleAlarm(context: Context, alarm: AlarmEntity) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("alarm_id", alarm.id)
            putExtra("label", alarm.label)
            putExtra("skip_friday", alarm.skipFriday)
            putExtra("kind", "CUSTOM")
        }
        val pi = PendingIntent.getBroadcast(
            context, alarm.id.toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (!alarm.enabled) { am.cancel(pi); return }
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, alarm.hour)
            set(Calendar.MINUTE, alarm.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
            if (alarm.skipFriday && get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY) add(Calendar.DAY_OF_YEAR, 1)
        }
        setExact(am, cal.timeInMillis, pi)
    }

    private fun scheduleAutoItem(
        context: Context,
        reqCode: Int,
        enabled: Boolean,
        hour: Int,
        minute: Int,
        title: String,
        body: String,
        kind: String,
        onlyFriday: Boolean = false
    ) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("alarm_id", reqCode.toLong())
            putExtra("title", title)
            putExtra("label", body)
            putExtra("kind", kind)
            putExtra("only_friday", onlyFriday)
        }
        val pi = PendingIntent.getBroadcast(
            context, reqCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (!enabled) { am.cancel(pi); return }
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
            if (onlyFriday) {
                while (get(Calendar.DAY_OF_WEEK) != Calendar.FRIDAY) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }
        }
        setExact(am, cal.timeInMillis, pi)
    }

    fun scheduleAllAuto(context: Context, settings: GuardianSettings) {
        val today = LocalDate.now()
        val sch = PrayerMath.calculate(today, settings.latitude, settings.longitude, settings.calcMethod, settings.hanafiAsr)
        val prayers = listOf(
            Triple(9101, settings.autoFajr, Pair(sch.fajr, "ফজরের নামাজ" to "ফজরের ওয়াক্ত হয়েছে। অজু করে নামাজের জন্য প্রস্তুত হোন।")),
            Triple(9102, settings.autoDhuhr, Pair(sch.dhuhr, "যোহরের নামাজ" to "যোহরের ওয়াক্ত হয়েছে। অনুগ্রহ করে নামাজ আদায় করুন।")),
            Triple(9103, settings.autoAsr, Pair(sch.asr, "আসরের নামাজ" to "আসরের ওয়াক্ত হয়েছে। সময় থাকতে নামাজ আদায় করুন।")),
            Triple(9104, settings.autoMaghrib, Pair(sch.maghrib, "মাগরিবের নামাজ" to "মাগরিবের ওয়াক্ত হয়েছে। অনুগ্রহ করে নামাজ আদায় করুন।")),
            Triple(9105, settings.autoIsha, Pair(sch.isha, "ইশার নামাজ" to "ইশার ওয়াক্ত হয়েছে। নামাজ ও বিতর আদায় করুন।"))
        )
        prayers.forEach { (code, enabled, data) ->
            val (t, textPair) = data
            scheduleAutoItem(context, code, enabled, t.hour, t.minute, textPair.first, textPair.second, "PRAYER")
        }
        // Daily family Dua & Tasbih reminders
        scheduleAutoItem(context, 9201, settings.morningDuaEnabled, 6, 30, "সকালের আজকার ও দোয়া", "সকালের মাসনুন দোয়া ও জিকিরগুলো পাঠ করুন।", "DUA")
        scheduleAutoItem(context, 9202, settings.tasbihReminderEnabled, 15, 30, "তাসবিহ ও জিকির", "কিছুক্ষণ সময় নিয়ে সুবহানাল্লাহ, আলহামদুলিল্লাহ, আল্লাহু আকবার পড়ুন।", "TASBIH")
        scheduleAutoItem(context, 9203, settings.eveningDuaEnabled, 17, 30, "সন্ধ্যার আজকার ও দোয়া", "সন্ধ্যার মাসনুন দোয়াগুলো পড়ে নিজেকে ও পরিবারকে নিরাপদ রাখুন।", "DUA")
        scheduleAutoItem(context, 9204, settings.nightDuaEnabled, 21, 30, "রাতের দোয়া ও সূরা মুলক", "ঘুমানোর আগে দোয়া, আয়াতুল কুরসি ও সূরা মুলক পাঠ করুন।", "DUA")
        scheduleAutoItem(context, 9205, settings.jummahReminderEnabled, 11, 30, "জুমুআর প্রস্তুতি", "আজ পবিত্র জুমুআ! গোসল, দরূদ শরীফ ও সূরা কাহাফ পাঠ করুন।", "DUA", onlyFriday = true)
    }

    fun cancelAlarm(context: Context, alarmId: Long) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(
            context, alarmId.toInt(),
            Intent(context, AlarmReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        am.cancel(pi)
    }

    fun rescheduleAll(context: Context) {
        GuardianDatabase(context).getAlarms().forEach { scheduleAlarm(context, it) }
        try {
            val settings = runBlocking { GuardianPreferences(context).settingsFlow.first() }
            scheduleAllAuto(context, settings)
        } catch (_: Exception) { }
    }
}

class StopAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        AlarmAudioPlayer.stop()
        val id = intent.getIntExtra("notif_id", -1)
        if (id > 0) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.cancel(id)
        }
    }
}

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        AlarmHelper.ensureChannel(context)
        val id = intent.getLongExtra("alarm_id", 1L)
        val title = intent.getStringExtra("title") ?: "AR Guardian"
        val label = intent.getStringExtra("label") ?: "নামাজ ও জিকিরের সময় হয়েছে"
        val kind = intent.getStringExtra("kind") ?: "CUSTOM"
        val skipFriday = intent.getBooleanExtra("skip_friday", false)
        val onlyFriday = intent.getBooleanExtra("only_friday", false)
        val isFriday = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY

        val shouldFire = !(skipFriday && isFriday) && (!onlyFriday || isFriday)
        if (shouldFire) {
            val mode = try {
                runBlocking { GuardianPreferences(context).settingsFlow.first().reminderMode }
            } catch (_: Exception) { "VOICE_BN" }

            val stopIntent = Intent(context, StopAlarmReceiver::class.java).apply {
                putExtra("notif_id", id.toInt())
            }
            val stopPi = PendingIntent.getBroadcast(
                context, id.toInt() + 50000, stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val notif = NotificationCompat.Builder(context, AlarmHelper.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_placeholder)
                .setContentTitle(title)
                .setContentText(label)
                .setStyle(NotificationCompat.BigTextStyle().bigText(label))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .addAction(android.R.drawable.ic_media_pause, "বন্ধ করুন / Stop", stopPi)
                .build()
            nm.notify(id.toInt(), notif)

            when (kind) {
                "PRAYER" -> when (mode) {
                    "ADHAN_MP3" -> if (!AlarmAudioPlayer.playCustomAdhan(context)) AlarmAudioPlayer.playRawVoice(context, R.raw.voice_namaz)
                    "VOICE_BN" -> AlarmAudioPlayer.playRawVoice(context, R.raw.voice_namaz)
                    "BOTH" -> {
                        AlarmAudioPlayer.playRawVoice(context, R.raw.voice_namaz) {
                            AlarmAudioPlayer.playCustomAdhan(context)
                        }
                    }
                    else -> {
                        try {
                            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                            RingtoneManager.getRingtone(context, uri)?.play()
                        } catch (_: Exception) {}
                    }
                }
                "TASBIH" -> AlarmAudioPlayer.playRawVoice(context, R.raw.voice_tasbih)
                "DUA" -> AlarmAudioPlayer.playRawVoice(context, R.raw.voice_dua)
                else -> AlarmAudioPlayer.playRawVoice(context, R.raw.voice_namaz)
            }
        }

        if (kind == "CUSTOM") {
            GuardianDatabase(context).getAlarms().find { it.id == id }?.let { AlarmHelper.scheduleAlarm(context, it) }
        } else {
            try {
                val settings = runBlocking { GuardianPreferences(context).settingsFlow.first() }
                AlarmHelper.scheduleAllAuto(context, settings)
            } catch (_: Exception) {}
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            AlarmHelper.rescheduleAll(context)
        }
    }
}
