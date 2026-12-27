package com.abdurrahman.arguardian.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.abdurrahman.arguardian.R
import com.abdurrahman.arguardian.data.DashboardCardKey
import com.abdurrahman.arguardian.data.GuardianPreferences
import com.abdurrahman.arguardian.data.GuardianSettings
import com.abdurrahman.arguardian.ui.theme.CardBorder
import com.abdurrahman.arguardian.ui.theme.CardDark
import com.abdurrahman.arguardian.ui.theme.GoldHighlight
import com.abdurrahman.arguardian.ui.theme.GoldPrimary
import com.abdurrahman.arguardian.ui.theme.MatteBlack
import com.abdurrahman.arguardian.ui.theme.OfflineGreen
import com.abdurrahman.arguardian.ui.theme.SurfaceDark
import com.abdurrahman.arguardian.ui.theme.TextPrimary
import com.abdurrahman.arguardian.ui.theme.TextSecondary
import com.abdurrahman.arguardian.ui.theme.WarnAmber
import com.abdurrahman.arguardian.util.rememberDeviceStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class NavTab(
    val icon: ImageVector,
    val labelBn: String,
    val labelEn: String,
    val phaseBn: String,
    val phaseEn: String,
    val descBn: String,
    val descEn: String
)

private val mainTabs = listOf(
    NavTab(Icons.Rounded.Home, "হোম", "Home", "Phase 1 — ড্যাশবোর্ড", "Phase 1 — Dashboard", "", ""),
    NavTab(
        Icons.Rounded.EditNote,
        "নোট", "Notes",
        "Phase 2 — স্মার্ট নোটপ্যাড ও ভল্ট",
        "Phase 2 — Smart Notepad & Vault",
        "আনলিমিটেড অফলাইন নোট, ফোল্ডার, চেকলিস্ট, ছবি/PDF/ভয়েস অ্যাটাচমেন্ট এবং এনক্রিপ্টেড ৬ ডিজিট PIN ভল্ট।",
        "Unlimited offline notes, folders, checklists, photo/PDF/voice attachments & encrypted 6-digit PIN Vault."
    ),
    NavTab(
        Icons.Rounded.MenuBook,
        "লাইব্রেরি", "Library",
        "Phase 5 — ইসলামিক ডিজিটাল লাইব্রেরি",
        "Phase 5 — Islamic Digital Library",
        "Tanzil অপরিবর্তিত কুরআন (১১৪ সূরা), অনুবাদ, আজকার/দোয়া, ওপেন হাদিস সেট ও ব্যক্তিগত তাফসির PDF।",
        "Unmodified Tanzil Quran (114 Surahs), attributed translations, Adhkar/Duas, open Hadith sets & personal Tafsir PDFs."
    ),
    NavTab(
        Icons.Rounded.Mosque,
        "নামাজ", "Salah",
        "Phase 3 ও 4 — নামাজ, কিবলা ও অ্যালার্ম",
        "Phase 3 & 4 — Salah, Qibla & Alarms",
        "জ্যোতির্বিদ্যাভিত্তিক নামাজের সময়, সেন্সর কিবলা কম্পাস, অফলাইন MP3 আজান, তাসবিহ ও ছুটির দিন স্কিপ অ্যালার্ম।",
        "Astronomical prayer times, sensor Qibla compass, offline MP3 Adhan, Tasbih & holiday-aware alarms."
    ),
    NavTab(
        Icons.Rounded.Dashboard,
        "হাব", "Hub",
        "Phase 6 — স্টাডি, কাজ ও ফাইন্যান্স",
        "Phase 6 — Study, Work & Finance",
        "এডিটযোগ্য স্টাডি রুটিন, Graphics IT প্রজেক্ট ট্র্যাকার এবং ৳ BDT পার্সোনাল ফাইন্যান্স ম্যানেজার।",
        "Editable study routine, Graphics IT project tracker & personal finance manager in ৳ BDT."
    )
)

