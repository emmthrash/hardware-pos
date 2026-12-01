package com.store.pos

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class ProductStore(private val file: File) {

    fun load(): List<Product> {
        if (!file.exists()) return emptyList()
        return try {
            val arr = JSONArray(file.readText())
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Product(
                    id = o.getLong("id"),
                    name = o.getString("name"),
                    priceCents = o.getLong("priceCents"),
                    quantity = o.getInt("quantity"),
                    costCents = o.optLong("costCents", 0L),
                    archived = o.optBoolean("archived", false)
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun save(list: List<Product>) {
        val arr = JSONArray()
        for (p in list) {
            val o = JSONObject()
            o.put("id", p.id)
            o.put("name", p.name)
            o.put("priceCents", p.priceCents)
            o.put("quantity", p.quantity)
            o.put("costCents", p.costCents)
            o.put("archived", p.archived)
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
