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
import android.os.Handler
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.abdurrahman.arguardian.MainActivity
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
    private val handler = Handler(Looper.getMainLooper())
    private var fadeRunnable: Runnable? = null

    fun stop() {
        fadeRunnable?.let { handler.removeCallbacks(it) }
        fadeRunnable = null
        try {
            player?.stop()
            player?.release()
        } catch (_: Exception) {
        } finally {
            player = null
        }
    }

    private fun startFadeIn(mp: MediaPlayer) {
        var step = 0
        val steps = 8
        mp.setVolume(0.2f, 0.2f)
        val r = object : Runnable {
            override fun run() {
                step++
                val v = (0.2f + 0.8f * step / steps).coerceIn(0.2f, 1f)
                try { mp.setVolume(v, v) } catch (_: Exception) { return }
                if (step < steps) handler.postDelayed(this, 500L)
            }
        }
        fadeRunnable = r
        handler.postDelayed(r, 500L)
    }

    private fun buildAlarmAudioAttributes(bypassDnd: Boolean): AudioAttributes {
        val usage = if (bypassDnd) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_NOTIFICATION
        return AudioAttributes.Builder()
            .setUsage(usage)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
    }

    fun playCustomAdhan(
        context: Context,
        bypassDnd: Boolean = true,
        fadeIn: Boolean = false,
        onDone: (() -> Unit)? = null
    ): Boolean {
        val f = File(context.filesDir, "adhan.mp3")
        if (!f.exists() || f.length() < 1000L) return false
        return try {
            stop()
            val mp = MediaPlayer().apply {
                setAudioAttributes(buildAlarmAudioAttributes(bypassDnd))
                setDataSource(f.absolutePath)
                setOnCompletionListener {
                    stop()
                    onDone?.invoke()
                }
                prepare()
                if (fadeIn) startFadeIn(this)
                start()
            }
            player = mp
            true
        } catch (_: Exception) {
            stop()
            false
        }
    }

    fun playRawVoice(
        context: Context,
        resId: Int,
        bypassDnd: Boolean = true,
        fadeIn: Boolean = false,
        onDone: (() -> Unit)? = null
    ) {
        try {
            stop()
            val afd = context.resources.openRawResourceFd(resId) ?: return
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(if (bypassDnd) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_NOTIFICATION)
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
                if (fadeIn) startFadeIn(this)
                start()
            }
            player = mp
        } catch (_: Exception) {
            stop()
        }
    }
}

