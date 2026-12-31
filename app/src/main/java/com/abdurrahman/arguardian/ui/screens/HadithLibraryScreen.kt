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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdurrahman.arguardian.ui.fmtNum
import com.abdurrahman.arguardian.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class HadithBookDef(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val approxCountBn: String
)

data class HadithItem(
    val number: Int,
    val text: String,
    val grade: String = ""
)

val kutubSittahBooks = listOf(
    HadithBookDef("ben-bukhari", "সহিহ বুখারী", "Sahih al-Bukhari", "৭,০০০+ হাদিস"),
    HadithBookDef("ben-muslim", "সহিহ মুসলিম", "Sahih Muslim", "৭,০০০+ হাদিস"),
    HadithBookDef("ben-abudawud", "সুনানে আবু দাউদ", "Sunan Abi Dawud", "৫,০০০+ হাদিস"),
    HadithBookDef("ben-tirmidhi", "জামে তিরমিযী", "Jami' at-Tirmidhi", "৩,৯০০+ হাদিস"),
    HadithBookDef("ben-nasai", "সুনানে নাসায়ী", "Sunan an-Nasa'i", "৫,৭০০+ হাদিস"),
    HadithBookDef("ben-ibnmajah", "সুনানে ইবনে মাজাহ", "Sunan Ibn Majah", "৪,৩০০+ হাদিস")
)

@Composable
fun HadithLibraryScreen(isBn: Boolean) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedBook by remember { mutableStateOf<HadithBookDef?>(null) }
    var hadiths by remember { mutableStateOf<List<HadithItem>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var search by remember { mutableStateOf("") }
    var page by remember { mutableIntStateOf(0) }
    val pageSize = 20

    fun isCached(bookId: String): Boolean =
        File(ctx.filesDir, "hadith_cache/$bookId.json").exists()

    fun openBook(book: HadithBookDef) {
        selectedBook = book
        search = ""
        page = 0
        errorMsg = null
        loading = true
        hadiths = emptyList()
        scope.launch {
            val loaded = withContext(Dispatchers.IO) { loadOrFetchHadithBook(ctx, book.id) }
            if (loaded.isNotEmpty()) {
                hadiths = loaded
            } else {
                errorMsg = if (isBn) {
                    "হাদিস গ্রন্থটি লোড করা যায়নি। ইন্টারনেট সংযোগ চালু রেখে আবার চেষ্টা করুন (একবার লোড হলে আজীবন অফলাইনে থাকবে)।"
                } else {
                    "Could not load this book. Check internet connection and retry (cached offline once downloaded)."
                }
            }
            loading = false
        }
    }

    if (selectedBook == null) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                if (isBn) "সিহাহ সিত্তাহ — পূর্ণ হাদিস গ্রন্থসমূহ (বাংলা)" else "Kutub al-Sittah — Full Hadith Books (Bengali)",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = GoldHighlight
            )
            Text(
                if (isBn) "কোনো ফাইল ইম্পোর্ট করতে হবে না। যেকোনো গ্রন্থে ১ ট্যাপ করলে যাচাইকৃত ওপেন-সোর্স হাদিসগুলো স্বয়ংক্রিয়ভাবে অ্যাপের ভেতরে সেভ হয়ে যাবে এবং এরপর আজীবন অফলাইনে পড়া যাবে।"
                else "No manual import needed. Tap any book once to auto-cache verified open-source Bengali Hadiths inside the app for permanent offline reading.",
                fontSize = 11.sp,
                color = TextSecondary,
                lineHeight = 16.sp
            )
            kutubSittahBooks.forEach { book ->
                val cached = remember(book.id) { isCached(book.id) }
                Card(
                    Modifier.fillMaxWidth().clickable { openBook(book) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(CardDark),
                    border = BorderStroke(1.dp, if (cached) OfflineGreen.copy(alpha = 0.55f) else GoldPrimary.copy(alpha = 0.35f))
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = (if (cached) OfflineGreen else GoldPrimary).copy(alpha = 0.14f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                if (cached) Icons.Rounded.OfflinePin else Icons.Rounded.MenuBook,
                                null,
                                tint = if (cached) OfflineGreen else GoldPrimary,
                                modifier = Modifier.padding(10.dp).size(24.dp)
                            )
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(if (isBn) book.titleBn else book.titleEn, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = GoldHighlight)
                            Text(
                                "${book.approxCountBn} • " + (if (cached) (if (isBn) "অফলাইনে প্রস্তুত" else "Offline Ready") else (if (isBn) "১ ট্যাপে লোড হবে" else "Tap to load")),
                                fontSize = 11.sp,
                                color = if (cached) OfflineGreen else TextSecondary
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, null, tint = GoldHighlight)
                    }
                }
            }
            Text(
                if (isBn) "সূত্র: ওপেন-সোর্স fawazahmed0/hadith-api (jsDelivr CDN) — কোনো মনগড়া হাদিস নয়।"
                else "Source: Open-source fawazahmed0/hadith-api (jsDelivr CDN).",
                fontSize = 10.sp,
                color = TextSecondary
            )
        }
        return
    }

    val book = selectedBook!!
    val filtered = remember(hadiths, search) {
        if (search.isBlank()) hadiths
        else {
            val q = search.trim()
            val num = q.toIntOrNull()
            hadiths.filter { h -> (num != null && h.number == num) || h.text.contains(q, ignoreCase = true) }
        }
    }
    val totalPages = ((filtered.size + pageSize - 1) / pageSize).coerceAtLeast(1)
    val safePage = page.coerceIn(0, totalPages - 1)
    val pageItems = filtered.drop(safePage * pageSize).take(pageSize)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { selectedBook = null }) {
                Icon(Icons.Rounded.ArrowBack, "Back", tint = GoldHighlight)
            }
            Column(Modifier.weight(1f)) {
                Text(if (isBn) book.titleBn else book.titleEn, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = GoldHighlight)
                if (hadiths.isNotEmpty()) {
                    Text(
                        if (isBn) "মোট ${fmtNum(hadiths.size.toString(), true)} টি হাদিস (অফলাইনে সংরক্ষিত)" else "${hadiths.size} Hadiths (cached offline)",
                        fontSize = 10.sp,
                        color = OfflineGreen
                    )
                }
            }
        }

        if (loading) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(SurfaceDark)) {
                Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(color = GoldPrimary)
                    Text(
                        if (isBn) "প্রথমবার ${book.titleBn} লোড হচ্ছে... একবার সেভ হলে পরে আর ইন্টারনেট লাগবে না।"
                        else "Downloading ${book.titleEn} once for permanent offline reading...",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else if (errorMsg != null) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(SurfaceDark), border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.4f))) {
                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(errorMsg!!, fontSize = 12.sp, color = TextPrimary, textAlign = TextAlign.Center)
                    Button(
                        onClick = { openBook(book) },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnPrimaryColor)
                    ) { Text(if (isBn) "আবার চেষ্টা করুন" else "Retry") }
                }
            }
        } else {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it; page = 0 },
                placeholder = { Text(if (isBn) "হাদিস নম্বর বা শব্দ লিখুন..." else "Search by number or word...") },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = GoldPrimary) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = { if (safePage > 0) page = safePage - 1 }, enabled = safePage > 0) {
                    Text(if (isBn) "← আগে" else "← Prev", fontSize = 11.sp, color = if (safePage > 0) GoldHighlight else CardBorder)
                }
                Text(
                    if (isBn) "পৃষ্ঠা ${fmtNum((safePage + 1).toString(), true)} / ${fmtNum(totalPages.toString(), true)}" else "Page ${safePage + 1} / $totalPages",
                    fontSize = 11.sp,
                    color = GoldPrimary,
                    fontWeight = FontWeight.Bold
                )
                OutlinedButton(onClick = { if (safePage < totalPages - 1) page = safePage + 1 }, enabled = safePage < totalPages - 1) {
                    Text(if (isBn) "পরে →" else "Next →", fontSize = 11.sp, color = if (safePage < totalPages - 1) GoldHighlight else CardBorder)
                }
            }
            pageItems.forEach { h ->
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(CardDark),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${if (isBn) book.titleBn else book.titleEn} #${fmtNum(h.number.toString(), isBn)}",
                                fontSize = 11.sp,
                                color = GoldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            if (h.grade.isNotBlank()) {
                                Surface(color = OfflineGreen.copy(alpha = 0.14f), shape = RoundedCornerShape(50)) {
                                    Text(h.grade, fontSize = 9.sp, color = OfflineGreen, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                }
                            }
                        }
                        Text(h.text, fontSize = 13.sp, color = TextPrimary, lineHeight = 21.sp)
                    }
                }
            }
        }
    }
}

