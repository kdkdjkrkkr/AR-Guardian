package com.abdurrahman.arguardian.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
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
import com.abdurrahman.arguardian.ui.filterNumInput
import com.abdurrahman.arguardian.ui.fmtNum
import com.abdurrahman.arguardian.ui.parseBnDouble
import com.abdurrahman.arguardian.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun HubScreen(db: GuardianDatabase, settings: GuardianSettings, isBn: Boolean, onDataChanged: () -> Unit) {
    var subTab by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(subTab == 0, { subTab = 0 }, { Text(if (isBn) "পড়াশোনা" else "Study", fontSize = 11.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = MatteBlack))
            FilterChip(subTab == 1, { subTab = 1 }, { Text("Graphics IT", fontSize = 11.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = MatteBlack))
            FilterChip(subTab == 2, { subTab = 2 }, { Text(if (isBn) "হিসাব" else "Finance", fontSize = 11.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = MatteBlack))
        }
        when (subTab) {
            0 -> StudyTab(db, isBn, onDataChanged)
            1 -> WorkTab(db, settings.currencySymbol, isBn, onDataChanged)
            2 -> FinanceTab(db, settings, isBn)
        }
    }
}

@Composable
private fun StudyTab(db: GuardianDatabase, isBn: Boolean, onDataChanged: () -> Unit) {
    var k by remember { mutableIntStateOf(0) }
    val tasks = remember(k) { db.getStudyTasks() }
    var showAdd by remember { mutableStateOf(false) }
    var running by remember { mutableStateOf(false) }
    var secs by remember { mutableIntStateOf(25 * 60) }
    LaunchedEffect(running) { while (running && secs > 0) { delay(1000L); secs-- }; if (secs == 0) running = false }

    Card(colors = CardDefaults.cardColors(containerColor = CardDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f)), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(if (isBn) "পোমোডোরো ফোকাস" else "Pomodoro", fontSize = 11.sp, color = GoldPrimary)
                Text(fmtNum(String.format("%02d:%02d", secs / 60, secs % 60), isBn), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = GoldHighlight)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { running = !running }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack)) { Text(if (running) (if (isBn) "থামান" else "Pause") else (if (isBn) "শুরু" else "Start")) }
                OutlinedButton(onClick = { running = false; secs = 1500 }) { Text(if (isBn) "রিসেট" else "Reset", color = GoldHighlight) }
            }
        }
    }
    Button(onClick = { showAdd = true }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack), modifier = Modifier.fillMaxWidth()) { Text(if (isBn) "+ পড়ার কাজ / পরীক্ষা" else "+ Add Study Task", fontWeight = FontWeight.Bold) }
    tasks.forEach { t ->
        Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), border = BorderStroke(1.dp, if (t.isDone) OfflineGreen.copy(alpha = 0.5f) else CardBorder), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(t.isDone, { db.saveStudyTask(t.copy(isDone = it, progress = if (it) 100 else 0)); k++; onDataChanged() })
                Column(Modifier.weight(1f)) { Text(t.title, color = TextPrimary, fontWeight = FontWeight.SemiBold); Text("${t.subject} ${t.examDate}", color = GoldPrimary, fontSize = 11.sp) }
                IconButton(onClick = { db.deleteStudyTask(t.id); k++; onDataChanged() }) { Icon(Icons.Rounded.Delete, null, tint = DangerRed, modifier = Modifier.size(18.dp)) }
            }
        }
    }
    if (showAdd) {
        var sub by remember { mutableStateOf("") }; var title by remember { mutableStateOf("") }; var dt by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false }, containerColor = SurfaceDark,
            title = { Text(if (isBn) "নতুন পড়ার টাস্ক" else "New Study Task", color = GoldHighlight) },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { OutlinedTextField(sub, { sub = it }, label = { Text(if (isBn) "বিষয়" else "Subject") }, singleLine = true); OutlinedTextField(title, { title = it }, label = { Text(if (isBn) "কাজ" else "Task") }, singleLine = true); OutlinedTextField(dt, { dt = it }, label = { Text(if (isBn) "তারিখ" else "Date") }, singleLine = true) } },
            confirmButton = { Button(onClick = { if (title.isNotBlank()) { db.saveStudyTask(StudyTaskEntity(subject = sub, title = title, examDate = dt)); k++; onDataChanged(); showAdd = false } }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack)) { Text(if (isBn) "সেভ" else "Save") } },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text(if (isBn) "বাতিল" else "Cancel") } }
        )
    }
}

