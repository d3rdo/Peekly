package io.github.denis201git.tgspyglass.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.denis201git.tgspyglass.data.CustomFontManager
import io.github.denis201git.tgspyglass.data.preferences.ThemeCache
import io.github.denis201git.tgspyglass.data.preferences.ThemePreferences
import io.github.denis201git.tgspyglass.data.preferences.ThemeSettings
import io.github.denis201git.tgspyglass.ui.theme.AccentPalette
import io.github.denis201git.tgspyglass.ui.theme.AppFont
import io.github.denis201git.tgspyglass.ui.theme.AppTheme
import io.github.denis201git.tgspyglass.ui.theme.DividerShape
import io.github.denis201git.tgspyglass.ui.theme.TextAlignmentOption
import io.github.denis201git.tgspyglass.ui.theme.TextContrast
import io.github.denis201git.tgspyglass.ui.theme.TimeFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ThemeViewModel(
    private val application: Application
) : AndroidViewModel(application) {

    private val preferences = ThemePreferences(application)

    private val initialSettings = ThemeSettings(
        theme = ThemeCache.readTheme(application),
        accent = ThemeCache.readAccent(application),
        textContrast = ThemeCache.readTextContrast(application)
    )

    /**
     * One shared DataStore collector for the whole theme/preferences file.
     * Every exposed StateFlow below is derived from this single stream, so
     * screens collecting different fields do not each re-read DataStore.
     */
    private val settings: StateFlow<ThemeSettings> = preferences.settings.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        initialSettings
    )

    private fun <T> derived(
        initial: T,
        selector: (ThemeSettings) -> T
    ): StateFlow<T> = settings
        .map(selector)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), initial)

    val theme = derived(initialSettings.theme) { it.theme }

    val accent = derived(initialSettings.accent) { it.accent }

    val font = derived(initialSettings.font) { it.font }

    val customFonts = derived(initialSettings.customFonts) { it.customFonts }

    val selectedCustomFontId = derived(initialSettings.selectedCustomFontId) {
        it.selectedCustomFontId
    }

    val textContrast = derived(initialSettings.textContrast) { it.textContrast }

    val channelCardBackground = derived(initialSettings.channelCardBackground) {
        it.channelCardBackground
    }

    val channelDividers = derived(initialSettings.channelDividers) {
        it.channelDividers
    }

    val messageDividers = derived(initialSettings.messageDividers) {
        it.messageDividers
    }

    val dividerOpacity = derived(initialSettings.dividerOpacity) { it.dividerOpacity }

    val dividerWidth = derived(initialSettings.dividerWidth) { it.dividerWidth }

    val dividerShape = derived(initialSettings.dividerShape) { it.dividerShape }

    val textAlignment = derived(initialSettings.textAlignment) { it.textAlignment }

    val timeFormat = derived(initialSettings.timeFormat) { it.timeFormat }

    val compactChannelCards = derived(initialSettings.compactChannelCards) {
        it.compactChannelCards
    }

    val showChannelAvatars = derived(initialSettings.showChannelAvatars) {
        it.showChannelAvatars
    }

    val fontScalePercent = derived(initialSettings.fontScalePercent) {
        it.fontScalePercent
    }

    val allFolderOrder = derived(initialSettings.allFolderOrder) {
        it.allFolderOrder
    }

    init {
        viewModelScope.launch(Dispatchers.IO) {
            preferences.applyCompactChannelCardsDefaultOnce()
            CustomFontManager.migrateLegacyFont(application)?.let { entry ->
                preferences.migrateLegacyCustomFont(entry)
            }
            // Backfill the synchronous splash cache for installs created
            // before the cache existed, and keep it aligned with DataStore.
            val current = preferences.settings.first()
            ThemeCache.writeSnapshot(
                application,
                current.theme,
                current.accent,
                current.textContrast
            )
        }
    }

    fun setTheme(theme: AppTheme) {
        viewModelScope.launch {
            preferences.setTheme(theme)
        }
    }

    fun setAccent(accent: AccentPalette) {
        viewModelScope.launch {
            preferences.setAccent(accent)
        }
    }

    fun setFont(font: AppFont) {
        viewModelScope.launch {
            preferences.setFont(font)
        }
    }

    fun selectCustomFont(id: String) {
        viewModelScope.launch {
            preferences.selectCustomFont(id)
        }
    }

    fun setTextContrast(contrast: TextContrast) {
        viewModelScope.launch {
            preferences.setTextContrast(contrast)
        }
    }

    fun setChannelCardBackground(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setChannelCardBackground(enabled)
        }
    }

    fun setChannelDividers(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setChannelDividers(enabled)
        }
    }

    fun setMessageDividers(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setMessageDividers(enabled)
        }
    }

    fun setDividerOpacity(percent: Int) {
        viewModelScope.launch {
            preferences.setDividerOpacity(percent)
        }
    }

    fun setDividerWidth(percent: Int) {
        viewModelScope.launch {
            preferences.setDividerWidth(percent)
        }
    }

    fun setDividerShape(shape: DividerShape) {
        viewModelScope.launch {
            preferences.setDividerShape(shape)
        }
    }

    fun setTextAlignment(alignment: TextAlignmentOption) {
        viewModelScope.launch {
            preferences.setTextAlignment(alignment)
        }
    }

    fun setTimeFormat(format: TimeFormat) {
        viewModelScope.launch {
            preferences.setTimeFormat(format)
        }
    }

    fun setCompactChannelCards(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setCompactChannelCards(enabled)
        }
    }

    fun setShowChannelAvatars(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setShowChannelAvatars(enabled)
        }
    }

    fun setFontScalePercent(percent: Int) {
        viewModelScope.launch {
            preferences.setFontScalePercent(percent)
        }
    }

    fun setAllFolderOrder(order: Int) {
        viewModelScope.launch {
            preferences.setAllFolderOrder(order)
        }
    }

    fun importCustomFont(
        uri: Uri,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val imported = withContext(Dispatchers.IO) {
                val entry = CustomFontManager.importFont(application, uri)
                    ?: return@withContext false
                preferences.addCustomFont(entry)
                preferences.selectCustomFont(entry.id)
                true
            }
            onResult(imported)
        }
    }
}
