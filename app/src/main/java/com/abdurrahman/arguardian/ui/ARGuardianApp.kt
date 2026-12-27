package com.abdurrahman.arguardian.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdurrahman.arguardian.R
import com.abdurrahman.arguardian.ui.theme.CardBorder
import com.abdurrahman.arguardian.ui.theme.CardDark
import com.abdurrahman.arguardian.ui.theme.GoldHighlight
import com.abdurrahman.arguardian.ui.theme.GoldPrimary
import com.abdurrahman.arguardian.ui.theme.MatteBlack
import com.abdurrahman.arguardian.ui.theme.OfflineGreen
import com.abdurrahman.arguardian.ui.theme.SurfaceDark
import com.abdurrahman.arguardian.ui.theme.TextPrimary
import com.abdurrahman.arguardian.ui.theme.TextSecondary

private data class NavTab(
    val label: String,
    val icon: ImageVector,
    val phaseInfo: String,
    val description: String
)

private val mainTabs = listOf(
    NavTab(
        label = "Home",
        icon = Icons.Rounded.Home,
        phaseInfo = "Phase 1 — Dashboard & Profile",
        description = "Customizable dashboard, live date & prayer countdown, battery & offline indicators."
    ),
    NavTab(
        label = "Notes",
        icon = Icons.Rounded.EditNote,
        phaseInfo = "Phase 2 — Smart Notepad & Vault",
        description = "Unlimited offline notes, folders, checklists, PDF/photo/voice attachments & encrypted 6-digit PIN Vault."
    ),
    NavTab(
        label = "Library",
        icon = Icons.Rounded.MenuBook,
        phaseInfo = "Phase 5 — Islamic Digital Library",
        description = "Complete unmodified Tanzil Quran, attributed translations, open Hadith sets, Adhkar & personal Tafsir PDFs."
    ),
    NavTab(
        label = "Salah",
        icon = Icons.Rounded.Mosque,
        phaseInfo = "Phase 3 & 4 — Salah, Qibla & Alarms",
        description = "Astronomical prayer times, sensor Qibla compass, offline MP3 Adhan, Tasbih & holiday-aware alarms."
    ),
    NavTab(
        label = "Hub",
        icon = Icons.Rounded.Dashboard,
        phaseInfo = "Phase 6 — Study, Work & Finance",
        description = "Editable study routine, Graphics IT project tracker & personal finance manager in ৳ BDT."
    )
)

@Composable
fun ARGuardianApp() {
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    val activeTab = mainTabs[selectedTabIndex]

    Scaffold(
        containerColor = MatteBlack,
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceDark,
                tonalElevation = 0.dp
            ) {
                mainTabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label, fontSize = 11.sp) },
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
            HeaderBar()

            if (selectedTabIndex == 0) {
                ProfileHeroCard()
                PhaseStatusCard()
                UpcomingModulesPreview()
            } else {
                PlaceholderModuleCard(activeTab)
            }
        }
    }
}

@Composable
private fun HeaderBar() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "AR GUARDIAN",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                color = GoldHighlight
            )
            Text(
                text = "Personal Life & Islamic Companion",
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
        Surface(
            color = CardDark,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, OfflineGreen.copy(alpha = 0.45f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(OfflineGreen)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Offline Ready",
                    fontSize = 11.sp,
                    color = OfflineGreen,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun ProfileHeroCard() {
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
                    .size(78.dp)
                    .clip(CircleShape)
                    .border(2.dp, GoldPrimary, CircleShape)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "ABDUR RAHMAN",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Laksam, Cumilla • Bangladesh",
                    fontSize = 12.sp,
                    color = GoldHighlight
                )
                Text(
                    text = "Phase 0 Native Build Installed",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun PhaseStatusCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = GoldPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Zero-Internet Foundation Active",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
            }
            Text(
                text = "This native Kotlin + Jetpack Compose shell has zero INTERNET permissions, zero ads, and zero trackers. Every module from Phases 1–7 will build cleanly on top of this foundation.",
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun UpcomingModulesPreview() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "DEVELOPMENT ROADMAP",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.2.sp,
            color = GoldPrimary
        )
        mainTabs.drop(1).forEach { tab ->
            Card(
                modifier = Modifier.fillMaxWidth(),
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
                            text = tab.phaseInfo,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Text(
                            text = tab.description,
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
private fun PlaceholderModuleCard(tab: NavTab) {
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
                imageVector = if (tab.label == "Notes") Icons.Rounded.Lock else Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = GoldPrimary,
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = tab.phaseInfo,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = GoldHighlight
            )
            Text(
                text = tab.description,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Planned in upcoming development phase",
                fontSize = 12.sp,
                color = Color(0xFF7B7B8A)
            )
        }
    }
}
