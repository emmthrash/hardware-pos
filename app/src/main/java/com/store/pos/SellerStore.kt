package com.store.pos

import android.content.Context

class SellerStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("pos_seller", Context.MODE_PRIVATE)

    fun getName(): String {
        return (prefs.getString("name", "") ?: "").trim()
    }

    fun setName(name: String) {
        prefs.edit().putString("name", name.take(40)).apply()
    }
}
