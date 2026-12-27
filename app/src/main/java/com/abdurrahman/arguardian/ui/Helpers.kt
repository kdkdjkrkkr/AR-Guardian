package com.abdurrahman.arguardian.ui

fun toBnDigits(input: String): String {
    val map = mapOf('0' to '০','1' to '১','2' to '২','3' to '৩','4' to '৪','5' to '৫','6' to '৬','7' to '৭','8' to '৮','9' to '৯')
    return input.map { map[it] ?: it }.joinToString("")
}
fun fmtNum(value: String, isBn: Boolean): String = if (isBn) toBnDigits(value) else value
data class ReminderQuote(val bn: String, val en: String, val tagBn: String, val tagEn: String)
val dailyQuotes = listOf(
    ReminderQuote("সকাল-সন্ধ্যার যিকির ও নিয়মিত ইস্তিগফার হৃদয়ে প্রশান্তি এনে দেয়। কাজ শুরুর আগে 'বিসমিল্লাহ' বলুন।","Consistent morning and evening adhkar calm the heart. Begin every task with 'Bismillah'.","সকালের স্মরণ","Daily Dhikr"),
    ReminderQuote("নামাজকে আপনার কাজের রুটিনে নয়, বরং আপনার পুরো রুটিনকে নামাজের চারপাশে সাজান।","Do not fit prayer into your schedule; build your schedule around your prayers.","নামাজ গাইড","Salah Focus"),
    ReminderQuote("অল্প হলেও প্রতিদিন নিয়মিত কুরআন তিলাওয়াত ও অর্থ বোঝার অভ্যাস গড়ুন।","Build a small but consistent daily habit of reciting and reflecting upon the Quran.","কুরআন অভ্যাস","Quran Habit")
)
