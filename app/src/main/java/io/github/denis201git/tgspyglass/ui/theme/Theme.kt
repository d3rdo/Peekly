package io.github.denis201git.tgspyglass.ui.theme

import android.app.Activity
import android.graphics.drawable.ColorDrawable
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import java.io.File

@Immutable
data class AppExtraColors(
    val success: Color,
    val mediaScrim: Color,
    val onMedia: Color
)

val LocalAppExtraColors = staticCompositionLocalOf {
    AppExtraColors(
        success = Color(0xFF2E7D32),
        mediaScrim = Color.Black,
        onMedia = Color.White
    )
}

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

internal fun interpolateScheme(
    start: ColorScheme,
    end: ColorScheme,
    fraction: Float
): ColorScheme {
    if (fraction >= 1f) return end
    if (fraction <= 0f) return start

    fun mix(first: Color, second: Color): Color = lerp(first, second, fraction)

    return end.copy(
        primary = mix(start.primary, end.primary),
        onPrimary = mix(start.onPrimary, end.onPrimary),
        primaryContainer = mix(start.primaryContainer, end.primaryContainer),
        onPrimaryContainer = mix(start.onPrimaryContainer, end.onPrimaryContainer),
        inversePrimary = mix(start.inversePrimary, end.inversePrimary),
        secondary = mix(start.secondary, end.secondary),
        onSecondary = mix(start.onSecondary, end.onSecondary),
        secondaryContainer = mix(start.secondaryContainer, end.secondaryContainer),
        onSecondaryContainer = mix(start.onSecondaryContainer, end.onSecondaryContainer),
        tertiary = mix(start.tertiary, end.tertiary),
        onTertiary = mix(start.onTertiary, end.onTertiary),
        tertiaryContainer = mix(start.tertiaryContainer, end.tertiaryContainer),
        onTertiaryContainer = mix(start.onTertiaryContainer, end.onTertiaryContainer),
        background = mix(start.background, end.background),
        onBackground = mix(start.onBackground, end.onBackground),
        surface = mix(start.surface, end.surface),
        onSurface = mix(start.onSurface, end.onSurface),
        surfaceVariant = mix(start.surfaceVariant, end.surfaceVariant),
        onSurfaceVariant = mix(start.onSurfaceVariant, end.onSurfaceVariant),
        surfaceTint = mix(start.surfaceTint, end.surfaceTint),
        inverseSurface = mix(start.inverseSurface, end.inverseSurface),
        inverseOnSurface = mix(start.inverseOnSurface, end.inverseOnSurface),
        error = mix(start.error, end.error),
        onError = mix(start.onError, end.onError),
        errorContainer = mix(start.errorContainer, end.errorContainer),
        onErrorContainer = mix(start.onErrorContainer, end.onErrorContainer),
        outline = mix(start.outline, end.outline),
        outlineVariant = mix(start.outlineVariant, end.outlineVariant),
        scrim = mix(start.scrim, end.scrim),
        surfaceBright = mix(start.surfaceBright, end.surfaceBright),
        surfaceDim = mix(start.surfaceDim, end.surfaceDim),
        surfaceContainer = mix(start.surfaceContainer, end.surfaceContainer),
        surfaceContainerHigh = mix(start.surfaceContainerHigh, end.surfaceContainerHigh),
        surfaceContainerHighest = mix(start.surfaceContainerHighest, end.surfaceContainerHighest),
        surfaceContainerLow = mix(start.surfaceContainerLow, end.surfaceContainerLow),
        surfaceContainerLowest = mix(start.surfaceContainerLowest, end.surfaceContainerLowest)
    )
}

private fun ColorScheme.signature(): List<Color> = listOf(
    primary,
    onPrimary,
    primaryContainer,
    onPrimaryContainer,
    inversePrimary,
    secondary,
    onSecondary,
    secondaryContainer,
    onSecondaryContainer,
    tertiary,
    onTertiary,
    tertiaryContainer,
    onTertiaryContainer,
    background,
    onBackground,
    surface,
    onSurface,
    surfaceVariant,
    onSurfaceVariant,
    surfaceTint,
    inverseSurface,
    inverseOnSurface,
    error,
    onError,
    errorContainer,
    onErrorContainer,
    outline,
    outlineVariant,
    scrim,
    surfaceBright,
    surfaceDim,
    surfaceContainer,
    surfaceContainerHigh,
    surfaceContainerHighest,
    surfaceContainerLow,
    surfaceContainerLowest
)

private data class AnimatedThemeColors(
    val scheme: ColorScheme,
    val success: Color
)

private const val THEME_ANIMATION_DURATION_MS = 240

private class SystemBarState {
    var initialized = false
    var useDarkIcons: Boolean? = null
    var backgroundArgb: Int = 0
}

