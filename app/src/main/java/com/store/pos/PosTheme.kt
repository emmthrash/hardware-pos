package com.store.pos

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

data class AccentPreset(
    val key: String,
    val name: String,
    val color: Color
)

object PosAccents {
    val presets = listOf(
        AccentPreset("cyan", "Cyan Glow", Color(0xFF00E5FF)),
        AccentPreset("pumpkin", "Jack-o'-Lantern Glow", Color(0xFFFFB300)),
        AccentPreset("crimson", "Crimson Glow", Color(0xFFFF1744)),
        AccentPreset("light_green", "Light Green", Color(0xFF90EE90)),
        AccentPreset("heavy_green", "Heavy Green", Color(0xFF00C853))
    )

    fun get(key: String): AccentPreset {
        return presets.firstOrNull { it.key == key } ?: presets[0]
    }
}

class ThemeStore(context: Context) {
    private val prefs = context.getSharedPreferences(
        "pos_theme_preferences",
        Context.MODE_PRIVATE
    )

    fun isDark(): Boolean {
        return prefs.getBoolean("dark_mode", false)
    }

    fun setDark(enabled: Boolean) {
        prefs.edit().putBoolean("dark_mode", enabled).apply()
    }

    fun getAccent(): String {
        return prefs.getString("accent", "cyan") ?: "cyan"
    }

    fun setAccent(key: String) {
        if (PosAccents.presets.any { it.key == key }) {
            prefs.edit().putString("accent", key).apply()
        }
    }
}

@Composable
fun PosTheme(
    darkMode: Boolean,
    accentKey: String,
    content: @Composable () -> Unit
) {
    val accent = PosAccents.get(accentKey).color

    val onAccent = if (
        accent.red * 0.299f +
        accent.green * 0.587f +
        accent.blue * 0.114f > 0.55f
    ) {
        Color.Black
    } else {
        Color.White
    }

    val colors = if (darkMode) {
        darkColorScheme(
            primary = accent,
            onPrimary = onAccent,
            secondary = accent,
            onSecondary = onAccent,
            background = Color(0xFF101216),
            onBackground = Color(0xFFE8EAF0),
            surface = Color(0xFF191C22),
            onSurface = Color(0xFFE8EAF0),
            surfaceVariant = Color(0xFF252932),
            onSurfaceVariant = Color(0xFFB8C0CC),
            outline = Color(0xFF454B56)
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = onAccent,
            secondary = accent,
            onSecondary = onAccent,
            background = Color(0xFFF5F6F8),
            onBackground = Color(0xFF191B20),
            surface = Color.White,
            onSurface = Color(0xFF191B20),
            surfaceVariant = Color(0xFFE8EBF0),
            onSurfaceVariant = Color(0xFF454B56),
            outline = Color(0xFF858D99)
        )
    }

    MaterialTheme(
        colorScheme = colors,
        content = content
    )
}
