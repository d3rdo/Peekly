package io.github.denis201git.tgspyglass

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.denis201git.tgspyglass.data.CustomFontManager
import io.github.denis201git.tgspyglass.data.preferences.ThemePreferences
import io.github.denis201git.tgspyglass.navigation.AppNavGraph
import io.github.denis201git.tgspyglass.ui.localization.AppLanguage
import io.github.denis201git.tgspyglass.ui.localization.LocalStrings
import io.github.denis201git.tgspyglass.ui.localization.currentStrings
import io.github.denis201git.tgspyglass.ui.theme.AppFont
import io.github.denis201git.tgspyglass.ui.theme.AppTheme
import io.github.denis201git.tgspyglass.ui.theme.TGParserTheme
import io.github.denis201git.tgspyglass.viewmodel.LanguageViewModel
import io.github.denis201git.tgspyglass.viewmodel.ThemeViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {

    private fun applyInitialTheme() {
        val theme = try {
            runBlocking { ThemePreferences(applicationContext).theme.first() }
        } catch (e: Exception) {
            AppTheme.SYSTEM
        }

        setTheme(
            when (theme) {
                AppTheme.LIGHT -> R.style.SplashTheme_Light
                AppTheme.DARK -> R.style.SplashTheme_Dark
                AppTheme.AMOLED -> R.style.SplashTheme_Amoled
                AppTheme.SOLARIZED_LIGHT -> R.style.SplashTheme_SolarizedLight
                AppTheme.SOLARIZED_DARK -> R.style.SplashTheme_SolarizedDark
                AppTheme.GRUVBOX_LIGHT -> R.style.SplashTheme_GruvboxLight
                AppTheme.GRUVBOX_DARK -> R.style.SplashTheme_GruvboxDark
                AppTheme.SYSTEM -> R.style.SplashTheme_System
            }
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        applyInitialTheme()
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        setContent {
            val themeViewModel: ThemeViewModel = viewModel()
            val languageViewModel: LanguageViewModel = viewModel()

            val theme by themeViewModel.theme.collectAsState()
            val accent by themeViewModel.accent.collectAsState()
            val font by themeViewModel.font.collectAsState()
            val textContrast by themeViewModel.textContrast.collectAsState()
            val fontScalePercent by themeViewModel.fontScalePercent.collectAsState()
            val customFonts by themeViewModel.customFonts.collectAsState()
            val selectedCustomFontId by themeViewModel.selectedCustomFontId.collectAsState()
            val language by languageViewModel.language.collectAsState()

            val strings = currentStrings(
                language = when (language) {
                    "ru" -> AppLanguage.RUSSIAN
                    "ja" -> AppLanguage.JAPANESE
                    else -> AppLanguage.ENGLISH
                }
            )

            val selectedCustomFont = customFonts.firstOrNull {
                it.id == selectedCustomFontId
            }
            val customFontFile = remember(font, selectedCustomFont?.fileName) {
                if (font == AppFont.CUSTOM && selectedCustomFont != null) {
                    CustomFontManager.fontFile(
                        applicationContext,
                        selectedCustomFont.fileName
                    )
                } else {
                    null
                }
            }

            TGParserTheme(
                appTheme = theme,
                accent = accent,
                font = font,
                textContrast = textContrast,
                customFontFile = customFontFile,
                fontScale = fontScalePercent / 100f
            ) {
                CompositionLocalProvider(LocalStrings provides strings) {
                    AppNavGraph()
                }
            }
        }
    }
}
