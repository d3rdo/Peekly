package io.github.denis201git.tgspyglass.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.denis201git.tgspyglass.data.CustomFontManager
import io.github.denis201git.tgspyglass.data.preferences.ThemePreferences
import io.github.denis201git.tgspyglass.ui.theme.AccentPalette
import io.github.denis201git.tgspyglass.ui.theme.AppFont
import io.github.denis201git.tgspyglass.ui.theme.AppTheme
import io.github.denis201git.tgspyglass.ui.theme.DividerShape
import io.github.denis201git.tgspyglass.ui.theme.TextAlignmentOption
import io.github.denis201git.tgspyglass.ui.theme.TextContrast
import io.github.denis201git.tgspyglass.ui.theme.TimeFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ThemeViewModel(
    private val application: Application
) : AndroidViewModel(application) {

    private val preferences = ThemePreferences(application)

    init {
        viewModelScope.launch(Dispatchers.IO) {
            preferences.applyCompactChannelCardsDefaultOnce()
            CustomFontManager.migrateLegacyFont(application)?.let { entry ->
                preferences.migrateLegacyCustomFont(entry)
            }
        }
    }

    val theme = preferences.theme.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        AppTheme.SYSTEM
    )

    val accent = preferences.accent.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        AccentPalette.SYSTEM
    )

    val font = preferences.font.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        AppFont.SYSTEM
    )

    val customFonts = preferences.customFonts.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val selectedCustomFontId = preferences.selectedCustomFontId.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        ""
    )

    val textContrast = preferences.textContrast.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        TextContrast.NORMAL
    )

    val channelCardBackground = preferences.channelCardBackground.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        true
    )

    val channelDividers = preferences.channelDividers.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        true
    )

    val messageDividers = preferences.messageDividers.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        true
    )

    val dividerOpacity = preferences.dividerOpacity.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        55
    )

    val dividerWidth = preferences.dividerWidth.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        90
    )

    val dividerShape = preferences.dividerShape.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        DividerShape.STRAIGHT
    )

    val textAlignment = preferences.textAlignment.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        TextAlignmentOption.LEFT
    )

    val timeFormat = preferences.timeFormat.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        TimeFormat.HOUR_24
    )

    val compactChannelCards = preferences.compactChannelCards.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        true
    )

    val showChannelAvatars = preferences.showChannelAvatars.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        true
    )

    val fontScalePercent = preferences.fontScalePercent.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        100
    )

    val allFolderOrder = preferences.allFolderOrder.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        0
    )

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
