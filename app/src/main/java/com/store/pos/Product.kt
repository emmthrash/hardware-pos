package com.store.pos

import java.math.RoundingMode

data class Product(
    val id: Long,
    val name: String,
    val priceCents: Long,
    val quantity: Int,
    val costCents: Long = 0L,
    val archived: Boolean = false
)

fun parsePriceCents(text: String): Long? {
    val v = text.trim().toBigDecimalOrNull() ?: return null
    if (v.signum() < 0) return null
    return v.movePointRight(2).setScale(0, RoundingMode.HALF_UP).toLong()
}

fun formatCents(cents: Long): String {
    val whole = cents / 100
    val frac = (cents % 100).toString().padStart(2, '0')
    return whole.toString() + "." + frac
}
