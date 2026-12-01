package com.store.pos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.io.File

private const val LOW_STOCK_LIMIT = 5

// Empty text means "not set" (0). Otherwise it must be a valid non-negative amount.
private fun parseOptionalCents(text: String): Long? {
    if (text.isBlank()) return 0L
    return parsePriceCents(text)
}

private fun costLine(p: Product): String {
    if (p.costCents <= 0L) return "Buying price not set"
    val base = "Buy " + formatMoney(p.costCents)
    if (p.priceCents <= 0L) return base
    val margin = (p.priceCents - p.costCents) * 100L / p.priceCents
    return base + "   Margin " + margin.toString() + "%"
}

@Composable
fun ProductScreen() {
    val context = LocalContext.current
    val store = remember { ProductStore(File(context.filesDir, "products.json")) }
    val products = remember { mutableStateListOf<Product>().apply { addAll(store.load()) } }
    val saleStore = remember { SaleStore(File(context.filesDir, "sales.json")) }
    val sales = remember { mutableStateListOf<Sale>().apply { addAll(saleStore.load()) } }

    var name by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var showArchived by remember { mutableStateOf(false) }

    var editing by remember { mutableStateOf<Product?>(null) }
    var editName by remember { mutableStateOf("") }
    var editCost by remember { mutableStateOf("") }
    var editPrice by remember { mutableStateOf("") }
    var editError by remember { mutableStateOf("") }

    var selling by remember { mutableStateOf<Product?>(null) }
    var sellQty by remember { mutableStateOf("1") }
    var sellError by remember { mutableStateOf("") }

    fun submit() {
        val trimmed = name.trim()
        val cents = parsePriceCents(price)
        val costCents = parseOptionalCents(cost)
        val q = qty.trim().toIntOrNull()
        if (trimmed.isEmpty()) {
            error = "Enter a product name"
            return
        }
        if (cents == null) {
            error = "Enter a valid selling price, e.g. 12.50"
            return
        }
        if (costCents == null) {
            error = "Enter a valid buying price, e.g. 10.00 (or leave empty)"
            return
        }
        if (q == null || q < 0) {
            error = "Enter a valid quantity, e.g. 10"
            return
        }
        val id = (products.maxOfOrNull { it.id } ?: 0L) + 1L
        products.add(Product(id, trimmed, cents, q, costCents))
        store.save(products.toList())
        name = ""
        cost = ""
        price = ""
        qty = ""
        error = ""
    }

    fun archive(p: Product) {
        val idx = products.indexOfFirst { it.id == p.id }
        if (idx < 0) return
        products[idx] = products[idx].copy(archived = true)
        store.save(products.toList())
    }

    fun unarchive(p: Product) {
        val idx = products.indexOfFirst { it.id == p.id }
        if (idx < 0) return
        products[idx] = products[idx].copy(archived = false)
        store.save(products.toList())
    }

    fun adjust(p: Product, delta: Int) {
        if (delta != -1 && delta != 1) return

        val idx = products.indexOfFirst { it.id == p.id }
        if (idx < 0) return

        val current = products[idx]
        if (current.archived) return

        val newQty = current.quantity.toLong() + delta.toLong()
        if (newQty < 0L || newQty > Int.MAX_VALUE.toLong()) return

        products[idx] = current.copy(quantity = newQty.toInt())
        store.save(products.toList())
    }

    fun startSell(p: Product) {
        if (p.archived) {
            error = "Archived products cannot be sold"
            return
        }
        if (p.quantity < 1) {
            error = "Out of stock: " + p.name
            return
        }
        error = ""
        selling = p
        sellQty = "1"
        sellError = ""
    }

    fun confirmSell() {
        val p = selling ?: return
        val q = sellQty.trim().toIntOrNull()
        if (q == null || q < 1) {
            sellError = "Enter a quantity of 1 or more"
            return
        }
        val idx = products.indexOfFirst { it.id == p.id }
        if (idx < 0) {
            selling = null
            sellError = "Product no longer exists"
            return
        }
        val cur = products[idx]
        if (cur.archived) {
            sellError = "This product is archived and cannot be sold"
            return
        }
        if (q > cur.quantity) {
            sellError = "Only " + cur.quantity.toString() + " in stock"
            return
        }
        products[idx] = cur.copy(quantity = cur.quantity - q)
        store.save(products.toList())
        val saleId = (sales.maxOfOrNull { it.id } ?: 0L) + 1L
        sales.add(Sale(saleId, cur.id, cur.name, cur.priceCents, q, System.currentTimeMillis(), cur.costCents, SellerStore(context).getName()))
        saleStore.save(sales.toList())
        error = ""
        selling = null
    }

    fun startEdit(p: Product) {
        editing = p
        editName = p.name
        editCost = if (p.costCents > 0L) formatCents(p.costCents) else ""
        editPrice = formatCents(p.priceCents)
        editError = ""
    }

    fun saveEdit() {
        val p = editing ?: return
        val n = editName.trim()
        val cents = parsePriceCents(editPrice)
        val costCents = parseOptionalCents(editCost)
        if (n.isEmpty()) {
            editError = "Enter a product name"
            return
        }
        if (cents == null) {
            editError = "Enter a valid selling price, e.g. 12.50"
            return
        }
        if (costCents == null) {
            editError = "Enter a valid buying price, e.g. 10.00 (or leave empty)"
            return
        }
        val idx = products.indexOfFirst { it.id == p.id }
        if (idx >= 0) {
            products[idx] = products[idx].copy(name = n, priceCents = cents, costCents = costCents)
            store.save(products.toList())
        }
        editing = null
    }

    val totalCents = sales.sumOf { it.unitPriceCents * it.quantity }
    val needle = query.trim()
    val activeProducts = products.filter { !it.archived }
    val visible = products.filter {
        it.archived == showArchived && it.name.contains(needle, ignoreCase = true)
    }
    val lowCount = activeProducts.count { it.quantity <= LOW_STOCK_LIMIT }
    val itemsText = if (needle.isEmpty()) {
        (if (showArchived) products.count { it.archived } else activeProducts.size).toString()
    } else {
        visible.size.toString() + " of " + (if (showArchived) products.count { it.archived } else activeProducts.size).toString()
    }

    if (editing != null) {
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text("Edit product") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editCost,
                        onValueChange = { editCost = it },
                        label = { Text("Buying price") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editPrice,
                        onValueChange = { editPrice = it },
                        label = { Text("Selling price") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (editError.isNotEmpty()) {
                        Text(editError, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { saveEdit() }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { editing = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    val sellingProduct = selling
    if (sellingProduct != null) {
        val qv = sellQty.trim().toIntOrNull()
        AlertDialog(
            onDismissRequest = { selling = null },
            title = { Text("Sell: " + sellingProduct.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Price each: " + formatMoney(sellingProduct.priceCents))
                    OutlinedTextField(
                        value = sellQty,
                        onValueChange = { sellQty = it },
                        label = { Text("Quantity") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (qv != null && qv > 0) {
                        Text("Total: " + formatMoney(sellingProduct.priceCents * qv.toLong()))
                    }
                    if (sellError.isNotEmpty()) {
                        Text(sellError, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { confirmSell() }) {
                    Text("Sell")
                }
            },
            dismissButton = {
                TextButton(onClick = { selling = null }) {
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
        Text("Products", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = cost,
                onValueChange = { cost = it },
                label = { Text("Buying price") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                label = { Text("Selling price") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = qty,
            onValueChange = { qty = it },
            label = { Text("In stock") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        if (error.isNotEmpty()) {
            Text(error, color = MaterialTheme.colorScheme.error)
        }

        Button(onClick = { submit() }, modifier = Modifier.fillMaxWidth()) {
            Text("Add product")
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search products") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        TextButton(onClick = { showArchived = !showArchived }) {
            Text(if (showArchived) "Show active products" else "Show archived products")
        }

        Text(
            "Items: " + itemsText +
                "   Low: " + lowCount.toString() +
                "   Sales: " + sales.size.toString() +
                "   Total: " + formatMoney(totalCents),
            style = MaterialTheme.typography.labelLarge
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(visible, key = { it.id }) { p ->
                val low = p.quantity <= LOW_STOCK_LIMIT

                val stockText = when {
                    p.quantity == 0 -> "OUT OF STOCK"
                    low -> "LOW STOCK"
                    else -> "IN STOCK"
                }

                val stockColor = when {
                    p.archived -> MaterialTheme.colorScheme.secondary
                    p.quantity == 0 -> MaterialTheme.colorScheme.error
                    low -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.primary
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    p.name,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    stockText,
                                    color = stockColor,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }

                            Text(
                                formatMoney(p.priceCents),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Text(
                            costLine(p),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (!p.archived) {
                                TextButton(onClick = { adjust(p, -1) }) {
                                    Text("-")
                                }
                            }

                            Text(
                                if (p.archived) {
                                    "ARCHIVED - Stock: " + p.quantity.toString()
                                } else {
                                    "Quantity: " + p.quantity.toString()
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )

                            if (!p.archived) {
                                TextButton(onClick = { adjust(p, 1) }) {
                                    Text("+")
                                }

                                Spacer(modifier = Modifier.weight(1f))

                                Button(onClick = { startSell(p) }) {
                                    Text("Sell")
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { startEdit(p) }) {
                                Text("Edit")
                            }

                            if (p.archived) {
                                TextButton(onClick = { unarchive(p) }) {
                                    Text("Restore")
                                }
                            } else {
                                TextButton(onClick = { archive(p) }) {
                                    Text("Archive")
                                }
                            }
                        }
                    }
                }
            }        }
    }
}

