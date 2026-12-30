package io.github.denis201git.tgspyglass.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

private data class AccentColors(
    val light: Color,
    val dark: Color,
    val solarized: Color,
    val gruvbox: Color
)

private data class SurfacePalette(
    val isDark: Boolean,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val surfaceBright: Color,
    val surfaceDim: Color,
    val containerLowest: Color,
    val containerLow: Color,
    val container: Color,
    val containerHigh: Color,
    val containerHighest: Color,
    val outline: Color,
    val outlineVariant: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val success: Color
)

private val RegularLight = SurfacePalette(
    isDark = false,
    background = Color(0xFFF5F6F8),
    onBackground = Color(0xFF1A1C1E),
    surface = Color(0xFFF5F6F8),
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFE4E7EC),
    onSurfaceVariant = Color(0xFF5D6269),
    surfaceBright = Color(0xFFF5F6F8),
    surfaceDim = Color(0xFFDCE0E5),
    containerLowest = Color(0xFFFFFFFF),
    containerLow = Color(0xFFFAFBFC),
    container = Color(0xFFFFFFFF),
    containerHigh = Color(0xFFFFFFFF),
    containerHighest = Color(0xFFFFFFFF),
    outline = Color(0xFF767B82),
    outlineVariant = Color(0xFFC9CDD4),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    success = Color(0xFF2E7D32)
)

private val RegularDark = SurfacePalette(
    isDark = true,
    background = Color(0xFF101214),
    onBackground = Color(0xFFE6E8EB),
    surface = Color(0xFF101214),
    onSurface = Color(0xFFE6E8EB),
    surfaceVariant = Color(0xFF292D33),
    onSurfaceVariant = Color(0xFFB6BCC6),
    surfaceBright = Color(0xFF262A30),
    surfaceDim = Color(0xFF101214),
    containerLowest = Color(0xFF0B0D0F),
    containerLow = Color(0xFF15181B),
    container = Color(0xFF191C20),
    containerHigh = Color(0xFF20242A),
    containerHighest = Color(0xFF282D34),
    outline = Color(0xFF8A9099),
    outlineVariant = Color(0xFF3D434B),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    success = Color(0xFF81C784)
)

private val Amoled = SurfacePalette(
    isDark = true,
    background = Color.Black,
    onBackground = Color(0xFFE8EAED),
    surface = Color.Black,
    onSurface = Color(0xFFE8EAED),
    surfaceVariant = Color(0xFF1B1F23),
    onSurfaceVariant = Color(0xFFAAB0B9),
    surfaceBright = Color(0xFF202429),
    surfaceDim = Color.Black,
    containerLowest = Color.Black,
    containerLow = Color(0xFF080A0C),
    container = Color(0xFF0E1013),
    containerHigh = Color(0xFF15181B),
    containerHighest = Color(0xFF1D2024),
    outline = Color(0xFF7E858E),
    outlineVariant = Color(0xFF2C3138),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    success = Color(0xFF81C784)
)

private val SolarizedLight = SurfacePalette(
    isDark = false,
    background = Color(0xFFFDF6E3),
    onBackground = Color(0xFF4F646B),
    surface = Color(0xFFFDF6E3),
    onSurface = Color(0xFF4F646B),
    surfaceVariant = Color(0xFFEEE8D5),
    onSurfaceVariant = Color(0xFF51686F),
    surfaceBright = Color(0xFFFFFBF0),
    surfaceDim = Color(0xFFE6DFCC),
    containerLowest = Color(0xFFFFFBF0),
    containerLow = Color(0xFFFAF4E4),
    container = Color(0xFFF5EFDD),
    containerHigh = Color(0xFFEEE8D5),
    containerHighest = Color(0xFFE6DFCC),
    outline = Color(0xFF93A1A1),
    outlineVariant = Color(0xFFD3CCB9),
    error = Color(0xFFDC322F),
    onError = Color(0xFFFDF6E3),
    errorContainer = Color(0xFFF5D3CE),
    onErrorContainer = Color(0xFF7A1E1B),
    success = Color(0xFF859900)
)

