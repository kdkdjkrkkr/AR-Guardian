package com.abdurrahman.arguardian.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdurrahman.arguardian.data.*
import com.abdurrahman.arguardian.ui.fmtNum
import com.abdurrahman.arguardian.ui.theme.*
import com.abdurrahman.arguardian.util.PrayerMath
import kotlinx.coroutines.delay
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val fivePrayers = listOf(
    "Fajr" to ("ফজর" to "২ সু. + ২ ফ."),
    "Dhuhr" to ("যোহর" to "৪ সু. + ৪ ফ. + ২ সু."),
    "Asr" to ("আসর" to "৪ ফ."),
    "Maghrib" to ("মাগরিব" to "৩ ফ. + ২ সু."),
    "Isha" to ("ইশা" to "৪ ফ. + ২ সু. + ৩ বি.")
)

@Composable
fun HomeScreen(
    db: GuardianDatabase,
    settings: GuardianSettings,
    isBn: Boolean,
    onOpenQuran: () -> Unit,
    onOpenLastRead: (SurahInfo) -> Unit,
    onOpenSalah: () -> Unit,
    onOpenLibraryDuas: () -> Unit,
    onOpenTools: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val ctx = LocalContext.current
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1000L)
        }
    }

    val todayKey = now.toLocalDate().toString()
    var checkKey by remember { mutableIntStateOf(0) }
    val doneSet = remember(todayKey, checkKey) { db.getIbadahForDate(todayKey) }
    var showRakat by remember { mutableStateOf(false) }

    val sch = remember(now.toLocalDate(), settings.latitude, settings.longitude, settings.calcMethod, settings.hanafiAsr) {
        PrayerMath.calculate(now.toLocalDate(), settings.latitude, settings.longitude, settings.calcMethod, settings.hanafiAsr)
    }
    val nafl = remember(sch) { PrayerMath.naflTimes(sch) }
    val sehri = remember(sch) { PrayerMath.sehriEnd(sch) }
    val curWin = remember(now, sch) { PrayerMath.currentWindow(now, sch) }
    val nextP = remember(now, sch) { PrayerMath.nextPrayer(now, sch) }
    val tFmt = remember { DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH) }
    val isFriday = now.dayOfWeek == DayOfWeek.FRIDAY
    val lastSurah = all114Surahs.find { it.number == settings.lastReadSurah } ?: all114Surahs.first()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Greeting, Date & Location Row
        Card(
            Modifier.fillMaxWidth().clickable { onOpenSettings() },
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(CardDark),
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (isBn) "আসসালামু আলাইকুম" else "Assalamu Alaikum",
                        fontSize = if (settings.easyMode) 17.sp else 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldHighlight
                    )
                    Text(
                        fmtNum(
                            DateTimeFormatter.ofPattern("dd MMM yyyy 'AH'", Locale.ENGLISH)
                                .format(HijrahDate.from(now.toLocalDate().plusDays(settings.hijriOffsetDays.toLong()))),
                            isBn
                        ) + " • " + BangabdaHelper.toBangabda(now.toLocalDate()),
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                        Icon(Icons.Rounded.LocationOn, null, tint = GoldPrimary, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(3.dp))
                        Text(settings.locationLabel, fontSize = 11.sp, color = TextPrimary)
                    }
                }
                Icon(Icons.Rounded.Tune, contentDescription = "Location & Settings", tint = GoldHighlight)
            }
        }

        // 2. Live Prayer Window, Remaining Time, Sehri/Iftar & Makruh Warning
        Card(
            Modifier.fillMaxWidth().clickable { onOpenSalah() },
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(CardDark),
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(
                            if (isBn) "চলমান ওয়াক্ত: ${curWin.nameBn}" else "Current: ${curWin.nameEn}",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                        Text(
                            if (isBn) "পরবর্তী: ${nextP.nameBn} (${fmtNum(nextP.time.format(tFmt), true)})" else "Next: ${nextP.nameEn} (${nextP.time.format(tFmt)})",
                            fontSize = if (settings.easyMode) 19.sp else 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldHighlight
                        )
                    }
                    Surface(color = SurfaceDark, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, OfflineGreen.copy(alpha = 0.5f))) {
                        Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(if (isBn) "বাকি সময়" else "Ends in", fontSize = 9.sp, color = TextSecondary)
                            Text(
                                fmtNum(curWin.remainingText, isBn),
                                fontSize = if (settings.easyMode) 18.sp else 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = OfflineGreen
                            )
                        }
                    }
                }

                // Makruh / Forbidden time warning
                if (curWin.makruhWarningBn != null) {
                    Surface(
                        color = WarnAmber.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, WarnAmber.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.WarningAmber, null, tint = WarnAmber, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (isBn) curWin.makruhWarningBn else (curWin.makruhWarningEn ?: ""),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                        }
                    }
                }

                if (settings.musafirMode) {
                    Surface(
                        color = GoldPrimary.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (isBn) "মুসাফির / কসর মোড চালু: যোহর, আসর ও ইশা ২ রাকাত ফরজ" else "Musafir/Qasr active: Dhuhr, Asr & Isha are 2 rakat fard",
                            fontSize = 11.sp,
                            color = GoldHighlight,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                // Sehri & Iftar row
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(color = SurfaceDark, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                        Column(Modifier.padding(10.dp)) {
                            Text(if (isBn) "সেহরির শেষ সময়" else "Sehri Ends", fontSize = 10.sp, color = TextSecondary)
                            Text(fmtNum(sehri.format(tFmt), isBn), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = GoldHighlight)
                        }
                    }
                    Surface(color = SurfaceDark, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                        Column(Modifier.padding(10.dp)) {
                            Text(if (isBn) "ইফতার / মাগরিব" else "Iftar / Maghrib", fontSize = 10.sp, color = TextSecondary)
                            Text(fmtNum(sch.maghrib.format(tFmt), isBn), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = OfflineGreen)
                        }
                    }
                }

                // Compact Nafl schedule
                if (!settings.easyMode) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isBn) "তাহাজ্জুদ: ${fmtNum(nafl.tahajjudStart.format(tFmt), true)}" else "Tahajjud: ${nafl.tahajjudStart.format(tFmt)}", fontSize = 10.sp, color = TextSecondary)
                        Text(if (isBn) "ইশরাক: ${fmtNum(nafl.ishraqStart.format(tFmt), true)}" else "Ishraq: ${nafl.ishraqStart.format(tFmt)}", fontSize = 10.sp, color = TextSecondary)
                        Text(if (isBn) "চাশত: ${fmtNum(nafl.duhaStart.format(tFmt), true)}" else "Duha: ${nafl.duhaStart.format(tFmt)}", fontSize = 10.sp, color = TextSecondary)
                    }
                }
            }
        }

        // 3. 4 Big Quick-Action Cards (2x2 Grid)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickTile(Icons.Rounded.MenuBook, if (isBn) "কুরআন পড়ুন" else "Read Quran", if (isBn) "১১৪ সূরা ও ৩ মোড" else "114 Surahs", Modifier.weight(1f), settings.easyMode, onOpenQuran)
            QuickTile(Icons.Rounded.Explore, if (isBn) "কিবলা" else "Qibla", if (isBn) "সঠিক দিক নির্ণয়" else "Compass", Modifier.weight(1f), settings.easyMode, onOpenSalah)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickTile(Icons.Rounded.VolunteerActivism, if (isBn) "দোয়া ও আজকার" else "Duas", if (isBn) "দৈনন্দিন দোয়া" else "Daily Adhkar", Modifier.weight(1f), settings.easyMode, onOpenLibraryDuas)
            QuickTile(Icons.Rounded.Apps, if (isBn) "সব টুলস" else "All Tools", if (isBn) "তাসবিহ, কাযা, যাকাত" else "Utilities", Modifier.weight(1f), settings.easyMode, onOpenTools)
        }

        // 4. Last Read Quran Card
        Card(
            Modifier.fillMaxWidth().clickable { onOpenLastRead(lastSurah) },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(SurfaceDark),
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f))
        ) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text(if (isBn) "আগের পড়া চালিয়ে যান" else "Continue Reading", fontSize = 11.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
                    Text(
                        "${fmtNum(lastSurah.number.toString(), isBn)}. ${lastSurah.nameEn} • ${if (isBn) "আয়াত ${fmtNum(settings.lastReadAyah.toString(), true)}" else "Ayah ${settings.lastReadAyah}"}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
                Icon(Icons.Rounded.PlayArrow, null, tint = GoldPrimary)
            }
        }

        // 5. Today's 5-Prayer 1-Tap Check-in + Rakat Table Toggle + Monthly Share
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(CardDark),
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (isBn) "আজকের নামাজ চেক-ইন (${fmtNum(doneSet.size.toString(), true)}/৫)" else "Today's Salah (${doneSet.size}/5)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldHighlight
                    )
                    Row {
                        TextButton(onClick = { showRakat = !showRakat }) {
                            Text(if (isBn) "রাকাত" else "Rakat", fontSize = 11.sp, color = GoldPrimary)
                        }
                        TextButton(onClick = {
                            val txt = PrayerMath.monthlyScheduleText(
                                settings.locationLabel,
                                now.year,
                                now.monthValue,
                                settings.latitude,
                                settings.longitude,
                                settings.calcMethod,
                                settings.hanafiAsr
                            )
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, txt)
                            }
                            try { ctx.startActivity(Intent.createChooser(send, if (isBn) "মাসিক সময়সূচি শেয়ার" else "Share Monthly Schedule")) } catch (_: Exception) {}
                        }) {
                            Text(if (isBn) "শেয়ার" else "Share", fontSize = 11.sp, color = GoldPrimary)
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    val timeList = listOf(sch.fajr, sch.dhuhr, sch.asr, sch.maghrib, sch.isha)
                    fivePrayers.forEachIndexed { idx, (key, pair) ->
                        val checked = key in doneSet
                        Surface(
                            color = if (checked) OfflineGreen.copy(alpha = 0.2f) else SurfaceDark,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (checked) OfflineGreen else CardBorder),
                            modifier = Modifier.weight(1f).padding(horizontal = 2.dp).clickable {
                                db.setIbadah(todayKey, key, !checked)
                                checkKey++
                            }
                        ) {
                            Column(Modifier.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    null,
                                    tint = if (checked) OfflineGreen else TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(if (isBn) pair.first else key.take(3), fontSize = 10.sp, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                Text(fmtNum(timeList[idx].format(DateTimeFormatter.ofPattern("h:mm", Locale.ENGLISH)), isBn), fontSize = 9.sp, color = TextSecondary)
                                if (showRakat) {
                                    Text(pair.second, fontSize = 8.sp, color = GoldHighlight)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Friday Jummah Special Card
        if (isFriday) {
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(GoldPrimary.copy(alpha = 0.14f)),
                border = BorderStroke(1.dp, GoldPrimary)
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.Mosque, null, tint = GoldHighlight, modifier = Modifier.size(28.dp))
                    Column {
                        Text(if (isBn) "জুম্মা মোবারক!" else "Jummah Mubarak!", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = GoldHighlight)
                        Text(
                            if (isBn) "আজ সূরা আল-কাহাফ তেলাওয়াত, বেশি দরূদ পাঠ ও সময়ের আগেই মসজিদে যাওয়ার প্রস্তুতি নিন।" else "Recite Surah Al-Kahf, send abundant salawat, and arrive early for Jummah.",
                            fontSize = 12.sp,
                            color = TextPrimary,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier,
    easyMode: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.heightIn(min = if (easyMode) 96.dp else 82.dp).clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(CardDark),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, null, tint = GoldPrimary, modifier = Modifier.size(if (easyMode) 28.dp else 24.dp))
            Text(title, fontSize = if (easyMode) 15.sp else 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(subtitle, fontSize = 10.sp, color = TextSecondary)
        }
    }
}
