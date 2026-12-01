package com.store.pos

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class Expense(
    val id: Long,
    val description: String,
    val amountCents: Long,
    val timeMillis: Long
)

class ExpenseStore(private val file: File) {

    fun load(): List<Expense> {
        if (!file.exists()) return emptyList()
        return try {
            val arr = JSONArray(file.readText())
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Expense(
                    id = o.getLong("id"),
                    description = o.getString("description"),
                    amountCents = o.getLong("amountCents"),
                    timeMillis = o.getLong("timeMillis")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun save(list: List<Expense>) {
        val arr = JSONArray()
        for (x in list) {
            val o = JSONObject()
            o.put("id", x.id)
            o.put("description", x.description)
            o.put("amountCents", x.amountCents)
            o.put("timeMillis", x.timeMillis)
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
