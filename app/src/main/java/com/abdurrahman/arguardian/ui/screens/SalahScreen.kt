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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import com.abdurrahman.arguardian.data.AlarmEntity
import com.abdurrahman.arguardian.data.GuardianDatabase
import com.abdurrahman.arguardian.data.GuardianSettings
import com.abdurrahman.arguardian.ui.fmtNum
import com.abdurrahman.arguardian.ui.theme.*
import com.abdurrahman.arguardian.util.AlarmHelper
import com.abdurrahman.arguardian.util.PrayerMath
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

@Composable
fun SalahScreen(db: GuardianDatabase, settings: GuardianSettings, isBn: Boolean) {
    var subTab by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(if (isBn) "নামাজ" else "Times", if (isBn) "কিবলা" else "Qibla", if (isBn) "তাসবিহ" else "Tasbih", if (isBn) "অ্যালার্ম" else "Alarms").forEachIndexed { idx, lbl ->
                FilterChip(subTab == idx, { subTab = idx }, { Text(lbl, fontSize = 11.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = MatteBlack))
            }
        }
        when (subTab) {
            0 -> PrayerTimesTab(db, settings, isBn)
            1 -> QiblaCompassTab(settings, isBn)
            2 -> TasbihTab(db, isBn)
            3 -> AlarmsTab(db, isBn)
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

    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        list.forEachIndexed { i, it -> FilterChip(i == idx, { idx = i }, { Text(it.title, fontSize = 10.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = MatteBlack)) }
    }
    Card(colors = CardDefaults.cardColors(containerColor = CardDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(active.arabic, fontSize = 26.sp, color = GoldHighlight)
            Surface(shape = CircleShape, color = SurfaceDark, border = BorderStroke(4.dp, GoldPrimary), modifier = Modifier.size(156.dp).clickable {
                vibe(); val nc = active.count + 1
                db.updateTasbih(if (nc >= active.target) active.copy(count = 0, rounds = active.rounds + 1) else active.copy(count = nc)); k++
            }) {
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
private fun AlarmsTab(db: GuardianDatabase, isBn: Boolean) {
    val ctx = LocalContext.current
    var k by remember { mutableIntStateOf(0) }
    val alarms = remember(k) { db.getAlarms() }
    var showAdd by remember { mutableStateOf(false) }

    Button(onClick = { showAdd = true }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack), modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.Rounded.AlarmAdd, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text(if (isBn) "নতুন অ্যালার্ম" else "Add Alarm", fontWeight = FontWeight.Bold)
    }
    Text(if (isBn) "Redmi Note 8 (MIUI): Autostart চালু ও Battery Saver → No restrictions দিন।" else "Redmi Note 8 (MIUI): Enable Autostart & 'No restrictions' for battery.", fontSize = 11.sp, color = WarnAmber)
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
                        OutlinedTextField(h, { h = it.filter(Char::isDigit).take(2) }, label = { Text("Hour") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(m, { m = it.filter(Char::isDigit).take(2) }, label = { Text("Min") }, modifier = Modifier.weight(1f))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(sf, { sf = it }); Text(if (isBn) "শুক্রবার বন্ধ রাখুন" else "Skip Friday", color = TextPrimary) }
                }
            },
            confirmButton = { Button(onClick = { val e = AlarmEntity(label = lbl.ifBlank { "Alarm" }, hour = (h.toIntOrNull() ?: 6).coerceIn(0, 23), minute = (m.toIntOrNull() ?: 0).coerceIn(0, 59), skipFriday = sf); val id = db.saveAlarm(e); AlarmHelper.scheduleAlarm(ctx, e.copy(id = id)); k++; showAdd = false }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack)) { Text(if (isBn) "সেভ" else "Save") } },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text(if (isBn) "বাতিল" else "Cancel") } }
        )
    }
}
