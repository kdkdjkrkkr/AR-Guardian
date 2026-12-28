package com.abdurrahman.arguardian.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.json.JSONArray
import org.json.JSONObject

data class NoteEntity(
    val id: Long = 0, val title: String, val body: String,
    val folder: String = "General", val colorHex: String = "#14141A",
    val isPinned: Boolean = false, val updatedAt: Long = System.currentTimeMillis()
)
data class ChecklistEntity(val id: Long = 0, val noteId: Long, val text: String, val isDone: Boolean = false)
data class AlarmEntity(val id: Long = 0, val label: String, val hour: Int, val minute: Int, val skipFriday: Boolean = false, val enabled: Boolean = true)
data class TasbihEntity(val id: Long = 0, val title: String, val arabic: String, val count: Int = 0, val target: Int = 33, val rounds: Int = 0)
data class StudyTaskEntity(val id: Long = 0, val subject: String, val title: String, val examDate: String = "", val progress: Int = 0, val isDone: Boolean = false)
data class WorkProjectEntity(val id: Long = 0, val title: String, val client: String, val deadline: String, val amount: Double, val paymentStatus: String, val stage: String)
data class FinanceTxEntity(val id: Long = 0, val type: String, val title: String, val category: String, val amount: Double, val isChecked: Boolean = false, val createdAt: Long = System.currentTimeMillis())

