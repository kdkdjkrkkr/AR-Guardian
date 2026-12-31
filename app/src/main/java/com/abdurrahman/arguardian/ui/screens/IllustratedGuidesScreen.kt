package com.abdurrahman.arguardian.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdurrahman.arguardian.R
import com.abdurrahman.arguardian.ui.theme.*

@Composable
fun IllustratedGuidesScreen(isBn: Boolean) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            if (isBn) "চিত্রসহ নামাজ, বিবাহ ও জানাযার নমুনা" else "Illustrated Salah, Nikah & Janazah Guides",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = GoldHighlight
        )
        Text(
            if (isBn) "সকল চিত্র মুখবিহীন (শালীন ও সরল নকশা)। প্রথমে সংক্ষিপ্ত মাসায়েল ও পরে ধাপে ধাপে নিয়ম দেওয়া আছে।"
            else "All illustrations are modest faceless silhouettes. Each section covers core rulings followed by step-by-step practice.",
            fontSize = 11.sp,
            color = TextSecondary,
            lineHeight = 16.sp
        )

        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                if (isBn) "পুরুষ ও বড়দের নামাজ" else "Men's Salah",
                if (isBn) "নারী ও শিশুদের নামাজ" else "Women & Children",
                if (isBn) "অসুস্থ অবস্থার নামাজ" else "Sick / Seated",
                if (isBn) "বিবাহ ও জানাযার নমুনা" else "Nikah & Janazah"
            ).forEachIndexed { idx, lbl ->
                FilterChip(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    label = { Text(lbl, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldPrimary,
                        selectedLabelColor = OnPrimaryColor
                    )
                )
            }
        }

        when (selectedTab) {
            0 -> MenSalahGuideCard(isBn)
            1 -> WomenAndChildrenSalahGuideCard(isBn)
            2 -> SickSalahGuideCard(isBn)
            3 -> NikahAndJanazahSampleCard(isBn)
        }
    }
}

@Composable
private fun MenSalahGuideCard(isBn: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(CardDark),
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f))
        ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Image(
                    painter = painterResource(R.drawable.guide_salah_men),
                    contentDescription = "Men Salah Postures",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(12.dp))
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (isBn) "১. কিয়াম" else "1. Qiyam", fontSize = 10.sp, color = GoldHighlight, fontWeight = FontWeight.Bold)
                    Text(if (isBn) "২. রুকু" else "2. Ruku", fontSize = 10.sp, color = GoldHighlight, fontWeight = FontWeight.Bold)
                    Text(if (isBn) "৩. সেজদা" else "3. Sujud", fontSize = 10.sp, color = GoldHighlight, fontWeight = FontWeight.Bold)
                    Text(if (isBn) "৪. কায়দা" else "4. Qa'dah", fontSize = 10.sp, color = GoldHighlight, fontWeight = FontWeight.Bold)
                }
            }
        }

        GuideStepCard(
            title = if (isBn) "পুরুষ ও প্রাপ্তবয়স্কদের নামাজের ধাপ (A-to-Z)" else "Step-by-Step Salah Guide (Adult Men)",
            body = if (isBn) """
১. কিয়াম ও তাকবীরে তাহরীমা: কিবলামুখী হয়ে দাঁড়িয়ে মনে মনে নিয়ত করুন। কান পর্যন্ত হাত তুলে 'আল্লাহু আকবার' বলে হাত বাঁধুন (হানাফি মাজহাবে নাভির নিচে; শাফিঈ/অন্যান্য মাজহাবে বুকের ওপর)।
২. সানা ও কিরাত: সানা (সুবহানাকা আল্লাহুম্মা...), আঊযুবিল্লাহ, বিসমিল্লাহ, সূরা ফাতিহা ও অন্য একটি সূরা/কয়েকটি আয়াত পড়ুন।
৩. রুকু: 'আল্লাহু আকবার' বলে ঝুঁকে দুই হাত দিয়ে হাঁটু শক্ত করে ধরুন; পিঠ ও মাথা সমান রাখুন। অন্তত ৩ বার 'সুবহানা রাব্বিয়াল আযীম' পড়ুন।
৪. কওমা (রুকু থেকে ওঠা): 'সামিআল্লাহু লিমান হামিদাহ' বলে সোজা হয়ে দাঁড়ান এবং 'রাব্বানা লাকাল হামদ' বলুন।
৫. সেজদা (২ বার): 'আল্লাহু আকবার' বলে কপাল, নাক, দুই হাতের তালু, দুই হাঁটু ও পায়ের আঙ্গুল মাটিতে রেখে অন্তত ৩ বার 'সুবহানা রাব্বিয়াল আ'লা' পড়ুন। দুই সেজদার মাঝে শান্তভাবে বসে 'রাব্বিগফিরলী' বলুন।
৬. বৈঠক (কায়দা) ও সালাম: তাশাহহুদ (আত্তাহিয়্যাতু), শেষ বৈঠকে দরূদে ইবরাহীম ও দোয়ায়ে মাসূরা পড়ে ডানে ও বামে 'আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহ' বলে নামাজ শেষ করুন।

দলিল: সহিহ বুখারী ৭৫৭, ৭৮৯, ৮১২; সহিহ মুসলিম ৩৯৭।
            """.trimIndent() else "Stand facing Qiblah, raise hands for Takbirat al-Ihram, recite Sana, Al-Fatihah & a surah. Bow in Ruku keeping back level (Subhana Rabbiyal Azeem ×3), rise saying Sami'Allahu liman hamidah / Rabbana lakal hamd, perform two Sujuds (Subhana Rabbiyal A'la ×3), and sit for Tashahhud, Durood Ibrahim, Dua, and Salam."
        )
    }
}

