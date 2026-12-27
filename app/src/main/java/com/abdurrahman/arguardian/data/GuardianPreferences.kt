package com.abdurrahman.arguardian.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "ar_guardian_prefs")

enum class DashboardCardKey(val id: String) {
    PROFILE("profile"),
    CLOCK_PRAYER("clock_prayer"),
    SYSTEM_STATUS("system_status"),
    QUICK_STATS("quick_stats"),
    REMINDER("reminder");

    companion object {
        fun fromId(id: String): DashboardCardKey? = entries.find { it.id == id }
        val defaultOrder: List<DashboardCardKey> = entries.toList()
    }
}

data class GuardianSettings(
    val appTitle: String = "SAKINAH",
    val displayName: String = "ABDUR RAHMAN",
    val locationLabel: String = "লাকসাম, কুমিল্লা • বাংলাদেশ",
    val latitude: Double = 23.2363,
    val longitude: Double = 91.1198,
    val language: String = "bn",
    val fontScale: Float = 1.0f,
    val hijriOffsetDays: Int = 0,
    val hanafiAsr: Boolean = true,
    val calcMethod: String = "KARACHI",
    val currencySymbol: String = "৳",
    val monthlyBudget: Double = 5000.0,
    val cardOrder: List<DashboardCardKey> = DashboardCardKey.defaultOrder,
    val hiddenCards: Set<String> = emptySet(),
    // v2.0 Family, Auto-Adhan & Quran settings
    val reminderMode: String = "VOICE_BN",
    val autoFajr: Boolean = true,
    val autoDhuhr: Boolean = true,
    val autoAsr: Boolean = true,
    val autoMaghrib: Boolean = true,
    val autoIsha: Boolean = true,
    val morningDuaEnabled: Boolean = true,
    val tasbihReminderEnabled: Boolean = true,
    val eveningDuaEnabled: Boolean = true,
    val nightDuaEnabled: Boolean = true,
    val jummahReminderEnabled: Boolean = true,
    val quranFontSize: Float = 22f,
    val selectedQari: String = "ar.alafasy",
    val lastReadSurah: Int = 1,
    val lastReadAyah: Int = 1
)

class GuardianPreferences(private val context: Context) {
    private object Keys {
        val APP_TITLE = stringPreferencesKey("app_title")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val LOCATION_LABEL = stringPreferencesKey("location_label")
        val LAT = doublePreferencesKey("latitude")
        val LON = doublePreferencesKey("longitude")
        val LANGUAGE = stringPreferencesKey("language")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val HANAFI_ASR = booleanPreferencesKey("hanafi_asr")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val CURRENCY = stringPreferencesKey("currency_symbol")
        val BUDGET = doublePreferencesKey("monthly_budget")
        val CARD_ORDER = stringPreferencesKey("card_order")
        val HIDDEN_CARDS = stringPreferencesKey("hidden_cards")

        val REMINDER_MODE = stringPreferencesKey("reminder_mode")
        val AUTO_FAJR = booleanPreferencesKey("auto_fajr")
        val AUTO_DHUHR = booleanPreferencesKey("auto_dhuhr")
        val AUTO_ASR = booleanPreferencesKey("auto_asr")
        val AUTO_MAGHRIB = booleanPreferencesKey("auto_maghrib")
        val AUTO_ISHA = booleanPreferencesKey("auto_isha")
        val MORNING_DUA = booleanPreferencesKey("morning_dua")
        val TASBIH_REM = booleanPreferencesKey("tasbih_reminder")
        val EVENING_DUA = booleanPreferencesKey("evening_dua")
        val NIGHT_DUA = booleanPreferencesKey("night_dua")
        val JUMMAH_REM = booleanPreferencesKey("jummah_reminder")
        val QURAN_FONT = floatPreferencesKey("quran_font_size")
        val QARI = stringPreferencesKey("selected_qari")
        val LAST_SURAH = intPreferencesKey("last_read_surah")
        val LAST_AYAH = intPreferencesKey("last_read_ayah")
    }

    val settingsFlow: Flow<GuardianSettings> = context.dataStore.data.map { prefs ->
        val rawOrder = prefs[Keys.CARD_ORDER]
        val parsedOrder = if (rawOrder.isNullOrBlank()) DashboardCardKey.defaultOrder else {
            val saved = rawOrder.split(",").mapNotNull { DashboardCardKey.fromId(it.trim()) }
            saved + DashboardCardKey.defaultOrder.filter { it !in saved }
        }
        val rawHidden = prefs[Keys.HIDDEN_CARDS]
        val hiddenSet = if (rawHidden.isNullOrBlank()) emptySet() else {
            rawHidden.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        }
        GuardianSettings(
            appTitle = prefs[Keys.APP_TITLE] ?: "SAKINAH",
            displayName = prefs[Keys.DISPLAY_NAME] ?: "ABDUR RAHMAN",
            locationLabel = prefs[Keys.LOCATION_LABEL] ?: "লাকসাম, কুমিল্লা • বাংলাদেশ",
            latitude = prefs[Keys.LAT] ?: 23.2363,
            longitude = prefs[Keys.LON] ?: 91.1198,
            language = prefs[Keys.LANGUAGE] ?: "bn",
            fontScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
            hijriOffsetDays = prefs[Keys.HIJRI_OFFSET] ?: 0,
            hanafiAsr = prefs[Keys.HANAFI_ASR] ?: true,
            calcMethod = prefs[Keys.CALC_METHOD] ?: "KARACHI",
            currencySymbol = prefs[Keys.CURRENCY] ?: "৳",
            monthlyBudget = prefs[Keys.BUDGET] ?: 5000.0,
            cardOrder = parsedOrder,
            hiddenCards = hiddenSet,
            reminderMode = prefs[Keys.REMINDER_MODE] ?: "VOICE_BN",
            autoFajr = prefs[Keys.AUTO_FAJR] ?: true,
            autoDhuhr = prefs[Keys.AUTO_DHUHR] ?: true,
            autoAsr = prefs[Keys.AUTO_ASR] ?: true,
            autoMaghrib = prefs[Keys.AUTO_MAGHRIB] ?: true,
            autoIsha = prefs[Keys.AUTO_ISHA] ?: true,
            morningDuaEnabled = prefs[Keys.MORNING_DUA] ?: true,
            tasbihReminderEnabled = prefs[Keys.TASBIH_REM] ?: true,
            eveningDuaEnabled = prefs[Keys.EVENING_DUA] ?: true,
            nightDuaEnabled = prefs[Keys.NIGHT_DUA] ?: true,
            jummahReminderEnabled = prefs[Keys.JUMMAH_REM] ?: true,
            quranFontSize = prefs[Keys.QURAN_FONT] ?: 22f,
            selectedQari = prefs[Keys.QARI] ?: "ar.alafasy",
            lastReadSurah = prefs[Keys.LAST_SURAH] ?: 1,
            lastReadAyah = prefs[Keys.LAST_AYAH] ?: 1
        )
    }

