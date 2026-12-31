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

    /**
     * For past days (date < today), unchecked prayers auto-count as MISSED (বাদ)
     * so forgotten check-ins are honestly accounted for until edited by the user.
     */
    fun getEffectiveStatus(date: LocalDate, prayerKey: String, today: LocalDate = LocalDate.now()): PrayerStatus {
        val raw = getStatus(date.toString(), prayerKey)
        return if (raw == PrayerStatus.NONE && date.isBefore(today)) PrayerStatus.MISSED else raw
    }

    fun getDayMap(dateKey: String): Map<String, PrayerStatus> {
        return prayers.associateWith { getStatus(dateKey, it) }
    }

    fun getEffectiveDayMap(date: LocalDate, today: LocalDate = LocalDate.now()): Map<String, PrayerStatus> {
        return prayers.associateWith { getEffectiveStatus(date, it, today) }
    }

    fun summaryLastNDays(days: Int, endDate: LocalDate = LocalDate.now()): PeriodPrayerSummary {
        val today = LocalDate.now()
        var j = 0; var a = 0; var q = 0; var m = 0
        for (i in 0 until days) {
            val dt = endDate.minusDays(i.toLong())
            if (dt.isAfter(today)) continue
            for (p in prayers) {
                when (getEffectiveStatus(dt, p, today)) {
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
        val today = LocalDate.now()
        var j = 0; var a = 0; var q = 0; var m = 0
        for (d in 1..ym.lengthOfMonth()) {
            val dt = ym.atDay(d)
            if (dt.isAfter(today)) continue
            for (p in prayers) {
                when (getEffectiveStatus(dt, p, today)) {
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
