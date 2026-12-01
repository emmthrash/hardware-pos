package com.store.pos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(onLockNow: () -> Unit) {
    val context = LocalContext.current
    val pins = remember { PinStore(context) }
    val sellers = remember { SellerStore(context) }
    var sellerName by remember { mutableStateOf(sellers.getName()) }

    var hasPin by remember { mutableStateOf(pins.hasPin()) }
    var current by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    fun savePin() {
        message = ""
        if (hasPin && !pins.checkPin(current)) {
            error = "The current PIN is wrong"
            return
        }
        if (!isValidPin(newPin)) {
            error = "The new PIN must be 4 to 8 digits"
            return
        }
        if (newPin != confirmPin) {
            error = "The new PINs do not match"
            return
        }
        pins.setPin(newPin)
        hasPin = true
        current = ""
        newPin = ""
        confirmPin = ""
        error = ""
        message = "PIN saved"
    }

    fun removePin() {
        message = ""
        if (!pins.checkPin(current)) {
            error = "Enter the current PIN to remove it"
            return
        }
        pins.clearPin()
        hasPin = false
        current = ""
        newPin = ""
        confirmPin = ""
        error = ""
        message = "PIN removed"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = sellerName,
            onValueChange = {
                sellerName = it.take(40)
                sellers.setName(sellerName)
            },
            label = { Text("Seller name (saved on each sale)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            "PIN lock: " + (if (hasPin) "ON" else "OFF"),
            style = MaterialTheme.typography.titleMedium
        )

        if (hasPin) {
            PinField(value = current, label = "Current PIN", onChange = { current = it })
        }
        PinField(
            value = newPin,
            label = if (hasPin) "New PIN (4 to 8 digits)" else "PIN (4 to 8 digits)",
            onChange = { newPin = it }
        )
        PinField(value = confirmPin, label = "Repeat PIN", onChange = { confirmPin = it })

        if (error.isNotEmpty()) {
            Text(error, color = MaterialTheme.colorScheme.error)
        }
        if (message.isNotEmpty()) {
            Text(message)
        }

        Button(onClick = { savePin() }, modifier = Modifier.fillMaxWidth()) {
            Text(if (hasPin) "Change PIN" else "Set PIN")
        }
        if (hasPin) {
            Button(onClick = { removePin() }, modifier = Modifier.fillMaxWidth()) {
                Text("Remove PIN (enter current PIN above)")
            }
            Button(onClick = { onLockNow() }, modifier = Modifier.fillMaxWidth()) {
                Text("Lock now")
            }
        }

        Text(
            "If you forget the PIN, the only way back in is to clear the app data, " +
                "which erases everything. Use Share backup on the Summary tab first.",
            style = MaterialTheme.typography.labelSmall
        )
    }
}