@Composable
private fun WomenAndChildrenSalahGuideCard(isBn: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(CardDark),
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f))
        ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Image(
                    painter = painterResource(R.drawable.guide_salah_women),
                    contentDescription = "Women Salah Postures",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(12.dp))
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (isBn) "১. কিয়াম" else "1. Qiyam", fontSize = 10.sp, color = GoldHighlight, fontWeight = FontWeight.Bold)
                    Text(if (isBn) "২. রুকু" else "2. Ruku", fontSize = 10.sp, color = GoldHighlight, fontWeight = FontWeight.Bold)
                    Text(if (isBn) "৩. সেজদা" else "3. Sujud", fontSize = 10.sp, color = GoldHighlight, fontWeight = FontWeight.Bold)
                    Text(if (isBn) "৪. কায়দা" else "4. Qa'dah", fontSize = 10.sp, color = GoldHighlight, fontWeight = FontWeight.Bold)
                }
            }
        }

        GuideStepCard(
            title = if (isBn) "নারীদের নামাজের নিয়ম ও পর্দার বৈশিষ্ট্য" else "Women's Salah Posture & Modesty",
            body = if (isBn) """
নামাজের মূল ফরজ, ওয়াজিব, কিরাত, তাসবিহ ও নিয়ম পুরুষ ও নারীদের জন্য একই। তবে পর্দা ও শালীনতার কারণে হানাফি ফিকহে নারীদের ভঙ্গিতে কয়েকটি সতর্কতা উল্লেখ করা হয়:
• সতর: মুখমণ্ডল, হাতের কব্জি পর্যন্ত ও পায়ের পাতা বাদে পুরো শরীর ঢেকে রাখা ফরজ।
• হাত বাঁধা: তাকবীরে তাহরীমার সময় হাত কাঁধ পর্যন্ত তুলে বুকের ওপর হাত বাঁধা।
• রুকু: হাতের আঙ্গুল মিলিয়ে হাঁটুর ওপর রাখা এবং কনুই শরীরের সাথে মিলিয়ে রাখা।
• সেজদা: শরীর গুটিয়ে/সংকুচিত করে পেট উরুর সাথে ও বাহু মাটির সাথে মিলিয়ে রাখা (যাতে পর্দা বজায় থাকে)।
• বৈঠক: দুই পা ডান দিকে বের করে বাম নিতম্বের ওপর বসা।

নোট: অন্যান্য অনেক মুহাদ্দিসের মতে পুরুষ ও নারীর নামাজের পদ্ধতি প্রায় অভিন্ন। তাই যেকোনো নির্ভরযোগ্য মাজহাবের স্থানীয় আলেমের নির্দেশনা অনুসরণ করুন।
            """.trimIndent() else "All essential pillars and recitations are identical for men and women. Women must ensure full modest covering (except face, hands, and feet in Hanafi fiqh). Hanafi fiqh recommends compact, modest postures during Ruku, Sujud, and sitting."
        )

        GuideStepCard(
            title = if (isBn) "শিশুদের নামাজ শেখানোর বয়স ও সহজ ধাপ" else "Teaching Children Salah (Age & Method)",
            body = if (isBn) """
রাসূলুল্লাহ (সা.) বলেছেন: "তোমাদের সন্তানদের ৭ বছর বয়সে নামাজের নির্দেশ দাও এবং ১০ বছর বয়সে নামাজ না পড়লে শাসন করো ও তাদের বিছানা আলাদা করে দাও।" (সুনানে আবু দাউদ ৪৯৫; হাসান সহিহ)

শিশুদের শেখানোর সহজ ধাপ:
১. ৪–৬ বছর: বাবা-মায়ের পাশে দাঁড়িয়ে রুকু-সেজদা দেখিয়ে অভ্যাস গড়া।
২. ৭–৯ বছর: ওযু, সূরা ফাতিহা, ছোট সূরা ও তাশাহহুদ ভালোবাসার সাথে মুখস্থ করানো এবং নামাজের গুরুত্ব বোঝানো।
৩. ১০+ বছর: নিয়মিত ৫ ওয়াক্ত নামাজ আদায় নিশ্চিত করা, ভুল হলে ধৈর্যের সাথে সংশোধন করা এবং প্রশংসা করে উৎসাহ দেওয়া।
            """.trimIndent() else "The Prophet (peace be upon him) advised teaching children Salah at age 7 and taking it seriously by age 10 (Sunan Abi Dawud 495). Start with gentle imitation from ages 4–6, build recitation from 7–9, and establish consistency from 10+."
        )
    }
}

