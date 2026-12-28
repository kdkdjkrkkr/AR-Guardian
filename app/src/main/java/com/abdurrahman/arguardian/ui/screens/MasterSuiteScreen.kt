package com.abdurrahman.arguardian.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdurrahman.arguardian.data.*
import com.abdurrahman.arguardian.ui.filterNumInput
import com.abdurrahman.arguardian.ui.fmtNum
import com.abdurrahman.arguardian.ui.parseBnDouble
import com.abdurrahman.arguardian.ui.theme.*
import com.abdurrahman.arguardian.util.MasterStore
import com.abdurrahman.arguardian.util.PrayerMath
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun MasterSuiteScreen(settings: GuardianSettings, isBn: Boolean) {
    val ctx = LocalContext.current
    val store = remember { MasterStore(ctx) }
    var tab by remember { mutableIntStateOf(0) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                if (isBn) "মাসলা ও সিরাত" else "Deep Guide",
                if (isBn) "ইবাদত ট্র্যাকার" else "Worship",
                if (isBn) "পরিবার ও শিক্ষা" else "Learn & Kids",
                if (isBn) "জার্নাল" else "Journal",
                if (isBn) "টুলস ও সার্চ" else "Tools"
            ).forEachIndexed { i, lbl ->
                FilterChip(
                    selected = tab == i,
                    onClick = { tab = i },
                    label = { Text(lbl, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldPrimary,
                        selectedLabelColor = MatteBlack
                    )
                )
            }
        }

        when (tab) {
            0 -> DeepGuideTab(isBn)
            1 -> WorshipTrackerTab(store, isBn)
            2 -> LearnAndKidsTab(store, isBn)
            3 -> JournalTab(store, settings, isBn)
            4 -> ToolsAndSearchTab(settings, isBn)
        }
    }
}

