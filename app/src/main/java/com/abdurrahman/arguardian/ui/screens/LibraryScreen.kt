package com.abdurrahman.arguardian.ui.screens

import android.content.Intent
import android.net.Uri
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
fun LibraryScreen(
    db: GuardianDatabase,
    settings: GuardianSettings,
    prefs: GuardianPreferences,
    isBn: Boolean
) {
    val ctx = LocalContext.current
    var subTab by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }
    var duaCategory by remember { mutableStateOf("All") }
    var bmKey by remember { mutableIntStateOf(0) }
    val bookmarks = remember(bmKey) { db.getBookmarks() }
    var openSurah by remember { mutableStateOf<SurahInfo?>(null) }
    var expandedMasail by remember { mutableStateOf<Int?>(0) }

    if (openSurah != null) {
        QuranReaderScreen(
            surah = openSurah!!,
            settings = settings,
            prefs = prefs,
            isBn = isBn,
            onSelectSurah = { openSurah = it },
            onBack = { openSurah = null }
        )
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 4 Clean Tabs (Sources moved cleanly to Settings -> About & Licenses)
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                if (isBn) "দোয়া ও আজকার" else "Duas",
                if (isBn) "১১৪ সূরা" else "114 Surahs",
                if (isBn) "মাসলা ও হক" else "Masail & Rights",
                if (isBn) "জ্ঞানভান্ডার" else "Encyclopedia",
                if (isBn) "মাস্টার হাব" else "Master",
                if (isBn) "আরও টুলস" else "More",
                if (isBn) "ফ্রি বই" else "Free Books"
            ).forEachIndexed { idx, lbl ->
                FilterChip(
                    selected = subTab == idx,
                    onClick = { subTab = idx; search = "" },
                    label = { Text(lbl, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldPrimary,
                        selectedLabelColor = MatteBlack
                    )
                )
            }
        }

        if (subTab in 0..2) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text(if (isBn) "খুঁজুন..." else "Search...") },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = GoldPrimary) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        when (subTab) {
            // ===== TAB 0: 40+ DUAS & ADHKAR WITH BENGALI PRONUNCIATION =====
            0 -> {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    duaCategories.forEach { (key, bnLbl) ->
                        FilterChip(
                            selected = duaCategory == key,
                            onClick = { duaCategory = key },
                            label = { Text(if (isBn) bnLbl else key, fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldMuted,
                                selectedLabelColor = MatteBlack
                            )
                        )
                    }
                }
                val filtered = curatedLibraryEntries.filter { e ->
                    (duaCategory == "All" || e.category == duaCategory) &&
                        (search.isBlank() ||
                            e.titleBn.contains(search, true) ||
                            e.titleEn.contains(search, true) ||
                            e.pronunciationBn.contains(search, true) ||
                            e.translationBn.contains(search, true) ||
                            e.translationEn.contains(search, true))
                }
                Text(
                    if (isBn) "মোট ${fmtNum(filtered.size.toString(), true)} টি দোয়া (আরবি, উচ্চারণ ও অর্থসহ)" else "${filtered.size} Duas & Adhkar",
                    fontSize = 11.sp, color = TextSecondary
                )
                filtered.forEach { e ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardDark),
                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.25f))
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(e.category, fontSize = 10.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
                                Text("×${fmtNum(e.repeat.toString(), isBn)}", fontSize = 10.sp, color = OfflineGreen, fontWeight = FontWeight.Bold)
                            }
                            Text(if (isBn) e.titleBn else e.titleEn, fontWeight = FontWeight.Bold, color = GoldHighlight, fontSize = 14.sp)
                            Text(e.arabic, fontSize = 21.sp, lineHeight = 34.sp, color = TextPrimary, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                            Surface(color = SurfaceDark, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(if (isBn) "উচ্চারণ:" else "Pronunciation (BN):", fontSize = 10.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
                                    Text(e.pronunciationBn, fontSize = 13.sp, color = TextPrimary, lineHeight = 19.sp)
                                }
                            }
                            Text(if (isBn) "অর্থ: ${e.translationBn}" else e.translationEn, fontSize = 13.sp, color = TextSecondary, lineHeight = 20.sp)
                            Text(e.reference, fontSize = 11.sp, color = GoldMuted)
                        }
                    }
                }
            }

            // ===== TAB 1: CLICKABLE 114 SURAHS -> QURAN READER =====
            1 -> {
                val lastS = all114Surahs.find { it.number == settings.lastReadSurah }
                if (lastS != null && search.isBlank()) {
                    Card(
                        Modifier.fillMaxWidth().clickable { openSurah = lastS },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(CardDark),
                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f))
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(if (isBn) "সর্বশেষ পঠিত সূরা" else "Last Read Surah", fontSize = 10.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
                                Text("${fmtNum(lastS.number.toString(), isBn)}. ${lastS.nameEn} • ${if (isBn) "আয়াত ${fmtNum(settings.lastReadAyah.toString(), true)}" else "Ayah ${settings.lastReadAyah}"}", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Icon(Icons.Rounded.PlayArrow, null, tint = GoldPrimary)
                        }
                    }
                }
                all114Surahs.filter {
                    search.isBlank() || it.nameEn.contains(search, true) || it.nameAr.contains(search) || it.number.toString() == search.trim()
                }.forEach { s ->
                    val bm = s.number in bookmarks
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { openSurah = s },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                        border = BorderStroke(1.dp, if (bm) GoldPrimary else CardBorder)
                    ) {
                        Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(fmtNum(s.number.toString(), isBn), color = GoldPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.width(34.dp))
                            Column(Modifier.weight(1f)) {
                                Text(s.nameEn, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("${s.type} • ${fmtNum(s.ayahs.toString(), isBn)} ${if (isBn) "আয়াত • পড়তে ট্যাপ করুন" else "Ayahs • Tap to read"}", color = TextSecondary, fontSize = 11.sp)
                            }
                            Text(s.nameAr, color = GoldHighlight, fontSize = 18.sp)
                            IconButton(onClick = { db.toggleBookmark(s.number); bmKey++ }) {
                                Icon(if (bm) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, null, tint = if (bm) GoldPrimary else TextSecondary)
                            }
                        }
                    }
                }
            }

            // ===== TAB 2: NAMAZ MASAIL (দৈনন্দিন নামাজের মাসলা-মাসায়েল) =====
            2 -> {
                val filteredM = (namazMasailList + familyRightsMasail).filter {
                    search.isBlank() ||
                        it.titleBn.contains(search, true) ||
                        it.titleEn.contains(search, true) ||
                        it.detailsBn.contains(search, true) ||
                        it.categoryBn.contains(search, true)
                }
                filteredM.forEachIndexed { idx, m ->
                    val open = expandedMasail == idx
                    Card(
                        Modifier.fillMaxWidth().clickable { expandedMasail = if (open) null else idx },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(CardDark),
                        border = BorderStroke(1.dp, if (open) GoldPrimary.copy(alpha = 0.5f) else CardBorder)
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(m.categoryBn, fontSize = 10.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
                                    Text(if (isBn) m.titleBn else m.titleEn, color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                                Icon(if (open) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null, tint = GoldHighlight)
                            }
                            Text(m.summaryBn, fontSize = 12.sp, color = TextSecondary)
                            if (open) {
                                Surface(color = SurfaceDark, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    Text(if (isBn) m.detailsBn else m.detailsEn, fontSize = 13.sp, color = TextPrimary, lineHeight = 21.sp, modifier = Modifier.padding(12.dp))
                                }
                            }
                        }
                    }
                }
            }

            // ===== TAB 3: ENCYCLOPEDIA (DUROOD, 99 NAMES, HISTORY, RAMADAN/HAJJ, ZAKAT) =====
            3 -> KnowledgeScreen(isBn = isBn, currencySymbol = settings.currencySymbol)

            // ===== TAB 4: FREE ISLAMIC BOOKS & VERIFIED SOURCES =====
            4 -> MasterSuiteScreen(settings, isBn)
            5 -> ExtendedFeaturesScreen(settings, isBn)
            6 -> {
                Text(
                    if (isBn) "ফ্রি ও বৈধ ইসলামিক বইয়ের নির্ভরযোগ্য উৎসসমূহ — পড়তে যেকোনো কার্ডে ট্যাপ করুন:" else "Verified free Islamic reading sources — tap any card to open:",
                    fontSize = 12.sp, color = TextSecondary
                )
                freeIslamicBooks.forEach { b ->
                    Card(
                        Modifier.fillMaxWidth().clickable {
                            try {
                                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(b.url)))
                            } catch (_: Exception) {
                                Toast.makeText(ctx, if (isBn) "ব্রাউজার খোলা যায়নি" else "Could not open browser", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(CardDark),
                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.3f))
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.MenuBook, null, tint = GoldPrimary, modifier = Modifier.size(28.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(b.tagBn, fontSize = 10.sp, color = OfflineGreen, fontWeight = FontWeight.Bold)
                                Text(if (isBn) b.titleBn else b.titleEn, color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(b.descriptionBn, color = TextSecondary, fontSize = 12.sp, lineHeight = 18.sp)
                            }
                            Icon(Icons.Rounded.OpenInNew, null, tint = GoldMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}