private val SolarizedDark = SurfacePalette(
    isDark = true,
    background = Color(0xFF002B36),
    onBackground = Color(0xFFB5C2C3),
    surface = Color(0xFF002B36),
    onSurface = Color(0xFFB5C2C3),
    surfaceVariant = Color(0xFF073642),
    onSurfaceVariant = Color(0xFF8FA3A6),
    surfaceBright = Color(0xFF0C3F4C),
    surfaceDim = Color(0xFF002B36),
    containerLowest = Color(0xFF002832),
    containerLow = Color(0xFF032F3A),
    container = Color(0xFF073642),
    containerHigh = Color(0xFF0C3D49),
    containerHighest = Color(0xFF114653),
    outline = Color(0xFF586E75),
    outlineVariant = Color(0xFF1A4E59),
    error = Color(0xFFFF7A70),
    onError = Color(0xFF3B0908),
    errorContainer = Color(0xFF5C211E),
    onErrorContainer = Color(0xFFFFDAD6),
    success = Color(0xFFB7C95A)
)

private val GruvboxLight = SurfacePalette(
    isDark = false,
    background = Color(0xFFFBF1C7),
    onBackground = Color(0xFF3C3836),
    surface = Color(0xFFFBF1C7),
    onSurface = Color(0xFF3C3836),
    surfaceVariant = Color(0xFFEBDBB2),
    onSurfaceVariant = Color(0xFF504945),
    surfaceBright = Color(0xFFF9F5D7),
    surfaceDim = Color(0xFFEBDBB2),
    containerLowest = Color(0xFFF9F5D7),
    containerLow = Color(0xFFF2E5BC),
    container = Color(0xFFFBF1C7),
    containerHigh = Color(0xFFEBDBB2),
    containerHighest = Color(0xFFD5C4A1),
    outline = Color(0xFF7C6F64),
    outlineVariant = Color(0xFFD5C4A1),
    error = Color(0xFFCC241D),
    onError = Color(0xFFFBF1C7),
    errorContainer = Color(0xFFF0C2BC),
    onErrorContainer = Color(0xFF4A100C),
    success = Color(0xFF79740E)
)

private val GruvboxDark = SurfacePalette(
    isDark = true,
    background = Color(0xFF282828),
    onBackground = Color(0xFFEBDBB2),
    surface = Color(0xFF282828),
    onSurface = Color(0xFFEBDBB2),
    surfaceVariant = Color(0xFF3C3836),
    onSurfaceVariant = Color(0xFFBDAE93),
    surfaceBright = Color(0xFF3C3836),
    surfaceDim = Color(0xFF1D2021),
    containerLowest = Color(0xFF1D2021),
    containerLow = Color(0xFF242424),
    container = Color(0xFF282828),
    containerHigh = Color(0xFF32302F),
    containerHighest = Color(0xFF3C3836),
    outline = Color(0xFF928374),
    outlineVariant = Color(0xFF504945),
    error = Color(0xFFFB4934),
    onError = Color(0xFF282828),
    errorContainer = Color(0xFF5A1F1A),
    onErrorContainer = Color(0xFFFBF1C7),
    success = Color(0xFFB8BB26)
)

private fun accentColors(accent: AccentPalette): AccentColors = when (accent) {
    AccentPalette.SYSTEM,
    AccentPalette.BLUE -> AccentColors(
        light = Color(0xFF1565C0),
        dark = Color(0xFF8AB4F8),
        solarized = Color(0xFF268BD2),
        gruvbox = Color(0xFF83A598)
    )
    AccentPalette.TEAL -> AccentColors(
        light = Color(0xFF00796B),
        dark = Color(0xFF4DD0E1),
        solarized = Color(0xFF2AA198),
        gruvbox = Color(0xFF8EC07C)
    )
    AccentPalette.GREEN -> AccentColors(
        light = Color(0xFF2E7D32),
        dark = Color(0xFF81C784),
        solarized = Color(0xFF859900),
        gruvbox = Color(0xFFB8BB26)
    )
    AccentPalette.YELLOW -> AccentColors(
        light = Color(0xFF8A6500),
        dark = Color(0xFFF2CC60),
        solarized = Color(0xFFB58900),
        gruvbox = Color(0xFFFABD2F)
    )
    AccentPalette.ORANGE -> AccentColors(
        light = Color(0xFFB84A00),
        dark = Color(0xFFFFB74D),
        solarized = Color(0xFFCB4B16),
        gruvbox = Color(0xFFFE8019)
    )
    AccentPalette.RED -> AccentColors(
        light = Color(0xFFC62828),
        dark = Color(0xFFF28B82),
        solarized = Color(0xFFDC322F),
        gruvbox = Color(0xFFFB4934)
    )
    AccentPalette.MAGENTA -> AccentColors(
        light = Color(0xFFAD1457),
        dark = Color(0xFFF48FB1),
        solarized = Color(0xFFD33682),
        gruvbox = Color(0xFFD3869B)
    )
    AccentPalette.VIOLET -> AccentColors(
        light = Color(0xFF5E35B1),
        dark = Color(0xFFB39DDB),
        solarized = Color(0xFF6C71C4),
        gruvbox = Color(0xFFB16286)
    )
    AccentPalette.GRAY -> AccentColors(
        light = Color(0xFF6E6E6E),
        dark = Color(0xFFBDBDBD),
        solarized = Color(0xFF93A1A1),
        gruvbox = Color(0xFF928374)
    )
    AccentPalette.WHITE -> AccentColors(
        light = Color(0xFFFFFFFF),
        dark = Color(0xFFFFFFFF),
        solarized = Color(0xFFEEE8D5),
        gruvbox = Color(0xFFFBF1C7)
    )
}

