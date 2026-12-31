package com.abdurrahman.arguardian.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdurrahman.arguardian.data.*
import com.abdurrahman.arguardian.ui.fmtNum
import com.abdurrahman.arguardian.ui.theme.*

@Composable
fun KhutbahScreen(isBn: Boolean) {
    val ctx = LocalContext.current
    var subTab by remember { mutableIntStateOf(0) }
    var activeTalk by remember { mutableStateOf<SermonTalk?>(null) }
    var activeKhutbah by remember { mutableStateOf<KhutbahEntry?>(null) }
    var shortMode by remember { mutableStateOf(false) }
    var selectedTheme by remember { mutableStateOf("সব") }
    var verseSearch by remember { mutableStateOf("") }

    fun copyText(label: String, text: String) {
        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(ctx, if (isBn) "কপি করা হয়েছে!" else "Copied!", Toast.LENGTH_SHORT).show()
    }

    // Detail View: Full Ready-to-Read Talk (বয়ান / ওয়াজ / বক্তৃতা)
    if (activeTalk != null) {
        val t = activeTalk!!
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = { activeTalk = null }) {
                    Icon(Icons.Rounded.ArrowBack, null, tint = GoldHighlight)
                }
                Column(Modifier.weight(1f)) {
                    Text(if (isBn) t.titleBn else t.titleEn, color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(t.durationLabelBn, color = OfflineGreen, fontSize = 11.sp)
                }
                IconButton(onClick = {
                    val full = "${t.titleBn}\n\n${t.introBn}\n\nকুরআন:\n${t.quranEvidenceBn}\n\nহাদিস:\n${t.hadithEvidenceBn}\n\nমূল আলোচনা:\n${t.contextAndPointsBn}\n\nআমল:\n${t.practicalActionBn}\n\nদোয়া:\n${t.closingDuaBn}\n\nসূত্র: ${t.references}"
                    copyText(t.titleBn, full)
                }) {
                    Icon(Icons.Rounded.ContentCopy, null, tint = GoldPrimary)
                }
            }

            TalkSectionCard(if (isBn) "ভূমিকা (শুরু করার জন্য)" else "Opening", t.introBn)
            TalkSectionCard(if (isBn) "কুরআনের দলিল" else "Quran Evidence", t.quranEvidenceBn)
            TalkSectionCard(if (isBn) "সহীহ হাদিসের দলিল" else "Hadith Evidence", t.hadithEvidenceBn)
            TalkSectionCard(if (isBn) "মূল আলোচনা ও প্রেক্ষাপট" else "Core Discussion & Context", t.contextAndPointsBn)
            TalkSectionCard(if (isBn) "বাস্তব জীবনের আমল ও করণীয়" else "Practical Takeaways", t.practicalActionBn)
            TalkSectionCard(if (isBn) "সমাপ্তি ও দোয়া" else "Closing Dua", t.closingDuaBn)

            Text(
                (if (isBn) "প্রামাণিক সূত্র: " else "References: ") + t.references,
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
        return
    }

    // Detail View: Khutbah (সংক্ষিপ্ত / পূর্ণ আরবি + বাংলা উচ্চারণ + অর্থ)
    if (activeKhutbah != null) {
        val k = activeKhutbah!!
        val ar = if (shortMode) k.shortArabic else k.fullArabic
        val pr = if (shortMode) k.shortPronunciationBn else k.fullPronunciationBn
        val bn = if (shortMode) k.shortMeaningBn else k.fullMeaningBn
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = { activeKhutbah = null }) {
                    Icon(Icons.Rounded.ArrowBack, null, tint = GoldHighlight)
                }
                Column(Modifier.weight(1f)) {
                    Text(if (isBn) k.titleBn else k.titleEn, color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(k.reference, color = TextSecondary, fontSize = 11.sp)
                }
                IconButton(onClick = { copyText(k.titleBn, "$ar\n\nউচ্চারণ:\n$pr\n\nঅর্থ:\n$bn") }) {
                    Icon(Icons.Rounded.ContentCopy, null, tint = GoldPrimary)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = shortMode,
                    onClick = { shortMode = true },
                    label = { Text(if (isBn) "সংক্ষিপ্ত খুতবা" else "Short", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = OnPrimaryColor)
                )
                FilterChip(
                    selected = !shortMode,
                    onClick = { shortMode = false },
                    label = { Text(if (isBn) "বিস্তারিত খুতবা" else "Extended", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = OnPrimaryColor)
                )
            }

            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(CardDark),
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (isBn) "মূল আরবি খুতবা" else "Arabic Text", fontSize = 11.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
                    Text(ar, fontSize = 21.sp, lineHeight = 36.sp, color = TextPrimary, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                }
            }

            TalkSectionCard(if (isBn) "বাংলা উচ্চারণ" else "Bengali Pronunciation", pr)
            TalkSectionCard(if (isBn) "বাংলা অনুবাদ ও অর্থ" else "Bengali Meaning", bn)
            if (k.noteBn.isNotBlank()) {
                TalkSectionCard(if (isBn) "গুরুত্বপূর্ণ নোট ও তাহকীক" else "Note", k.noteBn)
            }
        }
        return
    }

    // Main Khutbah Hub
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            if (isBn) "খুতবা, বয়ান ও বিষয়ভিত্তিক কুরআন" else "Khutbah, Talks & Thematic Quran",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = GoldHighlight
        )
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                if (isBn) "বিবাহের খুতবা" else "Nikah",
                if (isBn) "জুমার ও ঈদের খুতবা" else "Jumu'ah/Eid",
                if (isBn) "জুমার বয়ান" else "Bayan",
                if (isBn) "ওয়াজ" else "Waz",
                if (isBn) "বক্তৃতা" else "Speeches",
                if (isBn) "বিষয়ভিত্তিক আয়াত" else "Verses"
            ).forEachIndexed { idx, lbl ->
                FilterChip(
                    selected = subTab == idx,
                    onClick = { subTab = idx },
                    label = { Text(lbl, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = OnPrimaryColor)
                )
            }
        }

        when (subTab) {
            0 -> {
                val list = khutbahEntries.filter { it.category == "nikah" }
                list.forEach { k ->
                    KhutbahListCard(k, isBn) { activeKhutbah = k }
                }
            }
            1 -> {
                val list = khutbahEntries.filter { it.category == "jummah" || it.category == "eid" }
                list.forEach { k ->
                    KhutbahListCard(k, isBn) { activeKhutbah = k }
                }
            }
            2 -> {
                sermonTalks.filter { it.type == "bayan" }.forEach { t ->
                    TalkListCard(t, isBn) { activeTalk = t }
                }
            }
            3 -> {
                sermonTalks.filter { it.type == "waz" }.forEach { t ->
                    TalkListCard(t, isBn) { activeTalk = t }
                }
            }
            4 -> {
                sermonTalks.filter { it.type == "speech" }.forEach { t ->
                    TalkListCard(t, isBn) { activeTalk = t }
                }
            }
            5 -> {
                val themes = listOf("সব") + thematicVerses.map { it.themeBn }.distinct()
                OutlinedTextField(
                    value = verseSearch,
                    onValueChange = { verseSearch = it },
                    placeholder = { Text(if (isBn) "বিষয় বা শব্দ দিয়ে আয়াত খুঁজুন..." else "Search verses...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = GoldPrimary) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    themes.forEach { th ->
                        FilterChip(
                            selected = selectedTheme == th,
                            onClick = { selectedTheme = th },
                            label = { Text(th, fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldMuted, selectedLabelColor = OnPrimaryColor)
                        )
                    }
                }
                val filtered = thematicVerses.filter { v ->
                    (selectedTheme == "সব" || v.themeBn == selectedTheme) &&
                        (verseSearch.isBlank() || v.translationBn.contains(verseSearch, true) || v.themeBn.contains(verseSearch, true) || v.reference.contains(verseSearch, true))
                }
                Text(
                    if (isBn) "মোট ${fmtNum(filtered.size.toString(), true)} টি যাচাইকৃত আয়াত" else "${filtered.size} verified verses",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
                filtered.forEach { v ->
                    Card(
                        Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(CardDark),
                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.3f))
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(v.themeBn, fontSize = 10.sp, color = OfflineGreen, fontWeight = FontWeight.Bold)
                                Text(v.reference, fontSize = 10.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
                            }
                            Text(v.arabic, fontSize = 20.sp, lineHeight = 34.sp, color = TextPrimary, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                            Text(v.translationBn, fontSize = 13.sp, lineHeight = 20.sp, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KhutbahListCard(k: KhutbahEntry, isBn: Boolean, onClick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(CardDark),
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f))
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(color = GoldPrimary.copy(alpha = 0.14f), shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Rounded.RecordVoiceOver, null, tint = GoldPrimary, modifier = Modifier.padding(10.dp).size(22.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(if (isBn) k.titleBn else k.titleEn, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = GoldHighlight)
                Text(if (isBn) "সংক্ষিপ্ত ও বিস্তারিত • আরবি, বাংলা উচ্চারণ ও অর্থ" else "Short & Full • Arabic + BN", fontSize = 11.sp, color = OfflineGreen)
                Text(k.reference, fontSize = 10.sp, color = TextSecondary)
            }
            Icon(Icons.Rounded.ChevronRight, null, tint = GoldHighlight)
        }
    }
}

@Composable
private fun TalkListCard(t: SermonTalk, isBn: Boolean, onClick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(CardDark),
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f))
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(color = OfflineGreen.copy(alpha = 0.14f), shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Rounded.Article, null, tint = OfflineGreen, modifier = Modifier.padding(10.dp).size(22.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(if (isBn) t.titleBn else t.titleEn, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = GoldHighlight)
                Text(t.durationLabelBn, fontSize = 11.sp, color = OfflineGreen)
                Text(t.references, fontSize = 10.sp, color = TextSecondary)
            }
            Icon(Icons.Rounded.ChevronRight, null, tint = GoldHighlight)
        }
    }
}

@Composable
private fun TalkSectionCard(title: String, body: String) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(SurfaceDark),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, fontSize = 11.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
            Text(body, fontSize = 13.sp, color = TextPrimary, lineHeight = 21.sp)
        }
    }
}
