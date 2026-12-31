package com.abdurrahman.arguardian.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdurrahman.arguardian.data.GuardianPreferences
import com.abdurrahman.arguardian.data.GuardianSettings
import com.abdurrahman.arguardian.data.bdHolidays2027
import com.abdurrahman.arguardian.data.bdOptionalMuslimHolidays2027
import com.abdurrahman.arguardian.ui.fmtNum
import com.abdurrahman.arguardian.ui.theme.*
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField
import java.time.temporal.ChronoUnit
import java.util.Locale

data class IslamicFestival(
    val hijriMonth: Int,
    val hijriDay: Int,
    val nameBn: String,
    val nameEn: String,
    val descBn: String
)

private val hijriMonthsBn = mapOf(
    1 to "মুহাররম", 2 to "সফর", 3 to "রবিউল আউয়াল", 4 to "রবিউস সানি",
    5 to "জুমাদাল উলা", 6 to "জুমাদাস সানি", 7 to "রজব", 8 to "শাবান",
    9 to "রমজান", 10 to "শাওয়াল", 11 to "জিলকদ", 12 to "জিলহজ"
)

private val hijriMonthsEn = mapOf(
    1 to "Muharram", 2 to "Safar", 3 to "Rabi' al-Awwal", 4 to "Rabi' al-Thani",
    5 to "Jumada al-Ula", 6 to "Jumada al-Thani", 7 to "Rajab", 8 to "Sha'ban",
    9 to "Ramadan", 10 to "Shawwal", 11 to "Dhu al-Qi'dah", 12 to "Dhu al-Hijjah"
)

val islamicFestivals = listOf(
    IslamicFestival(1, 1, "হিজরি নববর্ষ (মুহাররম)", "Islamic New Year", "হিজরি নতুন বছরের শুরু।"),
    IslamicFestival(1, 10, "পবিত্র আশুরা", "Day of Ashura", "নফল রোজা রাখার বিশেষ ফজিলতপূর্ণ দিন (৯ ও ১০ বা ১০ ও ১১ মুহাররম)।"),
    IslamicFestival(3, 12, "রবিউল আউয়াল (১২ তারিখ)", "12th Rabi' al-Awwal", "সীরাতুন নবী ﷺ আলোচনা ও দরূদ পাঠের স্মরণীয় মাস।"),
    IslamicFestival(7, 27, "শবে মিরাজ (২৭ রজব)", "Isra & Mi'raj (27 Rajab)", "পাঁচ ওয়াক্ত নামাজ ফরজ হওয়ার ঐতিহাসিক ঘটনা।"),
    IslamicFestival(8, 15, "শবে বরাত (১৫ শাবান)", "Mid-Sha'ban (15 Sha'ban)", "নফল ইবাদত ও তওবার রজনী হিসেবে পরিচিত (বাংলাদেশসহ বহু অঞ্চলে)।"),
    IslamicFestival(9, 1, "পবিত্র রমজান শুরু", "Start of Ramadan", "সিয়াম সাধনা, তারাবিহ ও কুরআন তেলাওয়াতের বরকতময় মাস।"),
    IslamicFestival(9, 27, "লাইলাতুল কদর (২৭ রাত)", "Laylat al-Qadr (Odd Nights)", "রমজানের শেষ দশকের বিজোড় রাতে (২১, ২৩, ২৫, ২৭, ২৯) অনুসন্ধান করুন।"),
    IslamicFestival(10, 1, "ঈদুল ফিতর", "Eid al-Fitr", "রমজানের পর মুসলিম উম্মাহর প্রধান আনন্দের দিন ও ফিতরা আদায়ের দিন।"),
    IslamicFestival(12, 9, "আরাফার দিন (৯ জিলহজ)", "Day of Arafah", "হজের প্রধান দিন; হাজী নয় এমনদের জন্য নফল রোজা রাখার বড় ফজিলত।"),
    IslamicFestival(12, 10, "ঈদুল আযহা", "Eid al-Adha", "কুরবানি, ত্যাগ ও ঈদের নামাজের মহান উৎসব।"),
    IslamicFestival(12, 11, "আইয়ামে তাশরীক (১১–১৩ জিলহজ)", "Days of Tashriq", "কুরবানি ও তাকবীরে তাশরীক পাঠের দিনসমূহ।")
)

private fun festivalFor(hDate: HijrahDate): IslamicFestival? {
    val m = hDate.get(ChronoField.MONTH_OF_YEAR)
    val d = hDate.get(ChronoField.DAY_OF_MONTH)
    return islamicFestivals.find { it.hijriMonth == m && it.hijriDay == d }
}