@Composable
private fun DeepGuideTab(isBn: Boolean) {
    var cat by remember { mutableStateOf("ALL") }
    var expanded by remember { mutableStateOf<String?>(deepMasailSeerahHajj.firstOrNull()?.title) }

    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        listOf(
            "ALL" to (if (isBn) "সব" else "All"),
            "MASAIL" to (if (isBn) "মাসলা" else "Masail"),
            "SEERAH" to (if (isBn) "সিরাত" else "Seerah"),
            "HAJJ" to (if (isBn) "হজ" else "Hajj"),
            "UMRAH" to (if (isBn) "ওমরাহ" else "Umrah"),
            "FIQH_EXTRA" to (if (isBn) "পরিবার ও জানাজা" else "Family/Janazah")
        ).forEach { (k, lbl) ->
            FilterChip(
                selected = cat == k,
                onClick = { cat = k },
                label = { Text(lbl, fontSize = 10.sp) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldMuted, selectedLabelColor = MatteBlack)
            )
        }
    }

    val list = if (cat == "ALL") deepMasailSeerahHajj else deepMasailSeerahHajj.filter { it.category == cat }
    list.forEach { item ->
        val isOpen = expanded == item.title
        Card(
            Modifier.fillMaxWidth().clickable { expanded = if (isOpen) null else item.title },
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(CardDark),
            border = BorderStroke(1.dp, if (isOpen) GoldPrimary else CardBorder)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(item.title, color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    Icon(if (isOpen) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null, tint = GoldPrimary)
                }
                Text(item.summary, color = TextSecondary, fontSize = 11.sp, lineHeight = 16.sp)
                if (isOpen) {
                    HorizontalDivider(color = CardBorder)
                    Text(item.details, color = TextPrimary, fontSize = 12.sp, lineHeight = 19.sp)
                    Surface(color = SurfaceDark, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("কুরআন: ${item.quranRef}", color = GoldHighlight, fontSize = 11.sp)
                            Text("হাদিস: ${item.hadithRef}", color = OfflineGreen, fontSize = 11.sp)
                            Text("ইজমা/কিয়াস ও নোট: ${item.ijmaQiyasNote}", color = TextSecondary, fontSize = 10.sp, lineHeight = 15.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorshipTrackerTab(store: MasterStore, isBn: Boolean) {
    var istighfar by remember { mutableIntStateOf(store.getIstighfarToday()) }
    var refreshKey by remember { mutableIntStateOf(0) }
    var breathActive by remember { mutableStateOf(false) }
    var breathSec by remember { mutableIntStateOf(60) }

    LaunchedEffect(breathActive) {
        if (breathActive) {
            breathSec = 60
            while (breathSec > 0 && breathActive) {
                delay(1000L)
                breathSec--
            }
            breathActive = false
        }
    }

    // 100x Daily Istighfar Ring
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))) {
        Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (isBn) "দৈনিক ১০০× ইস্তিগফার (আস্তাগফিরুল্লাহ)" else "Daily 100× Istighfar", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(fmtNum("$istighfar / 100", isBn), color = OfflineGreen, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            LinearProgressIndicator(progress = { (istighfar / 100f).coerceIn(0f, 1f) }, color = GoldPrimary, trackColor = CardBorder, modifier = Modifier.fillMaxWidth().height(7.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { istighfar++; store.setIstighfarToday(istighfar) }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack)) {
                    Text(if (isBn) "পড়েছি (+১)" else "Tap (+1)")
                }
                OutlinedButton(onClick = { istighfar = 0; store.setIstighfarToday(0) }) {
                    Text(if (isBn) "রিসেট" else "Reset", color = GoldHighlight)
                }
            }
        }
    }

    // 60-sec Calm Breathing + Dhikr Focus
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(SurfaceDark), border = BorderStroke(1.dp, CardBorder)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(if (isBn) "৬০ সেকেন্ড প্রশান্তি ও যিকির" else "60-sec Dhikr Focus", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(
                    if (breathActive) (if (isBn) "সুবহানাল্লাহ... বাকি ${fmtNum(breathSec.toString(), true)} সেকেন্ড" else "SubhanAllah... ${breathSec}s left")
                    else (if (isBn) "ধীরে শ্বাস নিন ও মনকে শান্ত করুন" else "Breathe slowly & remember Allah"),
                    color = TextSecondary, fontSize = 11.sp
                )
            }
            Button(onClick = { breathActive = !breathActive }, colors = ButtonDefaults.buttonColors(containerColor = if (breathActive) DangerRed else GoldPrimary, contentColor = MatteBlack)) {
                Text(if (breathActive) (if (isBn) "বন্ধ" else "Stop") else (if (isBn) "শুরু" else "Start"), fontSize = 11.sp)
            }
        }
    }

    // Mood-based Quran & Dua Picker
    var selectedMood by remember { mutableIntStateOf(0) }
    val mood = moodGuides[selectedMood]
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (isBn) "মনের অবস্থা অনুযায়ী কুরআনের বাণী" else "Mood-Based Quran Ayah", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                moodGuides.forEachIndexed { idx, m ->
                    FilterChip(selectedMood == idx, { selectedMood = idx }, { Text(m.moodBn, fontSize = 10.sp) })
                }
            }
            Text(mood.arabic, color = GoldHighlight, fontSize = 18.sp, lineHeight = 28.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Text(mood.meaningBn, color = TextPrimary, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Text(mood.ref, color = OfflineGreen, fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
    }

    // Qaza Namaz Counter
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (isBn) "কাজা নামাজ কাউন্টার (অফলাইন সেভ)" else "Qaza Namaz Counter", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            val prayers = listOf("fajr" to "ফজর", "dhuhr" to "যোহর", "asr" to "আসর", "maghrib" to "মাগরিব", "isha" to "ইশা", "witr" to "বিতর")
            prayers.forEach { (key, bnName) ->
                val count = remember(refreshKey) { store.getQaza(key) }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(bnName, color = TextPrimary, fontSize = 13.sp)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(onClick = { store.setQaza(key, count - 1); refreshKey++ }, Modifier.size(28.dp)) { Icon(Icons.Rounded.RemoveCircleOutline, null, tint = GoldHighlight) }
                        Text(fmtNum(count.toString(), isBn), color = GoldHighlight, fontWeight = FontWeight.Bold, modifier = Modifier.widthIn(min = 24.dp), textAlign = TextAlign.Center)
                        IconButton(onClick = { store.setQaza(key, count + 1); refreshKey++ }, Modifier.size(28.dp)) { Icon(Icons.Rounded.AddCircleOutline, null, tint = OfflineGreen) }
                    }
                }
            }
        }
    }

    // Morning/Evening Adhkar Daily Checklist
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(if (isBn) "সকাল-সন্ধ্যার আজকার চেকলিস্ট" else "Morning & Evening Adhkar", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            morningEveningAdhkar.forEachIndexed { idx, txt ->
                val checked = remember(refreshKey) { store.isAdhkarDone(idx) }
                Row(Modifier.fillMaxWidth().clickable { store.setAdhkarDone(idx, !checked); refreshKey++ }.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked, { store.setAdhkarDone(idx, it); refreshKey++ })
                    Text(txt, color = if (checked) OfflineGreen else TextPrimary, fontSize = 12.sp)
                }
            }
        }
    }

    // 30-Day Quran Khatam Checklist
    val doneJuz = remember(refreshKey) { store.completedJuzCount() }
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("${if (isBn) "৩০ পারা খতম প্ল্যানার" else "30-Juz Khatam Planner"}: ${fmtNum("$doneJuz/30", isBn)}", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            LinearProgressIndicator(progress = { doneJuz / 30f }, color = OfflineGreen, trackColor = CardBorder, modifier = Modifier.fillMaxWidth().height(6.dp))
            juz30List.chunked(6).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { j ->
                        val ok = remember(refreshKey) { store.isJuzDone(j.juz) }
                        Surface(
                            modifier = Modifier.weight(1f).clickable { store.setJuzDone(j.juz, !ok); refreshKey++ },
                            shape = RoundedCornerShape(8.dp),
                            color = if (ok) OfflineGreen.copy(alpha = 0.28f) else SurfaceDark,
                            border = BorderStroke(1.dp, if (ok) OfflineGreen else CardBorder)
                        ) {
                            Text(fmtNum(j.juz.toString(), isBn), color = if (ok) OfflineGreen else TextPrimary, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LearnAndKidsTab(store: MasterStore, isBn: Boolean) {
    var section by remember { mutableIntStateOf(0) }
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(
            if (isBn) "কুইজ" else "Quiz",
            if (isBn) "বাচ্চাদের আরবি" else "Arabic Kids",
            if (isBn) "২৫ নবী" else "25 Prophets",
            if (isBn) "নববীর হাদিস" else "Nawawi Hadith",
            if (isBn) "৩০ পারা" else "30 Juz"
        ).forEachIndexed { idx, lbl ->
            FilterChip(section == idx, { section = idx }, { Text(lbl, fontSize = 10.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldMuted, selectedLabelColor = MatteBlack))
        }
    }

    when (section) {
        0 -> {
            var qIdx by remember { mutableIntStateOf(0) }
            var picked by remember { mutableStateOf<Int?>(null) }
            var score by remember { mutableIntStateOf(0) }
            var best by remember { mutableIntStateOf(store.getQuizBest()) }
            val q = islamicQuizBank[qIdx]
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f))) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("স্কোর: ${fmtNum(score.toString(), isBn)} • সেরা: ${fmtNum(best.toString(), isBn)}", color = OfflineGreen, fontSize = 11.sp)
                    Text(q.question, color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    q.options.forEachIndexed { i, opt ->
                        val isCorrect = i == q.correctIndex
                        val bg = when {
                            picked == null -> SurfaceDark
                            isCorrect -> OfflineGreen.copy(alpha = 0.25f)
                            picked == i -> DangerRed.copy(alpha = 0.25f)
                            else -> SurfaceDark
                        }
                        Surface(
                            Modifier.fillMaxWidth().clickable(enabled = picked == null) {
                                picked = i
                                if (isCorrect) {
                                    score++
                                    store.saveQuizScore(score)
                                    best = store.getQuizBest()
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = bg,
                            border = BorderStroke(1.dp, if (picked != null && isCorrect) OfflineGreen else CardBorder)
                        ) {
                            Text(opt, color = TextPrimary, fontSize = 12.sp, modifier = Modifier.padding(10.dp))
                        }
                    }
                    if (picked != null) {
                        Text(q.explanation, color = TextSecondary, fontSize = 11.sp)
                        Button(onClick = { qIdx = (qIdx + 1) % islamicQuizBank.size; picked = null }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack)) {
                            Text(if (isBn) "পরের প্রশ্ন" else "Next Question")
                        }
                    }
                }
            }
        }
        1 -> {
            var active by remember { mutableStateOf(arabicAlphabetBoard.first()) }
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, GoldPrimary)) {
                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(active.first, color = GoldHighlight, fontSize = 52.sp, fontWeight = FontWeight.Bold)
                    Text(active.second, color = OfflineGreen, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("হরকত: যবর (${active.first}َ) • যের (${active.first}ِ) • পেশ (${active.first}ُ)", color = TextSecondary, fontSize = 12.sp)
                }
            }
            arabicAlphabetBoard.chunked(5).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { pair ->
                        Surface(
                            Modifier.weight(1f).clickable { active = pair },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active == pair) GoldPrimary else SurfaceDark,
                            border = BorderStroke(1.dp, CardBorder)
                        ) {
                            Text(pair.first, color = if (active == pair) MatteBlack else GoldHighlight, fontSize = 22.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 8.dp))
                        }
                    }
                    repeat(5 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        2 -> prophets25.forEach { p ->
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${fmtNum(p.order.toString(), isBn)}. ${p.nameBn}", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("${p.titleBn} — ${p.noteBn}", color = TextSecondary, fontSize = 11.sp)
                    }
                    Text(p.nameAr, color = GoldPrimary, fontSize = 20.sp)
                }
            }
        }
        3 -> nawawiHighlights.forEach { h ->
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(h.title, color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(h.textBn, color = TextPrimary, fontSize = 12.sp, lineHeight = 18.sp)
                    Text("শিক্ষা: ${h.lessonBn}", color = OfflineGreen, fontSize = 11.sp)
                    Text("সূত্র: ${h.sourceRef}", color = TextSecondary, fontSize = 10.sp)
                }
            }
        }
        4 -> juz30List.forEach { j ->
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(SurfaceDark), border = BorderStroke(1.dp, CardBorder)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("পারা ${fmtNum(j.juz.toString(), isBn)} • ${j.nameBn}", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(j.startSurahBn, color = TextSecondary, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun JournalTab(store: MasterStore, settings: GuardianSettings, isBn: Boolean) {
    val ctx = LocalContext.current
    var gratitude by remember { mutableStateOf(store.getGratitude()) }
    var tadabbur by remember { mutableStateOf(store.getTadabbur()) }
    var sadaqahAmt by remember { mutableStateOf("") }
    var sadaqahTotal by remember { mutableDoubleStateOf(store.getSadaqahTotal()) }
    var mKey by remember { mutableIntStateOf(0) }

    val muhasabahItems = listOf(
        "আজ ৫ ওয়াক্ত নামাজ সময়মতো আদায় করেছি",
        "কুরআন তিলাওয়াত ও অর্থ পড়ার চেষ্টা করেছি",
        "কারো সাথে খারাপ ব্যবহার বা গীবত করিনি",
        "মা-বাবা ও পরিবারের খোঁজ নিয়েছি",
        "ঘুমানোর আগে ইস্তিগফার ও সূরা মুলক পড়েছি"
    )

    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (isBn) "আজকের আলহামদুলিল্লাহ জার্নাল" else "Daily Alhamdulillah Journal", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            OutlinedTextField(gratitude, { gratitude = it }, placeholder = { Text(if (isBn) "আজ কোন ৩টি নেয়ামতের জন্য শুকরিয়া?" else "What are you grateful for today?") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            Button(onClick = { store.setGratitude(gratitude); Toast.makeText(ctx, if (isBn) "সেভ হয়েছে!" else "Saved!", Toast.LENGTH_SHORT).show() }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack)) {
                Text(if (isBn) "সেভ করুন" else "Save")
            }
        }
    }

    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(if (isBn) "রাতের মুহাসাবা (আত্মসমালোচনা)" else "Nightly Muhasabah", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            muhasabahItems.forEachIndexed { idx, txt ->
                val done = remember(mKey) { store.isMuhasabahDone(idx) }
                Row(Modifier.fillMaxWidth().clickable { store.setMuhasabahDone(idx, !done); mKey++ }, verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(done, { store.setMuhasabahDone(idx, it); mKey++ })
                    Text(txt, color = if (done) OfflineGreen else TextPrimary, fontSize = 12.sp)
                }
            }
        }
    }

    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("${if (isBn) "ব্যক্তিগত সদকা ট্র্যাকার" else "Private Sadaqah Tracker"}: ${settings.currencySymbol}${fmtNum("%.0f".format(sadaqahTotal), isBn)}", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(sadaqahAmt, { sadaqahAmt = filterNumInput(it, true) }, placeholder = { Text(settings.currencySymbol) }, singleLine = true, modifier = Modifier.weight(1f))
                Button(onClick = {
                    val v = parseBnDouble(sadaqahAmt)
                    if (v > 0) {
                        store.addSadaqah(v)
                        sadaqahTotal = store.getSadaqahTotal()
                        sadaqahAmt = ""
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack)) {
                    Text(if (isBn) "যোগ" else "Add")
                }
            }
        }
    }

    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (isBn) "কুরআন তাদাব্বুর ও খুতবা নোট" else "Tadabbur & Khutbah Notes", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            OutlinedTextField(tadabbur, { tadabbur = it }, placeholder = { Text(if (isBn) "পছন্দের আয়াত, শিক্ষা বা জুমুআর খুতবার নোট লিখুন..." else "Write reflection or Friday Khutbah notes...") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            Button(onClick = { store.setTadabbur(tadabbur); Toast.makeText(ctx, if (isBn) "নোট সেভ হয়েছে!" else "Note saved!", Toast.LENGTH_SHORT).show() }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack)) {
                Text(if (isBn) "নোট সেভ" else "Save Note")
            }
        }
    }
}

