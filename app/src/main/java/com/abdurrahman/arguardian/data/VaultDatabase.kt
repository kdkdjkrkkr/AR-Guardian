package com.abdurrahman.arguardian.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

data class VaultNote(val id: Long = 0, val title: String, val body: String, val updatedAt: Long = System.currentTimeMillis())

class VaultDatabase(context: Context) : SQLiteOpenHelper(context, "guardian_vault.db", null, 1) {
    private var activeKey: SecretKey? = null
    private val prefs = context.getSharedPreferences("vault_meta", Context.MODE_PRIVATE)

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE vault_notes (id INTEGER PRIMARY KEY AUTOINCREMENT, iv_b64 TEXT NOT NULL, cipher_b64 TEXT NOT NULL, updated_at INTEGER NOT NULL)")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}

    fun isPinConfigured(): Boolean = prefs.getString("salt_b64", null) != null && prefs.getString("verifier_b64", null) != null
    fun isUnlocked(): Boolean = activeKey != null
    fun lock() { activeKey = null }

    fun getLockoutRemainingSeconds(): Long {
        val rem = (prefs.getLong("lockout_until", 0L) - System.currentTimeMillis()) / 1000L
        return if (rem > 0) rem else 0L
    }

    private fun deriveKey(pin: String, salt: ByteArray): SecretKey {
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val bytes = factory.generateSecret(PBEKeySpec(pin.toCharArray(), salt, 120_000, 256)).encoded
        return SecretKeySpec(bytes, "AES")
    }

    private fun sha256(bytes: ByteArray): ByteArray = MessageDigest.getInstance("SHA-256").digest(bytes)

    fun setupPin(newPin: String): Boolean {
        if (newPin.length != 6 || !newPin.all { it.isDigit() }) return false
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val key = deriveKey(newPin, salt)
        prefs.edit()
            .putString("salt_b64", Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString("verifier_b64", Base64.encodeToString(sha256(key.encoded), Base64.NO_WRAP))
            .putInt("fail_count", 0).putLong("lockout_until", 0L).apply()
        activeKey = key
        return true
    }

    fun unlockWithPin(pin: String): Boolean {
        if (getLockoutRemainingSeconds() > 0) return false
        val saltB64 = prefs.getString("salt_b64", null) ?: return false
        val verB64 = prefs.getString("verifier_b64", null) ?: return false
        val candidate = deriveKey(pin, Base64.decode(saltB64, Base64.NO_WRAP))
        val expected = Base64.decode(verB64, Base64.NO_WRAP)
        return if (MessageDigest.isEqual(expected, sha256(candidate.encoded))) {
            prefs.edit().putInt("fail_count", 0).putLong("lockout_until", 0L).apply()
            activeKey = candidate; true
        } else {
            val fails = prefs.getInt("fail_count", 0) + 1
            val lockMs = when { fails >= 8 -> 5 * 60_000L; fails >= 5 -> 30_000L; else -> 0L }
            prefs.edit().putInt("fail_count", fails).putLong("lockout_until", if (lockMs > 0) System.currentTimeMillis() + lockMs else 0L).apply()
            false
        }
    }

    private fun encrypt(plainText: String, key: SecretKey): Pair<String, String> {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key)
        return Base64.encodeToString(cipher.iv, Base64.NO_WRAP) to Base64.encodeToString(cipher.doFinal(plainText.toByteArray(Charsets.UTF_8)), Base64.NO_WRAP)
    }

    private fun decrypt(ivB64: String, ctB64: String, key: SecretKey): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, Base64.decode(ivB64, Base64.NO_WRAP)))
        return String(cipher.doFinal(Base64.decode(ctB64, Base64.NO_WRAP)), Charsets.UTF_8)
    }

    fun saveNote(note: VaultNote) {
        val key = activeKey ?: return
        val packed = "${note.title.replace("\u001F", " ")}\u001F${note.body}"
        val (iv, ct) = encrypt(packed, key)
        writableDatabase.insert("vault_notes", null, ContentValues().apply {
            put("iv_b64", iv); put("cipher_b64", ct); put("updated_at", System.currentTimeMillis())
        })
    }

    fun getNotes(): List<VaultNote> {
        val key = activeKey ?: return emptyList()
        val list = mutableListOf<VaultNote>()
        readableDatabase.query("vault_notes", null, null, null, null, null, "updated_at DESC").use { c ->
            while (c.moveToNext()) {
                try {
                    val plain = decrypt(c.getString(1), c.getString(2), key)
                    val p = plain.split("\u001F", limit = 2)
                    list.add(VaultNote(c.getLong(0), p.getOrElse(0) { "" }, p.getOrElse(1) { "" }, c.getLong(3)))
                } catch (_: Exception) {}
            }
        }
        return list
    }

    fun deleteNote(id: Long) {
        if (activeKey != null) writableDatabase.delete("vault_notes", "id=?", arrayOf(id.toString()))
    }
}
