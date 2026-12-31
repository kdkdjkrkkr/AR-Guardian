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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdurrahman.arguardian.data.*
import com.abdurrahman.arguardian.ui.theme.*

private data class ToolCardDef(val id: String, val icon: ImageVector, val bn: String, val en: String, val descBn: String, val descEn: String)

private val toolCards = listOf(
    ToolCardDef("guides", Icons.Rounded.AccessibilityNew, "চিত্রসহ নামাজ, বিবাহ ও জানাযা", "Illustrated Salah, Nikah & Janazah", "মুখবিহীন শালীন চিত্রে নারী-পুরুষ-শিশু ও অসুস্থ অবস্থার নামাজ, বিবাহ ও জানাযার নমুনা", "Faceless visual guides for Salah, Nikah dialogue & Janazah"),
    ToolCardDef("master", Icons.Rounded.TrackChanges, "ইবাদত ও ট্র্যাকার", "Worship Tracker", "কাযা, খতম, কুইজ, আরবি বর্ণমালা ও জার্নাল", "Qaza, Khatam, Quiz, Alphabet & Journal"),
    ToolCardDef("extended", Icons.Rounded.AutoAwesome, "কার্ড, হিটম্যাপ ও আরও টুলস", "Cards, Heatmap & More", "৩৬৫ দিনের হিটম্যাপ, গ্রিটিং কার্ড ও কুরবানি হিসাব", "365 Heatmap, Greeting Card & Qurbani"),
    ToolCardDef("savings", Icons.Rounded.Savings, "৩৬৫ দিনের টাকা জমানো", "365-Day Savings Tracker", "প্রতিদিনের জমানো টাকা, লক্ষ্য ও অগ্রগতির হিসাব", "Daily savings log, 365-day progress & goal"),
    ToolCardDef("calendar", Icons.Rounded.CalendarMonth, "হিজরি ক্যালেন্ডার ও ২০২৭ ছুটি", "Hijri Calendar & 2027 Holidays", "ইসলামিক তারিখ, উৎসব ও ২০২৭ সালের সরকারি ছুটি", "Islamic dates, festivals & official 2027 BD holidays"),
    ToolCardDef("hub", Icons.Rounded.Dashboard, "পড়া, কাজ ও হিসাব (হাব)", "Study, Work & Finance", "দৈনন্দিন বাজেট, আয়-ব্যয় ও কাজের তালিকা", "Daily budget, expenses & tasks"),
    ToolCardDef("notes", Icons.Rounded.EditNote, "ব্যক্তিগত নোটস ও ভল্ট", "Notes & Vault", "নোট, চেকলিস্ট ও গোপনীয় ভল্ট সংরক্ষণ", "Notes, checklists & private vault")
)

@Composable
fun ToolsHubScreen(
    db: GuardianDatabase,
    vaultDb: VaultDatabase,
    settings: GuardianSettings,
    prefs: GuardianPreferences,
    isBn: Boolean,
    onStatsChanged: () -> Unit
) {
    var activeTool by remember { mutableStateOf<String?>(null) }

    if (activeTool != null) {
        val currentTitle = toolCards.find { it.id == activeTool }?.let { if (isBn) it.bn else it.en } ?: ""
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { activeTool = null }) {
                    Icon(Icons.Rounded.ArrowBack, "Back", tint = GoldHighlight)
                }
                Text(currentTitle, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoldHighlight)
            }
            when (activeTool) {
                "guides" -> IllustratedGuidesScreen(isBn = isBn)
                "master" -> MasterSuiteScreen(settings, isBn)
                "extended" -> ExtendedFeaturesScreen(settings, isBn)
                "savings" -> SavingsTrackerScreen(settings = settings, isBn = isBn)
                "calendar" -> CalendarScreen(settings = settings, prefs = prefs, isBn = isBn)
                "hub" -> HubScreen(db, settings, isBn, onStatsChanged)
                "notes" -> NotesVaultScreen(db, vaultDb, isBn, onStatsChanged)
            }
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            if (isBn) "সব ডিজিটাল টুলস ও ইউটিলিটি" else "All Digital Tools & Utilities",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = GoldHighlight
        )
        Text(
            if (isBn) "আগে যেগুলো লাইব্রেরির ভেতরে লুকানো ছিল, এখন সব এখানে ১ ট্যাপে পাবেন।" else "All tools previously inside Library are now organized right here.",
            fontSize = 12.sp,
            color = TextSecondary
        )
        toolCards.forEach { tc ->
            Card(
                Modifier.fillMaxWidth().clickable { activeTool = tc.id },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(CardDark),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(color = GoldPrimary.copy(alpha = 0.14f), shape = RoundedCornerShape(12.dp)) {
                        Icon(tc.icon, null, tint = GoldPrimary, modifier = Modifier.padding(10.dp).size(26.dp))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(if (isBn) tc.bn else tc.en, fontSize = if (settings.easyMode) 16.sp else 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(if (isBn) tc.descBn else tc.descEn, fontSize = 11.sp, color = TextSecondary)
                    }
                    Icon(Icons.Rounded.ChevronRight, null, tint = GoldHighlight)
                }
            }
        }
    }
}
