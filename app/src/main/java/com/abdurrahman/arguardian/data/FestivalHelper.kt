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
    private fun isLastFridayOfRamadan(date: LocalDate, offsetDays: Int): Boolean {
        if (date.dayOfWeek != DayOfWeek.FRIDAY) return false
        val h = HijrahDate.from(date.plusDays(offsetDays.toLong()))
        if (h.get(ChronoField.MONTH_OF_YEAR) != 9) return false
        val nextFri = HijrahDate.from(date.plusDays(7L + offsetDays.toLong()))
        return nextFri.get(ChronoField.MONTH_OF_YEAR) != 9
    }

    private fun isLastWednesdayOfSafar(date: LocalDate, offsetDays: Int): Boolean {
        if (date.dayOfWeek != DayOfWeek.WEDNESDAY) return false
        val h = HijrahDate.from(date.plusDays(offsetDays.toLong()))
        if (h.get(ChronoField.MONTH_OF_YEAR) != 2) return false
        val nextWed = HijrahDate.from(date.plusDays(7L + offsetDays.toLong()))
        return nextWed.get(ChronoField.MONTH_OF_YEAR) != 2
    }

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
            hm == 12 && hd in 11..13 -> DailySpotlight(
                "আইয়ামে তাশরীক (${hd} জিলহজ্জ)",
                "Days of Tashriq ($hd Dhul-Hijjah)",
                "প্রত্যেক ফরজ নামাজের পর তাকবীরে তাশরীক পাঠ করুন এবং কুরবানির মাধ্যমে আল্লাহর শুকরিয়া আদায় করুন।",
                "Recite Takbirat of Tashriq after every fard prayer and give thanks to Allah.",
                isMajorFestival = true
            )
            hm == 12 && hd == 9 -> DailySpotlight(
                "আরাফার দিন (৯ জিলহজ্জ)",
                "Day of Arafah (9 Dhul-Hijjah)",
                "যারা হজ্বে নেই তাদের জন্য আজকের রোজা রাখা অত্যন্ত ফজিলতপূর্ণ, পাশাপাশি বেশি বেশি ইস্তিগফার ও তাকবীর।",
                "Fasting on the Day of Arafah is highly recommended for non-pilgrims, along with abundant dhikr and dua.",
                isMajorFestival = true
            )
            hm == 1 && hd == 1 -> DailySpotlight(
                "হিজরি নববর্ষ মোবারক (১ মহররম)",
                "Islamic New Year (1 Muharram)",
                "নতুন হিজরি বছরের শুরুতে আল্লাহর কাছে ঈমান, সুস্থতা ও বরকতময় জীবনের দোয়া করুন।",
                "Welcome the new Hijri year with gratitude, reflection, and prayers for barakah.",
                isMajorFestival = true
            )
            hm == 1 && hd == 10 -> DailySpotlight(
                "পবিত্র আশুরা (১০ মহররম)",
                "Day of Ashura (10 Muharram)",
                "আজকের সাথে ৯ বা ১১ মহররম মিলিয়ে রোজা রাখা সুন্নাত এবং বেশি বেশি তওবা ও দোয়া করা।",
                "Fast on the 10th alongside the 9th or 11th of Muharram, with sincere repentance and remembrance.",
                isMajorFestival = true
            )
            hm == 3 && hd == 12 -> DailySpotlight(
                "ঈদে মিলাদুন্নবী (সা.) — ১২ রবিউল আউয়াল",
                "12th Rabi' al-Awwal",
                "আজ রাসূলুল্লাহ (সা.)-এর সীরাত আলোচনা, বেশি বেশি দরূদ শরীফ পাঠ এবং তাঁর সুন্নাত জীবনে বাস্তবায়নের সংকল্প করুন।",
                "Reflect on the Seerah of the Prophet (peace be upon him), send abundant salawat, and revive his Sunnah.",
                isMajorFestival = true
            )
            hm == 4 && hd == 11 -> DailySpotlight(
                "ফাতেহা-ই-ইয়াজদাহাম (১১ রবিউস সানি)",
                "Fateha-e-Yazdaham (11 Rabi' al-Thani)",
                "নেক বান্দাদের স্মরণ, কুরআন তেলাওয়াত, ইস্তিগফার ও দান-সদকার মাধ্যমে আল্লাহর সন্তুষ্টি কামনা করুন।",
                "Remember Allah with Quran recitation, istighfar, and charity.",
                isMajorFestival = true
            )
            isLastWednesdayOfSafar(date, hijriOffsetDays) -> DailySpotlight(
                "আখেরি চাহার সোম্বা (সফর মাসের শেষ বুধবার)",
                "Akheri Chahar Somba",
                "দরূদ শরীফ, শুকরানা নফল ইবাদত ও দোয়ার মাধ্যমে আল্লাহর কাছে সুস্থতা ও কল্যাণ প্রার্থনা করুন।",
                "Offer gratitude, salawat, and personal prayers for well-being and guidance.",
                isMajorFestival = true
            )
            isLastFridayOfRamadan(date, hijriOffsetDays) -> DailySpotlight(
                "জুমাতুল বিদা (রমজানের শেষ শুক্রবার)",
                "Jumatul Bida (Last Friday of Ramadan)",
                "রমজানের শেষ জুম্মায় সূরা আল-কাহাফ তেলাওয়াত, আগেভাগে মসজিদে উপস্থিতি ও আন্তরিক দোয়ায় শরীক হোন।",
                "Recite Surah Al-Kahf, arrive early for Jummah, and make heartfelt dua in this blessed farewell Friday.",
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
                "শবে বরাত (১৫ শাবান)",
                "Shab-e-Barat (15th of Shaban)",
                "ব্যক্তিগত ইবাদত, নফল নামাজ, ইস্তিগফার ও দোয়ার মাধ্যমে রাতটি কাটানো (শির্ক ও বিদ্বেষমুক্ত অন্তর রাখা)।",
                "Keep the heart free from malice & shirk, engage in sincere repentance, personal dua, and voluntary worship.",
                isMajorFestival = true
            )
            hm == 7 && hd == 27 -> DailySpotlight(
                "শবে মিরাজ (২৭ রজব)",
                "Shab-e-Miraj (27th of Rajab)",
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
            date.dayOfWeek == DayOfWeek.FRIDAY -> DailySpotlight(
                "জুম্মা মোবারক!",
                "Jummah Mubarak!",
                "আজ সূরা আল-কাহাফ তেলাওয়াত, বেশি দরূদ পাঠ ও সময়ের আগেই মসজিদে যাওয়ার প্রস্তুতি নিন।",
                "Recite Surah Al-Kahf, send abundant salawat, and arrive early for Jummah.",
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
