package com.abdurrahman.arguardian.ui

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.abdurrahman.arguardian.R
import com.abdurrahman.arguardian.data.*
import com.abdurrahman.arguardian.ui.screens.*
import com.abdurrahman.arguardian.ui.theme.*
import com.abdurrahman.arguardian.util.AlarmHelper
import com.abdurrahman.arguardian.util.LocationHelper
import com.abdurrahman.arguardian.util.PrayerMath
import com.abdurrahman.arguardian.util.UpdateCheckResult
import com.abdurrahman.arguardian.util.InAppUpdater
import com.abdurrahman.arguardian.util.UpdateChecker
import com.abdurrahman.arguardian.util.rememberDeviceStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDateTime
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val CURRENT_APP_VERSION = "6.8.0"

private data class NavItem(val icon: ImageVector, val bn: String, val en: String)
private val navItems = listOf(
    NavItem(Icons.Rounded.Home, "হোম", "Home"),
    NavItem(Icons.Rounded.AutoStories, "কুরআন", "Quran"),
    NavItem(Icons.Rounded.Mosque, "নামাজ", "Salah"),
    NavItem(Icons.Rounded.RecordVoiceOver, "খুতবা", "Khutbah"),
    NavItem(Icons.Rounded.MenuBook, "লাইব্রেরি", "Library"),
    NavItem(Icons.Rounded.Apps, "টুলস", "Tools")
)

@Composable
private fun ProfileAvatar(avatarPath: String, modifier: Modifier) {
    val bmp = remember(avatarPath) {
        if (avatarPath.isNotBlank()) {
            try {
                val f = File(avatarPath)
                if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
            } catch (_: Exception) { null }
        } else null
    }
    if (bmp != null) {
        Image(bitmap = bmp, contentDescription = "Profile", contentScale = ContentScale.Crop, modifier = modifier)
    } else {
        Image(painterResource(R.drawable.sakinah_icon), contentDescription = "SAKINAH", contentScale = ContentScale.Crop, modifier = modifier)
    }
}

