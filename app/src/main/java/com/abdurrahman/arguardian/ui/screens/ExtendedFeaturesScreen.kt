package com.abdurrahman.arguardian.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.abdurrahman.arguardian.data.*
import com.abdurrahman.arguardian.ui.filterNumInput
import com.abdurrahman.arguardian.ui.fmtNum
import com.abdurrahman.arguardian.ui.parseBnDouble
import com.abdurrahman.arguardian.ui.theme.*
import com.abdurrahman.arguardian.util.MasterStore
import com.abdurrahman.arguardian.util.PrayerMath
import kotlinx.coroutines.delay
import java.io.File
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.*

@Composable
fun ExtendedFeaturesScreen(settings: GuardianSettings, isBn: Boolean) {
    var tab by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                if (isBn) "নামাজ ও রমজান" else "Salah/Ramadan",
                if (isBn) "কুরআন ও স্টাডি" else "Quran Study",
                if (isBn) "দোয়া ও ফিকহ" else "Dua/Fiqh",
                if (isBn) "পরিবার ও শিক্ষা" else "Family/Learn",
                if (isBn) "ভিজ্যুয়াল ও টুলস" else "Tools/Art"
            ).forEachIndexed { idx, lbl ->
                FilterChip(
                    selected = tab == idx,
                    onClick = { tab = idx },
                    label = { Text(lbl, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = MatteBlack)
                )
            }
        }
        when (tab) {
            0 -> SalahRamadanExtrasTab(settings, isBn)
            1 -> QuranStudyExtrasTab(settings, isBn)
            2 -> DuaFiqhExtrasTab(settings, isBn)
            3 -> FamilyLearnExtrasTab(isBn)
            4 -> VisualAndToolsExtrasTab(settings, isBn)
        }
    }
}

