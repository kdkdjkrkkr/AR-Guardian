package com.abdurrahman.arguardian.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.abdurrahman.arguardian.R
import com.abdurrahman.arguardian.data.*
import com.abdurrahman.arguardian.ui.screens.*
import com.abdurrahman.arguardian.ui.theme.*
import com.abdurrahman.arguardian.util.AlarmHelper
import com.abdurrahman.arguardian.util.PrayerMath
import com.abdurrahman.arguardian.util.rememberDeviceStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class NavItem(val icon: ImageVector, val bn: String, val en: String)
private val navItems = listOf(
    NavItem(Icons.Rounded.Home, "হোম", "Home"),
    NavItem(Icons.Rounded.EditNote, "নোট", "Notes"),
    NavItem(Icons.Rounded.MenuBook, "লাইব্রেরি", "Library"),
    NavItem(Icons.Rounded.Mosque, "নামাজ", "Salah"),
    NavItem(Icons.Rounded.Dashboard, "হাব", "Hub")
)

@Composable
fun ARGuardianApp(settings: GuardianSettings, prefs: GuardianPreferences, db: GuardianDatabase, vaultDb: VaultDatabase) {
    val ctx = LocalContext.current
    val isBn = settings.language != "en"
    var tabIdx by rememberSaveable { mutableIntStateOf(0) }
    var showSettings by remember { mutableStateOf(false) }
    var showPhoto by remember { mutableStateOf(false) }
    var quoteIdx by rememberSaveable { mutableIntStateOf(0) }
    var statsKey by remember { mutableIntStateOf(0) }

    // Keep auto 5-prayer Adhan & daily family Dua reminders scheduled whenever settings change
    LaunchedEffect(
        settings.latitude, settings.longitude, settings.calcMethod, settings.hanafiAsr,
        settings.autoFajr, settings.autoDhuhr, settings.autoAsr, settings.autoMaghrib, settings.autoIsha,
        settings.morningDuaEnabled, settings.tasbihReminderEnabled, settings.eveningDuaEnabled,
        settings.nightDuaEnabled, settings.jummahReminderEnabled
    ) {
        AlarmHelper.ensureChannel(ctx)
        AlarmHelper.scheduleAllAuto(ctx, settings)
    }

    Scaffold(
        containerColor = MatteBlack,
        bottomBar = {
            NavigationBar(containerColor = SurfaceDark, tonalElevation = 0.dp) {
                navItems.forEachIndexed { idx, item ->
                    val lbl = if (isBn) item.bn else item.en
                    NavigationBarItem(selected = tabIdx == idx, onClick = { tabIdx = idx }, icon = { Icon(item.icon, lbl) }, label = { Text(lbl, fontSize = 11.sp) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = MatteBlack, selectedTextColor = GoldHighlight, indicatorColor = GoldPrimary, unselectedIconColor = TextSecondary, unselectedTextColor = TextSecondary))
                }
            }
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(settings.appTitle, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, color = GoldHighlight)
                    Text(if (isBn) "পারিবারিক ও ইসলামিক সঙ্গী" else "Family & Islamic Companion", fontSize = 12.sp, color = TextSecondary)
                }
                Surface(color = CardDark, shape = RoundedCornerShape(50), border = BorderStroke(1.dp, OfflineGreen.copy(alpha = 0.45f))) {
                    Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(OfflineGreen)); Spacer(Modifier.width(4.dp))
                        Text(if (isBn) "v2.0" else "v2.0", fontSize = 10.sp, color = OfflineGreen)
                    }
                }
                IconButton(onClick = { showSettings = true }) { Icon(Icons.Rounded.Settings, "Settings", tint = GoldHighlight) }
            }
            when (tabIdx) {
                0 -> settings.cardOrder.filter { it.id !in settings.hiddenCards }.forEach { ck ->
                    when (ck) {
                        DashboardCardKey.PROFILE -> Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f))) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Image(painterResource(R.drawable.profile_aqsa), "Abdur Rahman", contentScale = ContentScale.Crop, modifier = Modifier.size(78.dp).clip(CircleShape).border(2.dp, GoldPrimary, CircleShape).clickable { showPhoto = true })
                                Spacer(Modifier.width(14.dp))
                                Column {
                                    Text(settings.displayName, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Text(settings.locationLabel, fontSize = 12.sp, color = GoldHighlight)
                                    Text("AR Guardian v2.0 • Family Edition", fontSize = 11.sp, color = TextSecondary)
                                }
                            }
                        }
                        DashboardCardKey.CLOCK_PRAYER -> {
                            var now by remember { mutableStateOf(LocalDateTime.now()) }
                            LaunchedEffect(Unit) { while (true) { now = LocalDateTime.now(); delay(1000L) } }
                            val sch = remember(now.toLocalDate(), settings.latitude, settings.longitude, settings.calcMethod, settings.hanafiAsr) { PrayerMath.calculate(now.toLocalDate(), settings.latitude, settings.longitude, settings.calcMethod, settings.hanafiAsr) }
                            val next = remember(now, sch) { PrayerMath.nextPrayer(now, sch) }
                            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
                                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Text(fmtNum(now.format(DateTimeFormatter.ofPattern("hh:mm:ss a", Locale.ENGLISH)), isBn), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = GoldHighlight)
                                        Text(fmtNum(DateTimeFormatter.ofPattern("dd MMM yyyy 'AH'", Locale.ENGLISH).format(HijrahDate.from(now.toLocalDate().plusDays(settings.hijriOffsetDays.toLong()))), isBn), fontSize = 12.sp, color = GoldPrimary)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(if (isBn) "পরবর্তী: ${next.nameBn}" else "Next: ${next.nameEn}", fontSize = 12.sp, color = TextSecondary)
                                        Text(fmtNum(next.remainingText, isBn), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = OfflineGreen)
                                    }
                                }
                            }
                        }
                        DashboardCardKey.SYSTEM_STATUS -> {
                            val st = rememberDeviceStatus()
                            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
                                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(if (st.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd, null, tint = OfflineGreen, modifier = Modifier.size(18.dp))
                                        Text(" ${fmtNum(st.batteryPercent.toString(), isBn)}%", color = TextPrimary, fontSize = 12.sp)
                                        Spacer(Modifier.width(12.dp))
                                        Icon(if (st.isDeviceOnline) Icons.Rounded.Wifi else Icons.Rounded.WifiOff, null, tint = GoldHighlight, modifier = Modifier.size(16.dp))
                                        Text(if (st.isDeviceOnline) (if (isBn) " নেট আছে" else " Online") else (if (isBn) " অফলাইন" else " Offline"), color = TextSecondary, fontSize = 12.sp)
                                    }
                                    TextButton(onClick = { showSettings = true }) { Text(if (isBn) "সাজান" else "Customize", color = GoldHighlight, fontSize = 11.sp) }
                                }
                            }
                        }
                        DashboardCardKey.QUICK_STATS -> {
                            val (n, s, w) = remember(statsKey) { db.getQuickCounts() }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(Triple(if (isBn) "নোট" else "Notes", n, 1), Triple(if (isBn) "পড়া" else "Study", s, 4), Triple("Work", w, 4)).forEach { (l, v, dest) ->
                                    Card(Modifier.weight(1f).clickable { tabIdx = dest }, colors = CardDefaults.cardColors(SurfaceDark), border = BorderStroke(1.dp, CardBorder)) {
                                        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) { Text(fmtNum(v.toString(), isBn), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = GoldHighlight); Text(l, fontSize = 11.sp, color = TextSecondary) }
                                    }
                                }
                            }
                        }
                        DashboardCardKey.REMINDER -> {
                            val q = dailyQuotes[quoteIdx % dailyQuotes.size]
                            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.25f))) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(if (isBn) q.tagBn else q.tagEn, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
                                        IconButton(onClick = { quoteIdx = (quoteIdx + 1) % dailyQuotes.size }, Modifier.size(26.dp)) { Icon(Icons.Rounded.Refresh, null, tint = GoldHighlight, modifier = Modifier.size(16.dp)) }
                                    }
                                    Text(if (isBn) q.bn else q.en, fontSize = 13.sp, lineHeight = 19.sp, color = TextPrimary)
                                }
                            }
                        }
                    }
                }
                1 -> NotesVaultScreen(db, vaultDb, isBn) { statsKey++ }
                2 -> LibraryScreen(db, settings, prefs, isBn)
                3 -> SalahScreen(db, settings, prefs, isBn)
                4 -> HubScreen(db, settings, isBn) { statsKey++ }
            }
        }
    }

    if (showSettings) SettingsSheet(settings, prefs, db, isBn) { showSettings = false }
    if (showPhoto) Dialog({ showPhoto = false }, DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(MatteBlack.copy(alpha = 0.96f)).clickable { showPhoto = false }, contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Image(painterResource(R.drawable.profile_aqsa), "Abdur Rahman at Masjid al-Aqsa", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).border(2.dp, GoldPrimary, RoundedCornerShape(18.dp)))
                Button(onClick = { showPhoto = false }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack)) { Text(if (isBn) "বন্ধ করুন" else "Close") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsSheet(settings: GuardianSettings, prefs: GuardianPreferences, db: GuardianDatabase, isBn: Boolean, onDismiss: () -> Unit) {
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    var title by remember(settings.appTitle) { mutableStateOf(settings.appTitle) }
    var name by remember(settings.displayName) { mutableStateOf(settings.displayName) }
    var loc by remember(settings.locationLabel) { mutableStateOf(settings.locationLabel) }
    var lat by remember(settings.latitude) { mutableStateOf(settings.latitude.toString()) }
    var lon by remember(settings.longitude) { mutableStateOf(settings.longitude.toString()) }
    var cur by remember(settings.currencySymbol) { mutableStateOf(settings.currencySymbol) }
    var bud by remember(settings.monthlyBudget) { mutableStateOf(settings.monthlyBudget.toInt().toString()) }
    var showLicenses by remember { mutableStateOf(false) }

    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) try { ctx.contentResolver.openOutputStream(uri)?.use { it.write(db.exportBackupJson().toByteArray(Charsets.UTF_8)) }; Toast.makeText(ctx, if (isBn) "ব্যাকআপ সেভ হয়েছে!" else "Backup saved!", Toast.LENGTH_SHORT).show() } catch (_: Exception) {}
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = SurfaceDark) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(if (isBn) "সেটিংস ও ব্যাকআপ" else "Settings & Backup", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GoldHighlight)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(settings.language == "bn", { scope.launch { prefs.updateLanguage("bn") } }, { Text("বাংলা") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = MatteBlack))
                FilterChip(settings.language == "en", { scope.launch { prefs.updateLanguage("en") } }, { Text("English") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = MatteBlack))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("KARACHI", "MWL", "MAKKAH").forEach { m -> FilterChip(settings.calcMethod == m, { scope.launch { prefs.updatePrayerSettings(settings.hanafiAsr, m) } }, { Text(m, fontSize = 10.sp) }) }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (isBn) "হানাফি আসর" else "Hanafi Asr", color = TextPrimary); Switch(settings.hanafiAsr, { scope.launch { prefs.updatePrayerSettings(it, settings.calcMethod) } })
            }
            OutlinedTextField(title, { title = it }, label = { Text(if (isBn) "অ্যাপের নাম" else "App Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(name, { name = it }, label = { Text(if (isBn) "আপনার নাম" else "Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(loc, { loc = it }, label = { Text(if (isBn) "লোকেশন" else "Location") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(lat, { lat = it }, label = { Text("Lat") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(lon, { lon = it }, label = { Text("Lon") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(cur, { cur = it.take(3) }, label = { Text(if (isBn) "মুদ্রা" else "Currency") }, singleLine = true, modifier = Modifier.weight(0.6f))
                OutlinedTextField(bud, { bud = it.filter(Char::isDigit) }, label = { Text(if (isBn) "বাজেট" else "Budget") }, singleLine = true, modifier = Modifier.weight(1.4f))
            }
            Button(onClick = { scope.launch { prefs.updateProfile(title, name, loc, lat.toDoubleOrNull() ?: 23.2363, lon.toDoubleOrNull() ?: 91.1198); prefs.updateFinanceSettings(cur, bud.toDoubleOrNull() ?: 5000.0); Toast.makeText(ctx, if (isBn) "সেভ হয়েছে!" else "Saved!", Toast.LENGTH_SHORT).show() } }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack), modifier = Modifier.fillMaxWidth()) { Text(if (isBn) "সব সেটিংস সেভ করুন" else "Save Settings", fontWeight = FontWeight.Bold) }
            settings.cardOrder.forEachIndexed { i, ck ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(ck.name, color = TextPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = { scope.launch { prefs.moveCard(ck, -1, settings.cardOrder) } }, enabled = i > 0) { Icon(Icons.Rounded.ArrowUpward, null, tint = if (i > 0) GoldHighlight else CardBorder, modifier = Modifier.size(16.dp)) }
                    IconButton(onClick = { scope.launch { prefs.moveCard(ck, 1, settings.cardOrder) } }, enabled = i < settings.cardOrder.lastIndex) { Icon(Icons.Rounded.ArrowDownward, null, tint = if (i < settings.cardOrder.lastIndex) GoldHighlight else CardBorder, modifier = Modifier.size(16.dp)) }
                    Switch(ck.id !in settings.hiddenCards, { scope.launch { prefs.toggleCardVisibility(ck, settings.hiddenCards) } })
                }
            }
            OutlinedButton(onClick = { export.launch("ar_guardian_backup.json") }, modifier = Modifier.fillMaxWidth()) { Text(if (isBn) "ব্যাকআপ এক্সপোর্ট (JSON)" else "Export Backup (JSON)", color = GoldHighlight) }

            // Cleanly relocated Data Sources & Licenses section
            Card(
                Modifier.fillMaxWidth().clickable { showLicenses = !showLicenses },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(CardDark),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (isBn) "তথ্যসূত্র ও লাইসেন্স (About & Licenses)" else "About, Data Sources & Licenses", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Icon(if (showLicenses) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null, tint = GoldHighlight)
                    }
                    if (showLicenses) {
                        Text(
                            if (isBn) {
                                """
                                • কুরআন টেক্সট: Tanzil v1.1 (CC BY 3.0) — অপরিবর্তিত আরবি, সূত্র tanzil.net।
                                • বাংলা অনুবাদ: QuranEnc.com (Al-Mukhtasar, bengali_mokhtasar V1.0.0)।
                                • অনলাইন অডিও স্ট্রিম: Al Quran Cloud CDN (বিজ্ঞাপনমুক্ত)।
                                • ফ্রি বাংলা বইয়ের উৎস: HadithBD.com, QuranEnc.com, Islamic eBoi।
                                • নীতি: কোনো বানানো হাদিস বা ফতোয়া নেই। জটিল ব্যক্তিগত মাসআলার জন্য অবশ্যই একজন অভিজ্ঞ স্থানীয় আলেম বা মুফতির পরামর্শ নিন।
                                • ইন্টারনেট অনুমতি শুধু কুরআন অডিও স্ট্রিমিং ও বইয়ের লিংক খোলার জন্য ব্যবহৃত হয়; কোনো বিজ্ঞাপন বা ট্র্যাকার নেই।
                                """.trimIndent()
                            } else {
                                """
                                • Quran Arabic: Tanzil v1.1 (CC BY 3.0) — unmodified text, tanzil.net.
                                • Bengali Translation: QuranEnc.com (bengali_mokhtasar V1.0.0).
                                • Audio Streaming: Al Quran Cloud CDN (ad-free).
                                • Free Book Sources: HadithBD.com, QuranEnc.com, Islamic eBoi.
                                • Policy: No fabricated Hadith or fatwas. Consult a qualified local scholar for complex personal rulings.
                                • Internet permission is strictly for Quran audio streaming and opening verified free book links. Zero ads or trackers.
                                """.trimIndent()
                            },
                            fontSize = 11.sp,
                            color = TextSecondary,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