@Composable
fun ARGuardianApp(settings: GuardianSettings, prefs: GuardianPreferences) {
    val s = remember(settings.language) { stringsFor(settings.language) }
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showPhotoDialog by remember { mutableStateOf(false) }
    var reminderIndex by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        containerColor = MatteBlack,
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceDark,
                tonalElevation = 0.dp
            ) {
                mainTabs.forEachIndexed { index, tab ->
                    val label = if (s.isBn) tab.labelBn else tab.labelEn
                    NavigationBarItem(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        icon = { Icon(tab.icon, contentDescription = label) },
                        label = { Text(label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MatteBlack,
                            selectedTextColor = GoldHighlight,
                            indicatorColor = GoldPrimary,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            HeaderBar(
                appTitle = settings.appTitle,
                s = s,
                onOpenSettings = { showSettingsSheet = true }
            )

            if (selectedTabIndex == 0) {
                val visibleCards = settings.cardOrder.filter { it.id !in settings.hiddenCards }
                visibleCards.forEach { cardKey ->
                    when (cardKey) {
                        DashboardCardKey.PROFILE -> ProfileHeroCard(
                            settings = settings,
                            s = s,
                            onPhotoClick = { showPhotoDialog = true }
                        )
                        DashboardCardKey.CLOCK_HIJRI -> LiveClockHijriCard(
                            hijriOffset = settings.hijriOffsetDays,
                            s = s
                        )
                        DashboardCardKey.SYSTEM_STATUS -> RealSystemStatusCard(
                            s = s,
                            onCustomizeClick = { showSettingsSheet = true }
                        )
                        DashboardCardKey.REMINDER -> DailyReminderCard(
                            reminder = dailyReminders[reminderIndex % dailyReminders.size],
                            s = s,
                            onNext = { reminderIndex = (reminderIndex + 1) % dailyReminders.size }
                        )
                        DashboardCardKey.ROADMAP -> UpcomingModulesPreview(
                            s = s,
                            onTabJump = { selectedTabIndex = it }
                        )
                    }
                }
            } else {
                PlaceholderModuleCard(mainTabs[selectedTabIndex], s)
            }
        }
    }

    if (showSettingsSheet) {
        SettingsBottomSheet(
            settings = settings,
            prefs = prefs,
            s = s,
            onDismiss = { showSettingsSheet = false }
        )
    }

    if (showPhotoDialog) {
        PhotoViewerDialog(s = s, onDismiss = { showPhotoDialog = false })
    }
}

@Composable
private fun HeaderBar(
    appTitle: String,
    s: AppStrings,
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = appTitle,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                color = GoldHighlight
            )
            Text(
                text = s.subtitle,
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color = CardDark,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, OfflineGreen.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(OfflineGreen)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = s.offlineAppBadge,
                        fontSize = 10.sp,
                        color = OfflineGreen,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = s.settingsTitle,
                    tint = GoldHighlight
                )
            }
        }
    }
}

@Composable
private fun ProfileHeroCard(
    settings: GuardianSettings,
    s: AppStrings,
    onPhotoClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.profile_aqsa),
                contentDescription = "Abdur Rahman at Masjid al-Aqsa",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .border(2.dp, GoldPrimary, CircleShape)
                    .clickable { onPhotoClick() }
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = settings.displayName,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = settings.locationLabel,
                    fontSize = 12.sp,
                    color = GoldHighlight
                )
                Text(
                    text = s.phaseBadge,
                    fontSize = 11.sp,
                    color = TextSecondary
                )
                Text(
                    text = s.tapToViewPhoto,
                    fontSize = 10.sp,
                    color = GoldPrimary.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun LiveClockHijriCard(hijriOffset: Int, s: AppStrings) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1000L)
        }
    }

    val timeStr = remember(now, s.isBn) {
        val raw = now.format(DateTimeFormatter.ofPattern("hh:mm:ss a", Locale.ENGLISH))
        if (s.isBn) toBanglaDigits(raw) else raw
    }
    val dateStr = remember(now, s.isBn) {
        val raw = now.format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy", Locale.ENGLISH))
        if (s.isBn) toBanglaDigits(raw) else raw
    }
    val hijriStr = remember(now.toLocalDate(), hijriOffset, s.isBn) {
        val hDate = HijrahDate.from(now.toLocalDate().plusDays(hijriOffset.toLong()))
        val raw = DateTimeFormatter.ofPattern("dd MMMM yyyy 'AH'", Locale.ENGLISH).format(hDate)
        if (s.isBn) toBanglaDigits(raw) else raw
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = timeStr,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldHighlight
                )
                Text(
                    text = dateStr,
                    fontSize = 12.sp,
                    color = TextPrimary
                )
                Text(
                    text = hijriStr,
                    fontSize = 12.sp,
                    color = GoldPrimary
                )
            }
            Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = GoldPrimary.copy(alpha = 0.7f),
                modifier = Modifier.size(34.dp)
            )
        }
    }
}