@Composable
private fun SalahRamadanExtrasTab(settings: GuardianSettings, isBn: Boolean) {
    val sch = remember(settings.latitude, settings.longitude, settings.calcMethod, settings.hanafiAsr) {
        PrayerMath.calculate(LocalDate.now(), settings.latitude, settings.longitude, settings.calcMethod, settings.hanafiAsr)
    }
    val fmt = remember { DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH) }
    val ishraq = remember(sch.sunrise) { sch.sunrise.plusMinutes(15) }
    val duha = remember(sch.sunrise) { sch.sunrise.plusMinutes(45) }
    val awwabin = remember(sch.maghrib) { sch.maghrib.plusMinutes(20) }
    val nightMinutes = remember(sch.maghrib, sch.fajr) {
        val m = sch.maghrib.toSecondOfDay() / 60
        val f = sch.fajr.toSecondOfDay() / 60
        ((f + 1440 - m) % 1440)
    }
    val tahajjudStart = remember(sch.maghrib, nightMinutes) { sch.maghrib.plusMinutes((nightMinutes * 2 / 3).toLong()) }

    val today = LocalDate.now()
    val isSunnahFastDay = today.dayOfWeek == DayOfWeek.MONDAY || today.dayOfWeek == DayOfWeek.THURSDAY
    val isFriday = today.dayOfWeek == DayOfWeek.FRIDAY

    // Golden Extra Prayer Times
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (isBn) "নফল নামাজের বিশেষ সময়সূচি" else "Voluntary Prayer Times", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("তাহাজ্জুদ (শেষ তৃতীয়াংশ): ${fmtNum(tahajjudStart.format(fmt), isBn)}", color = OfflineGreen, fontSize = 12.sp)
            Text("ইশরাক: ${fmtNum(ishraq.format(fmt), isBn)} • চাশত (দুহা): ${fmtNum(duha.format(fmt), isBn)}", color = TextPrimary, fontSize = 12.sp)
            Text("আওয়াবীন: ${fmtNum(awwabin.format(fmt), isBn)}", color = TextPrimary, fontSize = 12.sp)
            if (isFriday) Text("আজ পবিত্র জুমুআ! সূরা কাহফ ও বেশি বেশি দরূদ শরীফ পড়ুন।", color = GoldHighlight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            if (isSunnahFastDay) Text("আজ সোম/বৃহস্পতি—সুন্নাত রোজার বরকতময় দিন!", color = OfflineGreen, fontSize = 11.sp)
        }
    }

    // Custom Masjid Iqamah Countdown
    var iqamahMin by remember { mutableIntStateOf(15) }
    var running by remember { mutableStateOf(false) }
    var secLeft by remember { mutableIntStateOf(15 * 60) }
    LaunchedEffect(running) {
        if (running) {
            while (secLeft > 0 && running) { delay(1000L); secLeft-- }
            running = false
        }
    }
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(SurfaceDark), border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (isBn) "কাস্টম মসজিদ ইকামাহ কাউন্টডাউন" else "Masjid Iqamah Countdown", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(fmtNum("%02d:%02d".format(secLeft / 60, secLeft % 60), isBn), color = OfflineGreen, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(10, 15, 20).forEach { m ->
                    FilterChip(iqamahMin == m, { iqamahMin = m; running = false; secLeft = m * 60 }, { Text(fmtNum("${m}মি", isBn), fontSize = 10.sp) })
                }
                Button(onClick = { running = !running }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack)) {
                    Text(if (running) (if (isBn) "থামান" else "Pause") else (if (isBn) "শুরু" else "Start"), fontSize = 11.sp)
                }
            }
        }
    }

    // Travel Mode (Auto Qasr >78 km checker)
    var distStr by remember { mutableStateOf("") }
    val km = parseBnDouble(distStr)
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (isBn) "ট্রাভেল মোড (৭৮ কি.মি. কসর চেকার)" else "Travel Mode (Qasr >78 km)", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            OutlinedTextField(distStr, { distStr = filterNumInput(it, true) }, label = { Text(if (isBn) "সফরের দূরত্ব (কি.মি.)" else "Distance (km)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            if (km > 0) {
                Text(
                    if (km >= 78.0) "হানাফি মতে কসর প্রযোজ্য! যোহর, আসর ও ইশার ফরজ ২ রাকাত পড়ুন (ইমামের পেছনে হলে পূর্ণ ৪ রাকাত)।"
                    else "৭৮ কি.মি.-এর কম—মুকিম হিসেবে পূর্ণ নামাজ আদায় করুন।",
                    color = if (km >= 78.0) OfflineGreen else TextSecondary, fontSize = 11.sp
                )
            }
        }
    }

    // Ramadan Last 10 Nights + Bangabda Note
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(if (isBn) "রমজান ও শেষ ১০ রাতের গাইড" else "Ramadan Last 10 Nights", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("সেহরির শেষ (ফজর): ${fmtNum(sch.fajr.format(fmt), isBn)} • ইফতার (মাগরিব): ${fmtNum(sch.maghrib.format(fmt), isBn)}", color = OfflineGreen, fontSize = 11.sp)
            ramadanLast10Guide.forEach { Text("• $it", color = TextPrimary, fontSize = 11.sp, lineHeight = 16.sp) }
            Spacer(Modifier.height(4.dp))
            Text("বঙ্গাব্দ (বাংলা সন) সহায়ক: বাংলা তারিখ ও হিজরি চাঁদের দশা ক্যালেন্ডার ট্যাবে সমন্বিত আছে।", color = TextSecondary, fontSize = 10.sp)
        }
    }

    // Fajr Wake Guard Challenge
    var wakeDone by remember { mutableStateOf(false) }
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(SurfaceDark), border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (isBn) "ফজর ওয়েক গার্ড চ্যালেঞ্জ" else "Fajr Wake Guard", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(if (wakeDone) "আলহামদুলিল্লাহ! ফজরের জন্য প্রস্তুত—অজু করে নিন।" else "ঘুম তাড়াতে কনফার্ম করুন: ৫ + ৭ = ১২?", color = if (wakeDone) OfflineGreen else TextPrimary, fontSize = 11.sp)
            if (!wakeDone) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("১০", "১১", "১২").forEach { ans ->
                        OutlinedButton(onClick = { if (ans == "১২") wakeDone = true }) { Text(ans, color = GoldHighlight, fontSize = 11.sp) }
                    }
                }
            }
        }
    }

    // Per-Prayer Unique Motivation Notes
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(if (isBn) "প্রতি ওয়াক্তের অনুপ্রেরণা" else "Prayer Motivations", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            prayerMotivations.forEach { (p, msg) -> Text("$p: $msg", color = TextSecondary, fontSize = 11.sp, lineHeight = 16.sp) }
        }
    }
}

