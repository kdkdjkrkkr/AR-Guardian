package com.abdurrahman.arguardian.ui.screens

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.abdurrahman.arguardian.data.*
import com.abdurrahman.arguardian.ui.theme.*

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppFreeBooksSection(isBn: Boolean) {
    var activeBook by remember { mutableStateOf<FreeBookSource?>(null) }
    var activeChapter by remember { mutableStateOf<FoundationChapter?>(null) }
    var webProgress by remember { mutableIntStateOf(0) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    // 1. Offline built-in chapter reader
    if (activeChapter != null) {
        val ch = activeChapter!!
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = { activeChapter = null }) {
                    Icon(Icons.Rounded.ArrowBack, null, tint = GoldHighlight)
                }
                Column(Modifier.weight(1f)) {
                    Text(ch.badgeBn, fontSize = 10.sp, color = OfflineGreen, fontWeight = FontWeight.Bold)
                    Text(if (isBn) ch.titleBn else ch.titleEn, color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(CardDark),
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f))
            ) {
                Text(
                    if (isBn) ch.contentBn else ch.contentEn,
                    fontSize = 14.sp,
                    lineHeight = 23.sp,
                    color = TextPrimary,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
        return
    }

    // 2. In-App WebView Reader (keeps user inside SAKINAH, no external browser jump!)
    if (activeBook != null) {
        val b = activeBook!!
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(color = SurfaceDark, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, CardBorder)) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { activeBook = null }) {
                        Icon(Icons.Rounded.ArrowBack, null, tint = GoldHighlight)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(if (isBn) b.titleBn else b.titleEn, color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                        Text(if (isBn) "ইন-অ্যাপ রিডার (ক্যাশ সক্রিয়)" else "In-App Reader (Cached)", color = OfflineGreen, fontSize = 10.sp)
                    }
                    IconButton(onClick = { if (webViewRef?.canGoBack() == true) webViewRef?.goBack() }) {
                        Icon(Icons.Rounded.ChevronLeft, null, tint = GoldPrimary)
                    }
                    IconButton(onClick = { webViewRef?.reload() }) {
                        Icon(Icons.Rounded.Refresh, null, tint = GoldPrimary)
                    }
                }
            }
            if (webProgress in 1..99) {
                LinearProgressIndicator(
                    progress = { webProgress / 100f },
                    color = GoldPrimary,
                    trackColor = CardBorder,
                    modifier = Modifier.fillMaxWidth().height(4.dp)
                )
            }
            AndroidView(
                modifier = Modifier.fillMaxWidth().height(600.dp),
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false
                        settings.cacheMode = WebSettings.LOAD_DEFAULT
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                return false // stay inside the app reader
                            }
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                webProgress = newProgress
                            }
                        }
                        loadUrl(b.url)
                        webViewRef = this
                    }
                }
            )
        }
        return
    }

    // 3. Main Free Books & Offline Study Guide Hub
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            if (isBn) "অফলাইন তাজবীদ ও ইসলামিক ফাউন্ডেশন পাঠশালা" else "Offline Tajweed & Foundations Guide",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = GoldHighlight
        )
        Text(
            if (isBn) "সম্পূর্ণ অফলাইন • ইন্টারনেট ছাড়াই অ্যাপের ভেতরে সাজানো-গোছানো অবস্থায় পড়ুন।" else "100% offline structured study chapters inside the app.",
            fontSize = 11.sp,
            color = TextSecondary
        )
        foundationChapters.forEach { ch ->
            Card(
                Modifier.fillMaxWidth().clickable { activeChapter = ch },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(CardDark),
                border = BorderStroke(1.dp, OfflineGreen.copy(alpha = 0.45f))
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.OfflinePin, null, tint = OfflineGreen, modifier = Modifier.size(24.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(ch.badgeBn, fontSize = 10.sp, color = OfflineGreen, fontWeight = FontWeight.Bold)
                        Text(if (isBn) ch.titleBn else ch.titleEn, color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Icon(Icons.Rounded.ChevronRight, null, tint = GoldHighlight)
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        Text(
            if (isBn) "ইন-অ্যাপ ফ্রি ইসলামিক লাইব্রেরি (ব্রাউজারে না গিয়ে অ্যাপেই পড়ুন)" else "In-App Free Islamic Libraries",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = GoldHighlight
        )
        Text(
            if (isBn) "যেকোনো লাইব্রেরিতে ট্যাপ করলে অ্যাপের ভেতরেই ওপেন হবে এবং ক্যাশ হয়ে থাকবে।" else "Opens inside SAKINAH's built-in reader with caching.",
            fontSize = 11.sp,
            color = TextSecondary
        )
        freeIslamicBooks.forEach { b ->
            Card(
                Modifier.fillMaxWidth().clickable { activeBook = b },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(CardDark),
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f))
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.MenuBook, null, tint = GoldPrimary, modifier = Modifier.size(26.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(b.tagBn, fontSize = 10.sp, color = OfflineGreen, fontWeight = FontWeight.Bold)
                        Text(if (isBn) b.titleBn else b.titleEn, color = GoldHighlight, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(b.descriptionBn, color = TextSecondary, fontSize = 12.sp, lineHeight = 18.sp)
                    }
                    Icon(Icons.Rounded.ChevronRight, null, tint = GoldHighlight)
                }
            }
        }
    }
}
