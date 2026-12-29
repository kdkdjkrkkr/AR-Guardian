package com.abdurrahman.arguardian.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdurrahman.arguardian.R
import com.abdurrahman.arguardian.data.AlarmEntity
import com.abdurrahman.arguardian.data.GuardianDatabase
import com.abdurrahman.arguardian.data.GuardianPreferences
import com.abdurrahman.arguardian.data.GuardianSettings
import com.abdurrahman.arguardian.ui.filterNumInput
import com.abdurrahman.arguardian.ui.fmtNum
import com.abdurrahman.arguardian.ui.parseBnInt
import com.abdurrahman.arguardian.ui.theme.*
import com.abdurrahman.arguardian.util.AlarmAudioPlayer
import com.abdurrahman.arguardian.util.AlarmHelper
import com.abdurrahman.arguardian.util.PrayerMath
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

@Composable
fun SalahScreen(
    db: GuardianDatabase,
    settings: GuardianSettings,
    prefs: GuardianPreferences,
    isBn: Boolean
) {
    var subTab by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                if (isBn) "নামাজ" else "Times",
                if (isBn) "কিবলা" else "Qibla",
                if (isBn) "তাসবিহ" else "Tasbih",
                if (isBn) "আজান ও রিমাইন্ডার" else "Adhan & Alerts",
                if (isBn) "ক্যালেন্ডার" else "Calendar"
            ).forEachIndexed { idx, lbl ->
                FilterChip(
                    subTab == idx,
                    { subTab = idx },
                    { Text(lbl, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = OnPrimaryColor)
                )
            }
        }
        when (subTab) {
            0 -> PrayerTimesTab(db, settings, isBn)
            1 -> QiblaCompassTab(settings, isBn)
            2 -> TasbihTab(db, isBn)
            3 -> AlarmsTab(db, settings, prefs, isBn)
            4 -> CalendarScreen(settings, prefs, isBn)
        }
    }
}

