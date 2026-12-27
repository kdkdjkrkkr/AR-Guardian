package com.abdurrahman.arguardian.ui

data class AppStrings(
    val isBn: Boolean,
    val subtitle: String,
    val offlineAppBadge: String,
    val navHome: String,
    val navNotes: String,
    val navLibrary: String,
    val navSalah: String,
    val navHub: String,
    val settingsTitle: String,
    val customizeDashboard: String,
    val profileSection: String,
    val appTitleLabel: String,
    val displayNameLabel: String,
    val locationLabel: String,
    val saveBtn: String,
    val savedToast: String,
    val languageLabel: String,
    val fontSizeLabel: String,
    val fontSmall: String,
    val fontNormal: String,
    val fontLarge: String,
    val hijriOffsetLabel: String,
    val cardsSectionTitle: String,
    val cardProfileName: String,
    val cardClockName: String,
    val cardStatusName: String,
    val cardReminderName: String,
    val cardRoadmapName: String,
    val batteryLabel: String,
    val chargingText: String,
    val dischargingText: String,
    val phoneNetworkLabel: String,
    val onlineText: String,
    val offlineText: String,
    val appModeLabel: String,
    val zeroInternetText: String,
    val reminderTitle: String,
    val nextReminderBtn: String,
    val roadmapTitle: String,
    val phaseBadge: String,
    val tapToViewPhoto: String,
    val closeBtn: String,
    val upcomingHint: String,
    val photoNote: String
)

fun stringsFor(lang: String): AppStrings {
    return if (lang == "en") {
        AppStrings(
            isBn = false,
            subtitle = "Personal Life & Islamic Companion",
            offlineAppBadge = "100% Offline",
            navHome = "Home",
            navNotes = "Notes",
            navLibrary = "Library",
            navSalah = "Salah",
            navHub = "Hub",
            settingsTitle = "Settings & Profile",
            customizeDashboard = "Customize Dashboard",
            profileSection = "Profile Identity",
            appTitleLabel = "App Title",
            displayNameLabel = "Display Name",
            locationLabel = "Location",
            saveBtn = "Save Profile",
            savedToast = "Settings saved locally",
            languageLabel = "Language",
            fontSizeLabel = "Font Size",
            fontSmall = "Small",
            fontNormal = "Normal",
            fontLarge = "Large",
            hijriOffsetLabel = "Hijri Date Adjust",
            cardsSectionTitle = "Dashboard Cards (Show / Reorder)",
            cardProfileName = "Profile Card",
            cardClockName = "Live Clock & Hijri Date",
            cardStatusName = "Battery & Offline Status",
            cardReminderName = "Daily Islamic Reminder",
            cardRoadmapName = "Development Roadmap",
            batteryLabel = "Battery",
            chargingText = "Charging",
            dischargingText = "On Battery",
            phoneNetworkLabel = "Phone Network",
            onlineText = "Connected",
            offlineText = "Offline",
            appModeLabel = "App Internet",
            zeroInternetText = "Disabled",
            reminderTitle = "DAILY REMINDER",
            nextReminderBtn = "Next",
            roadmapTitle = "UPCOMING MODULES",
            phaseBadge = "Phase 1 • Native Live Dashboard",
            tapToViewPhoto = "Tap photo to expand",
            closeBtn = "Close",
            upcomingHint = "Scheduled for upcoming phase",
            photoNote = "Original Masjid al-Aqsa photo preserved verbatim"
        )
    } else {
        AppStrings(
            isBn = true,
            subtitle = "ব্যক্তিগত জীবন ও ইসলামিক সঙ্গী",
            offlineAppBadge = "১০০% অফলাইন",
            navHome = "হোম",
            navNotes = "নোট",
            navLibrary = "লাইব্রেরি",
            navSalah = "নামাজ",
            navHub = "হাব",
            settingsTitle = "সেটিংস ও প্রোফাইল",
            customizeDashboard = "ড্যাশবোর্ড সাজান",
            profileSection = "প্রোফাইল তথ্য",
            appTitleLabel = "অ্যাপের নাম",
            displayNameLabel = "আপনার নাম",
            locationLabel = "লোকেশন",
            saveBtn = "সেভ করুন",
            savedToast = "লোকাল স্টোরেজে সেভ হয়েছে",
            languageLabel = "অ্যাপের ভাষা",
            fontSizeLabel = "ফন্ট সাইজ",
            fontSmall = "ছোট",
            fontNormal = "সাধারণ",
            fontLarge = "বড়",
            hijriOffsetLabel = "হিজরি তারিখ সমন্বয়",
            cardsSectionTitle = "ড্যাশবোর্ড কার্ড (দেখান / সাজান)",
            cardProfileName = "প্রোফাইল কার্ড",
            cardClockName = "লাইভ ঘড়ি ও হিজরি তারিখ",
            cardStatusName = "ব্যাটারি ও অফলাইন স্ট্যাটাস",
            cardReminderName = "দৈনিক ইসলামিক রিমাইন্ডার",
            cardRoadmapName = "পরবর্তী ধাপসমূহ",
            batteryLabel = "ব্যাটারি",
            chargingText = "চার্জ হচ্ছে",
            dischargingText = "চালু আছে",
            phoneNetworkLabel = "ফোনের নেটওয়ার্ক",
            onlineText = "সংযুক্ত",
            offlineText = "অফলাইন",
            appModeLabel = "অ্যাপের ইন্টারনেট",
            zeroInternetText = "বন্ধ (নিরাপদ)",
            reminderTitle = "দৈনিক রিমাইন্ডার",
            nextReminderBtn = "পরবর্তী",
            roadmapTitle = "পরবর্তী মডিউলসমূহ",
            phaseBadge = "Phase 1 • লাইভ ড্যাশবোর্ড",
            tapToViewPhoto = "বড় করে দেখতে ছবিতে ট্যাপ করুন",
            closeBtn = "বন্ধ করুন",
            upcomingHint = "পরবর্তী ধাপে যুক্ত হবে",
            photoNote = "মূল মসজিদে আকসার ছবি অপরিবর্তিত রাখা হয়েছে"
        )
    }
}

