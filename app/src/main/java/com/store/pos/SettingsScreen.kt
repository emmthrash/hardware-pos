package com.store.pos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(
    onLockNow: () -> Unit,
    darkMode: Boolean,
    accentKey: String,
    onDarkModeChange: (Boolean) -> Unit,
    onAccentChange: (String) -> Unit
) {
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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall)

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Appearance", style = MaterialTheme.typography.titleLarge)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onDarkModeChange(false) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!darkMode)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (!darkMode)
                                MaterialTheme.colorScheme.onPrimary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Text("Light")
                    }

                    Button(
                        onClick = { onDarkModeChange(true) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (darkMode)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (darkMode)
                                MaterialTheme.colorScheme.onPrimary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Text("Dark")
                    }
                }

                Text("Accent colour", style = MaterialTheme.typography.titleMedium)

                PosAccents.presets.forEach { preset ->
                    val selected = accentKey == preset.key

                    Button(
                        onClick = { onAccentChange(preset.key) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = preset.color,
                            contentColor = if (
                                preset.color.red * 0.299f +
                                preset.color.green * 0.587f +
                                preset.color.blue * 0.114f > 0.55f
                            ) {
                                Color.Black
                            } else {
                                Color.White
                            }
                        )
                    ) {
                        Text(preset.name + if (selected) " - Selected" else "")
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Seller", style = MaterialTheme.typography.titleLarge)

                OutlinedTextField(
                    value = sellerName,
                    onValueChange = {
                        sellerName = it.take(40)
                        sellers.setName(sellerName)
                    },
                    label = { Text("Seller name") },
                    supportingText = {
                        Text("Saved automatically and recorded on each sale.")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Security", style = MaterialTheme.typography.titleLarge)

                Text(
                    "PIN lock: " + (if (hasPin) "ON" else "OFF"),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (hasPin)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (hasPin) {
                    PinField(
                        value = current,
                        label = "Current PIN",
                        onChange = {
                            current = it
                            error = ""
                        }
                    )
                }

                PinField(
                    value = newPin,
                    label = if (hasPin) "New PIN (4 to 8 digits)" else "PIN (4 to 8 digits)",
                    onChange = {
                        newPin = it
                        error = ""
                    }
                )

                PinField(
                    value = confirmPin,
                    label = "Repeat PIN",
                    onChange = {
                        confirmPin = it
                        error = ""
                    }
                )

                if (error.isNotEmpty()) {
                    Text(error, color = MaterialTheme.colorScheme.error)
                }

                if (message.isNotEmpty()) {
                    Text(message, color = MaterialTheme.colorScheme.primary)
                }

                Button(
                    onClick = { savePin() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (hasPin) "Change PIN" else "Set PIN")
                }

                if (hasPin) {
                    TextButton(
                        onClick = { removePin() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Remove PIN",
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Button(
                        onClick = { onLockNow() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Lock now")
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer
            )
        ) {
            Text(
                "PIN recovery warning: If you forget your PIN, you must clear the app data to regain access. This erases all products, sales and expenses. Share a backup from the Summary tab first.",
                modifier = Modifier.padding(12.dp),
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