@Composable
private fun animateThemeColors(
    targetScheme: ColorScheme,
    targetSuccess: Color
): AnimatedThemeColors {
    // ColorScheme does not implement structural equality, and appColorScheme()
    // produces a fresh instance on every recomposition. Using the color
    // signature as the animation key avoids restarting on every frame, while
    // a single Animatable drives the whole scene (background, cards, TopAppBar,
    // dialogs and system bars) so everything transitions in sync.
    val targetSignature = remember(targetScheme, targetSuccess) {
        targetScheme.signature() + targetSuccess
    }
    var fromScheme by remember { mutableStateOf(targetScheme) }
    var toScheme by remember { mutableStateOf(targetScheme) }
    var fromSuccess by remember { mutableStateOf(targetSuccess) }
    var toSuccess by remember { mutableStateOf(targetSuccess) }
    val progress = remember { Animatable(1f) }

    LaunchedEffect(targetSignature) {
        if (toScheme.signature() == targetScheme.signature() &&
            toSuccess == targetSuccess
        ) {
            return@LaunchedEffect
        }

        val currentProgress = progress.value
        fromScheme = if (currentProgress >= 0.999f) {
            toScheme
        } else {
            interpolateScheme(fromScheme, toScheme, currentProgress)
        }
        fromSuccess = if (currentProgress >= 0.999f) {
            toSuccess
        } else {
            lerp(fromSuccess, toSuccess, currentProgress)
        }
        toScheme = targetScheme
        toSuccess = targetSuccess
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = THEME_ANIMATION_DURATION_MS,
                easing = FastOutSlowInEasing
            )
        )
    }

    val fraction = progress.value.coerceIn(0f, 1f)
    return AnimatedThemeColors(
        scheme = interpolateScheme(fromScheme, toScheme, fraction),
        success = lerp(fromSuccess, toSuccess, fraction)
    )
}

@Composable
private fun systemDynamicScheme(
    appTheme: AppTheme,
    accent: AccentPalette,
    systemDark: Boolean
): ColorScheme? {
    if (accent != AccentPalette.SYSTEM ||
        isSolarizedTheme(appTheme) ||
        isGruvboxTheme(appTheme) ||
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S
    ) {
        return null
    }

    val context = LocalContext.current
    val dark = isDarkAppTheme(appTheme, systemDark)
    return remember(appTheme, accent, systemDark) {
        if (dark) {
            dynamicDarkColorScheme(context)
        } else {
            dynamicLightColorScheme(context)
        }
    }
}

@Composable
fun TGParserTheme(
    appTheme: AppTheme = AppTheme.SYSTEM,
    accent: AccentPalette = AccentPalette.SYSTEM,
    font: AppFont = AppFont.SYSTEM,
    textContrast: TextContrast = TextContrast.NORMAL,
    customFontFile: File? = null,
    fontScale: Float = 1f,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val dynamicScheme = systemDynamicScheme(appTheme, accent, systemDark)
    val targetScheme = remember(appTheme, accent, systemDark, textContrast, dynamicScheme) {
        appColorScheme(
            theme = appTheme,
            accent = accent,
            systemDark = systemDark,
            contrast = textContrast,
            dynamicBase = dynamicScheme
        )
    }
    val targetSuccess = remember(appTheme, systemDark) {
        successColorFor(appTheme, systemDark)
    }
    val animatedColors = animateThemeColors(
        targetScheme = targetScheme,
        targetSuccess = targetSuccess
    )
    val colorScheme = animatedColors.scheme
    val typography = remember(font, customFontFile, fontScale) {
        appTypography(font, customFontFile, fontScale)
    }
    val extraColors = AppExtraColors(
        success = animatedColors.success,
        mediaScrim = Color.Black,
        onMedia = Color.White
    )

    val view = LocalView.current
    val window = (view.context as? Activity)?.window

    // Keep the native window background in sync with the target theme so
    // navigation transitions and dialogs never reveal a stale (e.g. white)
    // backdrop in dark/AMOLED themes.
    val targetBackground = targetScheme.background
    LaunchedEffect(targetBackground) {
        window?.setBackgroundDrawable(ColorDrawable(targetBackground.toArgb()))
    }

    val background = colorScheme.background
    val backgroundArgb = background.toArgb()
    val useDarkIcons = background.luminance() > 0.5f
    val systemBarState = remember { SystemBarState() }

    SideEffect {
        val activityWindow = window ?: return@SideEffect
        if (!systemBarState.initialized) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                activityWindow.isNavigationBarContrastEnforced = false
            }
            systemBarState.initialized = true
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            systemBarState.backgroundArgb != backgroundArgb
        ) {
            // Pre-API 29 devices paint a window scrim on system bars; keep it
            // in lockstep with the animated theme background.
            @Suppress("DEPRECATION")
            activityWindow.statusBarColor = backgroundArgb
            @Suppress("DEPRECATION")
            activityWindow.navigationBarColor = backgroundArgb
            systemBarState.backgroundArgb = backgroundArgb
        }
        if (systemBarState.useDarkIcons != useDarkIcons) {
            val controller = WindowCompat.getInsetsController(activityWindow, view)
            controller.isAppearanceLightStatusBars = useDarkIcons
            controller.isAppearanceLightNavigationBars = useDarkIcons
            systemBarState.useDarkIcons = useDarkIcons
        }
    }

    CompositionLocalProvider(LocalAppExtraColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = AppShapes,
            content = content
        )
    }
}