data class ReminderItem(val textBn: String, val textEn: String, val tagBn: String, val tagEn: String)

val dailyReminders = listOf(
    ReminderItem(
        textBn = "সকাল-সন্ধ্যার যিকির ও নিয়মিত ইস্তিগফার হৃদয়ে প্রশান্তি এনে দেয়। কাজ শুরুর আগে 'বিসমিল্লাহ' বলুন।",
        textEn = "Consistent morning and evening adhkar bring calm to the heart. Begin every task with 'Bismillah'.",
        tagBn = "সকালের স্মরণ",
        tagEn = "Daily Dhikr"
    ),
    ReminderItem(
        textBn = "নামাজকে আপনার কাজের রুটিনে নয়, বরং আপনার পুরো রুটিনকে নামাজের চারপাশে সাজান।",
        textEn = "Do not fit prayer into your schedule; build your schedule around your prayers.",
        tagBn = "নামাজ গাইড",
        tagEn = "Salah Focus"
    ),
    ReminderItem(
        textBn = "অল্প হলেও প্রতিদিন নিয়মিত কুরআন তিলাওয়াত ও অর্থ বোঝার অভ্যাস গড়ুন।",
        textEn = "Build a small but consistent daily habit of reciting and reflecting upon the Quran.",
        tagBn = "কুরআন অভ্যাস",
        tagEn = "Quran Habit"
    )
)

fun toBanglaDigits(input: String): String {
    val map = mapOf(
        '0' to '০', '1' to '১', '2' to '২', '3' to '৩', '4' to '৪',
        '5' to '৫', '6' to '৬', '7' to '৭', '8' to '৮', '9' to '৯'
    )
    return input.map { map[it] ?: it }.joinToString("")
}
