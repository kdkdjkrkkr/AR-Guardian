package com.abdurrahman.arguardian.ui.screens

import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdurrahman.arguardian.data.GuardianPreferences
import com.abdurrahman.arguardian.data.GuardianSettings
import com.abdurrahman.arguardian.data.SurahInfo
import com.abdurrahman.arguardian.data.all114Surahs
import com.abdurrahman.arguardian.ui.fmtNum
import com.abdurrahman.arguardian.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class QuranAyah(val number: Int, val arabic: String, val bengali: String, val footnotes: String = "")

private val qariOptions = listOf(
    "ar.alafasy" to "Alafasy",
    "ar.husary" to "Husary",
    "ar.shuraim" to "Shuraim"
)

@Composable
fun QuranReaderScreen(
    surah: SurahInfo,
    settings: GuardianSettings,
    prefs: GuardianPreferences,
    isBn: Boolean,
    onSelectSurah: (SurahInfo) -> Unit,
    onBack: () -> Unit
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var ayahs by remember(surah.number) { mutableStateOf<List<QuranAyah>>(emptyList()) }
    var loading by remember(surah.number) { mutableStateOf(true) }
    var errorMsg by remember(surah.number) { mutableStateOf<String?>(null) }
    var showArabicInTranslation by remember { mutableStateOf(true) }
    var currentPage by remember(surah.number) { mutableIntStateOf(0) }
    val pageSize = 10

    // 3-Mode Reading Switch: 0 = Reading Only (Arabic), 1 = Translation, 2 = Tafsir & Study
    val mode = settings.quranReadingMode

    // Streaming audio state (online only, NO download option)
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(false) }
    var posMs by remember { mutableIntStateOf(0) }
    var durMs by remember { mutableIntStateOf(0) }
    var audioErr by remember { mutableStateOf<String?>(null) }

    fun releaseAudio() {
        try {
            player?.stop()
            player?.release()
        } catch (_: Exception) { }
        player = null
        isPlaying = false
        isBuffering = false
        posMs = 0
        durMs = 0
    }

    DisposableEffect(surah.number, settings.selectedQari) {
        onDispose { releaseAudio() }
    }

    LaunchedEffect(isPlaying, player) {
        while (isPlaying && player != null) {
            try {
                posMs = player?.currentPosition ?: 0
                durMs = (player?.duration ?: 0).coerceAtLeast(0)
            } catch (_: Exception) { }
            delay(500L)
        }
    }

    LaunchedEffect(surah.number) {
        loading = true
        errorMsg = null
        ayahs = emptyList()
        val loaded = withContext(Dispatchers.IO) { loadSurahAyahs(ctx, surah.number) }
        if (loaded.isNotEmpty()) {
            ayahs = loaded
            prefs.updateLastRead(surah.number, 1)
        } else {
            errorMsg = if (isBn) {
                "এই সূরার অফলাইন ফাইলটি পাওয়া যায়নি। ইন্টারনেট চালু থাকলে আবার চেষ্টা করুন।"
            } else {
                "Offline text not bundled for this surah. Check internet and tap Retry."
            }
        }
        loading = false
    }

    fun startStream() {
        releaseAudio()
        isBuffering = true
        audioErr = null
        val url = "https://cdn.islamic.network/quran/audio-surah/128/${settings.selectedQari}/${surah.number}.mp3"
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener {
                    isBuffering = false
                    durMs = it.duration.coerceAtLeast(0)
                    it.start()
                    isPlaying = true
                }
                setOnCompletionListener { isPlaying = false; posMs = 0 }
                setOnErrorListener { _, _, _ ->
                    isBuffering = false; isPlaying = false
                    audioErr = if (isBn) "অডিও চালু করা যায়নি। ইন্টারনেট সংযোগ দেখুন।" else "Could not stream audio. Check internet."
                    true
                }
                prepareAsync()
            }
            player = mp
        } catch (_: Exception) {
            isBuffering = false
            audioErr = if (isBn) "অডিও স্ট্রিম শুরু করতে সমস্যা হয়েছে।" else "Failed to start audio stream."
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Header Bar
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { releaseAudio(); onBack() }) {
                    Icon(Icons.Rounded.ArrowBack, "Back", tint = GoldHighlight)
                }
                Column {
                    Text("${fmtNum(surah.number.toString(), isBn)}. ${surah.nameEn}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoldHighlight)
                    Text("${surah.type} • ${fmtNum(surah.ayahs.toString(), isBn)} ${if (isBn) "আয়াত" else "Ayahs"}", fontSize = 11.sp, color = TextSecondary)
                }
            }
            Text(surah.nameAr, fontSize = 22.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
        }

        // 3-Mode Reading Switcher
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                0 to (if (isBn) "রিডিং মোড (শুধু আরবি)" else "Reading (Arabic)"),
                1 to (if (isBn) "অর্থসহ" else "Translation"),
                2 to (if (isBn) "তাফসীর ও স্টাডি" else "Tafsir & Study")
            ).forEach { (id, lbl) ->
                FilterChip(
                    selected = mode == id,
                    onClick = { scope.launch { prefs.updateQuranReadingMode(id) } },
                    label = { Text(lbl, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = OnPrimaryColor)
                )
            }
        }

        if (mode == 1) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (isBn) "আরবি আয়াত দেখান" else "Show Arabic text", fontSize = 11.sp, color = TextSecondary)
                Switch(showArabicInTranslation, { showArabicInTranslation = it })
            }
        }

        // Online Audio Player Card (Streaming only, no download button)
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f))) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isBn) "অনলাইন তেলাওয়াত (স্ট্রিম)" else "Online Recitation", fontSize = 12.sp, color = GoldHighlight, fontWeight = FontWeight.Bold)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        qariOptions.forEach { (id, lbl) ->
                            FilterChip(
                                selected = settings.selectedQari == id,
                                onClick = { scope.launch { prefs.updateQari(id) } },
                                label = { Text(lbl, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = OnPrimaryColor)
                            )
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = {
                        when {
                            isBuffering -> releaseAudio()
                            player != null && isPlaying -> { player?.pause(); isPlaying = false }
                            player != null && !isPlaying -> { player?.start(); isPlaying = true }
                            else -> startStream()
                        }
                    }) {
                        if (isBuffering) {
                            CircularProgressIndicator(Modifier.size(20.dp), color = GoldPrimary, strokeWidth = 2.dp)
                        } else {
                            Icon(if (isPlaying) Icons.Rounded.PauseCircle else Icons.Rounded.PlayCircle, null, tint = GoldPrimary, modifier = Modifier.size(34.dp))
                        }
                    }
                    Slider(
                        value = if (durMs > 0) posMs.toFloat() / durMs.toFloat() else 0f,
                        onValueChange = { frac ->
                            if (durMs > 0 && player != null) {
                                val target = (frac * durMs).toInt()
                                player?.seekTo(target)
                                posMs = target
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(thumbColor = GoldPrimary, activeTrackColor = GoldPrimary)
                    )
                    IconButton(onClick = { releaseAudio() }, enabled = player != null || isBuffering) {
                        Icon(Icons.Rounded.Stop, null, tint = if (player != null) TextPrimary else CardBorder)
                    }
                }
                if (audioErr != null) {
                    Text(audioErr!!, fontSize = 11.sp, color = GoldMuted)
                }
            }
        }

        // Arabic Font Size Control
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(if (isBn) "আরবি ফন্ট সাইজ" else "Arabic Size", fontSize = 11.sp, color = TextSecondary)
            Slider(
                value = settings.quranFontSize,
                onValueChange = { scope.launch { prefs.updateQuranFontSize(it) } },
                valueRange = 16f..36f,
                modifier = Modifier.width(180.dp),
                colors = SliderDefaults.colors(thumbColor = GoldPrimary, activeTrackColor = GoldPrimary)
            )
            Text(fmtNum(settings.quranFontSize.toInt().toString(), isBn), fontSize = 11.sp, color = GoldHighlight)
        }

        // Mode 2 authentic info banner & online fetch button for QuranEnc footnotes/tafsir
        if (mode == 2) {
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(GoldPrimary.copy(alpha = 0.10f)),
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f))
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        if (isBn) "তাফসীর, শানে নুজুল ও শিক্ষা (প্রামাণিক নীতি)" else "Tafsir & Study (Verified Sources Only)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldHighlight
                    )
                    Text(
                        if (isBn) "নির্ভরযোগ্যতা রক্ষায় কোনো বানানো শানে নুজুল বা তাফসীর যোগ করা হয়নি। নিচের বাটনে ট্যাপ করলে QuranEnc (Al-Mukhtasar) থেকে সংক্ষিপ্ত ব্যাখ্যা ও টীকা অনলাইন থেকে লোড করে অফলাইনে ক্যাশ হবে।" else "No fabricated tafsir or asbab al-nuzul is included. Tap below to fetch verified QuranEnc (Al-Mukhtasar) notes and cache them offline.",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        lineHeight = 16.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            scope.launch {
                                loading = true
                                val fetched = withContext(Dispatchers.IO) { fetchAndCacheSurah(ctx, surah.number) }
                                if (fetched.isNotEmpty()) ayahs = fetched
                                loading = false
                            }
                        }) {
                            Text(if (isBn) "তাফসীর টীকা লোড করুন" else "Load QuranEnc Notes", fontSize = 11.sp, color = GoldHighlight)
                        }
                        OutlinedButton(onClick = {
                            try {
                                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://quranenc.com/en/browse/bengali_mokhtasar/${surah.number}")))
                            } catch (_: Exception) {}
                        }) {
                            Text(if (isBn) "বিস্তারিত তাফসীর" else "Full Tafsir", fontSize = 11.sp, color = GoldPrimary)
                        }
                    }
                }
            }
        }

        // Content
        when {
            loading -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = GoldPrimary)
            }
            errorMsg != null -> Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(SurfaceDark), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.3f))) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(errorMsg!!, color = TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
                    Button(
                        onClick = {
                            scope.launch {
                                loading = true; errorMsg = null
                                val fetched = withContext(Dispatchers.IO) { fetchAndCacheSurah(ctx, surah.number) }
                                if (fetched.isNotEmpty()) { ayahs = fetched; prefs.updateLastRead(surah.number, 1) }
                                else errorMsg = if (isBn) "আবার চেষ্টা করেও পাওয়া যায়নি। নেট সংযোগ দেখুন।" else "Retry failed. Check internet."
                                loading = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnPrimaryColor)
                    ) { Text(if (isBn) "আবার চেষ্টা করুন" else "Retry") }
                }
            }
            mode == 0 -> {
                // Pure Arabic Reading Mode (Strict RTL + Paginated Mushaf pages)
                val totalPages = ((ayahs.size + pageSize - 1) / pageSize).coerceAtLeast(1)
                val safePage = currentPage.coerceIn(0, totalPages - 1)
                val pageItems = ayahs.drop(safePage * pageSize).take(pageSize)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { if (safePage > 0) currentPage = safePage - 1 }, enabled = safePage > 0) {
                        Text(if (isBn) "← আগের পাতা" else "← Prev Page", fontSize = 11.sp, color = if (safePage > 0) GoldHighlight else CardBorder)
                    }
                    Text(if (isBn) "পৃষ্ঠা ${fmtNum((safePage + 1).toString(), true)} / ${fmtNum(totalPages.toString(), true)}" else "Page ${safePage + 1} / $totalPages", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
                    OutlinedButton(onClick = { if (safePage < totalPages - 1) currentPage = safePage + 1 }, enabled = safePage < totalPages - 1) {
                        Text(if (isBn) "পরের পাতা →" else "Next Page →", fontSize = 11.sp, color = if (safePage < totalPages - 1) GoldHighlight else CardBorder)
                    }
                }
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(CardDark),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    val combinedArabic = remember(pageItems, isBn) {
                        pageItems.joinToString("  ") { "${it.arabic} ﴿${fmtNum(it.number.toString(), isBn)}﴾" }
                    }
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            combinedArabic,
                            fontSize = settings.quranFontSize.sp,
                            lineHeight = (settings.quranFontSize * 1.95f).sp,
                            color = TextPrimary,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth().padding(18.dp)
                        )
                    }
                }
            }
            else -> {
                ayahs.forEach { a ->
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(CardDark), border = BorderStroke(1.dp, CardBorder)) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = SurfaceDark, shape = RoundedCornerShape(50), border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f))) {
                                    Text(" ${fmtNum(a.number.toString(), isBn)} ", fontSize = 11.sp, color = GoldHighlight, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                                TextButton(onClick = { scope.launch { prefs.updateLastRead(surah.number, a.number) } }) {
                                    Icon(Icons.Rounded.BookmarkAdd, null, tint = if (settings.lastReadSurah == surah.number && settings.lastReadAyah == a.number) GoldPrimary else TextSecondary, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isBn) "পড়ার চিহ্ন" else "Mark", fontSize = 10.sp, color = GoldMuted)
                                }
                            }
                            if (mode == 2 || showArabicInTranslation) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        a.arabic,
                                        fontSize = settings.quranFontSize.sp,
                                        lineHeight = (settings.quranFontSize * 1.65f).sp,
                                        color = TextPrimary,
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            Text(a.bengali, fontSize = 14.sp, lineHeight = 22.sp, color = if (mode == 1 && !showArabicInTranslation) TextPrimary else TextSecondary)
                            if (mode == 2) {
                                Surface(color = SurfaceDark, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(if (isBn) "সংক্ষিপ্ত ব্যাখ্যা / তাফসীর:" else "Brief Tafsir / Footnotes:", fontSize = 10.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
                                        Text(
                                            if (a.footnotes.isNotBlank()) a.footnotes else (if (isBn) "এই আয়াতের আলাদা টীকা লোড করা নেই। ওপরে 'তাফসীর টীকা লোড করুন' বা 'বিস্তারিত তাফসীর' বাটনে ট্যাপ করুন।" else "No cached footnote for this ayah. Tap 'Load QuranEnc Notes' or 'Full Tafsir' above."),
                                            fontSize = 12.sp,
                                            lineHeight = 18.sp,
                                            color = if (a.footnotes.isNotBlank()) TextPrimary else TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Prev / Next Surah navigation
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            val prev = all114Surahs.find { it.number == surah.number - 1 }
            val next = all114Surahs.find { it.number == surah.number + 1 }
            OutlinedButton(onClick = { if (prev != null) { releaseAudio(); onSelectSurah(prev) } }, enabled = prev != null) {
                Text(if (isBn) "← আগের সূরা" else "← Previous", color = if (prev != null) GoldHighlight else CardBorder)
            }
            OutlinedButton(onClick = { if (next != null) { releaseAudio(); onSelectSurah(next) } }, enabled = next != null) {
                Text(if (isBn) "পরের সূরা →" else "Next →", color = if (next != null) GoldHighlight else CardBorder)
            }
        }

        Text(
            if (isBn) "সূত্র: মূল আরবি ও বাংলা অনুবাদ QuranEnc.com (Al-Mukhtasar V1.0.0) • তেলাওয়াত: Al Quran Cloud CDN" else "Source: QuranEnc.com (bengali_mokhtasar V1.0.0) • Audio: Al Quran Cloud CDN",
            fontSize = 10.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 10.dp)
        )
    }
}

