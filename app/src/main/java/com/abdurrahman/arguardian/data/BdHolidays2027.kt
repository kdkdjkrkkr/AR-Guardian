package com.abdurrahman.arguardian.data

data class BdHoliday(
    val dateLabel: String,
    val dayOfWeekBn: String,
    val nameBn: String,
    val nameEn: String,
    val typeBn: String,
    val isMoonDependent: Boolean = false,
    val isOptionalMuslim: Boolean = false
)

/**
 * Official 2027 Bangladesh Public Holidays
 * Source: Ministry of Public Administration Notification No. 05.00.0000.175.08.0008.25-105
 * Dated: 05 November 2026 (29 days total: 15 General + 14 Executive Order; 28 unique dates)
 */
val bdHolidays2027 = listOf(
    BdHoliday("24 Jan 2027", "রবিবার", "শবে বরাত*", "Shab-e-Barat*", "নির্বাহী আদেশ", isMoonDependent = true),
    BdHoliday("21 Feb 2027", "রবিবার", "শহীদ দিবস ও আন্তর্জাতিক মাতৃভাষা দিবস", "Shaheed Dibosh & Int'l Mother Language Day", "সাধারণ ছুটি"),
    BdHoliday("05 Mar 2027", "শুক্রবার", "জুমাতুল বিদা", "Jumatul Bida", "সাধারণ ছুটি"),
    BdHoliday("07 Mar 2027", "রবিবার", "শবে কদর*", "Shab-e-Qadr*", "নির্বাহী আদেশ", isMoonDependent = true),
    BdHoliday("08–12 Mar 2027", "সোম–শুক্র", "ঈদুল ফিতর* (মূল দিন ১০ মার্চ বুধবার)", "Eid-ul-Fitr* (Main day: 10 Mar Wed)", "৫ দিন (১ সাধারণ + ৪ নির্বাহী)", isMoonDependent = true),
    BdHoliday("26 Mar 2027", "শুক্রবার", "স্বাধীনতা ও জাতীয় দিবস", "Independence & National Day", "সাধারণ ছুটি"),
    BdHoliday("13 Apr 2027", "মঙ্গলবার", "চৈত্র সংক্রান্তি (রাঙ্গামাটি, খাগড়াছড়ি ও বান্দরবান)", "Chaitra Sankranti (CHT districts only)", "সাধারণ ছুটি"),
    BdHoliday("14 Apr 2027", "বুধবার", "পহেলা বৈশাখ / বাংলা নববর্ষ", "Pohela Boishakh / Bangla New Year", "সাধারণ ছুটি"),
    BdHoliday("01 May 2027", "শনিবার", "মে দিবস", "May Day / Labour Day", "সাধারণ ছুটি"),
    BdHoliday("15–20 May 2027", "শনি–বৃহঃ", "ঈদুল আযহা* (মূল দিন ১৭ মে সোমবার)", "Eid-ul-Adha* (Main day: 17 May Mon)", "৬ দিন (১ সাধারণ + ৫ নির্বাহী)", isMoonDependent = true),
    BdHoliday("20 May 2027", "বৃহস্পতিবার", "বুদ্ধ পূর্ণিমা* (ঈদুল আযহার ছুটির সাথে একই দিনে)", "Buddha Purnima* (overlaps Eid-ul-Azha)", "সাধারণ ছুটি", isMoonDependent = true),
    BdHoliday("16 Jun 2027", "বুধবার", "পবিত্র আশুরা*", "Ashura*", "নির্বাহী আদেশ", isMoonDependent = true),
    BdHoliday("05 Aug 2027", "বৃহস্পতিবার", "জুলাই গণ-অভ্যুত্থান দিবস", "July Mass Uprising Day", "সাধারণ ছুটি"),
    BdHoliday("15 Aug 2027", "রবিবার", "ঈদে মিলাদুন্নবী (সা.)*", "Eid-e-Miladunnabi (S)*", "সাধারণ ছুটি", isMoonDependent = true),
    BdHoliday("25 Aug 2027", "বুধবার", "জন্মাষ্টমী", "Janmashtami", "সাধারণ ছুটি"),
    BdHoliday("09–10 Oct 2027", "শনি–রবি", "দুর্গাপূজা (নবমী ও বিজয়া দশমী)", "Durga Puja (Nabami & Bijoya Dashami)", "নির্বাহী + সাধারণ ছুটি"),
    BdHoliday("07 Nov 2027", "রবিবার", "জাতীয় বিপ্লব ও সংহতি দিবস", "National Revolution & Solidarity Day", "সাধারণ ছুটি"),
    BdHoliday("16 Dec 2027", "বৃহস্পতিবার", "বিজয় দিবস", "Victory Day", "সাধারণ ছুটি"),
    BdHoliday("25 Dec 2027", "শনিবার", "বড়দিন", "Christmas Day", "সাধারণ ছুটি")
)

val bdOptionalMuslimHolidays2027 = listOf(
    BdHoliday("06 Jan 2027", "বুধবার", "শবে মিরাজ*", "Shab-e-Miraj*", "ঐচ্ছিক ছুটি (সর্বোচ্চ ৩টি/বছর)", isMoonDependent = true, isOptionalMuslim = true),
    BdHoliday("13 Mar 2027", "শনিবার", "ঈদুল ফিতর (পরবর্তী ৩য় দিন)*", "Eid-ul-Fitr (3rd day after)*", "ঐচ্ছিক ছুটি", isMoonDependent = true, isOptionalMuslim = true),
    BdHoliday("21 May 2027", "শুক্রবার", "ঈদুল আযহা (পরবর্তী ৪র্থ দিন)*", "Eid-ul-Azha (4th day after)*", "ঐচ্ছিক ছুটি", isMoonDependent = true, isOptionalMuslim = true),
    BdHoliday("28 Jul 2027", "বুধবার", "আখেরি চাহার সোম্বা*", "Akheri Chahar Somba*", "ঐচ্ছিক ছুটি", isMoonDependent = true, isOptionalMuslim = true),
    BdHoliday("13 Sep 2027", "সোমবার", "ফাতেহা-ই-ইয়াজদাহাম*", "Fateha-e-Yazdaham*", "ঐচ্ছিক ছুটি", isMoonDependent = true, isOptionalMuslim = true),
    BdHoliday("26 Dec 2027", "রবিবার", "শবে মিরাজ (বছরের দ্বিতীয়বার)*", "Shab-e-Miraj*", "ঐচ্ছিক ছুটি", isMoonDependent = true, isOptionalMuslim = true)
)