@Composable
private fun SickSalahGuideCard(isBn: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(CardDark),
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f))
        ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Image(
                    painter = painterResource(R.drawable.guide_salah_sick),
                    contentDescription = "Sick Seated Salah",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(12.dp))
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (isBn) "১. বসে কিয়াম" else "1. Seated", fontSize = 10.sp, color = GoldHighlight, fontWeight = FontWeight.Bold)
                    Text(if (isBn) "২. রুকুর ইশারা" else "2. Ruku Nod", fontSize = 10.sp, color = GoldHighlight, fontWeight = FontWeight.Bold)
                    Text(if (isBn) "৩. সেজদার ইশারা" else "3. Sujud Nod", fontSize = 10.sp, color = GoldHighlight, fontWeight = FontWeight.Bold)
                }
            }
        }

        GuideStepCard(
            title = if (isBn) "সর্বাবস্থায় নামাজ: অসুস্থ ও অক্ষম ব্যক্তির নিয়ম" else "Salah When Sick or Unable to Stand",
            body = if (isBn) """
ইসলামে নামাজ কখনো মাফ হয় না (জ্ঞান থাকা পর্যন্ত)। রাসূলুল্লাহ (সা.) বলেছেন: "দাঁড়িয়ে নামাজ পড়ো; না পারলে বসে পড়ো; তাও না পারলে কাত হয়ে শুয়ে পড়ো।" (সহিহ বুখারী ১১১৭)

১. দাঁড়িয়ে পড়তে না পারলে: মাটিতে বসে বা চেয়ারে বসে পড়ুন। রুকু করতে মাথা সামান্য ঝুঁকান এবং সেজদার জন্য রুকুর চেয়ে একটু বেশি ঝুঁকান।
২. বসতে না পারলে: কিবলামুখী হয়ে ডান কাতে বা চিত হয়ে (পা কিবলার দিকে সামান্য ভাঁজ করে) শুয়ে মাথার ইশারায় নামাজ পড়ুন।
৩. মাথা নাড়াতেও না পারলে: হানাফি ফিকহে এ অবস্থায় নামাজ স্থগিত থাকে এবং সুস্থ হলে কাযা করতে হয় (অন্যান্য মাজহাবে চোখের ইশারায় পড়ার কথাও বলা হয়েছে)।
৪. ওযু করতে অক্ষম হলে: তায়াম্মুম করুন। পানি ব্যবহার ক্ষতিকর হলে বা আশপাশে না থাকলে পবিত্র মাটি দিয়ে তায়াম্মুম জায়েজ (সূরা মায়েদা ৫:৬)।
            """.trimIndent() else "Pray standing; if unable, pray sitting; if unable, pray lying on your side (Sahih al-Bukhari 1117). On a chair, incline slightly for Ruku and slightly lower for Sujud. Perform tayammum if water is harmful or unavailable (5:6)."
        )
    }
}

