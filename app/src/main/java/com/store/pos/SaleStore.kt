package com.store.pos

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class SaleStore(private val file: File) {

    fun load(): List<Sale> {
        if (!file.exists()) return emptyList()
        return try {
            val arr = JSONArray(file.readText())
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Sale(
                    id = o.getLong("id"),
                    productId = o.getLong("productId"),
                    productName = o.getString("productName"),
                    unitPriceCents = o.getLong("unitPriceCents"),
                    quantity = o.getInt("quantity"),
                    timeMillis = o.getLong("timeMillis"),
                    unitCostCents = o.optLong("unitCostCents", 0L),
                    soldBy = o.optString("soldBy", ""),
                    isVoided = o.optBoolean("isVoided", false)
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun save(list: List<Sale>) {
        val arr = JSONArray()
        for (s in list) {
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
            arr.put(o)
        }
        val text = arr.toString()
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeText(text)
        if (!tmp.renameTo(file)) {
            file.writeText(text)
            tmp.delete()
        }
    }
}


