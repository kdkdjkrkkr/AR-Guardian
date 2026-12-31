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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdurrahman.arguardian.data.GuardianSettings
import com.abdurrahman.arguardian.data.SavingEntry
import com.abdurrahman.arguardian.data.SavingsStore
import com.abdurrahman.arguardian.ui.filterNumInput
import com.abdurrahman.arguardian.ui.fmtNum
import com.abdurrahman.arguardian.ui.parseBnDouble
import com.abdurrahman.arguardian.ui.theme.*
import java.time.LocalDate

@Composable
fun SavingsTrackerScreen(settings: GuardianSettings, isBn: Boolean) {
    val ctx = LocalContext.current
    val store = remember { SavingsStore(ctx) }
    var refreshKey by remember { mutableIntStateOf(0) }

    val entries = remember(refreshKey) { store.getEntries() }
    val totalSaved = remember(entries) { entries.sumOf { it.amount } }
    val savedDays = remember(entries) { entries.map { it.date }.toSet().size }
    val goal = remember(refreshKey) { store.getGoal() }
    val cur = settings.currencySymbol

    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf(LocalDate.now().toString()) }
    var editingId by remember { mutableStateOf<Long?>(null) }
    var showGoalDialog by remember { mutableStateOf(false) }

    val dayProgress = (savedDays / 365f).coerceIn(0f, 1f)
    val goalProgress = if (goal > 0) (totalSaved / goal).toFloat().coerceIn(0f, 1f) else 0f

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Summary Card
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(CardDark),
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(if (isBn) "মোট জমানো টাকা" else "Total Saved", fontSize = 11.sp, color = TextSecondary)
                        Text(
                            "$cur${fmtNum("%.0f".format(totalSaved), isBn)}",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = OfflineGreen
                        )
                    }
                    OutlinedButton(onClick = { showGoalDialog = true }) {
                        Text(
                            if (isBn) "লক্ষ্য: $cur${fmtNum("%.0f".format(goal), true)}" else "Goal: $cur${"%.0f".format(goal)}",
                            fontSize = 11.sp,
                            color = GoldHighlight
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isBn) "৩৬৫ দিনের অগ্রগতি" else "365-Day Progress", fontSize = 11.sp, color = TextSecondary)
                        Text(
                            if (isBn) "${fmtNum(savedDays.toString(), true)} / ৩৬৫ দিন" else "$savedDays / 365 days",
                            fontSize = 11.sp,
                            color = GoldHighlight,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { dayProgress },
                        color = GoldPrimary,
                        trackColor = CardBorder,
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isBn) "টাকার লক্ষ্যের অগ্রগতি" else "Amount Goal Progress", fontSize = 11.sp, color = TextSecondary)
                        Text(
                            "${fmtNum((goalProgress * 100).toInt().toString(), isBn)}%",
                            fontSize = 11.sp,
                            color = OfflineGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { goalProgress },
                        color = OfflineGreen,
                        trackColor = CardBorder,
                        modifier = Modifier.fillMaxWidth().height(6.dp)
                    )
                }
            }
        }

        // Add / Edit Entry Card
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(SurfaceDark),
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    if (editingId != null) {
                        if (isBn) "হিসাব পরিবর্তন করুন" else "Edit Entry"
                    } else {
                        if (isBn) "আজকের জমানো টাকা যোগ করুন" else "Add Daily Saving"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldHighlight
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dateText,
                        onValueChange = { dateText = it.take(10) },
                        label = { Text(if (isBn) "তারিখ (YYYY-MM-DD)" else "Date", fontSize = 10.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = filterNumInput(it, true, 12) },
                        label = { Text(if (isBn) "টাকা ($cur)" else "Amount ($cur)", fontSize = 10.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text(if (isBn) "নোট (ঐচ্ছিক)" else "Note (optional)", fontSize = 10.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val amt = parseBnDouble(amountText)
                            if (amt > 0 && dateText.isNotBlank()) {
                                store.addOrUpdateEntry(dateText.trim(), amt, noteText, editingId)
                                amountText = ""
                                noteText = ""
                                dateText = LocalDate.now().toString()
                                editingId = null
                                refreshKey++
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnPrimaryColor),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            if (editingId != null) (if (isBn) "আপডেট করুন" else "Update") else (if (isBn) "জমা হিসেবে লিখুন" else "Save Entry"),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (editingId != null) {
                        OutlinedButton(onClick = {
                            editingId = null
                            amountText = ""
                            noteText = ""
                            dateText = LocalDate.now().toString()
                        }) {
                            Text(if (isBn) "বাতিল" else "Cancel", color = TextSecondary)
                        }
                    }
                }
                // Quick preset amounts
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(20, 50, 100, 500).forEach { q ->
                        AssistChip(
                            onClick = { amountText = q.toString() },
                            label = { Text("+$cur${fmtNum(q.toString(), isBn)}", fontSize = 10.sp) }
                        )
                    }
                }
            }
        }

        // History List
        Text(
            if (isBn) "জমানোর ইতিহাস (${fmtNum(entries.size.toString(), true)}টি এন্ট্রি)" else "Savings History (${entries.size} entries)",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = GoldHighlight
        )

        if (entries.isEmpty()) {
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(CardDark),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Text(
                    if (isBn) "এখনো কোনো হিসাব যোগ করা হয়নি। প্রতিদিন অল্প অল্প করে জমানো শুরু করুন—ইনশাআল্লাহ বছর শেষে ভালো একটি অঙ্ক জমা হবে।" else "No entries yet. Start saving a little every day!",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(14.dp)
                )
            }
        } else {
            entries.forEach { e: SavingEntry ->
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(CardDark),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(e.date, fontSize = 11.sp, color = GoldMuted, fontWeight = FontWeight.SemiBold)
                            if (e.note.isNotBlank()) {
                                Text(e.note, fontSize = 12.sp, color = TextPrimary)
                            }
                        }
                        Text(
                            "+$cur${fmtNum("%.0f".format(e.amount), isBn)}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = OfflineGreen
                        )
                        IconButton(onClick = {
                            editingId = e.id
                            dateText = e.date
                            amountText = "%.0f".format(e.amount)
                            noteText = e.note
                        }) {
                            Icon(Icons.Rounded.Edit, null, tint = GoldHighlight, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = {
                            store.deleteEntry(e.id)
                            refreshKey++
                        }) {
                            Icon(Icons.Rounded.Delete, null, tint = DangerRed, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        Text(
            if (isBn) "নোট: এটি আপনার ব্যক্তিগত হিসাব রাখার অফলাইন টুল; এখানে আসল টাকা জমা বা লেনদেন হয় না।" else "Note: Offline tracking tool only; no real money is deposited or transferred.",
            fontSize = 10.sp,
            color = TextSecondary
        )
    }

    if (showGoalDialog) {
        var gText by remember { mutableStateOf("%.0f".format(goal)) }
        AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            containerColor = SurfaceDark,
            title = { Text(if (isBn) "বার্ষিক সঞ্চয়ের লক্ষ্য নির্ধারণ করুন" else "Set Annual Savings Goal", color = GoldHighlight, fontSize = 16.sp) },
            text = {
                OutlinedTextField(
                    value = gText,
                    onValueChange = { gText = filterNumInput(it, true, 12) },
                    label = { Text(if (isBn) "লক্ষ্য ($cur)" else "Goal ($cur)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val v = parseBnDouble(gText)
                        if (v > 0) {
                            store.setGoal(v)
                            refreshKey++
                        }
                        showGoalDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnPrimaryColor)
                ) {
                    Text(if (isBn) "সেভ" else "Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoalDialog = false }) {
                    Text(if (isBn) "বাতিল" else "Cancel", color = TextSecondary)
                }
            }
        )
    }
}
