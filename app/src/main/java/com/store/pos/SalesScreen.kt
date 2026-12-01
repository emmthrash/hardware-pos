package com.store.pos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SalesScreen() {
    val context = LocalContext.current
    val saleStore = remember { SaleStore(File(context.filesDir, "sales.json")) }
    val productStore = remember { ProductStore(File(context.filesDir, "products.json")) }
    val sales = remember { mutableStateListOf<Sale>().apply { addAll(saleStore.load()) } }
    val fmt = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }

    var voiding by remember { mutableStateOf<Sale?>(null) }

    fun confirmVoid() {
        val s = voiding ?: return
        if (!s.isVoided) {
            val products = productStore.load().toMutableList()
            val idx = products.indexOfFirst { it.id == s.productId }
            if (idx >= 0) {
                products[idx] = products[idx].copy(quantity = products[idx].quantity + s.quantity)
                productStore.save(products)
            }
            val saleIndex = sales.indexOfFirst { it.id == s.id }
            if (saleIndex >= 0) {
                sales[saleIndex] = s.copy(isVoided = true)
                saleStore.save(sales.toList())
            }
        }
        voiding = null
    }

    val activeSales = sales.filter { !it.isVoided }
    val totalCents = activeSales.sumOf { it.unitPriceCents * it.quantity }
    val sorted = sales.sortedByDescending { it.timeMillis }

    val voidingSale = voiding
    if (voidingSale != null) {
        AlertDialog(
            onDismissRequest = { voiding = null },
            title = { Text("Void sale?") },
            text = {
                Text(
                    voidingSale.productName + " x" + voidingSale.quantity.toString() +
                        " (" + formatMoney(voidingSale.unitPriceCents * voidingSale.quantity) +
                        ") will be marked void and the stock put back."
                )
            },
            confirmButton = {
                TextButton(onClick = { confirmVoid() }) {
                    Text("Void sale")
                }
            },
            dismissButton = {
                TextButton(onClick = { voiding = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Sales", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Sales: " + activeSales.size.toString() + "   Total: " + formatMoney(totalCents),
            style = MaterialTheme.typography.labelLarge
        )

        if (sales.isEmpty()) {
            Text("No sales yet")
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(sorted, key = { it.id }) { s ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.productName)
                        if (s.isVoided) {
                            Text("VOIDED", color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.labelSmall)
                        }
                        Text(
                            fmt.format(Date(s.timeMillis)) + "  x" + s.quantity.toString() +
                                (if (s.soldBy.isNotBlank()) "  sold by " + s.soldBy else ""),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Text(formatMoney(s.unitPriceCents * s.quantity))
                    if (!s.isVoided) {
                        TextButton(onClick = { voiding = s }) {
                            Text("Void")
                        }
                    }
                }
            }
        }
    }
}