fun isSolarizedTheme(theme: AppTheme): Boolean {
    return theme == AppTheme.SOLARIZED_LIGHT || theme == AppTheme.SOLARIZED_DARK
}

fun isGruvboxTheme(theme: AppTheme): Boolean {
    return theme == AppTheme.GRUVBOX_LIGHT || theme == AppTheme.GRUVBOX_DARK
}

fun isDarkAppTheme(theme: AppTheme, systemDark: Boolean): Boolean = when (theme) {
    AppTheme.SYSTEM -> systemDark
    AppTheme.LIGHT, AppTheme.SOLARIZED_LIGHT, AppTheme.GRUVBOX_LIGHT -> false
    AppTheme.DARK, AppTheme.AMOLED, AppTheme.SOLARIZED_DARK, AppTheme.GRUVBOX_DARK -> true
}

private fun contrastRatio(a: Color, b: Color): Float {
    val first = maxOf(a.luminance(), b.luminance()) + 0.05f
    val second = minOf(a.luminance(), b.luminance()) + 0.05f
    return first / second
}

private fun ensureReadableAccent(color: Color, background: Color): Color {
    if (contrastRatio(color, background) >= 4.5f) return color

    val target = if (background.luminance() > 0.5f) Color.Black else Color.White
    var low = 0f
    var high = 1f
    repeat(14) {
        val middle = (low + high) / 2f
        if (contrastRatio(lerp(color, target, middle), background) >= 4.5f) {
            high = middle
        } else {
            low = middle
        }
    }
    return lerp(color, target, high)
}

fun previewAccentColor(
    theme: AppTheme,
    accent: AccentPalette,
    systemDark: Boolean,
    dynamicPrimary: Color? = null
): Color {
    val colors = accentColors(if (accent == AccentPalette.SYSTEM) AccentPalette.BLUE else accent)
    val base = when {
        accent == AccentPalette.SYSTEM &&
            !isSolarizedTheme(theme) &&
            !isGruvboxTheme(theme) &&
            dynamicPrimary != null -> dynamicPrimary
        isSolarizedTheme(theme) -> colors.solarized
        isGruvboxTheme(theme) -> colors.gruvbox
        isDarkAppTheme(theme, systemDark) -> colors.dark
        else -> colors.light
    }
    return ensureReadableAccent(
        color = base,
        background = paletteFor(theme, systemDark).background
    )
}

private fun adjustTextContrast(
    color: Color,
    background: Color,
    contrast: TextContrast
): Color {
    val blend = contrast.blend
    return when {
        blend < 0f -> lerp(color, background, (-blend).coerceIn(0f, 0.5f))
        blend > 0f -> {
            val target = if (background.luminance() > 0.5f) Color.Black else Color.White
            lerp(color, target, blend.coerceIn(0f, 0.8f))
        }
        else -> color
    }
}

private fun paletteFor(theme: AppTheme, systemDark: Boolean): SurfacePalette = when (theme) {
    AppTheme.SYSTEM -> if (systemDark) RegularDark else RegularLight
    AppTheme.LIGHT -> RegularLight
    AppTheme.DARK -> RegularDark
    AppTheme.AMOLED -> Amoled
    AppTheme.SOLARIZED_LIGHT -> SolarizedLight
    AppTheme.SOLARIZED_DARK -> SolarizedDark
    AppTheme.GRUVBOX_LIGHT -> GruvboxLight
    AppTheme.GRUVBOX_DARK -> GruvboxDark
}

private fun contentColorFor(background: Color, theme: AppTheme): Color {
    val lightContent = when {
        isSolarizedTheme(theme) -> Color(0xFFFDF6E3)
        isGruvboxTheme(theme) -> Color(0xFFEBDBB2)
        else -> Color.White
    }
    val darkContent = when {
        isSolarizedTheme(theme) -> Color(0xFF002B36)
        isGruvboxTheme(theme) -> Color(0xFF282828)
        else -> Color(0xFF101214)
    }
    return if (background.luminance() > 0.22f) darkContent else lightContent
}

