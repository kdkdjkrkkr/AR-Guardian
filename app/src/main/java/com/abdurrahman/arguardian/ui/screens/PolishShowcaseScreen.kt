package com.abdurrahman.arguardian.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdurrahman.arguardian.data.BangabdaHelper
import com.abdurrahman.arguardian.data.GuardianSettings
import com.abdurrahman.arguardian.ui.filterNumInput
import com.abdurrahman.arguardian.ui.fmtNum
import com.abdurrahman.arguardian.ui.parseBnDouble
import com.abdurrahman.arguardian.ui.theme.*
import com.abdurrahman.arguardian.util.GreetingCardMaker
import com.abdurrahman.arguardian.util.MasterStore
import java.time.LocalDate

@Composable
fun PolishShowcaseSection(settings: GuardianSettings, isBn: Boolean) {
    val ctx = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val store = remember { MasterStore(ctx) }
    val todayBangabda = remember { BangabdaHelper.toBangabda(LocalDate.now()) }

    // Bangabda + Qibla Haptic Pulse
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f))) {
        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(if (isBn) "আজকের বাংলা তারিখ (বঙ্গাব্দ)" else "Today's Bangabda", color = TextSecondary, fontSize = 11.sp)
                Text(fmtNum(todayBangabda, isBn), color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            OutlinedButton(onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                Toast.makeText(ctx, if (isBn) "হ্যাপটিক-গ্লো সক্রিয়!" else "Haptic glow pulse!", Toast.LENGTH_SHORT).show()
            }) {
                Text(if (isBn) "হ্যাপটিক টেস্ট" else "Haptic", color = GoldHighlight, fontSize = 10.sp)
            }
        }
    }

    // 365-Day Golden Heatmap Preview (52x7 compact grid)
    val doneJuz = store.completedJuzCount()
    val istighfar = store.getIstighfarToday()
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (isBn) "৩৬৫-দিনের গোল্ডেন ইবাদত হিটম্যাপ" else "365-Day Golden Heatmap", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Canvas(Modifier.fillMaxWidth().height(54.dp)) {
                val cols = 30
                val rows = 7
                val gap = 3f
                val cellW = (size.width - gap * (cols - 1)) / cols
                val cellH = (size.height - gap * (rows - 1)) / rows
                for (c in 0 until cols) {
                    for (r in 0 until rows) {
                        val idx = c * rows + r
                        val color = when {
                            idx < doneJuz -> GoldPrimary
                            idx == doneJuz && istighfar > 0 -> OfflineGreen
                            else -> CardBorder.copy(alpha = 0.55f)
                        }
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(c * (cellW + gap), r * (cellH + gap)),
                            size = Size(cellW, cellH),
                            cornerRadius = CornerRadius(3f, 3f)
                        )
                    }
                }
            }
            Text(
                "সাপ্তাহিক Rizq & Barakah: খতম ${fmtNum("$doneJuz/30", isBn)} পারা • ইস্তিগফার ${fmtNum(istighfar.toString(), isBn)}× • সদকা ${settings.currencySymbol}${fmtNum("%.0f".format(store.getSadaqahTotal()), isBn)}",
                color = OfflineGreen, fontSize = 11.sp
            )
        }
    }

    // Royal Greeting Card PNG Image Maker (saves to Pictures/SAKINAH)
    var cardPreset by remember { mutableIntStateOf(0) }
    val presets = listOf(
        "জুমুআ মোবারক" to "আল্লাহ আপনার ও আপনার পরিবারের ওপর অশেষ রহমত ও প্রশান্তি বর্ষণ করুন।",
        "রমজান মোবারক" to "পবিত্র রমজানের বরকত, ক্ষমা ও তাকওয়া আমাদের জীবনকে আলোকিত করুক।",
        "ঈদ মোবারক" to "তাকাব্বালাল্লাহু মিন্না ওয়া মিনকুম — ঈদের আনন্দ ছড়িয়ে পড়ুক সবার ঘরে।"
    )
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(SurfaceDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (isBn) "রয়্যাল গ্রিটিং কার্ড ইমেজ মেকার (PNG)" else "Royal Greeting Card Maker (PNG)", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                presets.forEachIndexed { idx, p ->
                    FilterChip(cardPreset == idx, { cardPreset = idx }, { Text(p.first, fontSize = 10.sp) })
                }
            }
            Button(
                onClick = {
                    val (t, sub) = presets[cardPreset]
                    val ok = GreetingCardMaker.saveRoyalCardToGallery(ctx, t, sub)
                    Toast.makeText(
                        ctx,
                        if (ok) (if (isBn) "গ্যালারিতে সেভ হয়েছে (Pictures/SAKINAH)!" else "Saved to Gallery!")
                        else (if (isBn) "সেভ করা যায়নি" else "Failed to save"),
                        Toast.LENGTH_SHORT
                    ).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MatteBlack),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isBn) "১০৮০×১০৮০ PNG কার্ড গ্যালারিতে সেভ করুন" else "Save 1080×1080 PNG to Gallery", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    // Separate Qurbani Share Calculator
    var animalPrice by remember { mutableStateOf("") }
    var shares by remember { mutableStateOf("7") }
    val perShare = if (parseBnDouble(shares, 1.0) > 0) parseBnDouble(animalPrice) / parseBnDouble(shares, 1.0) else 0.0
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (isBn) "কুরবানি হিসাব ক্যালকুলেটর" else "Qurbani Share Calculator", color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(animalPrice, { animalPrice = filterNumInput(it, true) }, label = { Text("মোট দাম (${settings.currencySymbol})") }, singleLine = true, modifier = Modifier.weight(1.3f))
                OutlinedTextField(shares, { shares = filterNumInput(it, false, 1) }, label = { Text("ভাগ (১/৭)") }, singleLine = true, modifier = Modifier.weight(0.7f))
            }
            if (perShare > 0) {
                Text("প্রতি ভাগের খরচ: ${settings.currencySymbol}${fmtNum("%.0f".format(perShare), isBn)} (গরু/উটে সর্বোচ্চ ৭ ভাগ, ছাগল/ভেড়ায় ১ ভাগ)", color = OfflineGreen, fontSize = 11.sp)
            }
        }
    }
}