    suspend fun updateProfile(appTitle: String, displayName: String, locationLabel: String, lat: Double, lon: Double) {
        context.dataStore.edit {
            it[Keys.APP_TITLE] = appTitle.trim().ifBlank { "SAKINAH" }
            it[Keys.DISPLAY_NAME] = displayName.trim().ifBlank { "ABDUR RAHMAN" }
            it[Keys.LOCATION_LABEL] = locationLabel.trim().ifBlank { "লাকসাম, কুমিল্লা" }
            it[Keys.LAT] = lat; it[Keys.LON] = lon
        }
    }

    suspend fun updateHijriOffset(offset: Int) {
        context.dataStore.edit { it[Keys.HIJRI_OFFSET] = offset.coerceIn(-2, 2) }
    }

    suspend fun updateLanguage(lang: String) {
        context.dataStore.edit { it[Keys.LANGUAGE] = if (lang == "en") "en" else "bn" }
    }

    suspend fun updatePrayerSettings(hanafi: Boolean, method: String) {
        context.dataStore.edit { it[Keys.HANAFI_ASR] = hanafi; it[Keys.CALC_METHOD] = method }
    }

    suspend fun updateFinanceSettings(currency: String, budget: Double) {
        context.dataStore.edit {
            it[Keys.CURRENCY] = currency.ifBlank { "৳" }
            it[Keys.BUDGET] = budget.coerceAtLeast(0.0)
        }
    }

    suspend fun toggleCardVisibility(card: DashboardCardKey, currentHidden: Set<String>) {
        val updated = currentHidden.toMutableSet()
        if (card.id in updated) updated.remove(card.id) else updated.add(card.id)
        context.dataStore.edit { it[Keys.HIDDEN_CARDS] = updated.joinToString(",") }
    }

    suspend fun moveCard(card: DashboardCardKey, direction: Int, currentOrder: List<DashboardCardKey>) {
        val list = currentOrder.toMutableList()
        val idx = list.indexOf(card)
        val target = idx + direction
        if (idx in list.indices && target in list.indices) {
            list[idx] = list[target].also { list[target] = list[idx] }
            context.dataStore.edit { it[Keys.CARD_ORDER] = list.joinToString(",") { c -> c.id } }
        }
    }

    suspend fun updateReminderMode(mode: String) {
        context.dataStore.edit { it[Keys.REMINDER_MODE] = mode }
    }

    suspend fun setPrayerAuto(prayerKey: String, enabled: Boolean) {
        context.dataStore.edit {
            when (prayerKey) {
                "Fajr" -> it[Keys.AUTO_FAJR] = enabled
                "Dhuhr" -> it[Keys.AUTO_DHUHR] = enabled
                "Asr" -> it[Keys.AUTO_ASR] = enabled
                "Maghrib" -> it[Keys.AUTO_MAGHRIB] = enabled
                "Isha" -> it[Keys.AUTO_ISHA] = enabled
            }
        }
    }

    suspend fun setFamilyReminder(key: String, enabled: Boolean) {
        context.dataStore.edit {
            when (key) {
                "morning" -> it[Keys.MORNING_DUA] = enabled
                "tasbih" -> it[Keys.TASBIH_REM] = enabled
                "evening" -> it[Keys.EVENING_DUA] = enabled
                "night" -> it[Keys.NIGHT_DUA] = enabled
                "jummah" -> it[Keys.JUMMAH_REM] = enabled
            }
        }
    }

    suspend fun updateQuranFontSize(size: Float) {
        context.dataStore.edit { it[Keys.QURAN_FONT] = size.coerceIn(16f, 34f) }
    }

    suspend fun updateQari(qari: String) {
        context.dataStore.edit { it[Keys.QARI] = qari }
    }

    suspend fun updateLastRead(surah: Int, ayah: Int) {
        context.dataStore.edit {
            it[Keys.LAST_SURAH] = surah.coerceIn(1, 114)
            it[Keys.LAST_AYAH] = ayah.coerceAtLeast(1)
        }
    }
}
