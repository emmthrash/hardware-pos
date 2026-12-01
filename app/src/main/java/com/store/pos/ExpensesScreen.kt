package com.store.pos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ExpensesScreen() {
    val context = LocalContext.current
    val store = remember { ExpenseStore(File(context.filesDir, "expenses.json")) }
    val expenses = remember { mutableStateListOf<Expense>().apply { addAll(store.load()) } }
    val fmt = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }

    var description by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    fun submit() {
        val text = description.trim()
        val cents = parsePriceCents(amount)
        if (text.isEmpty()) {
            error = "Enter a description"
            return
        }
        if (cents == null || cents <= 0L) {
            error = "Enter a valid amount, e.g. 150.00"
            return
        }
        val id = (expenses.maxOfOrNull { it.id } ?: 0L) + 1L
        expenses.add(Expense(id, text, cents, System.currentTimeMillis()))
        store.save(expenses.toList())
        description = ""
        amount = ""
        error = ""
    }

    fun delete(x: Expense) {
        expenses.remove(x)
        store.save(expenses.toList())
    }

    val totalCents = expenses.sumOf { it.amountCents }
    val sorted = expenses.sortedByDescending { it.timeMillis }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Expenses", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("Amount") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        if (error.isNotEmpty()) {
            Text(error, color = MaterialTheme.colorScheme.error)
        }

        Button(onClick = { submit() }, modifier = Modifier.fillMaxWidth()) {
            Text("Add expense")
        }

        Text(
            "Expenses: " + expenses.size.toString() + "   Total spent: " + formatMoney(totalCents),
            style = MaterialTheme.typography.labelLarge
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(sorted, key = { it.id }) { x ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(x.description)
                        Text(
                            fmt.format(Date(x.timeMillis)),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Text(formatMoney(x.amountCents))
                    TextButton(onClick = { delete(x) }) {
                        Text("Delete")
                    }
                }
            }
        }
    }
}