private fun approxNextGregorian(fest: IslamicFestival, offsetDays: Int): LocalDate? {
    val today = LocalDate.now()
    for (i in 0..370) {
        val cand = today.plusDays(i.toLong())
        val h = HijrahDate.from(cand.plusDays(offsetDays.toLong()))
        if (h.get(ChronoField.MONTH_OF_YEAR) == fest.hijriMonth && h.get(ChronoField.DAY_OF_MONTH) == fest.hijriDay) {
            return cand
        }
    }
    return null
}

@Composable
fun CalendarScreen(settings: GuardianSettings, prefs: GuardianPreferences, isBn: Boolean) {
    val scope = rememberCoroutineScope()
    val today = LocalDate.now()
    var viewYm by remember { mutableStateOf(YearMonth.from(today)) }
    var selectedDate by remember { mutableStateOf(today) }

    val selectedHijri = remember(selectedDate, settings.hijriOffsetDays) {
        HijrahDate.from(selectedDate.plusDays(settings.hijriOffsetDays.toLong()))
    }
    val selMonthName = if (isBn) hijriMonthsBn[selectedHijri.get(ChronoField.MONTH_OF_YEAR)] ?: "" else hijriMonthsEn[selectedHijri.get(ChronoField.MONTH_OF_YEAR)] ?: ""
    val selFestival = festivalFor(selectedHijri)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Selected / Today Date Card + Moon Sighting Offset
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f))) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    fmtNum(selectedDate.format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale.ENGLISH)), isBn),
                    fontSize = 13.sp, color = TextSecondary
                )
                Text(
                    "${fmtNum(selectedHijri.get(ChronoField.DAY_OF_MONTH).toString(), isBn)} $selMonthName ${fmtNum(selectedHijri.get(ChronoField.YEAR).toString(), isBn)} AH",
                    fontSize = 20.sp, fontWeight = FontWeight.Bold, color = GoldHighlight
                )
                if (selFestival != null) {
                    Surface(color = SurfaceDark, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, OfflineGreen.copy(alpha = 0.6f))) {
                        Column(Modifier.padding(10.dp)) {
                            Text(if (isBn) selFestival.nameBn else selFestival.nameEn, color = OfflineGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(selFestival.descBn, color = TextPrimary, fontSize = 12.sp)
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isBn) "চাঁদ দেখা সমন্বয় (অফসেট):" else "Moon-sighting offset:", fontSize = 11.sp, color = TextSecondary)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedButton(onClick = { scope.launch { prefs.updateHijriOffset(settings.hijriOffsetDays - 1) } }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)) {
                            Text("-১", color = GoldHighlight, fontSize = 11.sp)
                        }
                        Text("${settings.hijriOffsetDays}d", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        OutlinedButton(onClick = { scope.launch { prefs.updateHijriOffset(settings.hijriOffsetDays + 1) } }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)) {
                            Text("+১", color = GoldHighlight, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // 2. Interactive Gregorian + Hijri Month Grid
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(SurfaceDark), border = BorderStroke(1.dp, CardBorder)) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { viewYm = viewYm.minusMonths(1) }) { Icon(Icons.Rounded.ChevronLeft, null, tint = GoldHighlight) }
                    Text(viewYm.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)), fontWeight = FontWeight.Bold, color = GoldHighlight, fontSize = 15.sp)
                    IconButton(onClick = { viewYm = viewYm.plusMonths(1) }) { Icon(Icons.Rounded.ChevronRight, null, tint = GoldHighlight) }
                }
                Row(Modifier.fillMaxWidth()) {
                    listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি").forEach { d ->
                        Text(d, Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (d == "শুক্র") OfflineGreen else TextSecondary)
                    }
                }
                val firstDay = viewYm.atDay(1)
                val startBlank = firstDay.dayOfWeek.value % 7 // Sun=0, Mon=1, ..., Sat=6
                val daysInMonth = viewYm.lengthOfMonth()
                val totalCells = ((startBlank + daysInMonth + 6) / 7) * 7
                for (rowStart in 0 until totalCells step 7) {
                    Row(Modifier.fillMaxWidth()) {
                        for (c in 0 until 7) {
                            val idx = rowStart + c
                            val dayNum = idx - startBlank + 1
                            if (dayNum !in 1..daysInMonth) {
                                Box(Modifier.weight(1f).height(44.dp))
                            } else {
                                val dt = viewYm.atDay(dayNum)
                                val h = HijrahDate.from(dt.plusDays(settings.hijriOffsetDays.toLong()))
                                val hDay = h.get(ChronoField.DAY_OF_MONTH)
                                val isToday = dt == today
                                val isSel = dt == selectedDate
                                val isFri = dt.dayOfWeek == DayOfWeek.FRIDAY
                                val hasFest = festivalFor(h) != null
                                Box(
                                    Modifier.weight(1f).height(44.dp).padding(2.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(when { isSel -> GoldPrimary; isToday -> CardDark; else -> MatteBlack.copy(alpha = 0.35f) })
                                        .clickable { selectedDate = dt },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            fmtNum(dayNum.toString(), isBn),
                                            fontSize = 12.sp,
                                            fontWeight = if (isToday || isSel) FontWeight.Bold else FontWeight.Medium,
                                            color = when { isSel -> MatteBlack; isFri -> OfflineGreen; else -> TextPrimary }
                                        )
                                        Text(
                                            fmtNum(hDay.toString(), isBn),
                                            fontSize = 9.sp,
                                            color = if (isSel) MatteBlack.copy(alpha = 0.75f) else GoldMuted
                                        )
                                    }
                                    if (hasFest) {
                                        Box(Modifier.align(Alignment.TopEnd).padding(3.dp).size(5.dp).clip(CircleShape).background(if (isSel) MatteBlack else OfflineGreen))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Upcoming Islamic Festivals & Special Days List
        Text(if (isBn) "আসন্ন ইসলামিক উৎসব ও বিশেষ দিনসমূহ" else "Upcoming Islamic Festivals & Special Days", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = GoldHighlight)
        Text(if (isBn) "*চাঁদ দেখার ওপর নির্ভর করে তারিখ ১–২ দিন পরিবর্তন হতে পারে।" else "*Dates may shift 1–2 days based on local moon sighting.", fontSize = 10.sp, color = TextSecondary)

        val upcoming = remember(settings.hijriOffsetDays) {
            islamicFestivals.map { f ->
                val g = approxNextGregorian(f, settings.hijriOffsetDays)
                val daysLeft = if (g != null) ChronoUnit.DAYS.between(today, g) else 999L
                Triple(f, g, daysLeft)
            }.sortedBy { it.third }
        }
        upcoming.forEach { (f, g, daysLeft) ->
            val mLbl = if (isBn) hijriMonthsBn[f.hijriMonth] ?: "" else hijriMonthsEn[f.hijriMonth] ?: ""
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, if (daysLeft <= 14L) OfflineGreen.copy(alpha = 0.6f) else CardBorder)) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(if (isBn) f.nameBn else f.nameEn, color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${fmtNum(f.hijriDay.toString(), isBn)} $mLbl" + (if (g != null) " • ${g.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH))}" else ""), color = GoldMuted, fontSize = 11.sp)
                        Text(f.descBn, color = TextSecondary, fontSize = 12.sp, lineHeight = 17.sp)
                    }
                    Surface(color = SurfaceDark, shape = RoundedCornerShape(50), border = BorderStroke(1.dp, OfflineGreen.copy(alpha = 0.5f))) {
                        Text(
                            if (daysLeft == 0L) (if (isBn) "আজ" else "Today") else (if (isBn) "${fmtNum(daysLeft.toString(), true)} দিন" else "${daysLeft}d"),
                            fontSize = 10.sp,
                            color = OfflineGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // 4. Official 2027 Bangladesh Public Holidays
        Spacer(Modifier.height(6.dp))
        Text(
            if (isBn) "২০২৭ সালের সরকারি ছুটি (বাংলাদেশ)" else "2027 Public Holidays (Bangladesh)",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = GoldHighlight
        )
        Text(
            if (isBn) "সূত্র: জনপ্রশাসন মন্ত্রণালয় প্রজ্ঞাপন (০৫ নভেম্বর ২০২৬) • *চাঁদ দেখার ওপর নির্ভরশীল" else "Source: Ministry of Public Administration (05 Nov 2026) • *Subject to moon sighting",
            fontSize = 10.sp,
            color = TextSecondary
        )
        bdHolidays2027.forEach { h ->
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(CardDark),
                border = BorderStroke(1.dp, if (h.isMoonDependent) GoldPrimary.copy(alpha = 0.4f) else CardBorder)
            ) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(if (isBn) h.nameBn else h.nameEn, color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("${h.dateLabel} (${h.dayOfWeekBn})", color = TextPrimary, fontSize = 11.sp)
                    }
                    Surface(color = SurfaceDark, shape = RoundedCornerShape(50), border = BorderStroke(1.dp, CardBorder)) {
                        Text(h.typeBn, fontSize = 9.sp, color = if (h.isMoonDependent) OfflineGreen else TextSecondary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }
        }
        Text(
            if (isBn) "ঐচ্ছিক মুসলিম ছুটি ২০২৭ (সর্বোচ্চ ৩টি)" else "Optional Muslim Holidays 2027 (max 3/year)",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = GoldMuted
        )
        bdOptionalMuslimHolidays2027.forEach { h ->
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(SurfaceDark),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(if (isBn) h.nameBn else h.nameEn, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Text("${h.dateLabel} • ${h.dayOfWeekBn}", color = TextSecondary, fontSize = 10.sp)
                    }
                    Text(if (isBn) "ঐচ্ছিক" else "Optional", fontSize = 10.sp, color = GoldMuted)
                }
            }
        }
    }
}
