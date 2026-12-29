package com.abdurrahman.arguardian.data

import android.content.Context
import java.time.LocalDate
import java.time.YearMonth

enum class PrayerStatus(val code: String, val bn: String, val en: String, val shortBn: String) {
    NONE("", "অনির্ধারিত", "Not set", "-"),
    JAMAAT("J", "জামাতে", "Jamaat", "জামাত"),
    ALONE("A", "একাকী", "Alone", "একাকী"),
    QAZA("Q", "কাযা", "Qaza", "কাযা"),
    MISSED("M", "পড়া হয়নি", "Missed", "বাদ");

    companion object {
        fun fromCode(code: String?): PrayerStatus =
            entries.find { it.code == code } ?: NONE
    }
}

data class PeriodPrayerSummary(
    val jamaat: Int,
    val alone: Int,
    val qaza: Int,
    val missed: Int,
    val totalDays: Int
)

class PrayerTrackerStore(context: Context) {
    private val sp = context.getSharedPreferences("sakinah_prayer_tracker_v1", Context.MODE_PRIVATE)
    private val prayers = listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")

    fun setStatus(dateKey: String, prayerKey: String, status: PrayerStatus) {
        sp.edit().putString("${dateKey}_$prayerKey", status.code).apply()
    }

    fun getStatus(dateKey: String, prayerKey: String): PrayerStatus {
        return PrayerStatus.fromCode(sp.getString("${dateKey}_$prayerKey", ""))
    }

    fun getDayMap(dateKey: String): Map<String, PrayerStatus> {
        return prayers.associateWith { getStatus(dateKey, it) }
    }

    fun summaryLastNDays(days: Int, endDate: LocalDate = LocalDate.now()): PeriodPrayerSummary {
        var j = 0; var a = 0; var q = 0; var m = 0
        for (i in 0 until days) {
            val dk = endDate.minusDays(i.toLong()).toString()
            for (p in prayers) {
                when (getStatus(dk, p)) {
                    PrayerStatus.JAMAAT -> j++
                    PrayerStatus.ALONE -> a++
                    PrayerStatus.QAZA -> q++
                    PrayerStatus.MISSED -> m++
                    PrayerStatus.NONE -> {}
                }
            }
        }
        return PeriodPrayerSummary(j, a, q, m, days)
    }

    fun summaryForMonth(ym: YearMonth): PeriodPrayerSummary {
        var j = 0; var a = 0; var q = 0; var m = 0
        for (d in 1..ym.lengthOfMonth()) {
            val dk = ym.atDay(d).toString()
            for (p in prayers) {
                when (getStatus(dk, p)) {
                    PrayerStatus.JAMAAT -> j++
                    PrayerStatus.ALONE -> a++
                    PrayerStatus.QAZA -> q++
                    PrayerStatus.MISSED -> m++
                    PrayerStatus.NONE -> {}
                }
            }
        }
        return PeriodPrayerSummary(j, a, q, m, ym.lengthOfMonth())
    }
}
