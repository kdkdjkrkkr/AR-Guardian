package com.abdurrahman.arguardian.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdurrahman.arguardian.data.GuardianDatabase
import com.abdurrahman.arguardian.data.all114Surahs
import com.abdurrahman.arguardian.data.curatedLibraryEntries
import com.abdurrahman.arguardian.ui.fmtNum
import com.abdurrahman.arguardian.ui.theme.*

@Composable
fun LibraryScreen(db: GuardianDatabase, isBn: Boolean) {
    var subTab by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }
    var bmKey by remember { mutableIntStateOf(0) }
    val bookmarks = remember(bmKey) { db.getBookmarks() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(subTab == 0, { subTab = 0 }, { Text(if (isBn) "আজকার ও দোয়া" else "Adhkar", fontSize = 11.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = MatteBlack))
            FilterChip(subTab == 1, { subTab = 1 }, { Text(if (isBn) "১১৪ সূরা" else "114 Surahs", fontSize = 11.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = MatteBlack))
            FilterChip(subTab == 2, { subTab = 2 }, { Text(if (isBn) "সোর্স" else "Sources", fontSize = 11.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = MatteBlack))
        }
        if (subTab != 2) {
            OutlinedTextField(search, { search = it }, placeholder = { Text(if (isBn) "খুঁজুন..." else "Search offline...") }, leadingIcon = { Icon(Icons.Rounded.Search, null, tint = GoldPrimary) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
        when (subTab) {
            0 -> curatedLibraryEntries.filter { search.isBlank() || it.titleBn.contains(search, true) || it.titleEn.contains(search, true) || it.translationBn.contains(search, true) || it.translationEn.contains(search, true) }.forEach { e ->
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.25f))) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${e.sourceType} • ${e.category}", fontSize = 10.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
                            Text("×${fmtNum(e.repeat.toString(), isBn)}", fontSize = 10.sp, color = OfflineGreen)
                        }
                        Text(if (isBn) e.titleBn else e.titleEn, fontWeight = FontWeight.Bold, color = GoldHighlight, fontSize = 14.sp)
                        Text(e.arabic, fontSize = 20.sp, lineHeight = 32.sp, color = TextPrimary, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                        Text(if (isBn) e.translationBn else e.translationEn, fontSize = 13.sp, color = TextSecondary, lineHeight = 19.sp)
                        Text(e.reference, fontSize = 11.sp, color = GoldMuted)
                    }
                }
            }
            1 -> all114Surahs.filter { search.isBlank() || it.nameEn.contains(search, true) || it.nameAr.contains(search) || it.number.toString() == search.trim() }.forEach { s ->
                val bm = s.number in bookmarks
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = SurfaceDark), border = BorderStroke(1.dp, if (bm) GoldPrimary else CardBorder)) {
                    Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(fmtNum(s.number.toString(), isBn), color = GoldPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.width(34.dp))
                        Column(Modifier.weight(1f)) { Text(s.nameEn, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp); Text("${s.type} • ${fmtNum(s.ayahs.toString(), isBn)} Ayahs", color = TextSecondary, fontSize = 11.sp) }
                        Text(s.nameAr, color = GoldHighlight, fontSize = 18.sp)
                        IconButton(onClick = { db.toggleBookmark(s.number); bmKey++ }) { Icon(if (bm) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, null, tint = if (bm) GoldPrimary else TextSecondary) }
                    }
                }
            }
            2 -> Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = CardDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f))) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (isBn) "ডেটা সোর্স ও লাইসেন্স নীতি" else "Data Sources & Licensing", fontWeight = FontWeight.Bold, color = GoldHighlight, fontSize = 15.sp)
                    val info = if (isBn) {
                        """
                        • কুরআন: Tanzil v1.1 (CC BY 3.0) — অপরিবর্তিত আরবি (tanzil.net)
                        • অনুবাদ: QuranEnc.com — অনুবাদক ও ভার্সন ক্রেডিটসহ
                        • হাদিস: Sunnah.com অফলাইন ডাম্প দেয় না; কোনো স্ক্র্যাপিং নেই
                        • কঠোর নীতি: কোনো বানানো হাদিস বা ফতোয়া নেই।
                        """.trimIndent()
                    } else {
                        """
                        • Quran: Tanzil v1.1 (CC BY 3.0) — unmodified Arabic (tanzil.net)
                        • Translations: QuranEnc.com — with translator & version credits
                        • Hadith: No official Sunnah.com offline dump; zero scraping
                        • Integrity: Zero fabricated Hadith or fatwas.
                        """.trimIndent()
                    }
                    Text(info, fontSize = 12.sp, lineHeight = 19.sp, color = TextSecondary)
                }
            }
        }
    }
}