@Composable
private fun NikahAndJanazahSampleCard(isBn: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(CardDark),
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f))
        ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Image(
                    painter = painterResource(R.drawable.guide_nikah_janazah),
                    contentDescription = "Nikah and Janazah Samples",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(12.dp))
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    Text(if (isBn) "বিবাহের মজলিস (নমুনা)" else "Nikah Council (Sample)", fontSize = 11.sp, color = GoldHighlight, fontWeight = FontWeight.Bold)
                    Text(if (isBn) "জানাযার কাতার (নমুনা)" else "Janazah Rows (Sample)", fontSize = 11.sp, color = OfflineGreen, fontWeight = FontWeight.Bold)
                }
            }
        }

        GuideStepCard(
            title = if (isBn) "বিবাহ (নিকাহ) ইজাব-কবুলের হুবহু নমুনা সংলাপ" else "Nikah Exact Dialogue Sample",
            body = if (isBn) """
মজলিসে উপস্থিত থাকবে: ইমাম/খতীব, বর, কনের ওলী/উকিল এবং কমপক্ষে ২ জন প্রাপ্তবয়স্ক মুসলিম পুরুষ সাক্ষী।

১. প্রস্তুতি: ইমাম কনের নাম, পিতার নাম ও নির্ধারিত মোহরানার পরিমাণ নিশ্চিত করবেন।
২. খুতবাতুল হাজাহ: ইমাম হামদ, দরূদ ও সূরা আলে ইমরান ৩:১০২, নিসা ৪:১ এবং আহযাব ৩৩:৭০–৭১ পাঠ করবেন।
৩. ইজাব (প্রস্তাব — উকিল/ইমাম বরকে বলবেন):
   "অমুক (কনের নাম), পিতা অমুক — তাকে আমি এত টাকা মোহরানায় ২ জন সাক্ষীর সামনে আপনার সাথে বিবাহ দিলাম; আপনি কি কবুল করলেন?"
৪. কবুল (গ্রহণ — বর স্পষ্ট ও উঁচু স্বরে বলবেন):
   "আলহামদুলিল্লাহ, আমি কবুল করলাম / কবুল।"
   (প্রচলিত আদব হিসেবে ৩ বার স্পষ্টভাবে উচ্চারণ করা হয়।)
৫. বরকতের দোয়া: "বারাকাল্লাহু লাকা, ওয়া বারাকা আলাইকা, ওয়া জামাআ বাইনাকুমা ফী খাইর।" (সুনানে আবু দাউদ ২১৩০)
            """.trimIndent() else "Imam recites Khutbatul Hajah, states the bride's name, father's name, and Mahr before 2 witnesses. Groom responds clearly: 'Alhamdulillah, I accept (Qabul).' Close with the Sunnah blessing dua (Abu Dawud 2130)."
        )

        GuideStepCard(
            title = if (isBn) "জানাযার নামাজের শর্টকাট নমুনা (এক নজরে ৪ তাকবীর)" else "Janazah Quick Shortcut Sample (4 Takbirs)",
            body = if (isBn) """
মাইয়্যেতকে কিবলার দিকে সামনে রেখে ইমাম দাঁড়াবেন এবং পেছনে মুসল্লিদের বেজোড় (১, ৩, ৫...) কাতার হবে। কোনো রুকু বা সেজদা নেই:

• ১ম তাকবীর (হাত তুলে 'আল্লাহু আকবার'): হাত বেঁধে সানা পড়ুন (অথবা জমহুর মতে সূরা ফাতিহা)।
• ২য় তাকবীর (হাত না তুলে 'আল্লাহু আকবার'): দরূদে ইবরাহীম পড়ুন।
• ৩য় তাকবীর (হাত না তুলে 'আল্লাহু আকবার'): মৃত ব্যক্তির জন্য দোয়া পড়ুন (বালেগ/নাবালেগ অনুযায়ী — লাইব্রেরির 'জানাযা ও কাফন' অংশে পূর্ণ আরবি ও বাংলা দোয়া আছে)।
• ৪র্থ তাকবীর (হাত না তুলে 'আল্লাহু আকবার'): একটু চুপ থেকে ডানে ও বামে সালাম ফিরান।
            """.trimIndent() else "Place the bier in front facing Qiblah. Odd rows behind the Imam. No ruku/sujud: 1st Takbir (raise hands) → Sana; 2nd Takbir → Durood Ibrahim; 3rd Takbir → Dua for deceased; 4th Takbir → Salam right & left."
        )
    }
}

@Composable
private fun GuideStepCard(title: String, body: String) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(SurfaceDark),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.MenuBook, null, tint = GoldPrimary, modifier = Modifier.size(16.dp))
                Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GoldHighlight)
            }
            Text(body, fontSize = 12.sp, color = TextPrimary, lineHeight = 20.sp)
        }
    }
}