@Composable
fun ARGuardianApp(settings: GuardianSettings, prefs: GuardianPreferences, db: GuardianDatabase, vaultDb: VaultDatabase) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val isBn = settings.language != "en"
    var tabIdx by rememberSaveable { mutableIntStateOf(0) }
    var activeSurah by remember { mutableStateOf<SurahInfo?>(null) }
    var showSettings by remember { mutableStateOf(false) }
    var showPhoto by remember { mutableStateOf(false) }
    var quoteIdx by rememberSaveable { mutableIntStateOf(0) }
    var statsKey by remember { mutableIntStateOf(0) }
    var showSplash by rememberSaveable { mutableStateOf(!settings.reducedMotion) }
    LaunchedEffect(settings.reducedMotion) {
        if (settings.reducedMotion) showSplash = false else { delay(2200L); showSplash = false }
    }
    var updateInfo by remember { mutableStateOf<UpdateCheckResult?>(null) }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            try {
                val out = File(ctx.filesDir, "user_avatar.jpg")
                ctx.contentResolver.openInputStream(uri)?.use { input ->
                    out.outputStream().use { output -> input.copyTo(output) }
                }
                scope.launch {
                    prefs.updateAvatarPath(out.absolutePath)
                    Toast.makeText(ctx, if (isBn) "প্রোফাইল ছবি সেভ হয়েছে!" else "Profile photo saved!", Toast.LENGTH_SHORT).show()
                }
            } catch (_: Exception) {
                Toast.makeText(ctx, if (isBn) "ছবি লোড করা যায়নি" else "Failed to load image", Toast.LENGTH_SHORT).show()
            }
        }
    }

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

    // Silent GitHub Releases update check on launch (only when enabled & online)
    LaunchedEffect(settings.autoUpdateCheck) {
        if (settings.autoUpdateCheck) {
            val res = UpdateChecker.checkLatest(CURRENT_APP_VERSION)
            if (res.hasUpdate) updateInfo = res
        }
    }

    val isMuted = System.currentTimeMillis() < settings.muteUntilMillis
    val mainScrollState = rememberScrollState()

    Scaffold(
        floatingActionButton = {
            if (mainScrollState.value > 500) {
                SmallFloatingActionButton(
                    onClick = { scope.launch { mainScrollState.animateScrollTo(0) } },
                    containerColor = GoldPrimary,
                    contentColor = OnPrimaryColor
                ) {
                    Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = if (isBn) "উপরে যান" else "Scroll to top")
                }
            }
        },
        containerColor = if (settings.reducedMotion || currentPalette.isLight) {
            MatteBlack
        } else {
            val h = java.time.LocalTime.now().hour
            if (settings.themePalette == "ROYAL_OLIVE") {
                when (h) {
                    in 4..6 -> Color(0xFF141B22) // Fajr dawn
                    in 7..15 -> Color(0xFF101713) // Calm day matte
                    in 16..18 -> Color(0xFF1B1612) // Warm sunset
                    else -> MatteBlack // Night
                }
            } else MatteBlack
        },
        bottomBar = {
            NavigationBar(containerColor = SurfaceDark, tonalElevation = 0.dp) {
                navItems.forEachIndexed { idx, item ->
                    val lbl = if (isBn) item.bn else item.en
                    NavigationBarItem(
                        selected = tabIdx == idx,
                        onClick = { tabIdx = idx },
                        icon = { Icon(item.icon, lbl) },
                        label = { Text(lbl, fontSize = 9.5.sp, maxLines = 1) },
                        alwaysShowLabel = true,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = OnPrimaryColor,
                            selectedTextColor = GoldHighlight,
                            indicatorColor = GoldPrimary,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                }
            }
        }
    ) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(mainScrollState).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(settings.appTitle, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, color = GoldHighlight)
                    Text(if (isBn) "ইলম, ইবাদত ও জীবনের প্রশান্ত সঙ্গী" else "Islamic Knowledge & Family Companion", fontSize = 12.sp, color = TextSecondary)
                }
                Surface(color = CardDark, shape = RoundedCornerShape(50), border = BorderStroke(1.dp, OfflineGreen.copy(alpha = 0.45f))) {
                    Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(OfflineGreen)); Spacer(Modifier.width(4.dp))
                        Text("v6.8", fontSize = 10.sp, color = OfflineGreen)
                    }
                }
                IconButton(onClick = { showSettings = true }) { Icon(Icons.Rounded.Settings, "Settings", tint = GoldHighlight) }
            }

            if (updateInfo?.hasUpdate == true) {
                var dlProgress by remember { mutableIntStateOf(-1) }
                var dlBusy by remember { mutableStateOf(false) }
                Card(
                    Modifier.fillMaxWidth().clickable(enabled = !dlBusy) {
                        val url = updateInfo!!.downloadUrl
                        if (url.endsWith(".apk", ignoreCase = true)) {
                            dlBusy = true
                            dlProgress = 0
                            scope.launch {
                                val apk = InAppUpdater.downloadApk(ctx, url) { p -> dlProgress = p }
                                dlBusy = false
                                if (apk != null) {
                                    val started = InAppUpdater.launchInstaller(ctx, apk)
                                    if (!started) {
                                        Toast.makeText(ctx, if (isBn) "অনুগ্রহ করে SAKINAH-এর জন্য 'Install unknown apps' চালু করুন।" else "Please allow 'Install unknown apps' once for SAKINAH.", Toast.LENGTH_LONG).show()
                                    }
                                } else {
                                    Toast.makeText(ctx, if (isBn) "ইন-অ্যাপ ডাউনলোড ব্যর্থ হয়েছে, ব্রাউজারে খোলা হচ্ছে..." else "In-app download failed, opening browser...", Toast.LENGTH_SHORT).show()
                                    try { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } catch (_: Exception) {}
                                }
                            }
                        } else {
                            try { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } catch (_: Exception) {}
                        }
                    },
                    colors = CardDefaults.cardColors(GoldPrimary.copy(alpha = 0.14f)),
                    border = BorderStroke(1.dp, GoldPrimary)
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(if (isBn) "নতুন আপডেট পাওয়া গেছে: ${updateInfo!!.latestTag}" else "Update available: ${updateInfo!!.latestTag}", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(
                                    if (dlBusy) (if (isBn) "ডাউনলোড হচ্ছে: ${dlProgress}%" else "Downloading: ${dlProgress}%")
                                    else (if (isBn) "ট্যাপ করে অ্যাপের ভেতর থেকেই আপডেট ডাউনলোড ও ইনস্টল করুন" else "Tap to download & install right inside the app"),
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            Icon(if (dlBusy) Icons.Rounded.Downloading else Icons.Rounded.Download, null, tint = GoldHighlight)
                        }
                        if (dlBusy && dlProgress in 0..100) {
                            LinearProgressIndicator(progress = { dlProgress / 100f }, color = GoldPrimary, trackColor = CardBorder, modifier = Modifier.fillMaxWidth().height(6.dp))
                        }
                    }
                }
            }

            if (isMuted) {
                Card(
                    Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(DangerRed.copy(alpha = 0.12f)),
                    border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f))
                ) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.NotificationsOff, null, tint = DangerRed, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isBn) "মসজিদ/মিটিং মিউট মোড চালু আছে" else "Masjid/Meeting Mute active", color = TextPrimary, fontSize = 12.sp)
                        }
                        TextButton(onClick = { scope.launch { prefs.updateMuteUntil(0L) } }) {
                            Text(if (isBn) "চালু করুন" else "Unmute", color = GoldHighlight, fontSize = 11.sp)
                        }
                    }
                }
            }

            when (tabIdx) {
                0 -> HomeScreen(
                    db = db,
                    settings = settings,
                    isBn = isBn,
                    onOpenQuran = { activeSurah = null; tabIdx = 1 },
                    onOpenLastRead = { surah -> activeSurah = surah; tabIdx = 1 },
                    onOpenSalah = { tabIdx = 2 },
                    onOpenLibraryDuas = { tabIdx = 4 },
                    onOpenTools = { tabIdx = 5 },
                    onOpenSettings = { showSettings = true },
                    onOpenPhoto = { showPhoto = true }
                )
                1 -> QuranHubScreen(
                    db = db,
                    settings = settings,
                    prefs = prefs,
                    isBn = isBn,
                    openSurah = activeSurah,
                    onSelectSurah = { activeSurah = it }
                )
                2 -> SalahScreen(db, settings, prefs, isBn)
                3 -> KhutbahScreen(isBn)
                4 -> LibraryScreen(db, settings, prefs, isBn)
                5 -> ToolsHubScreen(db, vaultDb, settings, prefs, isBn) { statsKey++ }
            }
        }
    }

    if (showSplash) Dialog({ showSplash = false }, DialogProperties(usePlatformDefaultWidth = false)) {
        val logoScale = remember { Animatable(0.75f) }
        val logoAlpha = remember { Animatable(0f) }
        val titleAlpha = remember { Animatable(0f) }
        val taglineAlpha = remember { Animatable(0f) }
        val infiniteRing = rememberInfiniteTransition(label = "splash_ring")
        val ringAngle by infiniteRing.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ring_angle"
        )
        LaunchedEffect(Unit) {
            launch { logoAlpha.animateTo(1f, tween(500)) }
            launch { logoScale.animateTo(1f, tween(650)) }
            delay(320L)
            launch { titleAlpha.animateTo(1f, tween(550)) }
            delay(380L)
            launch { taglineAlpha.animateTo(1f, tween(600)) }
        }
        Box(
            Modifier.fillMaxSize().background(MatteBlack).clickable { showSplash = false },
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(154.dp)
                        .graphicsLayer {
                            scaleX = logoScale.value
                            scaleY = logoScale.value
                            alpha = logoAlpha.value
                        }
                ) {
                    Canvas(modifier = Modifier.size(154.dp)) {
                        drawCircle(
                            color = GoldPrimary.copy(alpha = 0.22f),
                            style = Stroke(width = 3.dp.toPx())
                        )
                        drawArc(
                            color = GoldHighlight,
                            startAngle = ringAngle,
                            sweepAngle = 115f,
                            useCenter = false,
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = GoldPrimary.copy(alpha = 0.6f),
                            startAngle = (ringAngle + 180f) % 360f,
                            sweepAngle = 55f,
                            useCenter = false,
                            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Image(
                        painterResource(R.drawable.sakinah_icon),
                        "SAKINAH",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(116.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, GoldPrimary.copy(alpha = 0.7f), CircleShape)
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.graphicsLayer { alpha = titleAlpha.value }
                ) {
                    Text("সাকীনাহ", color = GoldHighlight, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                    Text("SAKINAH • سَكِينَة", color = GoldPrimary, fontSize = 16.sp, letterSpacing = 2.2.sp, fontWeight = FontWeight.SemiBold)
                }
                Text(
                    if (isBn) "ইলম, ইবাদত ও জীবনের প্রশান্ত সঙ্গী" else "Calm Islamic Companion",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.graphicsLayer { alpha = taglineAlpha.value }
                )
            }
            Text(
                "© 2026–2027 Abdur Rahman • Graphics IT",
                color = TextSecondary.copy(alpha = 0.65f),
                fontSize = 10.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 28.dp)
                    .graphicsLayer { alpha = taglineAlpha.value }
            )
        }
    }
    if (showSettings) SettingsSheet(settings, prefs, db, isBn, onPickAvatar = { avatarPicker.launch("image/*") }, onDataRestored = { statsKey++ }) { showSettings = false }
    if (showPhoto) Dialog({ showPhoto = false }, DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(MatteBlack.copy(alpha = 0.96f)).clickable { showPhoto = false }, contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ProfileAvatar(
                    avatarPath = settings.avatarPath,
                    modifier = Modifier.size(260.dp).clip(RoundedCornerShape(24.dp)).border(2.dp, GoldPrimary, RoundedCornerShape(24.dp))
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { avatarPicker.launch("image/*") }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnPrimaryColor)) {
                        Text(if (isBn) "গ্যালারি থেকে ছবি বদলান" else "Change Photo")
                    }
                    OutlinedButton(onClick = { showPhoto = false }) { Text(if (isBn) "বন্ধ করুন" else "Close", color = GoldHighlight) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsSheet(
    settings: GuardianSettings,
    prefs: GuardianPreferences,
    db: GuardianDatabase,
    isBn: Boolean,
    onPickAvatar: () -> Unit,
    onDataRestored: () -> Unit,
    onDismiss: () -> Unit
) {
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
    var showDistricts by remember { mutableStateOf(false) }
    var checkingUpdate by remember { mutableStateOf(false) }
    var updateStatus by remember { mutableStateOf<UpdateCheckResult?>(null) }

    val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val pm = ctx.getSystemService(Context.POWER_SERVICE) as PowerManager
    val hasNotif = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    val hasExactAlarm = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()
    val hasDndPolicy = nm.isNotificationPolicyAccessGranted
    val ignoringBattery = pm.isIgnoringBatteryOptimizations(ctx.packageName)

    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) try {
            ctx.contentResolver.openOutputStream(uri)?.use { it.write(FullBackupManager.exportAll(ctx, db).toByteArray(Charsets.UTF_8)) }; scope.launch { prefs.updateLastBackupMillis(System.currentTimeMillis()) }
            Toast.makeText(ctx, if (isBn) "ব্যাকআপ সেভ হয়েছে!" else "Backup saved!", Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {}
    }
    val importBackup = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) try {
            val raw = ctx.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            val summary = FullBackupManager.importAll(ctx, db, raw)
            onDataRestored()
            Toast.makeText(ctx, if (isBn) "রিস্টোর সম্পন্ন! (নোট/পড়া/কাজ/হিসাব: $summary)" else "Restored! (Notes/Study/Work/Finance: $summary)", Toast.LENGTH_LONG).show()
        } catch (_: Exception) {
            Toast.makeText(ctx, if (isBn) "সঠিক JSON ব্যাকআপ ফাইল নয়" else "Invalid JSON backup file", Toast.LENGTH_SHORT).show()
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = SurfaceDark) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(if (isBn) "সেটিংস, আজান ও ব্যাকআপ" else "Settings, Adhan & Backup", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GoldHighlight)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(settings.language == "bn", { scope.launch { prefs.updateLanguage("bn") } }, { Text("বাংলা") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = OnPrimaryColor))
                FilterChip(settings.language == "en", { scope.launch { prefs.updateLanguage("en") } }, { Text("English") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = OnPrimaryColor))
                AssistChip(onClick = onPickAvatar, label = { Text(if (isBn) "ছবি বদলান" else "Photo", fontSize = 11.sp) })
            }

            // v6.1 Dynamic Theme Engine & Accessibility
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f))) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (isBn) "থিম ও কালার প্যালেট (v6.1)" else "Theme & Color Palette (v6.1)", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SakinahThemeMode.entries.forEach { m ->
                            FilterChip(
                                selected = settings.themeMode.equals(m.id, ignoreCase = true),
                                onClick = {
                                    scope.launch {
                                        prefs.updateThemeMode(m.id)
                                        val cur = SakinahPalettePreset.fromId(settings.themePalette)
                                        if (m == SakinahThemeMode.LIGHT && !cur.isLight) prefs.updateThemePalette(SakinahPalettePreset.CLASSIC_IVORY.id)
                                        if (m == SakinahThemeMode.DARK && cur.isLight) prefs.updateThemePalette(SakinahPalettePreset.ROYAL_OLIVE.id)
                                    }
                                },
                                label = { Text(if (isBn) m.bn else m.en, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = OnPrimaryColor)
                            )
                        }
                    }
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SakinahPalettePreset.entries.forEach { p ->
                            FilterChip(
                                selected = settings.themePalette.equals(p.id, ignoreCase = true),
                                onClick = {
                                    scope.launch {
                                        prefs.updateThemePalette(p.id)
                                        prefs.updateThemeMode(if (p.isLight) SakinahThemeMode.LIGHT.id else SakinahThemeMode.DARK.id)
                                        prefs.updateSepiaTheme(p == SakinahPalettePreset.WARM_PARCHMENT)
                                    }
                                },
                                leadingIcon = {
                                    Box(Modifier.size(12.dp).clip(CircleShape).background(p.swatch).border(1.dp, TextSecondary.copy(alpha = 0.5f), CircleShape))
                                },
                                label = { Text(if (isBn) p.bn else p.en, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = OnPrimaryColor)
                            )
                        }
                    }
                    Text(
                        if (isBn) "ফন্টের মাপ: ${fmtNum((settings.fontScale * 100).toInt().toString(), isBn)}%" else "Font Scale: ${(settings.fontScale * 100).toInt()}%",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                    Slider(
                        value = settings.fontScale,
                        onValueChange = { scope.launch { prefs.updateFontScale(it) } },
                        valueRange = 0.85f..1.30f,
                        steps = 8,
                        colors = SliderDefaults.colors(thumbColor = GoldPrimary, activeTrackColor = GoldPrimary)
                    )
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(if (isBn) "রিডিউসড মোশন (লাইটওয়েট)" else "Reduced Motion (Lightweight)", color = TextPrimary, fontSize = 12.sp)
                            Text(if (isBn) "কম RAM ফোনের জন্য স্প্ল্যাশ ও ডায়নামিক স্কাই বন্ধ রাখে" else "Disables splash & dynamic sky for smoother speed", color = TextSecondary, fontSize = 10.sp)
                        }
                        Switch(settings.reducedMotion, { scope.launch { prefs.updateReducedMotion(it) } })
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(if (isBn) "সহজ মোড (Easy Mode)" else "Easy Mode (Elders)", color = TextPrimary, fontSize = 12.sp)
                            Text(if (isBn) "বড় লেখা, বড় বাটন ও পরিষ্কার ভিউ" else "Bigger text, bigger buttons & simpler view", color = TextSecondary, fontSize = 10.sp)
                        }
                        Switch(settings.easyMode, { scope.launch { prefs.updateEasyMode(it) } })
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(if (isBn) "মুসাফির / কসর মোড" else "Musafir / Qasr Mode", color = TextPrimary, fontSize = 12.sp)
                            Text(if (isBn) "সফরে থাকলে হোম পেজে ২ রাকাত কসর দেখাবে" else "Shows 2-rakat Qasr reminder on Home", color = TextSecondary, fontSize = 10.sp)
                        }
                        Switch(settings.musafirMode, { scope.launch { prefs.updateMusafirMode(it) } })
                    }
                }
            }

            // Adhan & Voice Follow-Up Controls
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f))) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (isBn) "আজান ও রিমাইন্ডার কন্ট্রোল (v6.1)" else "Adhan & Reminder Controls (v6.1)", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(if (isBn) "Silent / DND মোডেও আজান বাজবে" else "Play Adhan in Silent / DND", color = TextPrimary, fontSize = 12.sp)
                            Text(if (isBn) "ফজর ও জরুরি ওয়াক্তের জন্য অ্যালার্ম চ্যানেল ব্যবহার করে" else "Uses alarm stream for reliable alerts", color = TextSecondary, fontSize = 10.sp)
                        }
                        Switch(settings.bypassDnd, { scope.launch { prefs.updateBypassDnd(it) } })
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(if (isBn) "আজানের পর বাংলা ভয়েস ফলো-আপ" else "Post-Adhan Bengali voice follow-up", color = TextPrimary, fontSize = 12.sp)
                            Text(if (isBn) "আজান শেষ হওয়ার ২ মিনিট পর ১৫ মিনিট পর্যন্ত (মাগরিব বাদে)" else "2 min after Adhan for 15 min (excl. Maghrib)", color = TextSecondary, fontSize = 10.sp)
                        }
                        Switch(settings.postAdhanFollowUp, { scope.launch { prefs.updatePostAdhanFollowUp(it) } })
                    }
                    Text(if (isBn) "আজানের আগে প্রি-অ্যালার্ট:" else "Pre-Adhan Alert:", color = TextSecondary, fontSize = 11.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0, 5, 10).forEach { m ->
                            FilterChip(settings.preAdhanMinutes == m, { scope.launch { prefs.updatePreAdhanMinutes(m) } }, { Text(if (m == 0) (if (isBn) "বন্ধ" else "Off") else fmtNum("${m}মি", isBn), fontSize = 10.sp) })
                        }
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isBn) "ফজর ফেড-ইন ভলিউম (ধীরে বাড়বে)" else "Fajr gentle fade-in volume", color = TextPrimary, fontSize = 12.sp)
                        Switch(settings.fajrFadeIn, { scope.launch { prefs.updateFajrFadeIn(it) } })
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isBn) "নামাজের পর অটো-সাইলেন্ট (২০ মি.)" else "Auto-silent after Salah (20m)", color = TextPrimary, fontSize = 12.sp)
                        Switch(settings.autoSilentAfterSalah, { scope.launch { prefs.updateAutoSilentAfterSalah(it) } })
                    }

                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isBn) "মাসিক ব্যাকআপ রিমাইন্ডার" else "Monthly backup reminder", color = TextPrimary, fontSize = 12.sp)
                        Switch(settings.monthlyBackupReminder, { scope.launch { prefs.updateMonthlyBackupReminder(it) } })
                    }
                    Text(if (isBn) "মসজিদ / মিটিং কুইক মিউট:" else "Masjid / Meeting Quick Mute:", color = TextSecondary, fontSize = 11.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AssistChip(onClick = { scope.launch { prefs.updateMuteUntil(System.currentTimeMillis() + 3600_000L); Toast.makeText(ctx, if (isBn) "১ ঘণ্টার জন্য মিউট করা হয়েছে" else "Muted for 1 hour", Toast.LENGTH_SHORT).show() } }, label = { Text(if (isBn) "১ ঘণ্টা" else "1 hr", fontSize = 10.sp) })
                        AssistChip(onClick = { scope.launch { prefs.updateMuteUntil(System.currentTimeMillis() + 7200_000L); Toast.makeText(ctx, if (isBn) "২ ঘণ্টার জন্য মিউট করা হয়েছে" else "Muted for 2 hours", Toast.LENGTH_SHORT).show() } }, label = { Text(if (isBn) "২ ঘণ্টা" else "2 hr", fontSize = 10.sp) })
                        AssistChip(onClick = { scope.launch { prefs.updateMuteUntil(0L); Toast.makeText(ctx, if (isBn) "মিউট বন্ধ করা হয়েছে" else "Unmuted", Toast.LENGTH_SHORT).show() } }, label = { Text(if (isBn) "চালু রাখুন" else "Unmute", fontSize = 10.sp) })
                    }
                }
            }

            // MIUI / ColorOS Diagnostics Card
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(if (isBn) "পারমিশন ও ব্যাটারি ডায়াগনস্টিক" else "Permission & Battery Diagnostics", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    DiagnosticRow(if (isBn) "নোটিফিকেশন অনুমতি" else "Notifications", hasNotif, isBn) {
                        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName)
                        try { ctx.startActivity(intent) } catch (_: Exception) {}
                    }
                    DiagnosticRow(if (isBn) "এক্স্যাক্ট অ্যালার্ম" else "Exact Alarms", hasExactAlarm, isBn) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            try { ctx.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)) } catch (_: Exception) {}
                        }
                    }
                    DiagnosticRow(if (isBn) "DND বাইপাস অ্যাক্সেস" else "DND Access", hasDndPolicy, isBn) {
                        try { ctx.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)) } catch (_: Exception) {}
                    }
                    DiagnosticRow(if (isBn) "ব্যাটারি অপ্টিমাইজেশন বন্ধ" else "Unrestricted Battery", ignoringBattery, isBn) {
                        try { ctx.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) } catch (_: Exception) {}
                    }
                    Text(if (isBn) "টিপস: Redmi (MIUI) বা Oppo (ColorOS) ফোনে Autostart চালু রাখলে আজান কখনো মিস হবে না।" else "Tip: Enable Autostart on MIUI/ColorOS so alarms never miss.", color = TextSecondary, fontSize = 10.sp)
                }
            }

            // Location Auto-Detect & 64 Districts
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    val found = LocationHelper.getBestLastKnown(ctx)
                    if (found != null) {
                        val d = LocationHelper.nearestDistrict(found.latitude, found.longitude)
                        lat = "%.4f".format(Locale.ENGLISH, found.latitude)
                        lon = "%.4f".format(Locale.ENGLISH, found.longitude)
                        loc = if (d != null) (if (isBn) d.labelBn else d.labelEn) else (if (isBn) "বর্তমান অবস্থান" else "Current Location")
                        scope.launch { prefs.updateLocationOnly(loc, found.latitude, found.longitude) }
                        Toast.makeText(ctx, if (isBn) "লোকেশন পাওয়া গেছে: $loc" else "Location set: $loc", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(ctx, if (isBn) "GPS বন্ধ বা অনুমতি নেই—জেলা তালিকা থেকে বাছুন" else "GPS unavailable—pick a district below", Toast.LENGTH_SHORT).show()
                    }
                }, modifier = Modifier.weight(1f)) {
                    Text(if (isBn) "অটো লোকেশন" else "Auto GPS", fontSize = 11.sp, color = GoldHighlight)
                }
                OutlinedButton(onClick = { showDistricts = true }, modifier = Modifier.weight(1f)) {
                    Text(if (isBn) "জেলা / বিশ্ব শহর" else "BD / World", fontSize = 11.sp, color = GoldHighlight)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("KARACHI", "MWL", "MAKKAH").forEach { m -> FilterChip(settings.calcMethod == m, { scope.launch { prefs.updatePrayerSettings(settings.hanafiAsr, m) } }, { Text(m, fontSize = 10.sp) }) }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (isBn) "হানাফি আসর" else "Hanafi Asr", color = TextPrimary); Switch(settings.hanafiAsr, { scope.launch { prefs.updatePrayerSettings(it, settings.calcMethod) } })
            }
            OutlinedTextField(name, { name = it }, label = { Text(if (isBn) "আপনার নাম" else "Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(loc, { loc = it }, label = { Text(if (isBn) "লোকেশন" else "Location") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(lat, { lat = filterNumInput(it, true, 12) }, label = { Text("Lat") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(lon, { lon = filterNumInput(it, true, 12) }, label = { Text("Lon") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(cur, { cur = it.take(3) }, label = { Text(if (isBn) "মুদ্রা" else "Currency") }, singleLine = true, modifier = Modifier.weight(0.6f))
                OutlinedTextField(bud, { bud = filterNumInput(it, false, 10) }, label = { Text(if (isBn) "বাজেট" else "Budget") }, singleLine = true, modifier = Modifier.weight(1.4f))
            }
            Button(
                onClick = {
                    scope.launch {
                        prefs.updateProfile(title, name, loc, parseBnDouble(lat, settings.latitude), parseBnDouble(lon, settings.longitude))
                        prefs.updateFinanceSettings(cur, parseBnDouble(bud, settings.monthlyBudget))
                        Toast.makeText(ctx, if (isBn) "সেভ হয়েছে!" else "Saved!", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnPrimaryColor),
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (isBn) "সব সেটিংস সেভ করুন" else "Save Settings", fontWeight = FontWeight.Bold) }

            // GitHub Releases Auto-Update Card
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isBn) "অটো আপডেট চেক (GitHub)" else "Auto Update Check (GitHub)", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Switch(settings.autoUpdateCheck, { scope.launch { prefs.updateAutoUpdateCheck(it) } })
                    }
                    OutlinedButton(
                        enabled = !checkingUpdate,
                        onClick = {
                            scope.launch {
                                checkingUpdate = true
                                updateStatus = UpdateChecker.checkLatest(CURRENT_APP_VERSION)
                                checkingUpdate = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (checkingUpdate) (if (isBn) "চেক করা হচ্ছে..." else "Checking...") else (if (isBn) "এখনই আপডেট চেক করুন (v$CURRENT_APP_VERSION)" else "Check for Update (v$CURRENT_APP_VERSION)"),
                            color = GoldHighlight, fontSize = 11.sp
                        )
                    }
                    updateStatus?.let { st ->
                        val msg = when {
                            st.error != null -> if (isBn) "চেক করা যায়নি: ${st.error}" else "Check failed: ${st.error}"
                            st.hasUpdate -> if (isBn) "নতুন ভার্সন পাওয়া গেছে: ${st.latestTag}" else "New version available: ${st.latestTag}"
                            else -> if (isBn) "আপনার অ্যাপটি আপডেট আছে! (${st.latestTag})" else "You are up to date! (${st.latestTag})"
                        }
                        Text(msg, color = if (st.hasUpdate) OfflineGreen else TextSecondary, fontSize = 11.sp)
                        if (st.hasUpdate) {
                            TextButton(onClick = { try { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(st.downloadUrl))) } catch (_: Exception) {} }) {
                                Text(if (isBn) "GitHub থেকে ডাউনলোড করুন" else "Download from GitHub", color = GoldHighlight, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            // Developer, Website & Copyright Protection Card (v6.8)
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(CardDark),
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        if (isBn) "ডেভেলপার, ওয়েবসাইট ও কপিরাইট" else "Developer, Website & Copyright",
                        color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp
                    )
                    Text(
                        if (isBn) "© ২০২৬–২০২৭ সাকীনাহ (SAKINAH) • নির্মাতা: আবদুর রহমান (Graphics IT)। অ্যাপের ডিজাইন, লোগো, লেআউট ও মৌলিক কোড সর্বস্বত্ব সংরক্ষিত — অনুমতি ছাড়া কপি বা ক্লোন অ্যাপ তৈরি নিষিদ্ধ।"
                        else "© 2026–2027 SAKINAH • Developed by Abdur Rahman (Graphics IT). App code, branding, design & original compilations are All Rights Reserved.",
                        color = TextSecondary, fontSize = 11.sp, lineHeight = 17.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                try { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://graphics-it.cyou"))) } catch (_: Exception) {}
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("graphics-it.cyou", color = GoldHighlight, fontSize = 11.sp, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                try { ctx.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:info@graphics-it.cyou"))) } catch (_: Exception) {}
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (isBn) "ইমেইল করুন" else "Email", color = GoldHighlight, fontSize = 11.sp, maxLines = 1)
                        }
                    }
                }
            }

            settings.cardOrder.forEachIndexed { i, ck ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(ck.name, color = TextPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = { scope.launch { prefs.moveCard(ck, -1, settings.cardOrder) } }, enabled = i > 0) { Icon(Icons.Rounded.ArrowUpward, null, tint = if (i > 0) GoldHighlight else CardBorder, modifier = Modifier.size(16.dp)) }
                    IconButton(onClick = { scope.launch { prefs.moveCard(ck, 1, settings.cardOrder) } }, enabled = i < settings.cardOrder.lastIndex) { Icon(Icons.Rounded.ArrowDownward, null, tint = if (i < settings.cardOrder.lastIndex) GoldHighlight else CardBorder, modifier = Modifier.size(16.dp)) }
                    Switch(ck.id !in settings.hiddenCards, { scope.launch { prefs.toggleCardVisibility(ck, settings.hiddenCards) } })
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { export.launch("sakinah_backup.json") }, modifier = Modifier.weight(1f)) {
                    Text(if (isBn) "ব্যাকআপ এক্সপোর্ট" else "Export JSON", color = GoldHighlight, fontSize = 12.sp)
                }
                OutlinedButton(onClick = { importBackup.launch(arrayOf("application/json", "text/plain", "*/*")) }, modifier = Modifier.weight(1f)) {
                    Text(if (isBn) "ব্যাকআপ রিস্টোর" else "Restore JSON", color = GoldHighlight, fontSize = 12.sp)
                }
            }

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
                                • আজান অডিও: ফজর ও বাকি ৪ ওয়াক্তের অফলাইন MP3 (বিজ্ঞাপনমুক্ত)।
                                • নীতি: কোনো বানানো হাদিস বা ফতোয়া নেই। জটিল ব্যক্তিগত মাসআলার জন্য অবশ্যই অভিজ্ঞ স্থানীয় আলেমের পরামর্শ নিন।
                                • প্রাইভেসি: কোনো বিজ্ঞাপন বা ট্র্যাকার নেই; বন্ধুদের সাথে নিরাপদে শেয়ার করা যাবে।
                                """.trimIndent()
                            } else {
                                """
                                • Quran Arabic: Tanzil v1.1 (CC BY 3.0) — unmodified text, tanzil.net.
                                • Bengali Translation: QuranEnc.com (bengali_mokhtasar V1.0.0).
                                • Audio Streaming: Al Quran Cloud CDN (ad-free).
                                • Bundled Adhan: Offline Fajr & regular Adhan MP3s.
                                • Policy: No fabricated Hadith or fatwas. Consult a qualified scholar for complex rulings.
                                • Privacy: Zero ads or trackers; safe to share with family & friends.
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

    if (showDistricts) {
        var locTab by remember { mutableIntStateOf(0) } // 0 = BD, 1 = World
        var q by remember { mutableStateOf("") }
        var pickedDistrict by remember { mutableStateOf<BdDistrict?>(null) }
        val filteredBd = remember(q) {
            if (q.isBlank()) bdDistricts64 else bdDistricts64.filter {
                it.nameBn.contains(q.trim(), ignoreCase = true) || it.nameEn.contains(q.trim(), ignoreCase = true)
            }
        }
        val filteredWorld = remember(q) {
            if (q.isBlank()) worldCities else worldCities.filter {
                it.cityBn.contains(q.trim(), true) || it.cityEn.contains(q.trim(), true) ||
                    it.countryBn.contains(q.trim(), true) || it.countryEn.contains(q.trim(), true)
            }
        }
        AlertDialog(
            onDismissRequest = { showDistricts = false; pickedDistrict = null },
            containerColor = SurfaceDark,
            title = {
                Text(
                    if (locTab == 1) (if (isBn) "বিশ্বের শহর নির্বাচন" else "Select World City")
                    else if (pickedDistrict == null) (if (isBn) "বাংলাদেশ ও বিশ্বের লোকেশন" else "Location Picker")
                    else (if (isBn) "${pickedDistrict!!.nameBn} — উপজেলা / থানা" else "${pickedDistrict!!.nameEn} — Upazila / Thana"),
                    color = GoldHighlight,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(Modifier.heightIn(max = 400.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (pickedDistrict == null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(locTab == 0, { locTab = 0; q = "" }, { Text(if (isBn) "৬৪ জেলা (BD)" else "Bangladesh", fontSize = 11.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = OnPrimaryColor))
                            FilterChip(locTab == 1, { locTab = 1; q = "" }, { Text(if (isBn) "বিশ্বের শহর" else "World Cities", fontSize = 11.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = OnPrimaryColor))
                        }
                        OutlinedTextField(
                            value = q,
                            onValueChange = { q = it },
                            placeholder = { Text(if (locTab == 0) (if (isBn) "জেলা খুঁজুন..." else "Search district...") else (if (isBn) "শহর বা দেশ খুঁজুন..." else "Search city or country...")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (locTab == 1) {
                        LazyColumn(Modifier.fillMaxWidth()) {
                            items(filteredWorld) { c ->
                                Row(
                                    Modifier.fillMaxWidth().clickable {
                                        val newLabel = if (isBn) c.labelBn else c.labelEn
                                        lat = "%.4f".format(Locale.ENGLISH, c.lat)
                                        lon = "%.4f".format(Locale.ENGLISH, c.lon)
                                        loc = newLabel
                                        scope.launch { prefs.updateLocationOnly(newLabel, c.lat, c.lon) }
                                        showDistricts = false
                                    }.padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(if (isBn) "${c.cityBn}, ${c.countryBn}" else "${c.cityEn}, ${c.countryEn}", color = TextPrimary, fontSize = 13.sp)
                                    Icon(Icons.Rounded.Public, null, tint = GoldPrimary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    } else if (pickedDistrict == null) {
                        LazyColumn(Modifier.fillMaxWidth()) {
                            items(filteredBd) { d ->
                                Row(
                                    Modifier.fillMaxWidth().clickable { pickedDistrict = d }.padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(if (isBn) "${d.nameBn} (${d.nameEn})" else d.nameEn, color = TextPrimary, fontSize = 13.sp)
                                    Icon(Icons.Rounded.ChevronRight, null, tint = GoldHighlight, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    } else {
                        val upzList = remember(pickedDistrict) { upazilasForDistrict(pickedDistrict!!) }
                        LazyColumn(Modifier.fillMaxWidth()) {
                            items(upzList) { u ->
                                Row(
                                    Modifier.fillMaxWidth().clickable {
                                        val d = pickedDistrict!!
                                        val newLabel = if (isBn) "${u.nameBn}, ${d.nameBn}" else "${u.nameEn}, ${d.nameEn}"
                                        lat = "%.4f".format(Locale.ENGLISH, d.lat + u.latOffset)
                                        lon = "%.4f".format(Locale.ENGLISH, d.lon + u.lonOffset)
                                        loc = newLabel
                                        scope.launch { prefs.updateLocationOnly(newLabel, d.lat + u.latOffset, d.lon + u.lonOffset) }
                                        pickedDistrict = null
                                        showDistricts = false
                                    }.padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(if (isBn) "${u.nameBn} (${u.nameEn})" else u.nameEn, color = TextPrimary, fontSize = 13.sp)
                                    Icon(Icons.Rounded.Check, null, tint = OfflineGreen, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (pickedDistrict != null) {
                    TextButton(onClick = { pickedDistrict = null }) {
                        Text(if (isBn) "← জেলা তালিকা" else "← Districts", color = GoldHighlight)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showDistricts = false; pickedDistrict = null }) {
                    Text(if (isBn) "বন্ধ" else "Close", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun DiagnosticRow(label: String, ok: Boolean, isBn: Boolean, onFix: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.Warning, null, tint = if (ok) OfflineGreen else GoldPrimary, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, color = TextPrimary, fontSize = 11.sp)
        }
        if (!ok) {
            TextButton(onClick = onFix, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                Text(if (isBn) "চালু করুন" else "Enable", color = GoldHighlight, fontSize = 10.sp)
            }
        } else {
            Text(if (isBn) "ঠিক আছে" else "OK", color = OfflineGreen, fontSize = 10.sp)
        }
    }
}
