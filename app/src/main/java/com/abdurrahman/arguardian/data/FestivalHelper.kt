package com.abdurrahman.arguardian.data

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

data class DailySpotlight(
    val titleBn: String,
    val titleEn: String,
    val amalBn: String,
    val amalEn: String,
    val isMajorFestival: Boolean = false
)

object FestivalHelper {
    fun spotlightForDate(date: LocalDate, hijriOffsetDays: Int = 0): DailySpotlight? {
        val h = HijrahDate.from(date.plusDays(hijriOffsetDays.toLong()))
        val hm = h.get(ChronoField.MONTH_OF_YEAR)
        val hd = h.get(ChronoField.DAY_OF_MONTH)

        return when {
            hm == 10 && hd == 1 -> DailySpotlight(
                "ঈদুল ফিতর মোবারক!",
                "Eid-ul-Fitr Mubarak!",
                "ফজর শেষে গোসল, সুন্নাত অনুযায়ী কিছু খেয়ে ঈদগাহে যাওয়া, ফিতরা আদায় নিশ্চিত করা এবং তাকবীর পাঠ করা।",
                "Perform ghusl, eat something sweet before Eid prayer, ensure Zakat al-Fitr is paid, and recite Takbir.",
                isMajorFestival = true
            )
            hm == 12 && hd == 10 -> DailySpotlight(
                "ঈদুল আযহা মোবারক!",
                "Eid-ul-Adha Mubarak!",
                "ঈদের নামাজ আদায় করে কুরবানি করা, আইয়ামে তাশরীকের তাকবীর পাঠ ও আত্মীয়-দরিদ্রদের মাঝে গোশত বণ্টন।",
                "Offer Eid prayer, perform Qurbani, recite Takbirat of Tashriq, and share with family & those in need.",
                isMajorFestival = true
            )
            hm == 12 && hd == 9 -> DailySpotlight(
                "আরাফার দিন (৯ জিলহজ্জ)",
                "Day of Arafah (9 Dhul-Hijjah)",
                "যারা হজ্বে নেই তাদের জন্য আজকের রোজা রাখা অত্যন্ত ফজিলতপূর্ণ, পাশাপাশি বেশি বেশি ইস্তিগফার ও তাকবীর।",
                "Fasting on the Day of Arafah is highly recommended for non-pilgrims, along with abundant dhikr and dua.",
                isMajorFestival = true
            )
            hm == 1 && hd == 10 -> DailySpotlight(
                "আশুরা (১০ মহররম)",
                "Day of Ashura (10 Muharram)",
                "আজকের সাথে ৯ বা ১১ মহররম মিলিয়ে রোজা রাখা সুন্নাত এবং বেশি বেশি তওবা ও দোয়া করা।",
                "Fast on the 10th alongside the 9th or 11th of Muharram, with sincere repentance and remembrance.",
                isMajorFestival = true
            )
            hm == 9 && hd >= 21 && hd % 2 == 1 -> DailySpotlight(
                "রমজানের শেষ দশকের বেজোড় রাত (শবে কদর অনুসন্ধান)",
                "Odd Night of Last 10 Days (Seek Laylatul Qadr)",
                "রাতের নামাজ, কুরআন তেলাওয়াত এবং দোয়া: 'আল্লাহুম্মা ইন্নাকা আফুওয়ুন তুহিব্বুল আফওয়া ফা'ফু আন্নি'।",
                "Engage in night prayer, Quran recitation, and supplicate: Allahumma innaka 'afuwwun tuhibbul 'afwa fa'fu 'anni.",
                isMajorFestival = true
            )
            hm == 9 -> DailySpotlight(
                "মাহে রমজান — আজকের আমল",
                "Blessed Ramadan — Daily Amal",
                "সেহরি-ইফতারে দোয়া, অন্তত ১ পারা বা সাধ্যমতো কুরআন তেলাওয়াত, সদকা এবং গীবত ও মিথ্যা থেকে বিরত থাকা।",
                "Supplicate at Suhoor & Iftar, recite Quran daily, give charity, and guard your tongue.",
                isMajorFestival = false
            )
            hm == 8 && hd == 15 -> DailySpotlight(
                "১৫ শাবান (শবে বরাত)",
                "15th of Shaban",
                "ব্যক্তিগত ইবাদত, নফল নামাজ, ইস্তিগফার ও দোয়ার মাধ্যমে রাতটি কাটানো (হাদিসের নির্দেশনা অনুযায়ী শির্ক ও বিদ্বেষমুক্ত অন্তর রাখা)।",
                "Keep the heart free from malice & shirk, engage in sincere repentance, personal dua, and voluntary worship.",
                isMajorFestival = true
            )
            hm == 7 && hd == 27 -> DailySpotlight(
                "২৭ রজব (মেরাজের স্মৃতি)",
                "27th of Rajab (Isra & Mi'raj)",
                "পাঁচ ওয়াক্ত নামাজের গুরুত্ব স্মরণ করে আজকের নামাজগুলো মনোযোগ ও জামাতের সাথে আদায়ের চেষ্টা করুন।",
                "Reflect on the gift of the five daily prayers and pray attentively in congregation.",
                isMajorFestival = true
            )
            hd in 13..15 -> DailySpotlight(
                "আইয়ামে বীজ (চাঁদের ১৩–১৫ তারিখ)",
                "Ayyam al-Beed (13th–15th Hijri)",
                "আরবি মাসের ১৩, ১৪ ও ১৫ তারিখে নফল রোজা রাখা রাসূলুল্লাহ (সা.)-এর সুন্নাত।",
                "Fasting on the 13th, 14th, and 15th of the lunar month is a recommended Sunnah.",
                isMajorFestival = false
            )
            date.dayOfWeek == DayOfWeek.MONDAY || date.dayOfWeek == DayOfWeek.THURSDAY -> DailySpotlight(
                "সোমবার ও বৃহস্পতিবারের সুন্নাত আমল",
                "Monday / Thursday Sunnah",
                "আজ নফল রোজা রাখা ও বেশি বেশি দরূদ-ইস্তিগফার পাঠের উত্তম দিন।",
                "A blessed day for voluntary fasting, gratitude, and sending salawat.",
                isMajorFestival = false
            )
            else -> null
        }
    }
}
