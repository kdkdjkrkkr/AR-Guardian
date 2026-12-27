package com.abdurrahman.arguardian.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdurrahman.arguardian.data.*
import com.abdurrahman.arguardian.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun NotesVaultScreen(db: GuardianDatabase, vaultDb: VaultDatabase, isBn: Boolean, onDataChanged: () -> Unit) {
    var subTab by remember { mutableIntStateOf(0) }
    val context = LocalContext.current

    DisposableEffect(subTab) {
        val act = context as? Activity
        if (subTab == 1) act?.window?.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        else { act?.window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE); vaultDb.lock() }
        onDispose { act?.window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = subTab == 0, onClick = { subTab = 0 }, label = { Text(if (isBn) "স্মার্ট নোট" else "Smart Notes") }, leadingIcon = { Icon(Icons.Rounded.EditNote, null, Modifier.size(18.dp)) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = MatteBlack))
            FilterChip(selected = subTab == 1, onClick = { subTab = 1 }, label = { Text(if (isBn) "প্রাইভেট ভল্ট" else "Private Vault") }, leadingIcon = { Icon(Icons.Rounded.Lock, null, Modifier.size(18.dp)) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = MatteBlack))
        }
        if (subTab == 0) SmartNotesTab(db, isBn, onDataChanged) else PrivateVaultTab(vaultDb, isBn)
    }
}

@Composable
private fun SmartNotesTab(db: GuardianDatabase, isBn: Boolean, onDataChanged: () -> Unit) {
    var search by remember { mutableStateOf("") }
    var selectedFolder by remember { mutableStateOf("All") }
    var refreshKey by remember { mutableIntStateOf(0) }
    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }
    val folders = remember(refreshKey) { listOf("All") + db.getFolders() }
    val notes = remember(search, selectedFolder, refreshKey) { db.getNotes(search, selectedFolder) }

    OutlinedTextField(value = search, onValueChange = { search = it }, placeholder = { Text(if (isBn) "নোট খুঁজুন..." else "Search notes...") }, leadingIcon = { Icon(Icons.Rounded.Search, null, tint = GoldPrimary) }, singleLine = true, modifier = Modifier.fillMaxWidth())
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(folders) { f -> FilterChip(selected = selectedFolder == f, onClick = { selectedFolder = f }, label = { Text(f, fontSize = 12.sp) }) }
    }
    Button(onClick = { editingNote = NoteEntity(title = "", body = "", folder = "General") }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack), modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.Rounded.Add, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp))
        Text(if (isBn) "নতুন নোট যোগ করুন" else "Add New Note", fontWeight = FontWeight.Bold)
    }
    if (notes.isEmpty()) {
        Card(colors = CardDefaults.cardColors(containerColor = CardDark), border = BorderStroke(1.dp, CardBorder), modifier = Modifier.fillMaxWidth()) {
            Text(if (isBn) "এখনো কোনো নোট নেই।" else "No notes yet.", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(16.dp))
        }
    }
    notes.forEach { n ->
        val bg = try { Color(android.graphics.Color.parseColor(n.colorHex)) } catch (_: Exception) { CardDark }
        Card(modifier = Modifier.fillMaxWidth().clickable { editingNote = n }, shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = bg), border = BorderStroke(1.dp, if (n.isPinned) GoldPrimary else CardBorder)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(n.title, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = { db.saveNote(n.copy(isPinned = !n.isPinned)); refreshKey++ }, Modifier.size(28.dp)) { Icon(Icons.Rounded.PushPin, null, tint = if (n.isPinned) GoldHighlight else TextSecondary, modifier = Modifier.size(16.dp)) }
                    IconButton(onClick = { db.deleteNote(n.id); refreshKey++; onDataChanged() }, Modifier.size(28.dp)) { Icon(Icons.Rounded.Delete, null, tint = DangerRed, modifier = Modifier.size(16.dp)) }
                }
                Text(n.body, color = TextSecondary, fontSize = 13.sp, maxLines = 3)
                Text(n.folder, color = GoldPrimary, fontSize = 10.sp)
            }
        }
    }
    editingNote?.let { target ->
        var t by remember { mutableStateOf(target.title) }
        var b by remember { mutableStateOf(target.body) }
        var f by remember { mutableStateOf(target.folder) }
        var c by remember { mutableStateOf(target.colorHex) }
        var p by remember { mutableStateOf(target.isPinned) }
        var newChk by remember { mutableStateOf("") }
        var chkKey by remember { mutableIntStateOf(0) }
        val checks = remember(target.id, chkKey) { if (target.id > 0) db.getChecklists(target.id) else emptyList() }
        AlertDialog(
            onDismissRequest = { editingNote = null }, containerColor = SurfaceDark,
            title = { Text(if (isBn) "নোট এডিটর" else "Note Editor", color = GoldHighlight) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(t, { t = it }, label = { Text(if (isBn) "শিরোনাম" else "Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(f, { f = it }, label = { Text(if (isBn) "ফোল্ডার" else "Folder") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(b, { b = it }, label = { Text(if (isBn) "বিস্তারিত" else "Content") }, minLines = 3, maxLines = 5, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        listOf("#14141A", "#1C1A10", "#101C18", "#1B1220").forEach { hex ->
                            Box(Modifier.size(24.dp).background(Color(android.graphics.Color.parseColor(hex)), RoundedCornerShape(6.dp)).clickable { c = hex })
                        }
                        Spacer(Modifier.weight(1f))
                        Text(if (isBn) "পিন" else "Pin", color = TextSecondary, fontSize = 12.sp)
                        Switch(p, { p = it })
                    }
                    if (target.id > 0) {
                        checks.forEach { ci ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(ci.isDone, { db.toggleChecklist(ci.id, it); chkKey++ })
                                Text(ci.text, color = TextPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                IconButton(onClick = { db.deleteChecklist(ci.id); chkKey++ }, Modifier.size(22.dp)) { Icon(Icons.Rounded.Close, null, tint = TextSecondary, modifier = Modifier.size(14.dp)) }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(newChk, { newChk = it }, placeholder = { Text(if (isBn) "চেকলিস্ট আইটেম" else "Check item", fontSize = 12.sp) }, singleLine = true, modifier = Modifier.weight(1f))
                            IconButton(onClick = { if (newChk.isNotBlank()) { db.addChecklistItem(target.id, newChk.trim()); newChk = ""; chkKey++ } }) { Icon(Icons.Rounded.AddCircle, null, tint = GoldPrimary) }
                        }
                    }
                }
            },
            confirmButton = { Button(onClick = { db.saveNote(target.copy(title = t, body = b, folder = f, colorHex = c, isPinned = p)); editingNote = null; refreshKey++; onDataChanged() }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack)) { Text(if (isBn) "সেভ" else "Save") } },
            dismissButton = { TextButton(onClick = { editingNote = null }) { Text(if (isBn) "বাতিল" else "Cancel") } }
        )
    }
}

