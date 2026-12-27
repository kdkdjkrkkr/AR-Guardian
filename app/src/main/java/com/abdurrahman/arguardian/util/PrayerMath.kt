package com.abdurrahman.arguardian.util

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.*

data class PrayerSchedule(val fajr: LocalTime, val sunrise: LocalTime, val dhuhr: LocalTime, val asr: LocalTime, val maghrib: LocalTime, val isha: LocalTime)
data class NextPrayerInfo(val nameBn: String, val nameEn: String, val time: LocalTime, val remainingText: String)

object PrayerMath {
    private const val KAABA_LAT = 21.422487
    private const val KAABA_LON = 39.826206

    fun qiblaBearing(latDeg: Double, lonDeg: Double): Double {
        val p1 = Math.toRadians(latDeg); val p2 = Math.toRadians(KAABA_LAT); val dl = Math.toRadians(KAABA_LON - lonDeg)
        return (Math.toDegrees(atan2(sin(dl), cos(p1) * tan(p2) - sin(p1) * cos(dl))) + 360.0) % 360.0
    }

    fun distanceToMakkahKm(latDeg: Double, lonDeg: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(KAABA_LAT - latDeg); val dLon = Math.toRadians(KAABA_LON - lonDeg)
        val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(latDeg)) * cos(Math.toRadians(KAABA_LAT)) * sin(dLon / 2).pow(2)
        return r * 2 * atan2(sqrt(a), sqrt(1 - a))
    }

    fun calculate(date: LocalDate, lat: Double, lon: Double, method: String = "KARACHI", hanafiAsr: Boolean = true): PrayerSchedule {
        val tzHours = ZoneId.systemDefault().rules.getOffset(date.atStartOfDay()).totalSeconds / 3600.0
        val (fajrA, ishaA, ishaMin) = when (method) {
            "MWL" -> Triple(18.0, 17.0, 0)
            "MAKKAH" -> Triple(18.5, 0.0, 90)
            else -> Triple(18.0, 18.0, 0)
        }
        val jd = julianDate(date.year, date.monthValue, date.dayOfMonth) - lon / (15.0 * 24.0)
        val (decl, eqt) = sunPosition(jd)
        val dhuhrH = fixHour(12.0 + tzHours - lon / 15.0 - eqt)
        val riseH = dhuhrH - hourAngle(0.833, lat, decl)
        val setH = dhuhrH + hourAngle(0.833, lat, decl)
        val fajrH = dhuhrH - hourAngle(fajrA, lat, decl)
        val asrF = if (hanafiAsr) 2.0 else 1.0
        val asrA = -Math.toDegrees(atan(1.0 / (asrF + tan(Math.toRadians(abs(lat - decl))))))
        val asrH = dhuhrH + hourAngle(asrA, lat, decl)
        val ishaH = if (ishaMin > 0) setH + ishaMin / 60.0 else dhuhrH + hourAngle(ishaA, lat, decl)
        return PrayerSchedule(toTime(fajrH), toTime(riseH), toTime(dhuhrH + 2.0 / 60.0), toTime(asrH), toTime(setH), toTime(ishaH))
    }

    fun nextPrayer(now: LocalDateTime, s: PrayerSchedule): NextPrayerInfo {
        val items = listOf(Triple("ফজর", "Fajr", s.fajr), Triple("যোহর", "Dhuhr", s.dhuhr), Triple("আসর", "Asr", s.asr), Triple("মাগরিব", "Maghrib", s.maghrib), Triple("ইশা", "Isha", s.isha))
        val cur = now.toLocalTime()
        val (bn, en, t) = items.firstOrNull { it.third.isAfter(cur) } ?: Triple("ফজর", "Fajr", s.fajr)
        var sec = Duration.between(cur, t).seconds
        if (sec < 0) sec += 86400
        return NextPrayerInfo(bn, en, t, String.format("%02d:%02d:%02d", sec / 3600, (sec % 3600) / 60, sec % 60))
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year; var m = month; if (m <= 2) { y -= 1; m += 12 }
        val a = floor(y / 100.0); val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }
    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0; val g = fixAngle(357.529 + 0.98560028 * d); val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(Math.toRadians(g)) + 0.020 * sin(Math.toRadians(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = Math.toDegrees(atan2(cos(Math.toRadians(e)) * sin(Math.toRadians(l)), cos(Math.toRadians(l)))) / 15.0
        val decl = Math.toDegrees(asin(sin(Math.toRadians(e)) * sin(Math.toRadians(l))))
        return decl to (q / 15.0 - fixHour(ra))
    }
    private fun hourAngle(angle: Double, lat: Double, decl: Double): Double {
        val ratio = ((-sin(Math.toRadians(angle)) - sin(Math.toRadians(lat)) * sin(Math.toRadians(decl))) / (cos(Math.toRadians(lat)) * cos(Math.toRadians(decl)))).coerceIn(-1.0, 1.0)
        return Math.toDegrees(acos(ratio)) / 15.0
    }
    private fun fixAngle(a: Double) = (a % 360.0 + 360.0) % 360.0
    private fun fixHour(h: Double) = (h % 24.0 + 24.0) % 24.0
    private fun toTime(h: Double): LocalTime {
        val m = (fixHour(h) * 60.0).roundToInt() % 1440
        return LocalTime.of(m / 60, m % 60)
    }
}
