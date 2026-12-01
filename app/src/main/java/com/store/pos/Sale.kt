package com.store.pos

data class Sale(
    val id: Long,
    val productId: Long,
    val productName: String,
    val unitPriceCents: Long,
    val quantity: Int,
    val timeMillis: Long,
    val unitCostCents: Long = 0L,
    val soldBy: String = "",
    val isVoided: Boolean = false
)