@Composable
private fun PrayerTimesTab(db: GuardianDatabase, settings: GuardianSettings, isBn: Boolean) {
    val today = LocalDate.now()
    val dateKey = today.toString()
    val sch = remember(today, settings.latitude, settings.longitude, settings.calcMethod, settings.hanafiAsr) {
        PrayerMath.calculate(today, settings.latitude, settings.longitude, settings.calcMethod, settings.hanafiAsr)
    }
    var k by remember { mutableIntStateOf(0) }
    val done = remember(dateKey, k) { db.getIbadahForDate(dateKey) }
    val tf = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)
    val rows = listOf(
        Triple("Fajr", if (isBn) "ফজর" else "Fajr", sch.fajr),
        Triple("Sunrise", if (isBn) "সূর্যোদয়" else "Sunrise", sch.sunrise),
        Triple("Dhuhr", if (isBn) "যোহর" else "Dhuhr", sch.dhuhr),
        Triple("Asr", if (isBn) "আসর" else "Asr", sch.asr),
        Triple("Maghrib", if (isBn) "মাগরিব" else "Maghrib", sch.maghrib),
        Triple("Isha", if (isBn) "ইশা" else "Isha", sch.isha)
    )
    Card(colors = CardDefaults.cardColors(containerColor = CardDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f)), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("${settings.locationLabel} • ${settings.calcMethod} / ${if (settings.hanafiAsr) "Hanafi" else "Shafi'i"}", fontSize = 11.sp, color = GoldHighlight)
            rows.forEach { (key, lbl, time) ->
                val track = key != "Sunrise"; val isDone = key in done
                Surface(color = SurfaceDark, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, if (isDone) OfflineGreen.copy(alpha = 0.5f) else CardBorder), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (track) { Checkbox(isDone, { db.setIbadah(dateKey, key, it); k++ }, Modifier.size(22.dp)); Spacer(Modifier.width(8.dp)) }
                            Text(lbl, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        }
                        Text(fmtNum(time.format(tf), isBn), color = GoldHighlight, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun QiblaCompassTab(settings: GuardianSettings, isBn: Boolean) {
    val context = LocalContext.current
    val bearing = remember(settings.latitude, settings.longitude) { PrayerMath.qiblaBearing(settings.latitude, settings.longitude).toFloat() }
    val distKm = remember(settings.latitude, settings.longitude) { PrayerMath.distanceToMakkahKm(settings.latitude, settings.longitude).toInt() }
    var heading by remember { mutableFloatStateOf(0f) }
    var hasSensor by remember { mutableStateOf(true) }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rot = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        if (rot == null) { hasSensor = false; onDispose {} }
        else {
            val l = object : SensorEventListener {
                override fun onSensorChanged(e: SensorEvent) {
                    val rm = FloatArray(9); SensorManager.getRotationMatrixFromVector(rm, e.values)
                    val o = FloatArray(3); SensorManager.getOrientation(rm, o)
                    heading = (Math.toDegrees(o[0].toDouble()).toFloat() + 360f) % 360f
                }
                override fun onAccuracyChanged(s: Sensor?, a: Int) {}
            }
            sm.registerListener(l, rot, SensorManager.SENSOR_DELAY_UI)
            onDispose { sm.unregisterListener(l) }
        }
    }

    val aligned = abs(((bearing - heading + 540f) % 360f) - 180f) < 7f
    Card(colors = CardDefaults.cardColors(containerColor = CardDark), border = BorderStroke(1.dp, if (aligned) OfflineGreen else GoldPrimary.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(if (isBn) "আসল সেন্সর কিবলা কম্পাস" else "Real Sensor Qibla Compass", fontWeight = FontWeight.Bold, color = GoldHighlight)
            Box(Modifier.size(200.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val r = size.minDimension / 2f
                    drawCircle(SurfaceDark, r); drawCircle(if (aligned) OfflineGreen else GoldPrimary, r, style = Stroke(6f))
                    rotate(bearing - heading) {
                        drawLine(if (aligned) OfflineGreen else GoldHighlight, center, Offset(center.x, center.y - r + 18f), 10f)
                        drawCircle(if (aligned) OfflineGreen else GoldPrimary, 14f, Offset(center.x, center.y - r + 24f))
                    }
                    drawCircle(GoldPrimary, 10f, center)
                }
            }
            Text(if (aligned) (if (isBn) "কিবলার দিকে সঠিক অবস্থান!" else "Aligned with Qibla!") else (if (isBn) "ফোনটি সমতলে রেখে তীরটি সোজা করুন" else "Rotate until arrow points straight up"), color = if (aligned) OfflineGreen else TextPrimary, fontWeight = FontWeight.SemiBold)
            Text("${if (isBn) "কোণ" else "Bearing"}: ${fmtNum("%.1f".format(bearing), isBn)}° • ${fmtNum(distKm.toString(), isBn)} km", color = GoldHighlight, fontSize = 12.sp)
            if (!hasSensor) Text(if (isBn) "রোটেশন সেন্সর নেই।" else "No rotation sensor found.", color = WarnAmber, fontSize = 11.sp)
        }
    }
}

@Composable
private fun TasbihTab(db: GuardianDatabase, isBn: Boolean) {
    var k by remember { mutableIntStateOf(0) }
    val list = remember(k) { db.getTasbihList() }
    var idx by remember { mutableIntStateOf(0) }
    val active = list.getOrElse(idx) { return }
    val ctx = LocalContext.current

    fun vibe() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) (ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator.vibrate(VibrationEffect.createOneShot(25, VibrationEffect.DEFAULT_AMPLITUDE))
            else @Suppress("DEPRECATION") (ctx.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator).vibrate(25)
        } catch (_: Exception) {}
    }

    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        list.forEachIndexed { i, it -> FilterChip(i == idx, { idx = i }, { Text(it.title, fontSize = 10.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = OnPrimaryColor)) }
    }
    fun incTasbih() {
        vibe(); val nc = active.count + 1
        db.updateTasbih(if (nc >= active.target) active.copy(count = 0, rounds = active.rounds + 1) else active.copy(count = nc)); k++
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = CardDark),
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth().heightIn(min = 340.dp).clickable { incTasbih() }
    ) {
        Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(if (isBn) "যেকোনো জায়গায় ট্যাপ করুন" else "Tap anywhere to count", fontSize = 11.sp, color = TextSecondary)
            Text(active.arabic, fontSize = 26.sp, color = GoldHighlight)
            Surface(shape = CircleShape, color = SurfaceDark, border = BorderStroke(4.dp, GoldPrimary), modifier = Modifier.size(156.dp)) {
                Column(verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(fmtNum(active.count.toString(), isBn), fontSize = 42.sp, fontWeight = FontWeight.Bold, color = GoldHighlight)
                    Text("/ ${fmtNum(active.target.toString(), isBn)}", fontSize = 14.sp, color = TextSecondary)
                }
            }
            Text("${if (isBn) "সম্পন্ন রাউন্ড" else "Rounds"}: ${fmtNum(active.rounds.toString(), isBn)}", color = OfflineGreen)
            OutlinedButton(onClick = { db.updateTasbih(active.copy(count = 0, rounds = 0)); k++ }) { Text(if (isBn) "রিসেট" else "Reset", color = GoldHighlight) }
        }
    }
}