@Composable
private fun RealSystemStatusCard(s: AppStrings, onCustomizeClick: () -> Unit) {
    val status = rememberDeviceStatus()
    val pctText = if (s.isBn) "${toBanglaDigits(status.batteryPercent.toString())}%" else "${status.batteryPercent}%"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusChip(
                    icon = if (status.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    title = "${s.batteryLabel}: $pctText",
                    subtitle = if (status.isCharging) s.chargingText else s.dischargingText,
                    accent = if (status.batteryPercent > 20) OfflineGreen else WarnAmber,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                StatusChip(
                    icon = if (status.isDeviceOnline) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                    title = s.phoneNetworkLabel,
                    subtitle = if (status.isDeviceOnline) s.onlineText else s.offlineText,
                    accent = if (status.isDeviceOnline) GoldHighlight else OfflineGreen,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = OfflineGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${s.appModeLabel}: ${s.zeroInternetText}",
                        fontSize = 12.sp,
                        color = OfflineGreen
                    )
                }
                TextButton(onClick = onCustomizeClick) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = GoldHighlight,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = s.customizeDashboard,
                        fontSize = 11.sp,
                        color = GoldHighlight
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusChip(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = SurfaceDark,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Text(subtitle, fontSize = 10.sp, color = accent)
            }
        }
    }
}

