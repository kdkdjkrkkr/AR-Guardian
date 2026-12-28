package com.abdurrahman.arguardian.ui.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdurrahman.arguardian.data.*
import com.abdurrahman.arguardian.ui.fmtNum
import com.abdurrahman.arguardian.ui.theme.*

@Composable
fun QuranHubScreen(
    db: GuardianDatabase,
    settings: GuardianSettings,
    prefs: GuardianPreferences,
    isBn: Boolean,
    openSurah: SurahInfo?,
    onSelectSurah: (SurahInfo?) -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) } // 0 = 114 Surahs, 1 = Bookmarks, 2 = 100 Words
    var search by remember { mutableStateOf("") }
    var bmKey by remember { mutableIntStateOf(0) }
    val bookmarks = remember(bmKey) { db.getBookmarks() }

    if (openSurah != null) {
        QuranReaderScreen(
            surah = openSurah,
            settings = settings,
            prefs = prefs,
            isBn = isBn,
            onSelectSurah = { onSelectSurah(it) },
            onBack = { onSelectSurah(null) }
        )
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
                if (isBn) "১১৪ সূরা" else "114 Surahs",
                if (isBn) "বুকমার্ক" else "Bookmarks",
                if (isBn) "১০০ শব্দ" else "100 Words"
            ).forEachIndexed { idx, lbl ->
                FilterChip(
                    selected = subTab == idx,
                    onClick = { subTab = idx; search = "" },
                    label = { Text(lbl, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = OnPrimaryColor)
                )
            }
        }

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text(if (isBn) "সূরা বা শব্দ খুঁজুন..." else "Search Surah or word...") },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = GoldPrimary) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (subTab == 2) {
            val words = quranWords100.filter {
                search.isBlank() || it.ar.contains(search) || it.meaningBn.contains(search, true)
            }
            Text(
                if (isBn) "কুরআনের সর্বাধিক ব্যবহৃত ${fmtNum(words.size.toString(), true)}টি শব্দ" else "${words.size} common Quranic words",
                fontSize = 11.sp,
                color = TextSecondary
            )
            words.forEach { w ->
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(SurfaceDark),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(w.meaningBn, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            Text(w.pronBn, fontSize = 11.sp, color = TextSecondary)
                        }
                        Text(w.ar, fontSize = 22.sp, color = GoldHighlight, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            val lastS = all114Surahs.find { it.number == settings.lastReadSurah }
            if (lastS != null && search.isBlank() && subTab == 0) {
                Card(
                    Modifier.fillMaxWidth().clickable { onSelectSurah(lastS) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(CardDark),
                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f))
                ) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(if (isBn) "সর্বশেষ পঠিত সূরা (৩-মোড রিডার)" else "Last Read Surah (3-Mode Reader)", fontSize = 10.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
                            Text("${fmtNum(lastS.number.toString(), isBn)}. ${lastS.nameEn} • ${if (isBn) "আয়াত ${fmtNum(settings.lastReadAyah.toString(), true)}" else "Ayah ${settings.lastReadAyah}"}", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Icon(Icons.Rounded.PlayArrow, null, tint = GoldPrimary)
                    }
                }
            }

            val list = all114Surahs.filter {
                (subTab == 0 || it.number in bookmarks) &&
                    (search.isBlank() || it.nameEn.contains(search, true) || it.nameAr.contains(search) || it.number.toString() == search.trim())
            }
            if (list.isEmpty()) {
                Text(if (isBn) "কোনো সূরা পাওয়া যায়নি।" else "No Surahs found.", fontSize = 13.sp, color = TextSecondary, modifier = Modifier.padding(16.dp))
            } else {
                list.forEach { s ->
                    val bm = s.number in bookmarks
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onSelectSurah(s) },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(SurfaceDark),
                        border = BorderStroke(1.dp, if (bm) GoldPrimary else CardBorder)
                    ) {
                        Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(fmtNum(s.number.toString(), isBn), color = GoldPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.width(34.dp))
                            Column(Modifier.weight(1f)) {
                                Text(s.nameEn, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("${s.type} • ${fmtNum(s.ayahs.toString(), isBn)} ${if (isBn) "আয়াত" else "Ayahs"}", color = TextSecondary, fontSize = 11.sp)
                            }
                            Text(s.nameAr, color = GoldHighlight, fontSize = 18.sp)
                            IconButton(onClick = { db.toggleBookmark(s.number); bmKey++ }) {
                                Icon(if (bm) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, null, tint = if (bm) GoldPrimary else TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}
