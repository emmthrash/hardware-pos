package com.store.pos

import android.content.Context
import java.security.MessageDigest
import java.security.SecureRandom

fun isValidPin(pin: String): Boolean {
    return pin.length in 4..8 && pin.all { it.isDigit() }
}

class PinStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("pos_security", Context.MODE_PRIVATE)

    fun hasPin(): Boolean {
        return prefs.contains("pin_hash")
    }

    fun setPin(pin: String) {
        val saltBytes = ByteArray(16)
        SecureRandom().nextBytes(saltBytes)
        val salt = toHex(saltBytes)
        prefs.edit()
            .putString("pin_salt", salt)
            .putString("pin_hash", hash(salt, pin))
            .apply()
    }

    fun checkPin(pin: String): Boolean {
        val salt = prefs.getString("pin_salt", null) ?: return false
        val stored = prefs.getString("pin_hash", null) ?: return false
        return hash(salt, pin) == stored
    }

    fun clearPin() {
        prefs.edit()
            .remove("pin_salt")
            .remove("pin_hash")
            .apply()
    }

    private fun hash(salt: String, pin: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        return toHex(md.digest((salt + ":" + pin).toByteArray(Charsets.UTF_8)))
    }

    private fun toHex(bytes: ByteArray): String {
        val sb = StringBuilder()
        for (b in bytes) {
            sb.append(String.format("%02x", b.toInt() and 0xff))
        }
        return sb.toString()
    }
}
