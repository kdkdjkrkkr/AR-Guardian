package com.abdurrahman.arguardian.util

import android.content.Context
import java.time.LocalDate

/**
 * Lightweight SharedPreferences store for v4.0 trackers so upgrades never hit SQLite migration errors.
 */
class MasterStore(context: Context) {
    private val sp = context.getSharedPreferences("sakinah_v4_store", Context.MODE_PRIVATE)
    private fun todayKey(): String = LocalDate.now().toString()

    // Qaza Namaz counters
    fun getQaza(prayer: String): Int = sp.getInt("qaza_$prayer", 0)
    fun setQaza(prayer: String, value: Int) { sp.edit().putInt("qaza_$prayer", value.coerceAtLeast(0)).apply() }

    // Daily 100x Istighfar
    fun getIstighfarToday(): Int = sp.getInt("istighfar_${todayKey()}", 0)
    fun setIstighfarToday(value: Int) { sp.edit().putInt("istighfar_${todayKey()}", value.coerceAtLeast(0)).apply() }

    // Morning/Evening Adhkar daily checklist
    fun isAdhkarDone(idx: Int): Boolean = sp.getBoolean("adhkar_${todayKey()}_$idx", false)
    fun setAdhkarDone(idx: Int, done: Boolean) { sp.edit().putBoolean("adhkar_${todayKey()}_$idx", done).apply() }

    // 30-day Quran Khatam tracker (Juz 1..30)
    fun isJuzDone(juz: Int): Boolean = sp.getBoolean("khatam_juz_$juz", false)
    fun setJuzDone(juz: Int, done: Boolean) { sp.edit().putBoolean("khatam_juz_$juz", done).apply() }
    fun completedJuzCount(): Int = (1..30).count { isJuzDone(it) }

    // Gratitude & Tadabbur notes
    fun getGratitude(): String = sp.getString("gratitude_${todayKey()}", "") ?: ""
    fun setGratitude(text: String) { sp.edit().putString("gratitude_${todayKey()}", text).apply() }

    fun getTadabbur(): String = sp.getString("tadabbur_notes", "") ?: ""
    fun setTadabbur(text: String) { sp.edit().putString("tadabbur_notes", text).apply() }

    // Nightly Muhasabah checklist
    fun isMuhasabahDone(idx: Int): Boolean = sp.getBoolean("muhasabah_${todayKey()}_$idx", false)
    fun setMuhasabahDone(idx: Int, done: Boolean) { sp.edit().putBoolean("muhasabah_${todayKey()}_$idx", done).apply() }

    // Private Sadaqah total
    fun getSadaqahTotal(): Double = sp.getString("sadaqah_total", "0")?.toDoubleOrNull() ?: 0.0
    fun addSadaqah(amount: Double) {
        val next = (getSadaqahTotal() + amount).coerceAtLeast(0.0)
        sp.edit().putString("sadaqah_total", next.toString()).apply()
    }
    fun resetSadaqah() { sp.edit().putString("sadaqah_total", "0").apply() }

    // Quiz best score
    fun getQuizBest(): Int = sp.getInt("quiz_best", 0)
    fun saveQuizScore(score: Int) {
        if (score > getQuizBest()) sp.edit().putInt("quiz_best", score).apply()
    }
}
