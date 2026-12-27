package com.abdurrahman.arguardian.ui.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdurrahman.arguardian.data.*
import com.abdurrahman.arguardian.ui.fmtNum
import com.abdurrahman.arguardian.ui.theme.*

@Composable
fun KnowledgeScreen(isBn: Boolean, currencySymbol: String) {
    var kTab by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }
    var openHistory by remember { mutableStateOf<Int?>(0) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                if (isBn) "দরুদ" else "Durood",
                if (isBn) "৯৯ নাম" else "99 Names",
                if (isBn) "ইতিহাস ও সীরাত" else "History",
                if (isBn) "রমজান ও হজ" else "Ramadan/Hajj",
                if (isBn) "যাকাত হিসাব" else "Zakat"
            ).forEachIndexed { idx, lbl ->
                FilterChip(
                    selected = kTab == idx,
                    onClick = { kTab = idx; search = "" },
                    label = { Text(lbl, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = MatteBlack)
                )
            }
        }

        if (kTab == 1) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text(if (isBn) "আল্লাহর নাম খুঁজুন..." else "Search 99 names...") },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = GoldPrimary) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        when (kTab) {
            // 0: Durood & Salawat
            0 -> duroodEntries.forEach { e ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f))) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (isBn) e.titleBn else e.titleEn, color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(e.arabic, fontSize = 21.sp, lineHeight = 34.sp, color = TextPrimary, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                        Surface(color = SurfaceDark, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(10.dp)) {
                                Text(if (isBn) "উচ্চারণ:" else "Pronunciation (BN):", fontSize = 10.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
                                Text(e.pronunciationBn, fontSize = 13.sp, color = TextPrimary, lineHeight = 19.sp)
                            }
                        }
                        Text(if (isBn) "অর্থ: ${e.translationBn}" else e.translationEn, fontSize = 13.sp, color = TextSecondary, lineHeight = 20.sp)
                        Text(e.reference, fontSize = 11.sp, color = GoldMuted)
                    }
                }
            }

            // 1: 99 Names of Allah (Asma ul Husna)
            1 -> {
                val filtered = asmaUlHusna99.filter {
                    search.isBlank() ||
                        it.pronBn.contains(search, true) ||
                        it.meaningBn.contains(search, true) ||
                        it.meaningEn.contains(search, true) ||
                        it.number.toString() == search.trim()
                }
                filtered.forEach { n ->
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(SurfaceDark), border = BorderStroke(1.dp, CardBorder)) {
                        Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(fmtNum(n.number.toString(), isBn), color = GoldPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.width(34.dp))
                            Column(Modifier.weight(1f)) {
                                Text(n.pronBn, color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(if (isBn) n.meaningBn else n.meaningEn, color = TextSecondary, fontSize = 12.sp)
                            }
                            Text(n.arabic, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 2: Islamic History & Seerah
            2 -> islamicHistoryEntries.forEachIndexed { idx, h ->
                val open = openHistory == idx
                Card(
                    Modifier.fillMaxWidth().clickable { openHistory = if (open) null else idx },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(CardDark),
                    border = BorderStroke(1.dp, if (open) GoldPrimary.copy(alpha = 0.5f) else CardBorder)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(h.categoryBn, fontSize = 10.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
                                Text(if (isBn) h.titleBn else h.titleEn, color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Icon(if (open) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null, tint = GoldHighlight)
                        }
                        Text(h.summaryBn, color = TextSecondary, fontSize = 12.sp)
                        if (open) {
                            Surface(color = SurfaceDark, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(h.detailsBn, color = TextPrimary, fontSize = 13.sp, lineHeight = 20.sp)
                                    Text(h.sourceNote, color = GoldMuted, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }

            // 3: Ramadan & Hajj / Umrah Guide
            3 -> ramadanHajjEntries.forEach { h ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f))) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(h.categoryBn, fontSize = 10.sp, color = OfflineGreen, fontWeight = FontWeight.Bold)
                        Text(if (isBn) h.titleBn else h.titleEn, color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(h.detailsBn, color = TextPrimary, fontSize = 13.sp, lineHeight = 20.sp)
                        Text(h.sourceNote, color = GoldMuted, fontSize = 11.sp)
                    }
                }
            }

            // 4: Zakat Calculator (2.5%)
            4 -> ZakatCalculatorCard(isBn, currencySymbol)
        }
    }
}

@Composable
private fun ZakatCalculatorCard(isBn: Boolean, currencySymbol: String) {
    var cash by remember { mutableStateOf("") }
    var goldSilver by remember { mutableStateOf("") }
    var business by remember { mutableStateOf("") }
    var debt by remember { mutableStateOf("") }

    val totalAssets = (cash.toDoubleOrNull() ?: 0.0) + (goldSilver.toDoubleOrNull() ?: 0.0) + (business.toDoubleOrNull() ?: 0.0)
    val netZakatable = (totalAssets - (debt.toDoubleOrNull() ?: 0.0)).coerceAtLeast(0.0)
    val zakatDue = netZakatable * 0.025

    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(if (isBn) "যাকাত ক্যালকুলেটর (২.৫%)" else "Zakat Calculator (2.5%)", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = GoldHighlight)
            Text(
                if (isBn) "১ বছর নিসাব পরিমাণ সম্পদ থাকলে তার ২.৫% যাকাত ফরজ। (বর্তমান বাজারদর অনুযায়ী নিসাব স্থানীয় আলেমের কাছ থেকে নিশ্চিত করে নিন।)" else "2.5% of net zakatable wealth held for one lunar year above Nisab.",
                fontSize = 11.sp, color = TextSecondary
            )
            OutlinedTextField(cash, { cash = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text(if (isBn) "নগদ টাকা ও ব্যাংক ব্যালেন্স ($currencySymbol)" else "Cash & Bank ($currencySymbol)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(goldSilver, { goldSilver = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text(if (isBn) "স্বর্ণ ও রূপা (বর্তমান মূল্য $currencySymbol)" else "Gold & Silver value ($currencySymbol)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(business, { business = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text(if (isBn) "ব্যবসায়িক পণ্য / বিনিয়োগ ($currencySymbol)" else "Business Assets ($currencySymbol)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(debt, { debt = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text(if (isBn) "ঋণ / দেয় টাকা বাদ দিন ($currencySymbol)" else "Debts / Liabilities ($currencySymbol)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Surface(color = SurfaceDark, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, OfflineGreen.copy(alpha = 0.6f)), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${if (isBn) "মোট যাকাতযোগ্য সম্পদ" else "Net Zakatable"}: $currencySymbol${fmtNum("%.0f".format(netZakatable), isBn)}", color = TextSecondary, fontSize = 12.sp)
                    Text("${if (isBn) "প্রদেয় যাকাত (২.৫%)" else "Zakat Due (2.5%)"}: $currencySymbol${fmtNum("%.0f".format(zakatDue), isBn)}", color = OfflineGreen, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
