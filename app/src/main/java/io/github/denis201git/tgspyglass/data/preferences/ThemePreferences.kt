package io.github.denis201git.tgspyglass.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.github.denis201git.tgspyglass.data.CustomFontEntry
import io.github.denis201git.tgspyglass.ui.theme.AccentPalette
import io.github.denis201git.tgspyglass.ui.theme.AppFont
import io.github.denis201git.tgspyglass.ui.theme.AppTheme
import io.github.denis201git.tgspyglass.ui.theme.DividerShape
import io.github.denis201git.tgspyglass.ui.theme.TextAlignmentOption
import io.github.denis201git.tgspyglass.ui.theme.TextContrast
import io.github.denis201git.tgspyglass.ui.theme.TimeFormat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore(
    name = "settings"
)

data class ThemeSettings(
    val theme: AppTheme = AppTheme.SYSTEM,
    val accent: AccentPalette = AccentPalette.SYSTEM,
    val font: AppFont = AppFont.SYSTEM,
    val customFonts: List<CustomFontEntry> = emptyList(),
    val selectedCustomFontId: String = "",
    val textContrast: TextContrast = TextContrast.NORMAL,
    val channelCardBackground: Boolean = true,
    val channelDividers: Boolean = true,
    val messageDividers: Boolean = true,
    val dividerOpacity: Int = 55,
    val dividerWidth: Int = 90,
    val dividerShape: DividerShape = DividerShape.STRAIGHT,
    val textAlignment: TextAlignmentOption = TextAlignmentOption.LEFT,
    val timeFormat: TimeFormat = TimeFormat.HOUR_24,
    val compactChannelCards: Boolean = DEFAULT_COMPACT_CHANNEL_CARDS,
    val showChannelAvatars: Boolean = DEFAULT_SHOW_CHANNEL_AVATARS,
    val fontScalePercent: Int = DEFAULT_FONT_SCALE_PERCENT,
    val allFolderOrder: Int = DEFAULT_ALL_FOLDER_ORDER
)