@Composable
private fun QuranStudyExtrasTab(settings: GuardianSettings, isBn: Boolean) {
    var showBedside by remember { mutableStateOf(false) }
    var speed by remember { mutableStateOf("1×") }
    var sleepMin by remember { mutableIntStateOf(0) }

    // Smart Resume Banner
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(GoldPrimary.copy(alpha = 0.14f)), border = BorderStroke(1.dp, GoldPrimary)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(if (isBn) "স্মার্ট রিজিউম (শেষ পড়া)" else "Smart Resume", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("সূরা #${fmtNum(settings.lastReadSurah.toString(), isBn)}, আয়াত ${fmtNum(settings.lastReadAyah.toString(), isBn)}", color = TextPrimary, fontSize = 12.sp)
            }
            Button(onClick = { showBedside = true }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack)) {
                Text(if (isBn) "বেডসাইড ঘড়ি" else "Bedside", fontSize = 11.sp)
            }
        }
    }

    // Audio Speed & Sleep Timer Controls
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (isBn) "অডিও প্লেব্যাক স্পিড ও স্লিপ টাইমার" else "Audio Speed & Sleep Timer", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("0.75×", "1×", "1.25×").forEach { sp -> FilterChip(speed == sp, { speed = sp }, { Text(sp, fontSize = 10.sp) }) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(0, 15, 30, 60).forEach { m -> FilterChip(sleepMin == m, { sleepMin = m }, { Text(if (m == 0) "বন্ধ" else fmtNum("${m}মি", isBn), fontSize = 10.sp) }) }
            }
        }
    }

    // Topic-Based Quran Ayahs
    Text(if (isBn) "বিষয়ভিত্তিক কুরআনের আয়াত" else "Topic-Based Ayahs", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    topicAyahs.forEach { a ->
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("${a.topic} • ${a.ref}", color = GoldPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(a.arabic, color = GoldHighlight, fontSize = 16.sp, lineHeight = 26.sp)
                Text(a.meaningBn, color = TextPrimary, fontSize = 12.sp)
            }
        }
    }

    // Top Quranic Words
    Text(if (isBn) "কুরআনের গুরুত্বপূর্ণ শব্দভান্ডার" else "Key Quranic Words", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    quranWords100.chunked(2).forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            row.forEach { w ->
                Card(Modifier.weight(1f), colors = CardDefaults.cardColors(SurfaceDark), border = BorderStroke(1.dp, CardBorder)) {
                    Column(Modifier.padding(10.dp)) {
                        Text(w.ar, color = GoldHighlight, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("${w.pronBn}: ${w.meaningBn}", color = TextSecondary, fontSize = 10.sp)
                    }
                }
            }
        }
    }

    // Science/Ethics & Surah Virtues
    Text(if (isBn) "বিজ্ঞান, নৈতিকতা ও সূরার ফজিলত" else "Science, Ethics & Surah Virtues", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    scienceEthicsAyahs.forEach { a ->
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
            Column(Modifier.padding(10.dp)) { Text("${a.topic} (${a.ref})", color = OfflineGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold); Text(a.meaningBn, color = TextPrimary, fontSize = 12.sp) }
        }
    }
    surahVirtues.forEach { v ->
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(SurfaceDark), border = BorderStroke(1.dp, CardBorder)) {
            Column(Modifier.padding(10.dp)) { Text("${v.surah} • ${v.ref}", color = GoldHighlight, fontSize = 11.sp, fontWeight = FontWeight.Bold); Text(v.virtueBn, color = TextSecondary, fontSize = 11.sp) }
        }
    }

    if (showBedside) Dialog({ showBedside = false }, DialogProperties(usePlatformDefaultWidth = false)) {
        var now by remember { mutableStateOf(LocalTime.now()) }
        LaunchedEffect(Unit) { while (true) { now = LocalTime.now(); delay(1000L) } }
        Box(Modifier.fillMaxSize().background(MatteBlack).clickable { showBedside = false }, contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(fmtNum(now.format(DateTimeFormatter.ofPattern("hh:mm", Locale.ENGLISH)), isBn), color = GoldHighlight, fontSize = 64.sp, fontWeight = FontWeight.Bold)
                Text("أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ", color = GoldPrimary, fontSize = 20.sp, textAlign = TextAlign.Center)
                Text("জেনে রাখো, আল্লাহর স্মরণেই অন্তর প্রশান্ত হয় (রাদ ১৩:২৮)", color = TextSecondary, fontSize = 12.sp, textAlign = TextAlign.Center)
                Text(if (isBn) "বন্ধ করতে স্ক্রিনে ট্যাপ করুন" else "Tap anywhere to close", color = OfflineGreen, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun DuaFiqhExtrasTab(settings: GuardianSettings, isBn: Boolean) {
    val ctx = LocalContext.current
    val sp = remember { ctx.getSharedPreferences("sakinah_v5_duas", Context.MODE_PRIVATE) }
    var myDuaInput by remember { mutableStateOf("") }
    var myDuas by remember { mutableStateOf(sp.getString("list", "") ?: "") }
    var fitrMembers by remember { mutableStateOf("1") }
    var fitrRate by remember { mutableStateOf("110") }
    var showTasbih by remember { mutableStateOf(false) }
    var flipped by remember { mutableStateOf(false) }

    // Interactive Rakat-Doubt Flowchart
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f))) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (isBn) "রাকাত-সন্দেহ ও মাসবুক ফ্লোচার্ট" else "Rakat Doubt Helper", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            rakatDoubtSteps.forEach { (q, a) ->
                Text("• $q", color = GoldPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("  ↳ $a", color = TextPrimary, fontSize = 11.sp)
            }
        }
    }

    // Sadaqatul Fitr Calculator
    val fTotal = parseBnDouble(fitrMembers, 1.0) * parseBnDouble(fitrRate, 0.0)
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (isBn) "সদকাতুল ফিতর হিসাব" else "Sadaqatul Fitr Calculator", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(fitrMembers, { fitrMembers = filterNumInput(it, false, 3) }, label = { Text(if (isBn) "সদস্য" else "Members") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(fitrRate, { fitrRate = filterNumInput(it, true, 6) }, label = { Text(if (isBn) "জনপ্রতি (${settings.currencySymbol})" else "Rate") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            Text("মোট ফিতরা: ${settings.currencySymbol}${fmtNum("%.0f".format(fTotal), isBn)} (বর্তমান সরকারি/ইসলামিক ফাউন্ডেশন নির্ধারিত হার যাচাই করুন)", color = OfflineGreen, fontSize = 11.sp)
        }
    }

    // Flip-Reveal Hadith Card + Eye-free Fullscreen Tasbih
    Card(Modifier.fillMaxWidth().clickable { flipped = !flipped }, colors = CardDefaults.cardColors(SurfaceDark), border = BorderStroke(1.dp, GoldPrimary)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (isBn) "ফ্লিপ-রিভিল হাদিস (ট্যাপ করুন)" else "Flip-Reveal Hadith", color = GoldPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(if (!flipped) "সর্বোত্তম মানুষ কে?" else "সর্বোত্তম মানুষ সে, যে মানুষের সবচেয়ে বেশি উপকার করে। (মু'জামুল আওসাত / সহিহুল জামি)", color = GoldHighlight, fontSize = 13.sp)
        }
    }
    Button(onClick = { showTasbih = true }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack), modifier = Modifier.fillMaxWidth()) {
        Text(if (isBn) "চোখ-বন্ধ ফুলস্ক্রিন তাসবিহ চালু করুন" else "Open Fullscreen Eye-Free Tasbih")
    }

    // Custom My Dua List & Sadaqah Jariyah Parents Dua
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (isBn) "আমার ব্যক্তিগত দোয়া ও সদকায়ে জারিয়া লিস্ট" else "My Personal Dua List", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("মা-বাবার জন্য: رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا", color = OfflineGreen, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(myDuaInput, { myDuaInput = it }, placeholder = { Text(if (isBn) "নিজের দোয়া লিখুন..." else "Add personal dua...") }, singleLine = true, modifier = Modifier.weight(1f))
                Button(onClick = {
                    if (myDuaInput.isNotBlank()) {
                        myDuas = if (myDuas.isBlank()) myDuaInput.trim() else "$myDuas\n• ${myDuaInput.trim()}"
                        sp.edit().putString("list", myDuas).apply()
                        myDuaInput = ""
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack)) { Text("যোগ") }
            }
            if (myDuas.isNotBlank()) Text("• $myDuas", color = TextPrimary, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }

    if (showTasbih) Dialog({ showTasbih = false }, DialogProperties(usePlatformDefaultWidth = false)) {
        var cnt by remember { mutableIntStateOf(0) }
        Box(Modifier.fillMaxSize().background(MatteBlack).clickable { cnt++ }, contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(fmtNum(cnt.toString(), isBn), color = GoldHighlight, fontSize = 72.sp, fontWeight = FontWeight.Bold)
                Text(if (isBn) "যেকোনো জায়গায় ট্যাপ করুন (+১)" else "Tap anywhere (+1)", color = TextSecondary, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { cnt = 0 }) { Text("রিসেট", color = GoldHighlight) }
                    Button(onClick = { showTasbih = false }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack)) { Text("বন্ধ") }
                }
            }
        }
    }
}

