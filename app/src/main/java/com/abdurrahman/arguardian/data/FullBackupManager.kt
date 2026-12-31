package com.abdurrahman.arguardian.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Full unified backup & restore covering ALL local stores:
 * - GuardianDatabase (notes, study tasks, work projects, finance transactions, bookmarks)
 * - SavingsStore (365-day daily money savings tracker)
 * - PrayerTrackerStore (all stored daily prayer statuses)
 */
object FullBackupManager {
    fun exportAll(context: Context, db: GuardianDatabase): String {
        val root = JSONObject()
        root.put("backupVersion", "6.6")
        root.put("guardianDb", JSONObject(db.exportBackupJson()))

        // SavingsStore
        val savSp = context.getSharedPreferences("sakinah_savings_365_v1", Context.MODE_PRIVATE)
        val savObj = JSONObject()
        savObj.put("annual_goal", savSp.getString("annual_goal", "36500"))
        val savArr = try { JSONArray(savSp.getString("entries_json", "[]") ?: "[]") } catch (_: Exception) { JSONArray() }
        savObj.put("entries", savArr)
        root.put("savings365", savObj)

        // PrayerTrackerStore
        val ptSp = context.getSharedPreferences("sakinah_prayer_tracker_v1", Context.MODE_PRIVATE)
        val ptObj = JSONObject()
        ptSp.all.forEach { (k, v) -> if (v is String && v.isNotBlank()) ptObj.put(k, v) }
        root.put("prayerTracker", ptObj)

        return root.toString(2)
    }

    fun importAll(context: Context, db: GuardianDatabase, rawJson: String): String {
        val trimmed = rawJson.trim()
        val obj = JSONObject(trimmed)

        // Backward compatible with v6.1-v6.5 backup JSON
        if (!obj.has("guardianDb")) {
            return db.importBackupJson(trimmed)
        }

        val dbRes = db.importBackupJson(obj.getJSONObject("guardianDb").toString())

        var savCount = 0
        if (obj.has("savings365")) {
            val savObj = obj.getJSONObject("savings365")
            val savSp = context.getSharedPreferences("sakinah_savings_365_v1", Context.MODE_PRIVATE)
            val entries = savObj.optJSONArray("entries") ?: JSONArray()
            savCount = entries.length()
            savSp.edit()
                .putString("annual_goal", savObj.optString("annual_goal", "36500"))
                .putString("entries_json", entries.toString())
                .apply()
        }

        var ptCount = 0
        if (obj.has("prayerTracker")) {
            val ptObj = obj.getJSONObject("prayerTracker")
            val ptSp = context.getSharedPreferences("sakinah_prayer_tracker_v1", Context.MODE_PRIVATE)
            val ed = ptSp.edit()
            val keys = ptObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = ptObj.optString(k, "")
                if (v.isNotBlank()) {
                    ed.putString(k, v)
                    ptCount++
                }
            }
            ed.apply()
        }

        return "$dbRes | Savings:$savCount | Salah:$ptCount"
    }
}
