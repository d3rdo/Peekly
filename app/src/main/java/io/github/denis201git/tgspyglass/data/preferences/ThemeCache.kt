package io.github.denis201git.tgspyglass.data.preferences

import android.content.Context
import io.github.denis201git.tgspyglass.ui.theme.AccentPalette
import io.github.denis201git.tgspyglass.ui.theme.AppTheme
import io.github.denis201git.tgspyglass.ui.theme.TextContrast

/**
 * Tiny synchronous mirror of the appearance settings needed before Compose
 * (and before DataStore can be read): the splash window theme and the initial
 * ThemeViewModel state. DataStore remains the source of truth; this cache is
 * updated on every theme/accent/contrast change and on startup.
 *
 * Plain SharedPreferences are used here deliberately: this is a small,
 * read-on-startup file, and reading it synchronously does not block on
 * DataStore's coroutine/file initialization (no runBlocking on the main
 * thread at cold start).
 */
object ThemeCache {

    private const val PREFS_NAME = "appearance_cache"
    private const val KEY_THEME = "theme"
    private const val KEY_ACCENT = "accent"
    private const val KEY_CONTRAST = "text_contrast"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun readTheme(context: Context): AppTheme {
        val raw = runCatching { prefs(context).getString(KEY_THEME, null) }.getOrNull()
        return AppTheme.entries.firstOrNull { it.name == raw } ?: AppTheme.SYSTEM
    }

    fun readAccent(context: Context): AccentPalette {
        val raw = runCatching { prefs(context).getString(KEY_ACCENT, null) }.getOrNull()
        return AccentPalette.entries.firstOrNull { it.name == raw } ?: AccentPalette.SYSTEM
    }

    fun readTextContrast(context: Context): TextContrast {
        val raw = runCatching { prefs(context).getString(KEY_CONTRAST, null) }.getOrNull()
        return TextContrast.entries.firstOrNull { it.name == raw } ?: TextContrast.NORMAL
    }

    fun writeTheme(context: Context, theme: AppTheme) {
        runCatching {
            prefs(context).edit().putString(KEY_THEME, theme.name).apply()
        }
    }

    fun writeAccent(context: Context, accent: AccentPalette) {
        runCatching {
            prefs(context).edit().putString(KEY_ACCENT, accent.name).apply()
        }
    }

    fun writeTextContrast(context: Context, contrast: TextContrast) {
        runCatching {
            prefs(context).edit().putString(KEY_CONTRAST, contrast.name).apply()
        }
    }

    fun writeSnapshot(
        context: Context,
        theme: AppTheme,
        accent: AccentPalette,
        contrast: TextContrast
    ) {
        runCatching {
            prefs(context).edit()
                .putString(KEY_THEME, theme.name)
                .putString(KEY_ACCENT, accent.name)
                .putString(KEY_CONTRAST, contrast.name)
                .apply()
        }
    }
}
