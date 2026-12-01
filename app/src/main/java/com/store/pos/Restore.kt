package com.store.pos

import org.json.JSONObject
import java.io.File

// Returns null on success, or an error message. Nothing is written unless the whole text parses.
fun restoreBackupText(filesDir: File, text: String): String? {
    val root = (try {
        JSONObject(text.trim())
    } catch (e: Exception) {
        null
    }) ?: return "This is not valid backup text"

    if (root.optString("app") != "hardware-pos") return "This is not a Hardware POS backup"
    if (!root.has("products") || !root.has("sales") || !root.has("expenses")) {
        return "The backup is missing data"
    }

    var products: List<Product> = emptyList()
    var sales: List<Sale> = emptyList()
    var expenses: List<Expense> = emptyList()
    try {
        val pa = root.getJSONArray("products")
        products = (0 until pa.length()).map { i ->
            val o = pa.getJSONObject(i)
            Product(
                id = o.getLong("id"),
                name = o.getString("name"),
                priceCents = o.getLong("priceCents"),
                costCents = o.optLong("costCents", 0L),
                quantity = o.getInt("quantity"),
                archived = o.optBoolean("archived", false)
            )
        }
        val sa = root.getJSONArray("sales")
        sales = (0 until sa.length()).map { i ->
            val o = sa.getJSONObject(i)
            Sale(
                id = o.getLong("id"),
                productId = o.getLong("productId"),
                productName = o.getString("productName"),
                unitPriceCents = o.getLong("unitPriceCents"),
                quantity = o.getInt("quantity"),
                unitCostCents = o.optLong("unitCostCents", 0L),
                soldBy = o.optString("soldBy", ""),
                isVoided = o.optBoolean("isVoided", false),
                timeMillis = o.getLong("timeMillis")
            )
        }
        val ea = root.getJSONArray("expenses")
        expenses = (0 until ea.length()).map { i ->
            val o = ea.getJSONObject(i)
            Expense(
                id = o.getLong("id"),
                description = o.getString("description"),
                amountCents = o.getLong("amountCents"),
                timeMillis = o.getLong("timeMillis")
            )
        }
    } catch (e: Exception) {
        return "The backup data is damaged or incomplete"
    }

    try {
        ProductStore(File(filesDir, "products.json")).save(products)
        SaleStore(File(filesDir, "sales.json")).save(sales)
        ExpenseStore(File(filesDir, "expenses.json")).save(expenses)
    } catch (e: Exception) {
        return "Could not save the restored data"
    }
    return null
}