private fun parseCompactJson(raw: String): List<QuranAyah> {
    return try {
        val arr = JSONArray(raw)
        (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            QuranAyah(o.optInt("a", i + 1), o.optString("ar", ""), o.optString("bn", ""), o.optString("fn", ""))
        }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun loadSurahAyahs(context: android.content.Context, surahNumber: Int): List<QuranAyah> {
    // 1. Check local cache first (so fetched QuranEnc footnotes/tafsir persist offline!)
    val cacheFile = File(context.filesDir, "quran_cache/$surahNumber.json")
    if (cacheFile.exists()) {
        val list = parseCompactJson(cacheFile.readText(Charsets.UTF_8))
        if (list.isNotEmpty()) return list
    }

    // 2. Check bundled APK asset (offline)
    try {
        context.assets.open("quran/$surahNumber.json").bufferedReader(Charsets.UTF_8).use { r ->
            val list = parseCompactJson(r.readText())
            if (list.isNotEmpty()) return list
        }
    } catch (_: Exception) { }

    // 3. Fallback online fetch + cache
    return fetchAndCacheSurah(context, surahNumber)
}

private fun fetchAndCacheSurah(context: android.content.Context, surahNumber: Int): List<QuranAyah> {
    return try {
        val url = URL("https://quranenc.com/api/v1/translation/sura/bengali_mokhtasar/$surahNumber")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 10000
            readTimeout = 15000
            setRequestProperty("User-Agent", "SAKINAH-Family-App/6.2")
        }
        if (conn.responseCode != 200) return emptyList()
        val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        val result = JSONObject(body).optJSONArray("result") ?: return emptyList()
        val compact = JSONArray()
        val list = mutableListOf<QuranAyah>()
        for (i in 0 until result.length()) {
            val item = result.optJSONObject(i) ?: continue
            val a = item.optString("aya", (i + 1).toString()).toIntOrNull() ?: (i + 1)
            val ar = item.optString("arabic_text", "")
            val bn = item.optString("translation", "")
            val fn = item.optString("footnotes", "")
            list.add(QuranAyah(a, ar, bn, fn))
            compact.put(JSONObject().put("a", a).put("ar", ar).put("bn", bn).put("fn", fn))
        }
        val dir = File(context.filesDir, "quran_cache")
        dir.mkdirs()
        File(dir, "$surahNumber.json").writeText(compact.toString(), Charsets.UTF_8)
        list
    } catch (_: Exception) {
        emptyList()
    }
}
