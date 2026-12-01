package com.store.pos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LockState.init(applicationContext)
        takeSnapshot(filesDir)

        val themeStore = ThemeStore(applicationContext)

        setContent {
            var darkMode by rememberSaveable {
                mutableStateOf(themeStore.isDark())
            }

            var accentKey by rememberSaveable {
                mutableStateOf(themeStore.getAccent())
            }

            PosTheme(
                darkMode = darkMode,
                accentKey = accentKey
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    if (LockState.unlocked) {
                        var tab by rememberSaveable { mutableStateOf(0) }

                        Column(modifier = Modifier.fillMaxSize()) {
                            ScrollableTabRow(
                                selectedTabIndex = tab,
                                edgePadding = 0.dp
                            ) {
                                Tab(
                                    selected = tab == 0,
                                    onClick = { tab = 0 },
                                    text = { Text("Products") }
                                )
                                Tab(
                                    selected = tab == 1,
                                    onClick = { tab = 1 },
                                    text = { Text("Sales") }
                                )
                                Tab(
                                    selected = tab == 2,
                                    onClick = { tab = 2 },
                                    text = { Text("Expenses") }
                                )
                                Tab(
                                    selected = tab == 3,
                                    onClick = { tab = 3 },
                                    text = { Text("Summary") }
                                )
                                Tab(
                                    selected = tab == 4,
                                    onClick = { tab = 4 },
                                    text = { Text("Settings") }
                                )
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                when (tab) {
                                    0 -> ProductScreen()
                                    1 -> SalesScreen()
                                    2 -> ExpensesScreen()
                                    3 -> SummaryScreen()
                                    else -> SettingsScreen(
                                        onLockNow = {
                                            LockState.unlocked = false
                                        },
                                        darkMode = darkMode,
                                        accentKey = accentKey,
                                        onDarkModeChange = { enabled ->
                                            themeStore.setDark(enabled)
                                            darkMode = enabled
                                        },
                                        onAccentChange = { key ->
                                            themeStore.setAccent(key)
                                            accentKey = key
                                        }
                                    )
                                }
                            }
                        }
                    } else {
                        LockScreen(
                            onUnlock = {
                                LockState.unlocked = true
                            }
                        )
                    }
                }
            }
        }
    }
}
