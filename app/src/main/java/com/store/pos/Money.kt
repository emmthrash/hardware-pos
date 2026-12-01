package com.store.pos

const val CURRENCY_LABEL = "KSh"

fun formatMoney(cents: Long): String {
    return CURRENCY_LABEL + " " + formatCents(cents)
}
