package com.abdurrahman.arguardian.ui.screens

import android.content.Intent
import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdurrahman.arguardian.R
import com.abdurrahman.arguardian.data.*
import com.abdurrahman.arguardian.ui.fmtNum
import com.abdurrahman.arguardian.ui.theme.*
import com.abdurrahman.arguardian.util.PrayerMath
import kotlinx.coroutines.delay
import java.io.File
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.YearMonth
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
private fun HomeAvatar(avatarPath: String, modifier: Modifier) {
    val bmp = remember(avatarPath) {
        if (avatarPath.isNotBlank()) {
            try {
                val f = File(avatarPath)
                if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
            } catch (_: Exception) { null }
        } else null
    }
    if (bmp != null) {
        Image(bitmap = bmp, contentDescription = "Profile", contentScale = ContentScale.Crop, modifier = modifier)
    } else {
        Image(painterResource(R.drawable.sakinah_icon), contentDescription = "SAKINAH", contentScale = ContentScale.Crop, modifier = modifier)
    }
}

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
    onOpenSettings: () -> Unit,
    onOpenPhoto: () -> Unit
) {
    val ctx = LocalContext.current
    val tracker = remember { PrayerTrackerStore(ctx) }
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1000L)
        }
    }

    val today = now.toLocalDate()
    val todayKey = today.toString()
    var selectedCheckDate by remember { mutableStateOf(today) }
    val selectedDateKey = selectedCheckDate.toString()
    val isCheckingToday = selectedCheckDate == today
    var checkKey by remember { mutableIntStateOf(0) }
    val dayStatuses = remember(selectedDateKey, todayKey, checkKey) { tracker.getEffectiveDayMap(selectedCheckDate, today) }
    val summary30 = remember(todayKey, checkKey) { tracker.summaryLastNDays(30, today) }
    val lastMonthYm = remember(today) { YearMonth.from(today).minusMonths(1) }
    val lastMonthSummary = remember(today, checkKey) { tracker.summaryForMonth(lastMonthYm) }

    var showRakat by remember { mutableStateOf(false) }
    var showMonthlyReport by remember { mutableStateOf(false) }
    var pickPrayerForStatus by remember { mutableStateOf<Pair<String, String>?>(null) }

    val sch = remember(today, settings.latitude, settings.longitude, settings.calcMethod, settings.hanafiAsr) {
        PrayerMath.calculate(today, settings.latitude, settings.longitude, settings.calcMethod, settings.hanafiAsr)
    }
    val nafl = remember(sch) { PrayerMath.naflTimes(sch) }
    val sehri = remember(sch) { PrayerMath.sehriEnd(sch) }
    val curWin = remember(now, sch) { PrayerMath.currentWindow(now, sch) }
    val nextP = remember(now, sch) { PrayerMath.nextPrayer(now, sch) }
    val tFmt = remember { DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH) }
    val isFriday = now.dayOfWeek == DayOfWeek.FRIDAY
    val lastSurah = all114Surahs.find { it.number == settings.lastReadSurah } ?: all114Surahs.first()
    val spotlight = remember(today, settings.hijriOffsetDays) { FestivalHelper.spotlightForDate(today, settings.hijriOffsetDays) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val isFestive = spotlight?.isMajorFestival == true
        // 1. Visible Profile Card (Avatar, Name, Date & Location + Auto-Festival Theme)
        Card(
            Modifier.fillMaxWidth().clickable { onOpenSettings() },
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(if (isFestive) GoldPrimary.copy(alpha = 0.14f) else CardDark),
            border = BorderStroke(if (isFestive) 1.5.dp else 1.dp, if (isFestive) GoldPrimary else GoldPrimary.copy(alpha = 0.35f))
        ) {
            Row(
                Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HomeAvatar(
                    avatarPath = settings.avatarPath,
                    modifier = Modifier.size(56.dp).clip(CircleShape).border(2.dp, GoldPrimary, CircleShape).clickable { onOpenPhoto() }
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        settings.displayName,
                        fontSize = if (settings.easyMode) 17.sp else 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldHighlight
                    )
                    Text(
                        fmtNum(
                            DateTimeFormatter.ofPattern("dd MMM yyyy 'AH'", Locale.ENGLISH)
                                .format(HijrahDate.from(today.plusDays(settings.hijriOffsetDays.toLong()))),
                            isBn
                        ) + " • " + BangabdaHelper.toBangabda(today),
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                        Icon(Icons.Rounded.LocationOn, null, tint = GoldPrimary, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(3.dp))
                        Text(settings.locationLabel, fontSize = 11.sp, color = TextPrimary)
                    }
                }
                Icon(Icons.Rounded.Tune, contentDescription = "Settings", tint = GoldHighlight)
            }
        }

        // 2. Festival / Special Day Amal Spotlight (prominently at top!)
        if (spotlight != null) {
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    if (spotlight.isMajorFestival) GoldPrimary.copy(alpha = 0.16f) else SurfaceDark
                ),
                border = BorderStroke(1.dp, if (spotlight.isMajorFestival) GoldPrimary else GoldPrimary.copy(alpha = 0.4f))
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.AutoAwesome, null, tint = GoldHighlight, modifier = Modifier.size(22.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(if (isBn) spotlight.titleBn else spotlight.titleEn, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GoldHighlight)
                        Text(if (isBn) spotlight.amalBn else spotlight.amalEn, fontSize = 12.sp, color = TextPrimary, lineHeight = 18.sp)
                    }
                }
            }
        }

        // New-Month Reminder Banner (Days 1..3 of a new month)
        if (today.dayOfMonth in 1..3 && (lastMonthSummary.jamaat + lastMonthSummary.alone + lastMonthSummary.qaza + lastMonthSummary.missed) > 0) {
            Card(
                Modifier.fillMaxWidth().clickable { showMonthlyReport = true },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(OfflineGreen.copy(alpha = 0.12f)),
                border = BorderStroke(1.dp, OfflineGreen.copy(alpha = 0.5f))
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(if (isBn) "গত মাসের নামাজের হিসাব প্রস্তুত!" else "Last Month's Salah Report Ready!", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = OfflineGreen)
                        Text(
                            if (isBn) "জামাত: ${fmtNum(lastMonthSummary.jamaat.toString(), true)} • একাকী: ${fmtNum(lastMonthSummary.alone.toString(), true)} • কাযা: ${fmtNum(lastMonthSummary.qaza.toString(), true)} • বাদ: ${fmtNum(lastMonthSummary.missed.toString(), true)}"
                            else "Jamaat: ${lastMonthSummary.jamaat} • Alone: ${lastMonthSummary.alone} • Qaza: ${lastMonthSummary.qaza} • Missed: ${lastMonthSummary.missed}",
                            fontSize = 11.sp,
                            color = TextPrimary
                        )
                    }
                    Icon(Icons.Rounded.Assessment, null, tint = OfflineGreen)
                }
            }
        }

        // 3. Live Prayer Window, Remaining Time, Sehri/Iftar & Makruh Warning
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
                            Text(fmtNum(curWin.remainingText, isBn), fontSize = if (settings.easyMode) 18.sp else 16.sp, fontWeight = FontWeight.Bold, color = OfflineGreen)
                        }
                    }
                }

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
                            Text(if (isBn) curWin.makruhWarningBn else (curWin.makruhWarningEn ?: ""), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        }
                    }
                }

                if (settings.musafirMode) {
                    Surface(color = GoldPrimary.copy(alpha = 0.14f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            if (isBn) "মুসাফির / কসর মোড চালু: যোহর, আসর ও ইশা ২ রাকাত ফরজ" else "Musafir/Qasr active: Dhuhr, Asr & Isha are 2 rakat fard",
                            fontSize = 11.sp,
                            color = GoldHighlight,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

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

                if (!settings.easyMode) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isBn) "তাহাজ্জুদ: ${fmtNum(nafl.tahajjudStart.format(tFmt), true)}" else "Tahajjud: ${nafl.tahajjudStart.format(tFmt)}", fontSize = 10.sp, color = TextSecondary)
                        Text(if (isBn) "ইশরাক: ${fmtNum(nafl.ishraqStart.format(tFmt), true)}" else "Ishraq: ${nafl.ishraqStart.format(tFmt)}", fontSize = 10.sp, color = TextSecondary)
                        Text(if (isBn) "চাশত: ${fmtNum(nafl.duhaStart.format(tFmt), true)}" else "Duha: ${nafl.duhaStart.format(tFmt)}", fontSize = 10.sp, color = TextSecondary)
                    }
                }
            }
        }

        // 4. Time-Locked 5-Prayer 4-State Check-In (Jamaat / Alone / Qaza / Missed)
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(CardDark),
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(
                            if (isBn) "নামাজ চেক-ইন" else "Salah Check-in",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldHighlight
                        )
                        Text(
                            if (isCheckingToday) (if (isBn) "আজ • সময় হলেই চালু" else "Today • Time-locked")
                            else (if (isBn) "আগের দিন: $selectedDateKey (এডিট করুন)" else "Past day: $selectedDateKey"),
                            fontSize = 10.sp,
                            color = if (isCheckingToday) TextSecondary else WarnAmber
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { selectedCheckDate = selectedCheckDate.minusDays(1) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.ChevronLeft, null, tint = GoldHighlight, modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = { if (selectedCheckDate.isBefore(today)) selectedCheckDate = selectedCheckDate.plusDays(1) },
                            enabled = selectedCheckDate.isBefore(today),
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Rounded.ChevronRight, null, tint = if (selectedCheckDate.isBefore(today)) GoldHighlight else CardBorder, modifier = Modifier.size(18.dp))
                        }
                        TextButton(onClick = { showMonthlyReport = !showMonthlyReport }, contentPadding = PaddingValues(horizontal = 6.dp)) {
                            Text(if (isBn) "৩০ দিন" else "30d", fontSize = 11.sp, color = OfflineGreen)
                        }
                        TextButton(onClick = { showRakat = !showRakat }, contentPadding = PaddingValues(horizontal = 6.dp)) {
                            Text(if (isBn) "রাকাত" else "Rakat", fontSize = 11.sp, color = GoldPrimary)
                        }
                    }
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    val timeList = listOf(sch.fajr, sch.dhuhr, sch.asr, sch.maghrib, sch.isha)
                    fivePrayers.forEachIndexed { idx, (key, pair) ->
                        val pTime = timeList[idx]
                        val isUnlocked = !isCheckingToday || !now.toLocalTime().isBefore(pTime)
                        val st = dayStatuses[key] ?: PrayerStatus.NONE
                        val accent = when (st) {
                            PrayerStatus.JAMAAT -> OfflineGreen
                            PrayerStatus.ALONE -> GoldPrimary
                            PrayerStatus.QAZA -> WarnAmber
                            PrayerStatus.MISSED -> DangerRed
                            PrayerStatus.NONE -> CardBorder
                        }
                        Surface(
                            color = if (st != PrayerStatus.NONE) accent.copy(alpha = 0.16f) else SurfaceDark,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (isUnlocked) accent else CardBorder.copy(alpha = 0.5f)),
                            modifier = Modifier.weight(1f).padding(horizontal = 2.dp).clickable(enabled = isUnlocked) {
                                pickPrayerForStatus = key to (if (isBn) pair.first else key)
                            }
                        ) {
                            Column(Modifier.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    when {
                                        !isUnlocked -> Icons.Rounded.Lock
                                        st == PrayerStatus.JAMAAT -> Icons.Rounded.Groups
                                        st == PrayerStatus.ALONE -> Icons.Rounded.CheckCircle
                                        st == PrayerStatus.QAZA -> Icons.Rounded.Schedule
                                        st == PrayerStatus.MISSED -> Icons.Rounded.Cancel
                                        else -> Icons.Rounded.RadioButtonUnchecked
                                    },
                                    null,
                                    tint = if (!isUnlocked) TextSecondary.copy(alpha = 0.45f) else if (st == PrayerStatus.NONE) TextSecondary else accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(if (isBn) pair.first else key.take(3), fontSize = 10.sp, color = if (isUnlocked) TextPrimary else TextSecondary.copy(alpha = 0.6f), fontWeight = FontWeight.SemiBold)
                                Text(
                                    if (!isUnlocked) (if (isBn) "সময় হয়নি" else "Locked") else (if (st == PrayerStatus.NONE) fmtNum(pTime.format(DateTimeFormatter.ofPattern("h:mm", Locale.ENGLISH)), isBn) else st.shortBn),
                                    fontSize = 9.sp,
                                    color = if (st != PrayerStatus.NONE) accent else TextSecondary
                                )
                                if (showRakat) {
                                    Text(pair.second, fontSize = 8.sp, color = GoldHighlight)
                                }
                            }
                        }
                    }
                }

                // Constructive Self-Accountability / Kaffarah reminder when Qaza or Missed > 0
                if (summary30.qaza > 0 || summary30.missed > 0) {
                    Surface(
                        color = DangerRed.copy(alpha = 0.10f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                if (isBn) "আত্মশুদ্ধি ও কাফফারা রিমাইন্ডার" else "Self-Accountability Reminder",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = DangerRed
                            )
                            Text(
                                if (isBn) "গত ৩০ দিনে আপনার কাযা ${fmtNum(summary30.qaza.toString(), true)}টি ও বাদ ${fmtNum(summary30.missed.toString(), true)}টি। দেরি না করে তওবা, কাযা আদায়, ১০০× ইস্তিগফার ও সাধ্যমতো সদকা করুন।"
                                else "Last 30 days: ${summary30.qaza} Qaza & ${summary30.missed} Missed. Repent sincerely, make up missed prayers, recite 100× istighfar, and give voluntary sadaqah.",
                                fontSize = 11.sp,
                                color = TextPrimary,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                // Expandable 30-Day Summary Report
                if (showMonthlyReport) {
                    Surface(color = SurfaceDark, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(if (isBn) "গত ৩০ দিনের নামাজের হিসাব" else "Last 30 Days Summary", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GoldHighlight)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(if (isBn) "জামাত: ${fmtNum(summary30.jamaat.toString(), true)}" else "Jamaat: ${summary30.jamaat}", fontSize = 11.sp, color = OfflineGreen, fontWeight = FontWeight.Bold)
                                Text(if (isBn) "একাকী: ${fmtNum(summary30.alone.toString(), true)}" else "Alone: ${summary30.alone}", fontSize = 11.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
                                Text(if (isBn) "কাযা: ${fmtNum(summary30.qaza.toString(), true)}" else "Qaza: ${summary30.qaza}", fontSize = 11.sp, color = WarnAmber, fontWeight = FontWeight.Bold)
                                Text(if (isBn) "বাদ: ${fmtNum(summary30.missed.toString(), true)}" else "Missed: ${summary30.missed}", fontSize = 11.sp, color = DangerRed, fontWeight = FontWeight.Bold)
                            }
                            TextButton(onClick = {
                                val txt = PrayerMath.monthlyScheduleText(settings.locationLabel, now.year, now.monthValue, settings.latitude, settings.longitude, settings.calcMethod, settings.hanafiAsr)
                                val send = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, txt) }
                                try { ctx.startActivity(Intent.createChooser(send, if (isBn) "মাসিক সময়সূচি শেয়ার" else "Share Monthly Schedule")) } catch (_: Exception) {}
                            }) {
                                Text(if (isBn) "মাসিক নামাজের সময়সূচি শেয়ার করুন" else "Share Monthly Schedule", fontSize = 11.sp, color = GoldHighlight)
                            }
                        }
                    }
                }
            }
        }

        // 5. 4 Big Quick-Action Cards (2x2 Grid)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickTile(Icons.Rounded.MenuBook, if (isBn) "কুরআন পড়ুন" else "Read Quran", if (isBn) "১১৪ সূরা ও ৩ মোড" else "114 Surahs", Modifier.weight(1f), settings.easyMode, onOpenQuran)
            QuickTile(Icons.Rounded.Explore, if (isBn) "কিবলা" else "Qibla", if (isBn) "সঠিক দিক নির্ণয়" else "Compass", Modifier.weight(1f), settings.easyMode, onOpenSalah)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickTile(Icons.Rounded.VolunteerActivism, if (isBn) "দোয়া ও আজকার" else "Duas", if (isBn) "দৈনন্দিন দোয়া" else "Daily Adhkar", Modifier.weight(1f), settings.easyMode, onOpenLibraryDuas)
            QuickTile(Icons.Rounded.Apps, if (isBn) "সব টুলস" else "All Tools", if (isBn) "তাসবিহ, কাযা, যাকাত" else "Utilities", Modifier.weight(1f), settings.easyMode, onOpenTools)
        }

        // 6. Last Read Quran Card
        Card(
            Modifier.fillMaxWidth().clickable { onOpenLastRead(lastSurah) },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(SurfaceDark),
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f))
        ) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text(if (isBn) "আগের পড়া চালিয়ে যান" else "Continue Reading", fontSize = 11.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
                    Text("${fmtNum(lastSurah.number.toString(), isBn)}. ${lastSurah.nameEn} • ${if (isBn) "আয়াত ${fmtNum(settings.lastReadAyah.toString(), true)}" else "Ayah ${settings.lastReadAyah}"}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                }
                Icon(Icons.Rounded.PlayArrow, null, tint = GoldPrimary)
            }
        }

        // 7. Friday Jummah Special Card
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

    // 4-State Status Picker Dialog
    pickPrayerForStatus?.let { (prayerKey, prayerTitle) ->
        AlertDialog(
            onDismissRequest = { pickPrayerForStatus = null },
            containerColor = SurfaceDark,
            title = { Text(if (isBn) "$prayerTitle — অবস্থা নির্বাচন করুন" else "$prayerTitle — Mark Status", color = GoldHighlight, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        Triple(PrayerStatus.JAMAAT, OfflineGreen, if (isBn) "জামাতে আদায় করেছি" else "Prayed in Jamaat"),
                        Triple(PrayerStatus.ALONE, GoldPrimary, if (isBn) "একাকী আদায় করেছি" else "Prayed Alone"),
                        Triple(PrayerStatus.QAZA, WarnAmber, if (isBn) "কাযা হয়েছে / কাযা আদায়" else "Qaza"),
                        Triple(PrayerStatus.MISSED, DangerRed, if (isBn) "পড়া হয়নি" else "Missed")
                    ).forEach { (st, color, label) ->
                        OutlinedButton(
                            onClick = {
                                tracker.setStatus(selectedDateKey, prayerKey, st)
                                db.setIbadah(selectedDateKey, prayerKey, st == PrayerStatus.JAMAAT || st == PrayerStatus.ALONE)
                                checkKey++
                                pickPrayerForStatus = null
                            },
                            border = BorderStroke(1.dp, color),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(label, color = color, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickPrayerForStatus = null }) { Text(if (isBn) "বন্ধ" else "Close", color = TextSecondary) }
            }
        )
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
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, null, tint = GoldPrimary, modifier = Modifier.size(if (easyMode) 28.dp else 24.dp))
            Text(title, fontSize = if (easyMode) 15.sp else 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(subtitle, fontSize = 10.sp, color = TextSecondary)
        }
    }
}
