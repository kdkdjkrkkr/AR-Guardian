package com.abdurrahman.arguardian.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

data class SavingEntry(
    val id: Long,
    val date: String,
    val amount: Double,
    val note: String = ""
)

class SavingsStore(context: Context) {
    private val sp = context.getSharedPreferences("sakinah_savings_365_v1", Context.MODE_PRIVATE)

    fun getGoal(): Double = sp.getString("annual_goal", "36500")?.toDoubleOrNull() ?: 36500.0

    fun setGoal(goal: Double) {
        sp.edit().putString("annual_goal", goal.coerceAtLeast(0.0).toString()).apply()
    }

    fun getEntries(): List<SavingEntry> {
        val raw = sp.getString("entries_json", "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                SavingEntry(
                    id = o.optLong("id", i.toLong()),
                    date = o.optString("date", LocalDate.now().toString()),
                    amount = o.optDouble("amount", 0.0),
                    note = o.optString("note", "")
                )
            }.sortedByDescending { it.date + "_" + it.id }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveEntries(list: List<SavingEntry>) {
        val arr = JSONArray()
        list.forEach { e ->
            arr.put(
                JSONObject()
                    .put("id", e.id)
                    .put("date", e.date)
                    .put("amount", e.amount)
                    .put("note", e.note)
            )
        }
        sp.edit().putString("entries_json", arr.toString()).apply()
    }

    fun addOrUpdateEntry(date: String, amount: Double, note: String, editId: Long? = null) {
        val current = getEntries().toMutableList()
        if (editId != null) {
            val idx = current.indexOfFirst { it.id == editId }
            if (idx >= 0) {
                current[idx] = SavingEntry(editId, date, amount, note.trim())
            } else {
                current.add(SavingEntry(System.currentTimeMillis(), date, amount, note.trim()))
            }
        } else {
            current.add(SavingEntry(System.currentTimeMillis(), date, amount, note.trim()))
        }
        saveEntries(current)
    }

    fun deleteEntry(id: Long) {
        val current = getEntries().filterNot { it.id == id }
        saveEntries(current)
    }

    fun totalSaved(): Double = getEntries().sumOf { it.amount }

    fun uniqueDaysSaved(): Int = getEntries().map { it.date }.toSet().size
}