@Composable
private fun WorkTab(db: GuardianDatabase, cur: String, isBn: Boolean, onDataChanged: () -> Unit) {
    var k by remember { mutableIntStateOf(0) }
    val list = remember(k) { db.getWorkProjects() }
    var showAdd by remember { mutableStateOf(false) }

    Button(onClick = { showAdd = true }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack), modifier = Modifier.fillMaxWidth()) { Text(if (isBn) "+ নতুন Graphics IT প্রজেক্ট" else "+ Add Project", fontWeight = FontWeight.Bold) }
    list.forEach { p ->
        Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.25f)), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(p.title, fontWeight = FontWeight.Bold, color = GoldHighlight, modifier = Modifier.weight(1f))
                    Text("$cur${fmtNum("%.0f".format(p.amount), isBn)}", color = OfflineGreen, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { db.deleteWorkProject(p.id); k++; onDataChanged() }, Modifier.size(26.dp)) { Icon(Icons.Rounded.Delete, null, tint = DangerRed, modifier = Modifier.size(16.dp)) }
                }
                Text("${p.client} • ${p.deadline}", color = TextSecondary, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AssistChip(onClick = { db.saveWorkProject(p.copy(stage = when (p.stage) { "Pending" -> "Active"; "Active" -> "Completed"; "Completed" -> "Delivered"; else -> "Pending" })); k++; onDataChanged() }, label = { Text(p.stage, fontSize = 10.sp) })
                    AssistChip(onClick = { db.saveWorkProject(p.copy(paymentStatus = when (p.paymentStatus) { "Unpaid" -> "Partial"; "Partial" -> "Paid"; else -> "Unpaid" })); k++ }, label = { Text(p.paymentStatus, fontSize = 10.sp) })
                }
            }
        }
    }
    if (showAdd) {
        var t by remember { mutableStateOf("") }; var c by remember { mutableStateOf("") }; var d by remember { mutableStateOf("") }; var a by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false }, containerColor = SurfaceDark,
            title = { Text(if (isBn) "নতুন প্রজেক্ট" else "New Project", color = GoldHighlight) },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { OutlinedTextField(t, { t = it }, label = { Text("Title") }, singleLine = true); OutlinedTextField(c, { c = it }, label = { Text("Client") }, singleLine = true); OutlinedTextField(d, { d = it }, label = { Text("Deadline") }, singleLine = true); OutlinedTextField(a, { a = filterNumInput(it, true) }, label = { Text("Amount ($cur)") }, singleLine = true) } },
            confirmButton = { Button(onClick = { if (t.isNotBlank()) { db.saveWorkProject(WorkProjectEntity(title = t, client = c, deadline = d, amount = parseBnDouble(a), paymentStatus = "Unpaid", stage = "Pending")); k++; onDataChanged(); showAdd = false } }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack)) { Text("Save") } },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun FinanceTab(db: GuardianDatabase, settings: GuardianSettings, isBn: Boolean) {
    var k by remember { mutableIntStateOf(0) }
    val all = remember(k) { db.getFinanceTx() }
    val inc = all.filter { it.type == "INCOME" }.sumOf { it.amount }
    val exp = all.filter { it.type != "INCOME" }.sumOf { it.amount }
    val cur = settings.currencySymbol
    val pct = if (settings.monthlyBudget > 0) (exp / settings.monthlyBudget).toFloat().coerceIn(0f, 1f) else 0f
    var type by remember { mutableStateOf("EXPENSE") }; var title by remember { mutableStateOf("") }; var amt by remember { mutableStateOf("") }

    Card(colors = CardDefaults.cardColors(containerColor = CardDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f)), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column { Text(if (isBn) "আয়" else "Income", fontSize = 11.sp, color = TextSecondary); Text("$cur${fmtNum("%.0f".format(inc), isBn)}", color = OfflineGreen, fontWeight = FontWeight.Bold) }
                Column { Text(if (isBn) "খরচ" else "Expense", fontSize = 11.sp, color = TextSecondary); Text("$cur${fmtNum("%.0f".format(exp), isBn)}", color = DangerRed, fontWeight = FontWeight.Bold) }
                Column { Text(if (isBn) "ব্যালেন্স" else "Balance", fontSize = 11.sp, color = TextSecondary); Text("$cur${fmtNum("%.0f".format(inc - exp), isBn)}", color = GoldHighlight, fontWeight = FontWeight.Bold) }
            }
            LinearProgressIndicator(progress = { pct }, color = if (pct > 0.85f) DangerRed else GoldPrimary, trackColor = CardBorder, modifier = Modifier.fillMaxWidth().height(6.dp))
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("EXPENSE" to (if (isBn) "খরচ" else "Expense"), "SHOP" to (if (isBn) "বাজার" else "Shopping"), "INCOME" to (if (isBn) "আয়" else "Income")).forEach { (key, lbl) ->
            FilterChip(type == key, { type = key }, { Text(lbl, fontSize = 11.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = MatteBlack))
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(title, { title = it }, placeholder = { Text(if (isBn) "বিবরণ" else "Item", fontSize = 12.sp) }, singleLine = true, modifier = Modifier.weight(1.4f))
        OutlinedTextField(amt, { amt = filterNumInput(it, true) }, placeholder = { Text(cur, fontSize = 12.sp) }, singleLine = true, modifier = Modifier.weight(0.9f))
        IconButton(onClick = { val v = parseBnDouble(amt); if (title.isNotBlank() && v > 0) { db.saveFinanceTx(FinanceTxEntity(type = type, title = title.trim(), category = type, amount = v)); title = ""; amt = ""; k++ } }) { Icon(Icons.Rounded.AddCircle, null, tint = GoldPrimary, modifier = Modifier.size(34.dp)) }
    }
    all.forEach { tx ->
        Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), border = BorderStroke(1.dp, CardBorder), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (tx.type == "SHOP") Checkbox(tx.isChecked, { db.toggleShopItem(tx.id, it); k++ })
                Column(Modifier.weight(1f)) { Text(tx.title, color = TextPrimary, fontSize = 13.sp); Text(tx.type, color = GoldMuted, fontSize = 10.sp) }
                Text("${if (tx.type == "INCOME") "+" else "-"}$cur${fmtNum("%.0f".format(tx.amount), isBn)}", color = if (tx.type == "INCOME") OfflineGreen else GoldHighlight, fontWeight = FontWeight.Bold)
                IconButton(onClick = { db.deleteFinanceTx(tx.id); k++ }, Modifier.size(26.dp)) { Icon(Icons.Rounded.Delete, null, tint = DangerRed, modifier = Modifier.size(16.dp)) }
            }
        }
    }
}