class GuardianDatabase(context: Context) : SQLiteOpenHelper(context, "guardian_main.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE notes (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, body TEXT NOT NULL, folder TEXT NOT NULL DEFAULT 'General', color_hex TEXT NOT NULL DEFAULT '#14141A', is_pinned INTEGER NOT NULL DEFAULT 0, updated_at INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE checklists (id INTEGER PRIMARY KEY AUTOINCREMENT, note_id INTEGER NOT NULL, text TEXT NOT NULL, is_done INTEGER NOT NULL DEFAULT 0)")
        db.execSQL("CREATE TABLE alarms (id INTEGER PRIMARY KEY AUTOINCREMENT, label TEXT NOT NULL, hour INTEGER NOT NULL, minute INTEGER NOT NULL, skip_friday INTEGER NOT NULL DEFAULT 0, enabled INTEGER NOT NULL DEFAULT 1)")
        db.execSQL("CREATE TABLE tasbih (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, arabic TEXT NOT NULL, count INTEGER NOT NULL DEFAULT 0, target INTEGER NOT NULL DEFAULT 33, rounds INTEGER NOT NULL DEFAULT 0)")
        db.execSQL("CREATE TABLE ibadah_logs (date_key TEXT NOT NULL, prayer_name TEXT NOT NULL, done INTEGER NOT NULL DEFAULT 0, PRIMARY KEY (date_key, prayer_name))")
        db.execSQL("CREATE TABLE study_tasks (id INTEGER PRIMARY KEY AUTOINCREMENT, subject TEXT NOT NULL, title TEXT NOT NULL, exam_date TEXT NOT NULL DEFAULT '', progress INTEGER NOT NULL DEFAULT 0, is_done INTEGER NOT NULL DEFAULT 0)")
        db.execSQL("CREATE TABLE work_projects (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, client TEXT NOT NULL, deadline TEXT NOT NULL DEFAULT '', amount REAL NOT NULL DEFAULT 0, payment_status TEXT NOT NULL DEFAULT 'Unpaid', stage TEXT NOT NULL DEFAULT 'Pending')")
        db.execSQL("CREATE TABLE finance_tx (id INTEGER PRIMARY KEY AUTOINCREMENT, type TEXT NOT NULL, title TEXT NOT NULL, category TEXT NOT NULL DEFAULT 'General', amount REAL NOT NULL DEFAULT 0, is_checked INTEGER NOT NULL DEFAULT 0, created_at INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE surah_bookmarks (surah_num INTEGER PRIMARY KEY, saved_at INTEGER NOT NULL)")

        seedTasbih(db, "সুবহানাল্লাহ", "سُبْحَانَ اللَّهِ", 33)
        seedTasbih(db, "আলহামদুলিল্লাহ", "الْحَمْدُ لِلَّهِ", 33)
        seedTasbih(db, "আল্লাহু আকবার", "اللَّهُ أَكْبَرُ", 34)
        seedTasbih(db, "ইস্তিগফার", "أَسْتَغْفِرُ اللَّهَ", 100)
    }

    private fun seedTasbih(db: SQLiteDatabase, title: String, arabic: String, target: Int) {
        db.insert("tasbih", null, ContentValues().apply {
            put("title", title); put("arabic", arabic); put("count", 0); put("target", target); put("rounds", 0)
        })
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}

    fun getNotes(query: String = "", folder: String? = null): List<NoteEntity> {
        val list = mutableListOf<NoteEntity>()
        val args = mutableListOf<String>()
        val clauses = mutableListOf<String>()
        if (query.isNotBlank()) {
            clauses.add("(title LIKE ? OR body LIKE ? OR folder LIKE ?)")
            val q = "%${query.trim()}%"; args.addAll(listOf(q, q, q))
        }
        if (!folder.isNullOrBlank() && folder != "All") { clauses.add("folder = ?"); args.add(folder) }
        val where = if (clauses.isEmpty()) null else clauses.joinToString(" AND ")
        readableDatabase.query("notes", null, where, if (args.isEmpty()) null else args.toTypedArray(), null, null, "is_pinned DESC, updated_at DESC").use { c ->
            while (c.moveToNext()) list.add(NoteEntity(c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getString(4), c.getInt(5) == 1, c.getLong(6)))
        }
        return list
    }

    fun getFolders(): List<String> {
        val out = mutableListOf<String>()
        readableDatabase.rawQuery("SELECT DISTINCT folder FROM notes ORDER BY folder ASC", null).use { c -> while (c.moveToNext()) out.add(c.getString(0)) }
        return out
    }

    fun saveNote(n: NoteEntity): Long {
        val cv = ContentValues().apply {
            put("title", n.title.ifBlank { "Untitled" }); put("body", n.body)
            put("folder", n.folder.ifBlank { "General" }); put("color_hex", n.colorHex)
            put("is_pinned", if (n.isPinned) 1 else 0); put("updated_at", System.currentTimeMillis())
        }
        return if (n.id == 0L) writableDatabase.insert("notes", null, cv) else { writableDatabase.update("notes", cv, "id=?", arrayOf(n.id.toString())); n.id }
    }

    fun deleteNote(id: Long) {
        writableDatabase.delete("checklists", "note_id=?", arrayOf(id.toString()))
        writableDatabase.delete("notes", "id=?", arrayOf(id.toString()))
    }

    fun getChecklists(noteId: Long): List<ChecklistEntity> {
        val list = mutableListOf<ChecklistEntity>()
        readableDatabase.query("checklists", null, "note_id=?", arrayOf(noteId.toString()), null, null, "id ASC").use { c ->
            while (c.moveToNext()) list.add(ChecklistEntity(c.getLong(0), c.getLong(1), c.getString(2), c.getInt(3) == 1))
        }
        return list
    }
    fun addChecklistItem(noteId: Long, text: String) {
        writableDatabase.insert("checklists", null, ContentValues().apply { put("note_id", noteId); put("text", text); put("is_done", 0) })
    }
    fun toggleChecklist(id: Long, done: Boolean) {
        writableDatabase.update("checklists", ContentValues().apply { put("is_done", if (done) 1 else 0) }, "id=?", arrayOf(id.toString()))
    }
    fun deleteChecklist(id: Long) { writableDatabase.delete("checklists", "id=?", arrayOf(id.toString())) }

    fun getAlarms(): List<AlarmEntity> {
        val list = mutableListOf<AlarmEntity>()
        readableDatabase.query("alarms", null, null, null, null, null, "hour ASC, minute ASC").use { c ->
            while (c.moveToNext()) list.add(AlarmEntity(c.getLong(0), c.getString(1), c.getInt(2), c.getInt(3), c.getInt(4) == 1, c.getInt(5) == 1))
        }
        return list
    }
    fun saveAlarm(a: AlarmEntity): Long {
        val cv = ContentValues().apply {
            put("label", a.label.ifBlank { "Alarm" }); put("hour", a.hour); put("minute", a.minute)
            put("skip_friday", if (a.skipFriday) 1 else 0); put("enabled", if (a.enabled) 1 else 0)
        }
        return if (a.id == 0L) writableDatabase.insert("alarms", null, cv) else { writableDatabase.update("alarms", cv, "id=?", arrayOf(a.id.toString())); a.id }
    }
    fun deleteAlarm(id: Long) { writableDatabase.delete("alarms", "id=?", arrayOf(id.toString())) }

    fun getTasbihList(): List<TasbihEntity> {
        val list = mutableListOf<TasbihEntity>()
        readableDatabase.query("tasbih", null, null, null, null, null, "id ASC").use { c ->
            while (c.moveToNext()) list.add(TasbihEntity(c.getLong(0), c.getString(1), c.getString(2), c.getInt(3), c.getInt(4), c.getInt(5)))
        }
        return list
    }
    fun updateTasbih(item: TasbihEntity) {
        writableDatabase.update("tasbih", ContentValues().apply { put("count", item.count); put("rounds", item.rounds) }, "id=?", arrayOf(item.id.toString()))
    }

    fun getIbadahForDate(dateKey: String): Set<String> {
        val out = mutableSetOf<String>()
        readableDatabase.query("ibadah_logs", null, "date_key=? AND done=1", arrayOf(dateKey), null, null, null).use { c -> while (c.moveToNext()) out.add(c.getString(1)) }
        return out
    }
    fun setIbadah(dateKey: String, prayerName: String, done: Boolean) {
        writableDatabase.insertWithOnConflict("ibadah_logs", null, ContentValues().apply {
            put("date_key", dateKey); put("prayer_name", prayerName); put("done", if (done) 1 else 0)
        }, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getStudyTasks(): List<StudyTaskEntity> {
        val list = mutableListOf<StudyTaskEntity>()
        readableDatabase.query("study_tasks", null, null, null, null, null, "is_done ASC, id DESC").use { c ->
            while (c.moveToNext()) list.add(StudyTaskEntity(c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getInt(4), c.getInt(5) == 1))
        }
        return list
    }
    fun saveStudyTask(t: StudyTaskEntity) {
        val cv = ContentValues().apply {
            put("subject", t.subject.ifBlank { "General" }); put("title", t.title); put("exam_date", t.examDate)
            put("progress", t.progress.coerceIn(0, 100)); put("is_done", if (t.isDone) 1 else 0)
        }
        if (t.id == 0L) writableDatabase.insert("study_tasks", null, cv) else writableDatabase.update("study_tasks", cv, "id=?", arrayOf(t.id.toString()))
    }
    fun deleteStudyTask(id: Long) { writableDatabase.delete("study_tasks", "id=?", arrayOf(id.toString())) }

    fun getWorkProjects(): List<WorkProjectEntity> {
        val list = mutableListOf<WorkProjectEntity>()
        readableDatabase.query("work_projects", null, null, null, null, null, "id DESC").use { c ->
            while (c.moveToNext()) list.add(WorkProjectEntity(c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getDouble(4), c.getString(5), c.getString(6)))
        }
        return list
    }
    fun saveWorkProject(p: WorkProjectEntity) {
        val cv = ContentValues().apply {
            put("title", p.title); put("client", p.client.ifBlank { "Client" }); put("deadline", p.deadline)
            put("amount", p.amount); put("payment_status", p.paymentStatus); put("stage", p.stage)
        }
        if (p.id == 0L) writableDatabase.insert("work_projects", null, cv) else writableDatabase.update("work_projects", cv, "id=?", arrayOf(p.id.toString()))
    }
    fun deleteWorkProject(id: Long) { writableDatabase.delete("work_projects", "id=?", arrayOf(id.toString())) }

    fun getFinanceTx(): List<FinanceTxEntity> {
        val list = mutableListOf<FinanceTxEntity>()
        readableDatabase.query("finance_tx", null, null, null, null, null, "created_at DESC").use { c ->
            while (c.moveToNext()) list.add(FinanceTxEntity(c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getDouble(4), c.getInt(5) == 1, c.getLong(6)))
        }
        return list
    }
    fun saveFinanceTx(tx: FinanceTxEntity) {
        val cv = ContentValues().apply {
            put("type", tx.type); put("title", tx.title); put("category", tx.category)
            put("amount", tx.amount); put("is_checked", if (tx.isChecked) 1 else 0); put("created_at", System.currentTimeMillis())
        }
        writableDatabase.insert("finance_tx", null, cv)
    }
    fun toggleShopItem(id: Long, checked: Boolean) {
        writableDatabase.update("finance_tx", ContentValues().apply { put("is_checked", if (checked) 1 else 0) }, "id=?", arrayOf(id.toString()))
    }
    fun deleteFinanceTx(id: Long) { writableDatabase.delete("finance_tx", "id=?", arrayOf(id.toString())) }

    fun getBookmarks(): Set<Int> {
        val out = mutableSetOf<Int>()
        readableDatabase.query("surah_bookmarks", null, null, null, null, null, null).use { c -> while (c.moveToNext()) out.add(c.getInt(0)) }
        return out
    }
    fun toggleBookmark(surahNum: Int) {
        if (surahNum in getBookmarks()) writableDatabase.delete("surah_bookmarks", "surah_num=?", arrayOf(surahNum.toString()))
        else writableDatabase.insertWithOnConflict("surah_bookmarks", null, ContentValues().apply { put("surah_num", surahNum); put("saved_at", System.currentTimeMillis()) }, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getQuickCounts(): Triple<Int, Int, Int> {
        var n = 0; var s = 0; var w = 0
        readableDatabase.rawQuery("SELECT COUNT(*) FROM notes", null).use { if (it.moveToFirst()) n = it.getInt(0) }
        readableDatabase.rawQuery("SELECT COUNT(*) FROM study_tasks WHERE is_done=0", null).use { if (it.moveToFirst()) s = it.getInt(0) }
        readableDatabase.rawQuery("SELECT COUNT(*) FROM work_projects WHERE stage!='Delivered'", null).use { if (it.moveToFirst()) w = it.getInt(0) }
        return Triple(n, s, w)
    }

    fun exportBackupJson(): String {
        val root = JSONObject().apply { put("version", 1); put("exported_at", System.currentTimeMillis()) }
        val na = JSONArray(); getNotes().forEach { na.put(JSONObject().apply { put("title", it.title); put("body", it.body); put("folder", it.folder) }) }
        val sa = JSONArray(); getStudyTasks().forEach { sa.put(JSONObject().apply { put("subject", it.subject); put("title", it.title); put("done", it.isDone) }) }
        val wa = JSONArray(); getWorkProjects().forEach { wa.put(JSONObject().apply { put("title", it.title); put("client", it.client); put("amount", it.amount); put("stage", it.stage) }) }
        val fa = JSONArray(); getFinanceTx().forEach { fa.put(JSONObject().apply { put("type", it.type); put("title", it.title); put("amount", it.amount) }) }
        root.put("notes", na); root.put("study", sa); root.put("work", wa); root.put("finance", fa)
        return root.toString(2)
    }

    fun importBackupJson(jsonText: String): String {
        val root = JSONObject(jsonText)
        var nCount = 0
        var sCount = 0
        var wCount = 0
        var fCount = 0
        val wdb = writableDatabase
        wdb.beginTransaction()
        try {
            root.optJSONArray("notes")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val title = o.optString("title", "Untitled").ifBlank { "Untitled" }
                    val body = o.optString("body", "")
                    val folder = o.optString("folder", "General").ifBlank { "General" }
                    wdb.insert("notes", null, ContentValues().apply {
                        put("title", title)
                        put("body", body)
                        put("folder", folder)
                        put("color_hex", "#14141A")
                        put("is_pinned", 0)
                        put("updated_at", System.currentTimeMillis())
                    })
                    nCount++
                }
            }
            root.optJSONArray("study")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val subject = o.optString("subject", "General").ifBlank { "General" }
                    val title = o.optString("title", ""); if (title.isBlank()) continue
                    val done = o.optBoolean("done", false)
                    wdb.insert("study_tasks", null, ContentValues().apply {
                        put("subject", subject)
                        put("title", title)
                        put("exam_date", "")
                        put("progress", if (done) 100 else 0)
                        put("is_done", if (done) 1 else 0)
                    })
                    sCount++
                }
            }
            root.optJSONArray("work")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val title = o.optString("title", ""); if (title.isBlank()) continue
                    val client = o.optString("client", "Client").ifBlank { "Client" }
                    val amount = o.optDouble("amount", 0.0)
                    val stage = o.optString("stage", "Pending").ifBlank { "Pending" }
                    wdb.insert("work_projects", null, ContentValues().apply {
                        put("title", title)
                        put("client", client)
                        put("deadline", "")
                        put("amount", amount)
                        put("payment_status", "Unpaid")
                        put("stage", stage)
                    })
                    wCount++
                }
            }
            root.optJSONArray("finance")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val type = o.optString("type", "Expense").ifBlank { "Expense" }
                    val title = o.optString("title", ""); if (title.isBlank()) continue
                    val amount = o.optDouble("amount", 0.0)
                    wdb.insert("finance_tx", null, ContentValues().apply {
                        put("type", type)
                        put("title", title)
                        put("category", "General")
                        put("amount", amount)
                        put("is_checked", 0)
                        put("created_at", System.currentTimeMillis())
                    })
                    fCount++
                }
            }
            wdb.setTransactionSuccessful()
        } finally {
            wdb.endTransaction()
        }
        return "$nCount/$sCount/$wCount/$fCount"
    }
}
