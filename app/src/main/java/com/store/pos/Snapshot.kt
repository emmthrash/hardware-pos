package com.store.pos

import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val SNAPSHOT_FILES = listOf("products.json", "sales.json", "expenses.json")
private const val SNAPSHOT_KEEP = 7

fun takeSnapshot(filesDir: File) {
    try {
        val root = File(filesDir, "snapshots")
        val existing = root.listFiles()?.filter { it.isDirectory } ?: emptyList()
        val newest = existing.maxByOrNull { it.name }
        var changed = false
        for (name in SNAPSHOT_FILES) {
            val src = File(filesDir, name)
            if (!src.exists()) continue
            val prev = if (newest == null) null else File(newest, name)
            if (prev == null || !prev.exists() || !prev.readBytes().contentEquals(src.readBytes())) {
                changed = true
            }
        }
        if (!changed) return
        val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
        val dest = File(root, stamp)
        if (!dest.mkdirs()) return
        for (name in SNAPSHOT_FILES) {
            val src = File(filesDir, name)
            if (src.exists()) src.copyTo(File(dest, name), overwrite = true)
        }
        val all = root.listFiles()?.filter { it.isDirectory } ?: emptyList()
        all.sortedByDescending { it.name }.drop(SNAPSHOT_KEEP).forEach { it.deleteRecursively() }
    } catch (e: Exception) {
        // A failed snapshot must never stop the app from starting.
    }
}