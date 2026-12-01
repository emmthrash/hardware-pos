package com.store.pos

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
private fun SummaryLine(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(
            value,
            style = MaterialTheme.typography.bodyLarge,
            color = valueColor ?: MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SummaryBlock(
    title: String,
    salesCents: Long,
    expensesCents: Long,
    profitCents: Long
) {
    val net = profitCents - expensesCents

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge)

            SummaryLine("Sales revenue", formatMoney(salesCents))

            SummaryLine(
                "Gross profit",
                formatSigned(profitCents),
                MaterialTheme.colorScheme.primary
            )

            SummaryLine("Expenses", formatMoney(expensesCents))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (net >= 0L)
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("NET PROFIT / LOSS", style = MaterialTheme.typography.labelLarge)
                    Text(
                        formatSigned(net),
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (net >= 0L)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.error
                    )
                }
            }
        }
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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Summary", style = MaterialTheme.typography.headlineSmall)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SummaryBlock(
                    "Today",
                    todaySales,
                    todayExpenses,
                    profitOf(activeSales.filter { it.timeMillis >= startOfToday })
                )
            }

            item {
                SummaryBlock(
                    "All-time performance",
                    allSales,
                    allExpenses,
                    profitOf(activeSales)
                )
            }

            item {
                val noCost = activeSales.count { it.unitCostCents <= 0L }
                if (noCost > 0) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Text(
                            noCost.toString() +
                                " sale(s) have no buying price. These sales are excluded from gross profit calculations.",
                            modifier = Modifier.padding(12.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            item {
                if (message.isNotEmpty()) {
                    Text(
                        message,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            item {
                Text("Backup and restore", style = MaterialTheme.typography.titleMedium)
            }

            item {
                Button(
                    onClick = { shareBackup() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Share backup")
                }
            }

            item {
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
    }
}
