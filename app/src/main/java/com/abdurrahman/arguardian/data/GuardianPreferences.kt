package com.abdurrahman.arguardian.data

import android.content.Context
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
    CLOCK_HIJRI("clock_hijri"),
    SYSTEM_STATUS("system_status"),
    REMINDER("reminder"),
    ROADMAP("roadmap");

    companion object {
        fun fromId(id: String): DashboardCardKey? = entries.find { it.id == id }
        val defaultOrder: List<DashboardCardKey> = entries.toList()
    }
}

data class GuardianSettings(
    val appTitle: String = "AR GUARDIAN",
    val displayName: String = "ABDUR RAHMAN",
    val locationLabel: String = "লাকসাম, কুমিল্লা • বাংলাদেশ",
    val language: String = "bn", // "bn" or "en"
    val fontScale: Float = 1.0f, // 0.9f, 1.0f, 1.15f
    val hijriOffsetDays: Int = 0, // -2..+2
    val cardOrder: List<DashboardCardKey> = DashboardCardKey.defaultOrder,
    val hiddenCards: Set<String> = emptySet()
)

class GuardianPreferences(private val context: Context) {

    private object Keys {
        val APP_TITLE = stringPreferencesKey("app_title")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val LOCATION_LABEL = stringPreferencesKey("location_label")
        val LANGUAGE = stringPreferencesKey("language")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val CARD_ORDER = stringPreferencesKey("card_order")
        val HIDDEN_CARDS = stringPreferencesKey("hidden_cards")
    }

    val settingsFlow: Flow<GuardianSettings> = context.dataStore.data.map { prefs ->
        val rawOrder = prefs[Keys.CARD_ORDER]
        val parsedOrder = if (rawOrder.isNullOrBlank()) {
            DashboardCardKey.defaultOrder
        } else {
            val saved = rawOrder.split(",").mapNotNull { DashboardCardKey.fromId(it.trim()) }
            val missing = DashboardCardKey.defaultOrder.filter { it !in saved }
            saved + missing
        }

        val rawHidden = prefs[Keys.HIDDEN_CARDS]
        val hiddenSet = if (rawHidden.isNullOrBlank()) {
            emptySet()
        } else {
            rawHidden.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        }

        GuardianSettings(
            appTitle = prefs[Keys.APP_TITLE] ?: "AR GUARDIAN",
            displayName = prefs[Keys.DISPLAY_NAME] ?: "ABDUR RAHMAN",
            locationLabel = prefs[Keys.LOCATION_LABEL] ?: "লাকসাম, কুমিল্লা • বাংলাদেশ",
            language = prefs[Keys.LANGUAGE] ?: "bn",
            fontScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
            hijriOffsetDays = prefs[Keys.HIJRI_OFFSET] ?: 0,
            cardOrder = parsedOrder,
            hiddenCards = hiddenSet
        )
    }

    suspend fun updateProfile(appTitle: String, displayName: String, locationLabel: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.APP_TITLE] = appTitle.trim().ifBlank { "AR GUARDIAN" }
            prefs[Keys.DISPLAY_NAME] = displayName.trim().ifBlank { "ABDUR RAHMAN" }
            prefs[Keys.LOCATION_LABEL] = locationLabel.trim().ifBlank { "লাকসাম, কুমিল্লা" }
        }
    }

    suspend fun updateLanguage(lang: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = if (lang == "en") "en" else "bn"
        }
    }

    suspend fun updateFontScale(scale: Float) {
        context.dataStore.edit { prefs ->
            prefs[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.25f)
        }
    }

    suspend fun updateHijriOffset(offset: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.HIJRI_OFFSET] = offset.coerceIn(-2, 2)
        }
    }

    suspend fun toggleCardVisibility(card: DashboardCardKey, currentHidden: Set<String>) {
        val updated = currentHidden.toMutableSet()
        if (card.id in updated) updated.remove(card.id) else updated.add(card.id)
        context.dataStore.edit { prefs ->
            prefs[Keys.HIDDEN_CARDS] = updated.joinToString(",")
        }
    }

    suspend fun moveCard(card: DashboardCardKey, direction: Int, currentOrder: List<DashboardCardKey>) {
        val list = currentOrder.toMutableList()
        val idx = list.indexOf(card)
        val target = idx + direction
        if (idx in list.indices && target in list.indices) {
            list[idx] = list[target].also { list[target] = list[idx] }
            context.dataStore.edit { prefs ->
                prefs[Keys.CARD_ORDER] = list.joinToString(",") { it.id }
            }
        }
    }
}