@Composable
private fun FamilyLearnExtrasTab(isBn: Boolean) {
    var wKey by remember { mutableStateOf(emptySet<Int>()) }
    var fcIdx by remember { mutableIntStateOf(0) }
    var fcOpen by remember { mutableStateOf(false) }

    // Tajweed Basics
    Text(if (isBn) "তাজবীদের মৌলিক নিয়ম" else "Tajweed Basics", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    tajweedCards.forEach { (title, desc) ->
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
            Column(Modifier.padding(10.dp)) { Text(title, color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp); Text(desc, color = TextPrimary, fontSize = 11.sp) }
        }
    }

    // Wudu Learning Checklist
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(if (isBn) "ধাপে ধাপে অজু শেখার চেকলিস্ট" else "Wudu Step-by-Step", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            wuduChecklist.forEachIndexed { idx, step ->
                val done = idx in wKey
                Row(Modifier.fillMaxWidth().clickable { wKey = if (done) wKey - idx else wKey + idx }, verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(done, { wKey = if (it) wKey + idx else wKey - idx })
                    Text(step, color = if (done) OfflineGreen else TextPrimary, fontSize = 12.sp)
                }
            }
        }
    }

    // Flashcards QA
    val fc = flashcardsQA[fcIdx]
    Card(Modifier.fillMaxWidth().clickable { fcOpen = !fcOpen }, colors = CardDefaults.cardColors(SurfaceDark), border = BorderStroke(1.dp, GoldPrimary)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (isBn) "প্রশ্নোত্তর ফ্ল্যাশকার্ড (ট্যাপে উত্তর)" else "Q&A Flashcard", color = GoldPrimary, fontSize = 11.sp)
            Text(fc.q, color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            if (fcOpen) Text("উত্তর: ${fc.a}", color = OfflineGreen, fontSize = 12.sp)
            TextButton(onClick = { fcIdx = (fcIdx + 1) % flashcardsQA.size; fcOpen = false }) { Text("পরের কার্ড →", color = GoldHighlight, fontSize = 11.sp) }
        }
    }

    // Digital Detox & Family Monthly Target
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(if (isBn) "ফ্যামিলি টার্গেট ও রাত ১১টার ডিজিটাল ডিটক্স" else "Family Target & Digital Detox", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text("• রাত ১১:০০টার পর অপ্রয়োজনীয় স্ক্রিন বন্ধ করে সূরা মুলক পড়ে ঘুমান।", color = TextPrimary, fontSize = 11.sp)
            Text("• পরিবারের মাসিক লক্ষ্য: প্রতিদিন অন্তত ১ পৃষ্ঠা কুরআন, ১টি হাদিস ও ৫ ওয়াক্ত নামাজ।", color = TextSecondary, fontSize = 11.sp)
        }
    }
}