@Composable
private fun AlarmsTab(db: GuardianDatabase, settings: GuardianSettings, prefs: GuardianPreferences, isBn: Boolean) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var k by remember { mutableIntStateOf(0) }
    val alarms = remember(k) { db.getAlarms() }
    var showAdd by remember { mutableStateOf(false) }
    var hasAdhan by remember { mutableStateOf(AlarmHelper.hasCustomAdhan(ctx)) }

    val pickMp3 = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            if (AlarmHelper.copyAdhanMp3(ctx, uri)) {
                hasAdhan = true
                scope.launch { prefs.updateReminderMode("ADHAN_MP3") }
                Toast.makeText(ctx, if (isBn) "আজান MP3 সেভ হয়েছে!" else "Adhan MP3 saved!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(ctx, if (isBn) "ফাইলটি পড়া যায়নি" else "Could not read MP3", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // 1. Voice & Adhan Sound Mode Card
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f))) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(if (isBn) "নামাজের আজান ও বাংলা ভয়েস মোড" else "Adhan & Voice Mode", fontWeight = FontWeight.Bold, color = GoldHighlight, fontSize = 14.sp)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    "VOICE_BN" to (if (isBn) "বাংলা ভয়েস" else "BN Voice"),
                    "ADHAN_MP3" to (if (isBn) "আমার আজান MP3" else "My Adhan MP3"),
                    "BOTH" to (if (isBn) "ভয়েস + আজান" else "Voice + Adhan"),
                    "TONE" to (if (isBn) "ডিফল্ট টোন" else "Tone")
                ).forEach { (id, lbl) ->
                    FilterChip(
                        selected = settings.reminderMode == id,
                        onClick = { scope.launch { prefs.updateReminderMode(id) } },
                        label = { Text(lbl, fontSize = 10.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = OnPrimaryColor)
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { pickMp3.launch(arrayOf("audio/*")) },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.AudioFile, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp))
                    Text(if (hasAdhan) (if (isBn) "আজান MP3 বদলান" else "Change Adhan") else (if (isBn) "আজান MP3 দিন" else "Pick Adhan MP3"), fontSize = 11.sp)
                }
                OutlinedButton(onClick = { AlarmAudioPlayer.stop() }) {
                    Text(if (isBn) "থামান" else "Stop", fontSize = 11.sp, color = GoldHighlight)
                }
            }
            Text(if (isBn) "ডিফল্ট বাংলা ভয়েস টেস্ট করুন (১০০% অফলাইন):" else "Test bundled Bengali voice alerts:", fontSize = 11.sp, color = TextSecondary)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = { AlarmAudioPlayer.playRawVoice(ctx, R.raw.voice_namaz) }, modifier = Modifier.weight(1f)) { Text(if (isBn) "নামাজ" else "Namaz", fontSize = 10.sp, color = GoldHighlight) }
                OutlinedButton(onClick = { AlarmAudioPlayer.playRawVoice(ctx, R.raw.voice_tasbih) }, modifier = Modifier.weight(1f)) { Text(if (isBn) "তাসবিহ" else "Tasbih", fontSize = 10.sp, color = GoldHighlight) }
                OutlinedButton(onClick = { AlarmAudioPlayer.playRawVoice(ctx, R.raw.voice_dua) }, modifier = Modifier.weight(1f)) { Text(if (isBn) "দোয়া" else "Dua", fontSize = 10.sp, color = GoldHighlight) }
            }
        }
    }

    // 2. Per-prayer Auto Adhan Switches
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(SurfaceDark), border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (isBn) "অটো ৫ ওয়াক্ত নামাজের আজান" else "Auto 5-Prayer Alerts", fontWeight = FontWeight.Bold, color = GoldHighlight, fontSize = 13.sp)
            listOf(
                Triple("Fajr", if (isBn) "ফজর" else "Fajr", settings.autoFajr),
                Triple("Dhuhr", if (isBn) "যোহর" else "Dhuhr", settings.autoDhuhr),
                Triple("Asr", if (isBn) "আসর" else "Asr", settings.autoAsr),
                Triple("Maghrib", if (isBn) "মাগরিব" else "Maghrib", settings.autoMaghrib),
                Triple("Isha", if (isBn) "ইশা" else "Isha", settings.autoIsha)
            ).forEach { (key, lbl, on) ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(lbl, color = TextPrimary, fontSize = 13.sp)
                    Switch(on, { en ->
                        scope.launch {
                            prefs.setPrayerAuto(key, en)
                            val updated = when (key) {
                                "Fajr" -> settings.copy(autoFajr = en)
                                "Dhuhr" -> settings.copy(autoDhuhr = en)
                                "Asr" -> settings.copy(autoAsr = en)
                                "Maghrib" -> settings.copy(autoMaghrib = en)
                                else -> settings.copy(autoIsha = en)
                            }
                            AlarmHelper.scheduleAllAuto(ctx, updated)
                        }
                    })
                }
            }
        }
    }

    // 3. Auto Daily Family Dua / Tasbih Reminders
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(SurfaceDark), border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (isBn) "পরিবারের জন্য অটো দোয়া ও তাসবিহ রিমাইন্ডার" else "Auto Daily Dua Reminders", fontWeight = FontWeight.Bold, color = GoldHighlight, fontSize = 13.sp)
            listOf(
                Triple("morning", if (isBn) "সকালের দোয়া (০৬:৩০)" else "Morning Dua (06:30)", settings.morningDuaEnabled),
                Triple("tasbih", if (isBn) "তাসবিহ রিমাইন্ডার (১৫:৩০)" else "Tasbih (15:30)", settings.tasbihReminderEnabled),
                Triple("evening", if (isBn) "সন্ধ্যার দোয়া (১৭:৩০)" else "Evening Dua (17:30)", settings.eveningDuaEnabled),
                Triple("night", if (isBn) "রাতের দোয়া ও সূরা মুলক (২১:৩০)" else "Night Dua (21:30)", settings.nightDuaEnabled),
                Triple("jummah", if (isBn) "জুমুআ প্রস্তুতি (শুক্রবার ১১:৩০)" else "Jummah (Fri 11:30)", settings.jummahReminderEnabled)
            ).forEach { (key, lbl, on) ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(lbl, color = TextPrimary, fontSize = 12.sp)
                    Switch(on, { en ->
                        scope.launch {
                            prefs.setFamilyReminder(key, en)
                            val updated = when (key) {
                                "morning" -> settings.copy(morningDuaEnabled = en)
                                "tasbih" -> settings.copy(tasbihReminderEnabled = en)
                                "evening" -> settings.copy(eveningDuaEnabled = en)
                                "night" -> settings.copy(nightDuaEnabled = en)
                                else -> settings.copy(jummahReminderEnabled = en)
                            }
                            AlarmHelper.scheduleAllAuto(ctx, updated)
                        }
                    })
                }
            }
            Text(
                if (isBn) "Redmi (MIUI) / Oppo (ColorOS): ফোনের Settings থেকে Autostart চালু এবং Battery → No restrictions দিন, নইলে ব্যাকগ্রাউন্ডে আজান বন্ধ হতে পারে।" else "Redmi/Oppo: Enable Autostart and Battery → No restrictions for reliable background Adhan.",
                fontSize = 11.sp, color = WarnAmber
            )
        }
    }

    // 4. Custom Alarms
    Button(onClick = { showAdd = true }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack), modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.Rounded.AlarmAdd, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text(if (isBn) "অতিরিক্ত কাস্টম অ্যালার্ম যোগ করুন" else "Add Custom Alarm", fontWeight = FontWeight.Bold)
    }
    alarms.forEach { a ->
        Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), border = BorderStroke(1.dp, if (a.enabled) GoldPrimary.copy(alpha = 0.4f) else CardBorder), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(String.format("%02d:%02d", a.hour, a.minute), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = GoldHighlight)
                    Text(a.label, color = TextPrimary, fontSize = 13.sp)
                    if (a.skipFriday) Text(if (isBn) "শুক্রবার অটো-স্কিপ" else "Auto-skip Friday", color = OfflineGreen, fontSize = 10.sp)
                }
                Switch(a.enabled, { val u = a.copy(enabled = it); db.saveAlarm(u); AlarmHelper.scheduleAlarm(ctx, u); k++ })
                IconButton(onClick = { AlarmHelper.cancelAlarm(ctx, a.id); db.deleteAlarm(a.id); k++ }) { Icon(Icons.Rounded.Delete, null, tint = DangerRed, modifier = Modifier.size(18.dp)) }
            }
        }
    }
    if (showAdd) {
        var lbl by remember { mutableStateOf("") }; var h by remember { mutableStateOf("5") }; var m by remember { mutableStateOf("30") }; var sf by remember { mutableStateOf(true) }
        AlertDialog(
            onDismissRequest = { showAdd = false }, containerColor = SurfaceDark,
            title = { Text(if (isBn) "নতুন অ্যালার্ম" else "New Alarm", color = GoldHighlight) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(lbl, { lbl = it }, label = { Text(if (isBn) "নাম" else "Label") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(h, { h = filterNumInput(it, false, 2) }, label = { Text("Hour") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(m, { m = filterNumInput(it, false, 2) }, label = { Text("Min") }, modifier = Modifier.weight(1f))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(sf, { sf = it }); Text(if (isBn) "শুক্রবার বন্ধ রাখুন" else "Skip Friday", color = TextPrimary) }
                }
            },
            confirmButton = { Button(onClick = { val e = AlarmEntity(label = lbl.ifBlank { "Alarm" }, hour = parseBnInt(h, 6).coerceIn(0, 23), minute = parseBnInt(m, 0).coerceIn(0, 59), skipFriday = sf); val id = db.saveAlarm(e); AlarmHelper.scheduleAlarm(ctx, e.copy(id = id)); k++; showAdd = false }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack)) { Text(if (isBn) "সেভ" else "Save") } },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text(if (isBn) "বাতিল" else "Cancel") } }
        )
    }
}
