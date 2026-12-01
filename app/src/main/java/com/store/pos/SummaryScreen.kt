package com.store.pos

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.io.File
import java.util.Calendar

private fun profitOf(list: List<Sale>): Long {
    return list.filter { it.unitCostCents > 0L }
        .sumOf { (it.unitPriceCents - it.unitCostCents) * it.quantity }
}

private fun formatSigned(cents: Long): String {
    return if (cents < 0L) "-" + formatMoney(-cents) else formatMoney(cents)
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label)
        Text(value)
    }
}

@Composable
private fun SummaryBlock(title: String, salesCents: Long, expensesCents: Long, profitCents: Long) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        SummaryLine("Sales", formatMoney(salesCents))
        SummaryLine("Gross profit", formatSigned(profitCents))
        SummaryLine("Expenses", formatMoney(expensesCents))
        SummaryLine("Net", formatSigned(profitCents - expensesCents))
    }
}

@Composable
fun SummaryScreen() {
    val context = LocalContext.current

    var version by remember { mutableStateOf(0) }
    var showRestore by remember { mutableStateOf(false) }
    var restoreText by remember { mutableStateOf("") }
    var restoreError by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    val sales = remember(version) { SaleStore(File(context.filesDir, "sales.json")).load() }
    val activeSales = sales.filter { !it.isVoided }
    val expenses = remember(version) { ExpenseStore(File(context.filesDir, "expenses.json")).load() }

    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    val startOfToday = cal.timeInMillis

    val allSales = activeSales.sumOf { it.unitPriceCents * it.quantity }
    val allExpenses = expenses.sumOf { it.amountCents }
    val todaySales = activeSales.filter { it.timeMillis >= startOfToday }
        .sumOf { it.unitPriceCents * it.quantity }
    val todayExpenses = expenses.filter { it.timeMillis >= startOfToday }
        .sumOf { it.amountCents }

    fun shareBackup() {
        val products = ProductStore(File(context.filesDir, "products.json")).load()
        val text = buildBackupText(products, sales, expenses)
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_SUBJECT, "Hardware POS backup")
        intent.putExtra(Intent.EXTRA_TEXT, text)
        context.startActivity(Intent.createChooser(intent, "Share backup"))
    }

    fun doRestore() {
        val err = restoreBackupText(context.filesDir, restoreText)
        if (err != null) {
            restoreError = err
            return
        }
        restoreText = ""
        restoreError = ""
        showRestore = false
        message = "Backup restored"
        version = version + 1
    }

    if (showRestore) {
        AlertDialog(
            onDismissRequest = { showRestore = false },
            title = { Text("Restore backup") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Paste the backup text below. This replaces all current products, sales and expenses.")
                    OutlinedTextField(
                        value = restoreText,
                        onValueChange = { restoreText = it },
                        label = { Text("Backup text") },
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (restoreError.isNotEmpty()) {
                        Text(restoreError, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { doRestore() }) {
                    Text("Replace data")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestore = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text("Summary", style = MaterialTheme.typography.headlineSmall)
        SummaryBlock("Today", todaySales, todayExpenses, profitOf(activeSales.filter { it.timeMillis >= startOfToday }))
        SummaryBlock("All time", allSales, allExpenses, profitOf(activeSales))
        val noCost = activeSales.count { it.unitCostCents <= 0L }
        if (noCost > 0) {
            Text(noCost.toString() + " sale(s) have no buying price and are not counted in Gross profit")
        }
        if (message.isNotEmpty()) {
            Text(message)
        }
        Button(onClick = { shareBackup() }, modifier = Modifier.fillMaxWidth()) {
            Text("Share backup")
        }
        Button(
            onClick = {
                restoreError = ""
                message = ""
                showRestore = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Restore backup")
        }
    }
}