class ThemePreferences(
    private val context: Context
) {

    private val json = Json { ignoreUnknownKeys = true }

    private val themeKey = stringPreferencesKey("theme")
    private val accentKey = stringPreferencesKey("accent")
    private val fontKey = stringPreferencesKey("font")
    private val customFontsKey = stringPreferencesKey("custom_fonts")
    private val selectedCustomFontIdKey = stringPreferencesKey("selected_custom_font_id")
    private val textContrastKey = stringPreferencesKey("text_contrast")
    private val channelCardBackgroundKey = booleanPreferencesKey("channel_card_background")
    private val channelDividersKey = booleanPreferencesKey("channel_dividers")
    private val messageDividersKey = booleanPreferencesKey("message_dividers")
    private val dividerOpacityKey = intPreferencesKey("divider_opacity")
    private val dividerWidthKey = intPreferencesKey("divider_width")
    private val dividerShapeKey = stringPreferencesKey("divider_shape")
    private val textAlignmentKey = stringPreferencesKey("text_alignment")
    private val timeFormatKey = stringPreferencesKey("time_format")
    private val compactChannelCardsKey = booleanPreferencesKey(KEY_COMPACT_CHANNEL_CARDS)
    private val showChannelAvatarsKey = booleanPreferencesKey(KEY_SHOW_CHANNEL_AVATARS)
    private val fontSizeScaleKey = intPreferencesKey(KEY_FONT_SCALE_PERCENT)
    private val allFolderOrderKey = intPreferencesKey(KEY_ALL_FOLDER_ORDER)
    private val compactDefaultAppliedKey = booleanPreferencesKey("compact_channel_cards_default_v2")

    /**
     * Single mapped flow over the DataStore preferences file. Screens and the
     * ThemeViewModel derive their individual settings from this one stream
     * instead of each creating a separate DataStore collector.
     */
    val settings: Flow<ThemeSettings> = context.dataStore.data.map { preferences ->
        ThemeSettings(
            theme = AppTheme.entries.firstOrNull {
                it.name == preferences[themeKey]
            } ?: AppTheme.SYSTEM,
            accent = AccentPalette.entries.firstOrNull {
                it.name == preferences[accentKey]
            } ?: AccentPalette.SYSTEM,
            font = AppFont.entries.firstOrNull {
                it.name == preferences[fontKey]
            } ?: AppFont.SYSTEM,
            customFonts = decodeCustomFonts(preferences[customFontsKey]),
            selectedCustomFontId = preferences[selectedCustomFontIdKey].orEmpty(),
            textContrast = TextContrast.entries.firstOrNull {
                it.name == preferences[textContrastKey]
            } ?: TextContrast.NORMAL,
            channelCardBackground = preferences[channelCardBackgroundKey] ?: true,
            channelDividers = preferences[channelDividersKey] ?: true,
            messageDividers = preferences[messageDividersKey] ?: true,
            dividerOpacity = (preferences[dividerOpacityKey] ?: 55).coerceIn(10, 100),
            dividerWidth = (preferences[dividerWidthKey] ?: 90).coerceIn(20, 100),
            dividerShape = DividerShape.entries.firstOrNull {
                it.name == preferences[dividerShapeKey]
            } ?: DividerShape.STRAIGHT,
            textAlignment = TextAlignmentOption.entries.firstOrNull {
                it.name == preferences[textAlignmentKey]
            } ?: TextAlignmentOption.LEFT,
            timeFormat = TimeFormat.entries.firstOrNull {
                it.name == preferences[timeFormatKey]
            } ?: TimeFormat.HOUR_24,
            compactChannelCards = resolveBooleanPreference(
                preferences[compactChannelCardsKey],
                DEFAULT_COMPACT_CHANNEL_CARDS
            ),
            showChannelAvatars = resolveBooleanPreference(
                preferences[showChannelAvatarsKey],
                DEFAULT_SHOW_CHANNEL_AVATARS
            ),
            fontScalePercent = resolveFontScalePercent(preferences[fontSizeScaleKey]),
            allFolderOrder = resolveAllFolderOrder(preferences[allFolderOrderKey])
        )
    }

    suspend fun setTheme(theme: AppTheme) {
        ThemeCache.writeTheme(context, theme)
        context.dataStore.edit { preferences ->
            preferences[themeKey] = theme.name
        }
    }

    suspend fun setAccent(accent: AccentPalette) {
        ThemeCache.writeAccent(context, accent)
        context.dataStore.edit { preferences ->
            preferences[accentKey] = accent.name
        }
    }

    suspend fun setFont(font: AppFont) {
        context.dataStore.edit { preferences ->
            preferences[fontKey] = font.name
        }
    }

    suspend fun addCustomFont(entry: CustomFontEntry) {
        context.dataStore.edit { preferences ->
            val fonts = decodeCustomFonts(preferences[customFontsKey]).toMutableList()
            val existing = fonts.indexOfFirst { it.id == entry.id }
            if (existing >= 0) {
                fonts[existing] = entry
            } else {
                fonts.add(entry)
            }
            preferences[customFontsKey] = json.encodeToString(fonts)
        }
    }

    suspend fun selectCustomFont(id: String) {
        context.dataStore.edit { preferences ->
            preferences[fontKey] = AppFont.CUSTOM.name
            preferences[selectedCustomFontIdKey] = id
        }
    }

    suspend fun migrateLegacyCustomFont(entry: CustomFontEntry) {
        context.dataStore.edit { preferences ->
            val fonts = decodeCustomFonts(preferences[customFontsKey]).toMutableList()
            if (fonts.none { it.id == entry.id }) {
                fonts.add(entry)
            }
            preferences[customFontsKey] = json.encodeToString(fonts)
            if (preferences[fontKey] == AppFont.CUSTOM.name &&
                preferences[selectedCustomFontIdKey].isNullOrBlank()
            ) {
                preferences[selectedCustomFontIdKey] = entry.id
            }
        }
    }

    suspend fun setTextContrast(contrast: TextContrast) {
        ThemeCache.writeTextContrast(context, contrast)
        context.dataStore.edit { preferences ->
            preferences[textContrastKey] = contrast.name
        }
    }

    suspend fun setChannelCardBackground(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[channelCardBackgroundKey] = enabled
        }
    }

    suspend fun setChannelDividers(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[channelDividersKey] = enabled
        }
    }

    suspend fun setMessageDividers(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[messageDividersKey] = enabled
        }
    }

    suspend fun setDividerOpacity(percent: Int) {
        context.dataStore.edit { preferences ->
            preferences[dividerOpacityKey] = percent.coerceIn(10, 100)
        }
    }

    suspend fun setDividerWidth(percent: Int) {
        context.dataStore.edit { preferences ->
            preferences[dividerWidthKey] = percent.coerceIn(20, 100)
        }
    }

    suspend fun setDividerShape(shape: DividerShape) {
        context.dataStore.edit { preferences ->
            preferences[dividerShapeKey] = shape.name
        }
    }

    suspend fun setTextAlignment(alignment: TextAlignmentOption) {
        context.dataStore.edit { preferences ->
            preferences[textAlignmentKey] = alignment.name
        }
    }

    suspend fun setTimeFormat(format: TimeFormat) {
        context.dataStore.edit { preferences ->
            preferences[timeFormatKey] = format.name
        }
    }

    suspend fun setCompactChannelCards(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[compactChannelCardsKey] = enabled
        }
    }

    suspend fun setShowChannelAvatars(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[showChannelAvatarsKey] = enabled
        }
    }

    suspend fun setFontScalePercent(percent: Int) {
        context.dataStore.edit { preferences ->
            preferences[fontSizeScaleKey] = percent.coerceIn(
                MIN_FONT_SCALE_PERCENT,
                MAX_FONT_SCALE_PERCENT
            )
        }
    }

    suspend fun setAllFolderOrder(order: Int) {
        context.dataStore.edit { preferences ->
            preferences[allFolderOrderKey] = order.coerceAtLeast(0)
        }
    }

    /**
     * Makes the compact channel list the primary view once on upgrade.
     * Later explicit user choices are preserved.
     */
    suspend fun applyCompactChannelCardsDefaultOnce() {
        context.dataStore.edit { preferences ->
            if (preferences[compactDefaultAppliedKey] != true) {
                preferences[compactChannelCardsKey] = DEFAULT_COMPACT_CHANNEL_CARDS
                preferences[compactDefaultAppliedKey] = true
            }
        }
    }

    private fun decodeCustomFonts(raw: String?): List<CustomFontEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            json.decodeFromString<List<CustomFontEntry>>(raw)
        }.getOrDefault(emptyList())
    }
}