private fun cleanStr(o: JSONObject, key: String): String {
    if (o.isNull(key)) return ""
    val s = o.optString(key, "").trim()
    return if (s.equals("null", ignoreCase = true)) "" else s
}

private fun parseHadithJson(raw: String): List<HadithItem> {
    return try {
        val root = JSONObject(raw)
        val arr: JSONArray = root.optJSONArray("hadiths") ?: return emptyList()
        val list = ArrayList<HadithItem>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val txt = cleanStr(o, "text")
            if (txt.isBlank()) continue
            val num = o.optInt("hadithnumber", i + 1)
            var gradeStr = ""
            val grades = o.optJSONArray("grades")
            if (grades != null && grades.length() > 0) {
                val gObj = grades.optJSONObject(0)
                if (gObj != null) gradeStr = cleanStr(gObj, "grade")
            }
            list.add(HadithItem(num, txt, gradeStr))
        }
        list
    } catch (_: Exception) {
        emptyList()
    }
}

private fun loadOrFetchHadithBook(context: android.content.Context, editionId: String): List<HadithItem> {
    val dir = File(context.filesDir, "hadith_cache").apply { mkdirs() }
    val cacheFile = File(dir, "$editionId.json")
    if (cacheFile.exists() && cacheFile.length() > 100L) {
        val parsed = parseHadithJson(cacheFile.readText(Charsets.UTF_8))
        if (parsed.isNotEmpty()) return parsed
    }

    val urls = listOf(
        "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/$editionId.min.json",
        "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/$editionId.json"
    )
    for (u in urls) {
        try {
            val conn = (URL(u).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15000
                readTimeout = 45000
                setRequestProperty("User-Agent", "SAKINAH-Family-App/6.6")
            }
            if (conn.responseCode == 200) {
                val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val parsed = parseHadithJson(body)
                if (parsed.isNotEmpty()) {
                    cacheFile.writeText(body, Charsets.UTF_8)
                    return parsed
                }
            }
        } catch (_: Exception) { }
    }
    return emptyList()
}