@Composable
private fun PrivateVaultTab(vaultDb: VaultDatabase, isBn: Boolean) {
    var pin by remember { mutableStateOf("") }
    var pin2 by remember { mutableStateOf("") }
    var err by remember { mutableStateOf("") }
    var unlocked by remember { mutableStateOf(vaultDb.isUnlocked()) }
    var configured by remember { mutableStateOf(vaultDb.isPinConfigured()) }
    var refreshKey by remember { mutableIntStateOf(0) }
    var lockSec by remember { mutableLongStateOf(vaultDb.getLockoutRemainingSeconds()) }
    var showAdd by remember { mutableStateOf(false) }

    LaunchedEffect(lockSec) { if (lockSec > 0) { delay(1000L); lockSec = vaultDb.getLockoutRemainingSeconds() } }

    if (!configured) {
        Card(colors = CardDefaults.cardColors(containerColor = CardDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f)), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (isBn) "৬ সংখ্যার Vault PIN সেট করুন" else "Set Up 6-Digit Vault PIN", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = GoldHighlight)
                Text(if (isBn) "কোনো PIN হার্ডকোড করা নেই। আপনার PIN থেকে PBKDF2 + AES-256-GCM এনক্রিপশন তৈরি হবে।" else "No hardcoded PIN. Uses PBKDF2 (120k iterations) + AES-256-GCM encryption.", fontSize = 12.sp, color = TextSecondary)
                OutlinedTextField(pin, { if (it.length <= 6 && it.all(Char::isDigit)) pin = it }, label = { Text(if (isBn) "নতুন ৬ ডিজিট PIN" else "New 6-digit PIN") }, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(pin2, { if (it.length <= 6 && it.all(Char::isDigit)) pin2 = it }, label = { Text(if (isBn) "PIN নিশ্চিত করুন" else "Confirm PIN") }, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), singleLine = true, modifier = Modifier.fillMaxWidth())
                if (err.isNotBlank()) Text(err, color = DangerRed, fontSize = 12.sp)
                Button(onClick = {
                    when {
                        pin.length != 6 -> err = if (isBn) "৬ সংখ্যা দিন।" else "Enter 6 digits."
                        pin != pin2 -> err = if (isBn) "দুইটি PIN মেলেনি।" else "PINs do not match."
                        vaultDb.setupPin(pin) -> { configured = true; unlocked = true; pin = ""; pin2 = ""; err = "" }
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack), modifier = Modifier.fillMaxWidth()) { Text(if (isBn) "ভল্ট চালু করুন" else "Enable Vault", fontWeight = FontWeight.Bold) }
            }
        }
        return
    }

    if (!unlocked) {
        Card(colors = CardDefaults.cardColors(containerColor = CardDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f)), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (isBn) "ভল্ট লক করা আছে" else "Vault Locked", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = GoldHighlight)
                if (lockSec > 0) Text("${if (isBn) "অপেক্ষা করুন" else "Locked out"}: ${lockSec}s", color = DangerRed, fontSize = 12.sp)
                OutlinedTextField(pin, { if (it.length <= 6 && it.all(Char::isDigit)) pin = it }, label = { Text(if (isBn) "৬ ডিজিট PIN" else "Enter 6-digit PIN") }, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), singleLine = true, modifier = Modifier.fillMaxWidth())
                if (err.isNotBlank()) Text(err, color = DangerRed, fontSize = 12.sp)
                Button(onClick = {
                    if (vaultDb.unlockWithPin(pin)) { unlocked = true; pin = ""; err = "" }
                    else { lockSec = vaultDb.getLockoutRemainingSeconds(); err = if (isBn) "ভুল PIN!" else "Wrong PIN!"; pin = "" }
                }, enabled = lockSec == 0L, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack), modifier = Modifier.fillMaxWidth()) { Text(if (isBn) "আনলক" else "Unlock", fontWeight = FontWeight.Bold) }
            }
        }
        return
    }

    val items = remember(refreshKey) { vaultDb.getNotes() }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { showAdd = true }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack), modifier = Modifier.weight(1f)) { Text(if (isBn) "+ গোপন নোট" else "+ New Secret") }
        OutlinedButton(onClick = { vaultDb.lock(); unlocked = false }) { Text(if (isBn) "লক" else "Lock", color = GoldHighlight) }
    }
    Text(if (isBn) "AES-256-GCM এনক্রিপ্টেড • স্ক্রিনশট ব্লক" else "AES-256-GCM Encrypted • Screenshots Blocked", fontSize = 11.sp, color = OfflineGreen)
    items.forEach { v ->
        Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.25f)), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Text(v.title, fontWeight = FontWeight.Bold, color = GoldHighlight); Text(v.body, color = TextPrimary, fontSize = 13.sp) }
                IconButton(onClick = { vaultDb.deleteNote(v.id); refreshKey++ }) { Icon(Icons.Rounded.Delete, null, tint = DangerRed, modifier = Modifier.size(18.dp)) }
            }
        }
    }
    if (showAdd) {
        var t by remember { mutableStateOf("") }; var b by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false }, containerColor = SurfaceDark,
            title = { Text(if (isBn) "এনক্রিপ্টেড নোট" else "Encrypted Note", color = GoldHighlight) },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { OutlinedTextField(t, { t = it }, label = { Text(if (isBn) "শিরোনাম" else "Title") }, singleLine = true); OutlinedTextField(b, { b = it }, label = { Text(if (isBn) "তথ্য" else "Secret") }, minLines = 3) } },
            confirmButton = { Button(onClick = { vaultDb.saveNote(VaultNote(title = t.ifBlank { "Secret" }, body = b)); refreshKey++; showAdd = false }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack)) { Text(if (isBn) "সেভ" else "Save") } },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text(if (isBn) "বাতিল" else "Cancel") } }
        )
    }
}