private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
    return r * 2 * asin(sqrt(a))
}

@Composable
private fun VisualAndToolsExtrasTab(settings: GuardianSettings, isBn: Boolean) {
    val ctx = LocalContext.current
    val store = remember { MasterStore(ctx) }
    val distMakkah = remember(settings.latitude, settings.longitude) { haversineKm(settings.latitude, settings.longitude, 21.4225, 39.8262) }
    val distMadinah = remember(settings.latitude, settings.longitude) { haversineKm(settings.latitude, settings.longitude, 24.4672, 39.6112) }
    val distAqsa = remember(settings.latitude, settings.longitude) { haversineKm(settings.latitude, settings.longitude, 31.7767, 35.2345) }

    PolishShowcaseSection(settings, isBn)
    // Golden Sun-Progress Arc
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))) {
        Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (isBn) "গোল্ডেন সান-প্রগ্রেস আর্ক" else "Golden Sun-Progress Arc", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            val progress = remember {
                val nowMin = LocalTime.now().hour * 60 + LocalTime.now().minute
                ((nowMin - 360) / 720f).coerceIn(0f, 1f)
            }
            Canvas(Modifier.fillMaxWidth().height(90.dp)) {
                val w = size.width * 0.72f
                val left = (size.width - w) / 2f
                drawArc(CardBorder, 180f, 180f, false, Offset(left, 16f), Size(w, 140f), style = Stroke(10f, cap = StrokeCap.Round))
                drawArc(GoldPrimary, 180f, 180f * progress, false, Offset(left, 16f), Size(w, 140f), style = Stroke(10f, cap = StrokeCap.Round))
            }
            Text("দিন-রাতের প্রশান্ত ছন্দ • ${settings.locationLabel}", color = TextSecondary, fontSize = 10.sp)
        }
    }

    // Real Distance Lines to Makkah, Madinah & Al-Aqsa
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(if (isBn) "পবিত্র ৩ মসজিদের দূরত্ব (আপনার অবস্থান থেকে)" else "Distances to 3 Sacred Masjids", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("কাবা শরীফ (মক্কা): ${fmtNum("%.0f".format(distMakkah), isBn)} কি.মি.", color = OfflineGreen, fontSize = 12.sp)
            Text("মসজিদে নববী (মদিনা): ${fmtNum("%.0f".format(distMadinah), isBn)} কি.মি.", color = TextPrimary, fontSize = 12.sp)
            Text("মসজিদুল আকসা (জেরুজালেম): ${fmtNum("%.0f".format(distAqsa), isBn)} কি.মি.", color = TextPrimary, fontSize = 12.sp)
        }
    }

    // Digital Garden & Progress Summary
    val doneJuz = store.completedJuzCount()
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(SurfaceDark), border = BorderStroke(1.dp, OfflineGreen.copy(alpha = 0.45f))) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(if (isBn) "ডিজিটাল গার্ডেন ও ইবাদত প্রগ্রেস" else "Digital Garden Progress", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("খতম অগ্রগতি: ${fmtNum("$doneJuz/30", isBn)} পারা • আজকের ইস্তিগফার: ${fmtNum(store.getIstighfarToday().toString(), isBn)}×", color = OfflineGreen, fontSize = 12.sp)
            Text("মোট সদকা: ${settings.currencySymbol}${fmtNum("%.0f".format(store.getSadaqahTotal()), isBn)} • কুইজ সেরা স্কোর: ${fmtNum(store.getQuizBest().toString(), isBn)}", color = TextSecondary, fontSize = 11.sp)
        }
    }

    // Royal Greeting Card & Offline Share SAKINAH Button
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = {
            val txt = "জুমুআ / ঈদ / রমজান মোবারক!\n\n“আল্লাহ মুমিনদের অন্তরে সাকীনাহ (প্রশান্তি) নাযিল করেন।” — সূরা ফাতহ ৪৮:৪\n\n— SAKINAH (سَكِينَة)"
            try { ctx.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, txt), "Share Greeting")) } catch (_: Exception) {}
        }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack)) {
            Text(if (isBn) "গ্রিটিং শেয়ার" else "Greeting", fontSize = 11.sp)
        }
        OutlinedButton(onClick = {
            val shareTxt = "SAKINAH (سَكِينَة) — ইলম, ইবাদত ও জীবনের প্রশান্ত সঙ্গী (বিজ্ঞাপনমুক্ত, অফলাইন কুরআন ও আজান অ্যাপ)।"
            try { ctx.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, shareTxt), "Share SAKINAH")) } catch (_: Exception) {}
        }, modifier = Modifier.weight(1f)) {
            Text(if (isBn) "SAKINAH শেয়ার" else "Share App", color = GoldHighlight, fontSize = 11.sp)
        }
    }

    // Printable Salah Rakat Summary + Credits
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(if (isBn) "এক নজরে ৫ ওয়াক্তের রাকাত চার্ট" else "Salah Rakat Chart", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text("ফজর: ২ সুন্নাত + ২ ফরজ\nযোহর: ৪ সুন্নাত + ৪ ফরজ + ২ সুন্নাত + ২ নফল\nআসর: ৪ সুন্নাত (গায়রে মুয়াক্কাদা) + ৪ ফরজ\nমাগরিব: ৩ ফরজ + ২ সুন্নাত + ২ নফল\nইশা: ৪ সুন্নাত + ৪ ফরজ + ২ সুন্নাত + ৩ বিতর + ২ নফল", color = TextPrimary, fontSize = 11.sp, lineHeight = 17.sp)
        }
    }
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(SurfaceDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f))) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("SAKINAH (سَكِينَة) • v6.0", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("ইলম, ইবাদত ও জীবনের প্রশান্ত সঙ্গী। বিজ্ঞাপনমুক্ত, প্রাইভেসি-বান্ধব ও পরিবার/বন্ধুদের সাথে শেয়ারযোগ্য।", color = TextSecondary, fontSize = 11.sp)
        }
    }
}
