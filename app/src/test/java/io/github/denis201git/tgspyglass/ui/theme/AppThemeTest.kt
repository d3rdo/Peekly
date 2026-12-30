package io.github.denis201git.tgspyglass.ui.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppThemeTest {

    private fun contrastRatio(first: Color, second: Color): Float {
        val lighter = maxOf(first.luminance(), second.luminance()) + 0.05f
        val darker = minOf(first.luminance(), second.luminance()) + 0.05f
        return lighter / darker
    }

    @Test
    fun solarizedThemesUseCanonicalBackgrounds() {
        val dark = appColorScheme(
            theme = AppTheme.SOLARIZED_DARK,
            accent = AccentPalette.BLUE,
            systemDark = false
        )
        val light = appColorScheme(
            theme = AppTheme.SOLARIZED_LIGHT,
            accent = AccentPalette.BLUE,
            systemDark = true
        )

        assertEquals(Color(0xFF002B36), dark.background)
        assertEquals(Color(0xFFFDF6E3), light.background)
    }

    @Test
    fun gruvboxThemesUseCanonicalBackgrounds() {
        val dark = appColorScheme(
            theme = AppTheme.GRUVBOX_DARK,
            accent = AccentPalette.BLUE,
            systemDark = false
        )
        val light = appColorScheme(
            theme = AppTheme.GRUVBOX_LIGHT,
            accent = AccentPalette.BLUE,
            systemDark = true
        )

        assertEquals(Color(0xFF282828), dark.background)
        assertEquals(Color(0xFFFBF1C7), light.background)
        assertFalse(isDarkAppTheme(AppTheme.GRUVBOX_LIGHT, true))
        assertTrue(isDarkAppTheme(AppTheme.GRUVBOX_DARK, false))
        assertTrue(isGruvboxTheme(AppTheme.GRUVBOX_LIGHT))
        assertTrue(isGruvboxTheme(AppTheme.GRUVBOX_DARK))
    }

    @Test
    fun grayAndWhiteAccentsRemainReadable() {
        for (theme in AppTheme.entries) {
            for (accent in listOf(AccentPalette.GRAY, AccentPalette.WHITE)) {
                val scheme = appColorScheme(
                    theme = theme,
                    accent = accent,
                    systemDark = false
                )
                assertTrue(
                    "$theme/$accent primary contrast",
                    contrastRatio(scheme.primary, scheme.background) >= 4.45f
                )
            }
        }
    }

    @Test
    fun appTypographyAppliesFontScale() {
        val normal = appTypography(AppFont.SYSTEM, fontScale = 1f)
        val scaled = appTypography(AppFont.SYSTEM, fontScale = 1.25f)

        assertEquals(16f, normal.bodyLarge.fontSize.value, 0.01f)
        assertEquals(20f, scaled.bodyLarge.fontSize.value, 0.01f)
        assertEquals(24f, normal.bodyLarge.lineHeight.value, 0.01f)
        assertEquals(30f, scaled.bodyLarge.lineHeight.value, 0.01f)
    }

    @Test
    fun systemThemeFollowsSystemDarkness() {
        val light = appColorScheme(
            theme = AppTheme.SYSTEM,
            accent = AccentPalette.BLUE,
            systemDark = false
        )
        val dark = appColorScheme(
            theme = AppTheme.SYSTEM,
            accent = AccentPalette.BLUE,
            systemDark = true
        )

        assertFalse(isDarkAppTheme(AppTheme.SYSTEM, false))
        assertTrue(isDarkAppTheme(AppTheme.SYSTEM, true))
        assertTrue(light.background.luminance() > 0.5f)
        assertTrue(dark.background.luminance() < 0.5f)
    }

    @Test
    fun textColorsRemainReadableAcrossAllThemes() {
        val themes = AppTheme.entries
        val systemStates = listOf(false, true)

        for (theme in themes) {
            for (systemDark in systemStates) {
                val scheme = appColorScheme(
                    theme = theme,
                    accent = AccentPalette.BLUE,
                    systemDark = systemDark
                )

                assertTrue(
                    "$theme/$systemDark onSurface contrast",
                    contrastRatio(scheme.onSurface, scheme.background) >= 4.5f
                )
                assertTrue(
                    "$theme/$systemDark onSurfaceVariant contrast",
                    contrastRatio(scheme.onSurfaceVariant, scheme.background) >= 4.5f
                )
            }
        }
    }

    @Test
    fun everyAccentIsReadableOnEveryTheme() {
        for (theme in AppTheme.entries) {
            for (accent in AccentPalette.entries) {
                val scheme = appColorScheme(
                    theme = theme,
                    accent = accent,
                    systemDark = false
                )
                val ratio = contrastRatio(scheme.primary, scheme.background)
                assertTrue(
                    "$theme/$accent primary contrast = $ratio",
                    ratio >= 4.45f
                )
            }
        }
    }

    @Test
    fun accentPreviewUsesAdaptedSolarizedColor() {
        val color = previewAccentColor(
            theme = AppTheme.SOLARIZED_LIGHT,
            accent = AccentPalette.YELLOW,
            systemDark = false
        )

        assertTrue(
            contrastRatio(color, Color(0xFFFDF6E3)) >= 4.49f
        )
    }

    @Test
    fun fontsAreMappedToDistinctFamilies() {
        assertEquals(
            5,
            AppFont.entries
                .filter { it != AppFont.CUSTOM }
                .map { fontFamilyFor(it) }
                .distinct()
                .size
        )
        assertEquals(
            fontFamilyFor(AppFont.SYSTEM),
            fontFamilyFor(AppFont.CUSTOM, customFontFile = null)
        )
    }

    @Test
    fun systemAccentUsesDynamicPrimaryWhenProvided() {
        val dynamic = lightColorScheme(primary = Color(0xFF0B57D0))
        val scheme = appColorScheme(
            theme = AppTheme.LIGHT,
            accent = AccentPalette.SYSTEM,
            systemDark = false,
            dynamicBase = dynamic
        )

        assertEquals(Color(0xFF0B57D0), scheme.primary)
    }

    @Test
    fun interpolateSchemeAnimatesAllSceneColorsAtTheSameFraction() {
        val from = appColorScheme(
            theme = AppTheme.LIGHT,
            accent = AccentPalette.BLUE,
            systemDark = false
        )
        val to = appColorScheme(
            theme = AppTheme.AMOLED,
            accent = AccentPalette.RED,
            systemDark = true
        )
        val mid = interpolateScheme(from, to, 0.5f)

        assertEquals(lerp(from.background, to.background, 0.5f), mid.background)
        assertEquals(lerp(from.onBackground, to.onBackground, 0.5f), mid.onBackground)
        assertEquals(lerp(from.surface, to.surface, 0.5f), mid.surface)
        assertEquals(lerp(from.onSurface, to.onSurface, 0.5f), mid.onSurface)
        assertEquals(lerp(from.primary, to.primary, 0.5f), mid.primary)
        assertEquals(
            lerp(from.surfaceContainerHigh, to.surfaceContainerHigh, 0.5f),
            mid.surfaceContainerHigh
        )
        assertEquals(
            lerp(from.surfaceContainerLow, to.surfaceContainerLow, 0.5f),
            mid.surfaceContainerLow
        )
    }

    @Test
    fun interpolateSchemeReturnsExactEndpoints() {
        val from = appColorScheme(
            theme = AppTheme.SOLARIZED_LIGHT,
            accent = AccentPalette.BLUE,
            systemDark = false
        )
        val to = appColorScheme(
            theme = AppTheme.SOLARIZED_DARK,
            accent = AccentPalette.BLUE,
            systemDark = true
        )

        assertEquals(from.background, interpolateScheme(from, to, 0f).background)
        assertEquals(from.primary, interpolateScheme(from, to, 0f).primary)
        assertEquals(to.background, interpolateScheme(from, to, 1f).background)
        assertEquals(to.primary, interpolateScheme(from, to, 1f).primary)
    }

    @Test
    fun textContrastSettingChangesReadableContrast() {
        for (theme in AppTheme.entries.filter { it != AppTheme.SYSTEM }) {
            val low = appColorScheme(
                theme = theme,
                accent = AccentPalette.BLUE,
                systemDark = false,
                contrast = TextContrast.LOW
            )
            val normal = appColorScheme(
                theme = theme,
                accent = AccentPalette.BLUE,
                systemDark = false,
                contrast = TextContrast.NORMAL
            )
            val high = appColorScheme(
                theme = theme,
                accent = AccentPalette.BLUE,
                systemDark = false,
                contrast = TextContrast.HIGH
            )
            val maximum = appColorScheme(
                theme = theme,
                accent = AccentPalette.BLUE,
                systemDark = false,
                contrast = TextContrast.MAXIMUM
            )

            val ratios = listOf(low, normal, high, maximum).map {
                contrastRatio(it.onSurface, it.background)
            }
            assertTrue("$theme ratios = $ratios", ratios[0] <= ratios[1])
            assertTrue("$theme ratios = $ratios", ratios[1] <= ratios[2])
            assertTrue("$theme ratios = $ratios", ratios[2] <= ratios[3])
            assertTrue("$theme maximum ratio", ratios[3] > ratios[1])
        }
    }
}
