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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Sales", style = MaterialTheme.typography.headlineSmall)

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Completed sales", style = MaterialTheme.typography.labelLarge)
                    Text(
                        activeSales.size.toString(),
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Revenue", style = MaterialTheme.typography.labelLarge)
                    Text(
                        formatMoney(totalCents),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        if (sales.isEmpty()) {
            Text("No sales yet")
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(sorted, key = { it.id }) { s ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (s.isVoided)
                            MaterialTheme.colorScheme.surfaceVariant
                        else
                            MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    s.productName,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    "Quantity: " + s.quantity.toString() +
                                        " x " + formatMoney(s.unitPriceCents),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    formatMoney(s.unitPriceCents * s.quantity),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (s.isVoided)
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    else
                                        MaterialTheme.colorScheme.primary
                                )
                                if (s.isVoided) {
                                    Text(
                                        "VOIDED",
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }

                        Text(
                            fmt.format(Date(s.timeMillis)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (s.soldBy.isNotBlank()) {
                            Text(
                                "Sold by: " + s.soldBy,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (!s.isVoided) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { voiding = s }) {
                                    Text(
                                        "Void sale",
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