@Composable
private fun DailyReminderCard(
    reminder: ReminderItem,
    s: AppStrings,
    onNext: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${s.reminderTitle} • ${if (s.isBn) reminder.tagBn else reminder.tagEn}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GoldPrimary
                )
                IconButton(onClick = onNext, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = s.nextReminderBtn,
                        tint = GoldHighlight,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = if (s.isBn) reminder.textBn else reminder.textEn,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun UpcomingModulesPreview(s: AppStrings, onTabJump: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = s.roadmapTitle,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.2.sp,
            color = GoldPrimary
        )
        mainTabs.drop(1).forEachIndexed { offsetIdx, tab ->
            val tabIndex = offsetIdx + 1
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onTabJump(tabIndex) },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = null,
                        tint = GoldHighlight,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (s.isBn) tab.phaseBn else tab.phaseEn,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Text(
                            text = if (s.isBn) tab.descBn else tab.descEn,
                            fontSize = 12.sp,
                            color = TextSecondary,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaceholderModuleCard(tab: NavTab, s: AppStrings) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = if (tab.labelEn == "Notes") Icons.Rounded.Lock else Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = GoldPrimary,
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = if (s.isBn) tab.phaseBn else tab.phaseEn,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = GoldHighlight,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (s.isBn) tab.descBn else tab.descEn,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = s.upcomingHint,
                fontSize = 12.sp,
                color = Color(0xFF7B7B8A)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsBottomSheet(
    settings: GuardianSettings,
    prefs: GuardianPreferences,
    s: AppStrings,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var titleInput by remember(settings.appTitle) { mutableStateOf(settings.appTitle) }
    var nameInput by remember(settings.displayName) { mutableStateOf(settings.displayName) }
    var locInput by remember(settings.locationLabel) { mutableStateOf(settings.locationLabel) }
    var savedMsg by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceDark,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = s.settingsTitle,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = GoldHighlight
            )

            // Language Switch (Bengali / English only)
            Text(s.languageLabel, fontSize = 12.sp, color = GoldPrimary, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = settings.language == "bn",
                    onClick = { scope.launch { prefs.updateLanguage("bn") } },
                    label = { Text("বাংলা") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldPrimary,
                        selectedLabelColor = MatteBlack
                    )
                )
                FilterChip(
                    selected = settings.language == "en",
                    onClick = { scope.launch { prefs.updateLanguage("en") } },
                    label = { Text("English") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldPrimary,
                        selectedLabelColor = MatteBlack
                    )
                )
            }

            // Font Size
            Text(s.fontSizeLabel, fontSize = 12.sp, color = GoldPrimary, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0.9f to s.fontSmall, 1.0f to s.fontNormal, 1.15f to s.fontLarge).forEach { (scale, lbl) ->
                    FilterChip(
                        selected = kotlin.math.abs(settings.fontScale - scale) < 0.02f,
                        onClick = { scope.launch { prefs.updateFontScale(scale) } },
                        label = { Text(lbl) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary,
                            selectedLabelColor = MatteBlack
                        )
                    )
                }
            }

            // Hijri Offset
            Text(s.hijriOffsetLabel, fontSize = 12.sp, color = GoldPrimary, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (-2..2).forEach { off ->
                    val label = if (off > 0) "+$off" else "$off"
                    FilterChip(
                        selected = settings.hijriOffsetDays == off,
                        onClick = { scope.launch { prefs.updateHijriOffset(off) } },
                        label = { Text(if (s.isBn) toBanglaDigits(label) else label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary,
                            selectedLabelColor = MatteBlack
                        )
                    )
                }
            }

            // Profile Fields
            Text(s.profileSection, fontSize = 12.sp, color = GoldPrimary, fontWeight = FontWeight.SemiBold)
            val tfColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GoldPrimary,
                unfocusedBorderColor = CardBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedLabelColor = GoldHighlight,
                unfocusedLabelColor = TextSecondary
            )
            OutlinedTextField(
                value = titleInput,
                onValueChange = { titleInput = it },
                label = { Text(s.appTitleLabel) },
                singleLine = true,
                colors = tfColors,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                label = { Text(s.displayNameLabel) },
                singleLine = true,
                colors = tfColors,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = locInput,
                onValueChange = { locInput = it },
                label = { Text(s.locationLabel) },
                singleLine = true,
                colors = tfColors,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    scope.launch {
                        prefs.updateProfile(titleInput, nameInput, locInput)
                        savedMsg = true
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(s.saveBtn, fontWeight = FontWeight.Bold)
            }
            if (savedMsg) {
                Text(s.savedToast, fontSize = 12.sp, color = OfflineGreen)
            }

            // Dashboard Card Reorder & Toggle
            Text(s.cardsSectionTitle, fontSize = 12.sp, color = GoldPrimary, fontWeight = FontWeight.SemiBold)
            settings.cardOrder.forEachIndexed { idx, cardKey ->
                val isVisible = cardKey.id !in settings.hiddenCards
                val cardName = when (cardKey) {
                    DashboardCardKey.PROFILE -> s.cardProfileName
                    DashboardCardKey.CLOCK_HIJRI -> s.cardClockName
                    DashboardCardKey.SYSTEM_STATUS -> s.cardStatusName
                    DashboardCardKey.REMINDER -> s.cardReminderName
                    DashboardCardKey.ROADMAP -> s.cardRoadmapName
                }
                Surface(
                    color = CardDark,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(cardName, fontSize = 13.sp, color = TextPrimary, modifier = Modifier.weight(1f))
                        IconButton(
                            onClick = { scope.launch { prefs.moveCard(cardKey, -1, settings.cardOrder) } },
                            enabled = idx > 0,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Rounded.ArrowUpward, contentDescription = null, tint = if (idx > 0) GoldHighlight else CardBorder, modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = { scope.launch { prefs.moveCard(cardKey, 1, settings.cardOrder) } },
                            enabled = idx < settings.cardOrder.lastIndex,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Rounded.ArrowDownward, contentDescription = null, tint = if (idx < settings.cardOrder.lastIndex) GoldHighlight else CardBorder, modifier = Modifier.size(18.dp))
                        }
                        Switch(
                            checked = isVisible,
                            onCheckedChange = {
                                scope.launch { prefs.toggleCardVisibility(cardKey, settings.hiddenCards) }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MatteBlack,
                                checkedTrackColor = GoldPrimary
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PhotoViewerDialog(s: AppStrings, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MatteBlack.copy(alpha = 0.96f))
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.profile_aqsa),
                    contentDescription = "Abdur Rahman at Masjid al-Aqsa",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .border(2.dp, GoldPrimary, RoundedCornerShape(18.dp))
                )
                Text(s.photoNote, fontSize = 12.sp, color = GoldHighlight)
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(s.closeBtn, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