fun appColorScheme(
    theme: AppTheme,
    accent: AccentPalette,
    systemDark: Boolean,
    contrast: TextContrast = TextContrast.NORMAL,
    dynamicBase: ColorScheme? = null
): ColorScheme {
    val palette = paletteFor(theme, systemDark)
    val onBackground = adjustTextContrast(palette.onBackground, palette.background, contrast)
    val onSurface = adjustTextContrast(palette.onSurface, palette.surface, contrast)
    val onSurfaceVariant = adjustTextContrast(palette.onSurfaceVariant, palette.surface, contrast)
    val solarized = isSolarizedTheme(theme)
    val gruvbox = isGruvboxTheme(theme)
    val resolvedAccent = if (accent == AccentPalette.SYSTEM) AccentPalette.BLUE else accent
    val accents = accentColors(resolvedAccent)
    val usesDynamic = accent == AccentPalette.SYSTEM &&
        !solarized &&
        !gruvbox &&
        dynamicBase != null

    val primary = ensureReadableAccent(
        color = when {
            usesDynamic -> dynamicBase.primary
            solarized -> accents.solarized
            gruvbox -> accents.gruvbox
            palette.isDark -> accents.dark
            else -> accents.light
        },
        background = palette.background
    )
    val onPrimary = contentColorFor(primary, theme)
    val primaryContainer = lerp(
        palette.surface,
        primary,
        if (palette.isDark) 0.26f else 0.14f
    )
    val onPrimaryContainer = lerp(
        primary,
        palette.onSurface,
        if (palette.isDark) 0.62f else 0.36f
    )

    val secondary = if (usesDynamic) {
        dynamicBase.secondary
    } else {
        lerp(
            primary,
            palette.onSurface,
            if (palette.isDark) 0.28f else 0.38f
        )
    }
    val onSecondary = contentColorFor(secondary, theme)
    val secondaryContainer = lerp(
        palette.surface,
        secondary,
        if (palette.isDark) 0.24f else 0.14f
    )
    val onSecondaryContainer = onPrimaryContainer

    val tertiary = when {
        usesDynamic -> dynamicBase.tertiary
        solarized && palette.isDark -> Color(0xFFF48FB1)
        solarized -> Color(0xFFD33682)
        gruvbox && palette.isDark -> Color(0xFFD3869B)
        gruvbox -> Color(0xFFB16286)
        palette.isDark -> Color(0xFFE3B8C5)
        else -> Color(0xFF7D5260)
    }
    val onTertiary = contentColorFor(tertiary, theme)
    val tertiaryContainer = lerp(
        palette.surface,
        tertiary,
        if (palette.isDark) 0.24f else 0.14f
    )
    val onTertiaryContainer = lerp(
        tertiary,
        palette.onSurface,
        if (palette.isDark) 0.64f else 0.36f
    )

    val inversePrimary = when {
        solarized -> accents.solarized
        gruvbox -> accents.gruvbox
        palette.isDark -> accents.light
        else -> accents.dark
    }
    val inverseSurface = if (palette.isDark) Color(0xFFE9EAEC) else Color(0xFF2A2D31)
    val inverseOnSurface = if (palette.isDark) Color(0xFF1A1C1E) else Color(0xFFF1F2F4)

    val base = if (palette.isDark) darkColorScheme() else lightColorScheme()

    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        inversePrimary = inversePrimary,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        background = palette.background,
        onBackground = onBackground,
        surface = palette.surface,
        onSurface = onSurface,
        surfaceVariant = palette.surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceTint = primary,
        inverseSurface = inverseSurface,
        inverseOnSurface = inverseOnSurface,
        error = palette.error,
        onError = palette.onError,
        errorContainer = palette.errorContainer,
        onErrorContainer = palette.onErrorContainer,
        outline = palette.outline,
        outlineVariant = palette.outlineVariant,
        scrim = Color.Black,
        surfaceBright = palette.surfaceBright,
        surfaceDim = palette.surfaceDim,
        surfaceContainer = palette.container,
        surfaceContainerHigh = palette.containerHigh,
        surfaceContainerHighest = palette.containerHighest,
        surfaceContainerLow = palette.containerLow,
        surfaceContainerLowest = palette.containerLowest
    )
}

fun successColorFor(theme: AppTheme, systemDark: Boolean): Color {
    return paletteFor(theme, systemDark).success
}
