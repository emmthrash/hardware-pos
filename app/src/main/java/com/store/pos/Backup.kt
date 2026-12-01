package com.store.pos

import org.json.JSONArray
import org.json.JSONObject

fun buildBackupText(
    products: List<Product>,
    sales: List<Sale>,
    expenses: List<Expense>
): String {
    val productArr = JSONArray()
    for (p in products) {
        val o = JSONObject()
        o.put("id", p.id)
        o.put("name", p.name)
        o.put("priceCents", p.priceCents)
        o.put("quantity", p.quantity)
        o.put("costCents", p.costCents)
        o.put("archived", p.archived)
        productArr.put(o)
    }

    val saleArr = JSONArray()
    for (s in sales) {
        val o = JSONObject()
        o.put("id", s.id)
        o.put("productId", s.productId)
        o.put("productName", s.productName)
        o.put("unitPriceCents", s.unitPriceCents)
        o.put("quantity", s.quantity)
        o.put("timeMillis", s.timeMillis)
        o.put("unitCostCents", s.unitCostCents)
        o.put("soldBy", s.soldBy)
        o.put("isVoided", s.isVoided)
        saleArr.put(o)
    }

    val expenseArr = JSONArray()
    for (x in expenses) {
        val o = JSONObject()
        o.put("id", x.id)
        o.put("description", x.description)
        o.put("amountCents", x.amountCents)
        o.put("timeMillis", x.timeMillis)
        expenseArr.put(o)
    }

    val rootObj = JSONObject()
    rootObj.put("app", "hardware-pos")
    rootObj.put("version", 1)
    rootObj.put("createdMillis", System.currentTimeMillis())
    rootObj.put("products", productArr)
    rootObj.put("sales", saleArr)
    rootObj.put("expenses", expenseArr)
    return rootObj.toString()
}