@Composable
private fun ToolsAndSearchTab(settings: GuardianSettings, isBn: Boolean) {
    val ctx = LocalContext.current
    var q by remember { mutableStateOf("") }
    var wisdomIdx by remember { mutableIntStateOf(0) }
    var makkahNow by remember { mutableStateOf(LocalDateTime.now(ZoneId.of("Asia/Riyadh"))) }
    LaunchedEffect(Unit) { while (true) { makkahNow = LocalDateTime.now(ZoneId.of("Asia/Riyadh")); delay(1000L) } }

    val sch = remember(settings.latitude, settings.longitude, settings.calcMethod, settings.hanafiAsr) {
        PrayerMath.calculate(LocalDate.now(), settings.latitude, settings.longitude, settings.calcMethod, settings.hanafiAsr)
    }

    // Dual Clock (Local + Makkah) & Extra Prayer Times
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(if (isBn) "মক্কা শরীফ লাইভ সময়" else "Makkah Live Time", color = TextSecondary, fontSize = 11.sp)
                    Text(fmtNum(makkahNow.format(DateTimeFormatter.ofPattern("hh:mm:ss a", Locale.ENGLISH)), isBn), color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(if (isBn) "সূর্যোদয় (ইশরাক +১৫ মি.)" else "Sunrise", color = TextSecondary, fontSize = 11.sp)
                    Text(fmtNum(sch.sunrise.format(DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)), isBn), color = OfflineGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
            Text(
                if (isBn) "নিষিদ্ধ ৩ সময়: সূর্যোদয়ের সময় • ঠিক দ্বিপ্রহর (যাওয়াল) • সূর্যাস্তের সময় (এই সময়ে নফল/ফরজ নিষিদ্ধ)।"
                else "3 Forbidden Times: Sunrise • Solar Noon (Zawal) • Sunset.",
                color = DangerRed, fontSize = 10.sp
            )
        }
    }

    // Salaf Wisdom + Share Card
    val wisdom = salafWisdoms[wisdomIdx % salafWisdoms.size]
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(SurfaceDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.3f))) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (isBn) "আজকের প্রজ্ঞাপূর্ণ বাণী" else "Daily Wisdom", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(wisdom, color = TextPrimary, fontSize = 13.sp, lineHeight = 20.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { wisdomIdx++ }) { Text(if (isBn) "আরেকটি" else "Next", color = GoldHighlight, fontSize = 11.sp) }
                Button(onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "$wisdom\n\n— SAKINAH (سَكِينَة)")
                    }
                    try { ctx.startActivity(Intent.createChooser(send, "Share via")) } catch (_: Exception) {}
                }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack)) {
                    Text(if (isBn) "শেয়ার করুন" else "Share", fontSize = 11.sp)
                }
            }
        }
    }

    // Global Quick Search
    OutlinedTextField(q, { q = it }, placeholder = { Text(if (isBn) "মাসলা, সিরাত, হজ, নবী, হাদিস বা পারা খুঁজুন..." else "Search Masail, Seerah, Prophets, Hadith...") }, leadingIcon = { Icon(Icons.Rounded.Search, null, tint = GoldPrimary) }, singleLine = true, modifier = Modifier.fillMaxWidth())
    if (q.isNotBlank()) {
        val mHits = deepMasailSeerahHajj.filter { it.title.contains(q, true) || it.details.contains(q, true) }
        val pHits = prophets25.filter { it.nameBn.contains(q, true) || it.noteBn.contains(q, true) }
        val hHits = nawawiHighlights.filter { it.title.contains(q, true) || it.textBn.contains(q, true) }
        Text("${fmtNum((mHits.size + pHits.size + hHits.size).toString(), isBn)} টি ফলাফল পাওয়া গেছে", color = OfflineGreen, fontSize = 11.sp)
        mHits.forEach {
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
                Column(Modifier.padding(10.dp)) { Text(it.title, color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 12.sp); Text(it.summary, color = TextSecondary, fontSize = 11.sp) }
            }
        }
        pHits.forEach {
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
                Column(Modifier.padding(10.dp)) { Text("${it.nameBn} (${it.nameAr})", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 12.sp); Text(it.noteBn, color = TextSecondary, fontSize = 11.sp) }
            }
        }
        hHits.forEach {
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
                Column(Modifier.padding(10.dp)) { Text(it.title, color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 12.sp); Text(it.lessonBn, color = TextSecondary, fontSize = 11.sp) }
            }
        }
    }
}