object AlarmHelper {
    const val CHANNEL_ID = "sakinah_alarms_v60"
    const val ACTION_STOP = "com.abdurrahman.arguardian.STOP_ALARM"
    private const val FOLLOWUP_BASE_REQ = 9400
    private const val PREADHAN_BASE_REQ = 9500
    private const val SNOOZE_REQ = 9600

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
            "SAKINAH Adhan & Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            enableVibration(true)
            setBypassDnd(true)
            setSound(null, null)
        }
        nm.createNotificationChannel(ch)
    }

    private fun setExactClock(context: Context, am: AlarmManager, triggerMillis: Long, pi: PendingIntent) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
                return
            }
            val showIntent = PendingIntent.getActivity(
                context,
                8801,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            am.setAlarmClock(AlarmManager.AlarmClockInfo(triggerMillis, showIntent), pi)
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
        setExactClock(context, am, cal.timeInMillis, pi)
    }

    fun scheduleFajrSnooze(context: Context, minutes: Int) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("alarm_id", SNOOZE_REQ.toLong())
            putExtra("title", "ফজরের স্নুজ রিমাইন্ডার")
            putExtra("label", "আলহামদুলিল্লাহ, এবার উঠে অজু করে ফজরের নামাজ আদায় করুন।")
            putExtra("kind", "PRAYER")
            putExtra("prayer_key", "Fajr")
        }
        val pi = PendingIntent.getBroadcast(
            context, SNOOZE_REQ, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        setExactClock(context, am, System.currentTimeMillis() + minutes * 60_000L, pi)
    }

    /**
     * Bengali voice follow-up starting 2 min after Adhan ends, repeating every 3 min up to 15 min total.
     * Never called for Maghrib (Maghrib = Adhan ONLY).
     */
    fun schedulePostAdhanFollowUp(context: Context, prayerKey: String, prayerTitle: String) {
        if (prayerKey == "Maghrib") return
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val base = System.currentTimeMillis()
        val offsetsMin = listOf(2L, 5L, 8L, 11L, 14L)
        offsetsMin.forEachIndexed { idx, min ->
            val reqCode = FOLLOWUP_BASE_REQ + idx
            val intent = Intent(context, AlarmReceiver::class.java).apply {
                putExtra("alarm_id", reqCode.toLong())
                putExtra("title", "$prayerTitle • রিমাইন্ডার")
                putExtra("label", "অজু করে নামাজ আদায় করুন। (বন্ধ করলে এই ফলো-আপ থেমে যাবে)")
                putExtra("kind", "FOLLOWUP")
                putExtra("prayer_key", prayerKey)
            }
            val pi = PendingIntent.getBroadcast(
                context, reqCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            setExactClock(context, am, base + min * 60_000L, pi)
        }
    }

    fun cancelAllFollowUps(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        for (idx in 0 until 5) {
            val pi = PendingIntent.getBroadcast(
                context, FOLLOWUP_BASE_REQ + idx,
                Intent(context, AlarmReceiver::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            am.cancel(pi)
        }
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
        prayerKey: String = "",
        onlyFriday: Boolean = false
    ) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("alarm_id", reqCode.toLong())
            putExtra("title", title)
            putExtra("label", body)
            putExtra("kind", kind)
            putExtra("prayer_key", prayerKey)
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
        setExactClock(context, am, cal.timeInMillis, pi)
    }

    fun scheduleAllAuto(context: Context, settings: GuardianSettings) {
        val today = LocalDate.now()
        val sch = PrayerMath.calculate(today, settings.latitude, settings.longitude, settings.calcMethod, settings.hanafiAsr)
        val prayers = listOf(
            listOf(9101, settings.autoFajr, sch.fajr, "Fajr", "ফজরের নামাজ", "ফজরের ওয়াক্ত হয়েছে। অজু করে নামাজের জন্য প্রস্তুত হোন।"),
            listOf(9102, settings.autoDhuhr, sch.dhuhr, "Dhuhr", "যোহরের নামাজ", "যোহরের ওয়াক্ত হয়েছে। অনুগ্রহ করে নামাজ আদায় করুন।"),
            listOf(9103, settings.autoAsr, sch.asr, "Asr", "আসরের নামাজ", "আসরের ওয়াক্ত হয়েছে। সময় থাকতে নামাজ আদায় করুন।"),
            listOf(9104, settings.autoMaghrib, sch.maghrib, "Maghrib", "মাগরিবের নামাজ", "মাগরিবের ওয়াক্ত হয়েছে। অনুগ্রহ করে নামাজ আদায় করুন।"),
            listOf(9105, settings.autoIsha, sch.isha, "Isha", "ইশার নামাজ", "ইশার ওয়াক্ত হয়েছে। নামাজ ও বিতর আদায় করুন।")
        )
        prayers.forEachIndexed { idx, row ->
            val code = row[0] as Int
            val enabled = row[1] as Boolean
            val t = row[2] as java.time.LocalTime
            val pKey = row[3] as String
            val title = row[4] as String
            val body = row[5] as String
            scheduleAutoItem(context, code, enabled, t.hour, t.minute, title, body, "PRAYER", prayerKey = pKey)

            // Optional Pre-Adhan alert (5 / 10 min before)
            val preMin = settings.preAdhanMinutes
            val preTime = t.minusMinutes(preMin.toLong())
            scheduleAutoItem(
                context, PREADHAN_BASE_REQ + idx,
                enabled && preMin > 0,
                preTime.hour, preTime.minute,
                "$title • প্রস্তুতি",
                "আর $preMin মিনিট পর $title-এর আজান হবে।",
                "PREADHAN", prayerKey = pKey
            )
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
        AlarmHelper.cancelAllFollowUps(context)
        val id = intent.getIntExtra("notif_id", -1)
        if (id > 0) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.cancel(id)
        }
    }
}

class SnoozeAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        AlarmAudioPlayer.stop()
        AlarmHelper.cancelAllFollowUps(context)
        val id = intent.getIntExtra("notif_id", -1)
        val mins = intent.getIntExtra("minutes", 5)
        if (id > 0) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.cancel(id)
        }
        AlarmHelper.scheduleFajrSnooze(context, mins)
    }
}

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        AlarmHelper.ensureChannel(context)
        val id = intent.getLongExtra("alarm_id", 1L)
        val title = intent.getStringExtra("title") ?: "SAKINAH"
        val label = intent.getStringExtra("label") ?: "নামাজ ও জিকিরের সময় হয়েছে"
        val kind = intent.getStringExtra("kind") ?: "CUSTOM"
        val prayerKey = intent.getStringExtra("prayer_key") ?: ""
        val skipFriday = intent.getBooleanExtra("skip_friday", false)
        val onlyFriday = intent.getBooleanExtra("only_friday", false)
        val isFriday = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY

        val settings = try {
            runBlocking { GuardianPreferences(context).settingsFlow.first() }
        } catch (_: Exception) { GuardianSettings() }

        val isMuted = System.currentTimeMillis() < settings.muteUntilMillis
        val shouldFire = !isMuted && !(skipFriday && isFriday) && (!onlyFriday || isFriday)

        if (shouldFire) {
            val stopIntent = Intent(context, StopAlarmReceiver::class.java).apply {
                putExtra("notif_id", id.toInt())
            }
            val stopPi = PendingIntent.getBroadcast(
                context, id.toInt() + 50000, stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val builder = NotificationCompat.Builder(context, AlarmHelper.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_placeholder)
                .setContentTitle(title)
                .setContentText(label)
                .setStyle(NotificationCompat.BigTextStyle().bigText(label))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setAutoCancel(true)
                .addAction(android.R.drawable.ic_media_pause, "বন্ধ / নামাজ শুরু", stopPi)

            if (kind == "PRAYER" && prayerKey == "Fajr") {
                val sn5 = PendingIntent.getBroadcast(
                    context, 77005,
                    Intent(context, SnoozeAlarmReceiver::class.java).putExtra("notif_id", id.toInt()).putExtra("minutes", 5),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val sn10 = PendingIntent.getBroadcast(
                    context, 77010,
                    Intent(context, SnoozeAlarmReceiver::class.java).putExtra("notif_id", id.toInt()).putExtra("minutes", 10),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder.addAction(android.R.drawable.ic_popup_reminder, "স্নুজ ৫মি", sn5)
                builder.addAction(android.R.drawable.ic_popup_reminder, "১০মি", sn10)
            }

            nm.notify(id.toInt(), builder.build())

            val bypassDnd = settings.bypassDnd
            val fadeIn = settings.fajrFadeIn && prayerKey == "Fajr"
            val bundledAdhanRes = if (prayerKey == "Fajr") R.raw.adhan_fajr else R.raw.adhan_regular

            val afterAdhan: (() -> Unit)? = if (
                kind == "PRAYER" && settings.postAdhanFollowUp && prayerKey != "Maghrib"
            ) {
                {
                    if (!settings.autoSilentAfterSalah) {
                        AlarmHelper.schedulePostAdhanFollowUp(context, prayerKey, title)
                    }
                }
            } else null

            when (kind) {
                "PREADHAN" -> { /* Silent/light notification only */ }
                "PRAYER" -> when (settings.reminderMode) {
                    "ADHAN_MP3" -> {
                        if (AlarmHelper.hasCustomAdhan(context)) {
                            if (!AlarmAudioPlayer.playCustomAdhan(context, bypassDnd, fadeIn, afterAdhan)) {
                                AlarmAudioPlayer.playRawVoice(context, bundledAdhanRes, bypassDnd, fadeIn, afterAdhan)
                            }
                        } else {
                            AlarmAudioPlayer.playRawVoice(context, bundledAdhanRes, bypassDnd, fadeIn, afterAdhan)
                        }
                    }
                    "VOICE_BN" -> AlarmAudioPlayer.playRawVoice(context, R.raw.voice_namaz, bypassDnd, fadeIn, afterAdhan)
                    "BOTH" -> AlarmAudioPlayer.playRawVoice(context, bundledAdhanRes, bypassDnd, fadeIn, afterAdhan)
                    else -> {
                        try {
                            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                            RingtoneManager.getRingtone(context, uri)?.play()
                        } catch (_: Exception) {}
                        afterAdhan?.invoke()
                    }
                }
                "FOLLOWUP" -> AlarmAudioPlayer.playRawVoice(context, R.raw.voice_namaz, bypassDnd)
                "TASBIH" -> AlarmAudioPlayer.playRawVoice(context, R.raw.voice_tasbih, bypassDnd)
                "DUA" -> AlarmAudioPlayer.playRawVoice(context, R.raw.voice_dua, bypassDnd)
                else -> AlarmAudioPlayer.playRawVoice(context, R.raw.voice_namaz, bypassDnd)
            }
        }

        if (kind == "FOLLOWUP" || kind == "PREADHAN") return
        if (kind == "CUSTOM") {
            GuardianDatabase(context).getAlarms().find { it.id == id }?.let { AlarmHelper.scheduleAlarm(context, it) }
        } else {
            try {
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
