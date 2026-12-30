package io.github.denis201git.tgspyglass.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import io.github.denis201git.tgspyglass.R
import java.io.File

fun fontFamilyFor(
    font: AppFont,
    customFontFile: File? = null
): FontFamily = when (font) {
    AppFont.SYSTEM -> FontFamily.Default
    AppFont.PT_MONO -> FontFamily(Font(R.font.pt_mono, FontWeight.Normal, FontStyle.Normal))
    AppFont.DROID_SANS_MONO -> FontFamily(Font(R.font.droid_sans_mono, FontWeight.Normal, FontStyle.Normal))
    AppFont.INTER -> FontFamily(Font(R.font.inter, FontWeight.Normal, FontStyle.Normal))
    AppFont.GOOGLE_SANS -> FontFamily(Font(R.font.google_sans, FontWeight.Normal, FontStyle.Normal))
    AppFont.CUSTOM -> fontFamilyForFile(customFontFile)
}

fun fontFamilyForFile(file: File?): FontFamily {
    if (file == null || !file.exists() || !file.isFile) {
        return FontFamily.Default
    }

    return runCatching {
        FontFamily(
            Font(
                file = file,
                weight = FontWeight.Normal,
                style = FontStyle.Normal
            )
        )
    }.getOrDefault(FontFamily.Default)
}

fun appTypography(
    font: AppFont,
    customFontFile: File? = null,
    fontScale: Float = 1f
): Typography {
    val family = fontFamilyFor(font, customFontFile)
    val base = Typography()

    val typography = Typography(
        displayLarge = base.displayLarge.withFont(family),
        displayMedium = base.displayMedium.withFont(family),
        displaySmall = base.displaySmall.withFont(family),
        headlineLarge = base.headlineLarge.withFont(family),
        headlineMedium = base.headlineMedium.withFont(family),
        headlineSmall = base.headlineSmall.withFont(family),
        titleLarge = base.titleLarge.withFont(family),
        titleMedium = base.titleMedium.withFont(family, FontWeight.SemiBold),
        titleSmall = base.titleSmall.withFont(family, FontWeight.Medium),
        bodyLarge = base.bodyLarge.withFont(family).copy(
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.1.sp
        ),
        bodyMedium = base.bodyMedium.withFont(family).copy(
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.1.sp
        ),
        bodySmall = base.bodySmall.withFont(family).copy(
            fontSize = 12.sp,
            lineHeight = 17.sp,
            letterSpacing = 0.1.sp
        ),
        labelLarge = base.labelLarge.withFont(family, FontWeight.Medium),
        labelMedium = base.labelMedium.withFont(family, FontWeight.Medium),
        labelSmall = base.labelSmall.withFont(family, FontWeight.Medium).copy(
            fontSize = 11.sp,
            lineHeight = 15.sp,
            letterSpacing = 0.2.sp
        )
    )
    return if (fontScale == 1f) {
        typography
    } else {
        typography.scaled(fontScale.coerceIn(0.7f, 1.6f))
    }
}

private fun Typography.scaled(scale: Float): Typography {
    fun TextStyle.scaleStyle(): TextStyle = copy(
        fontSize = if (fontSize != TextUnit.Unspecified) {
            fontSize * scale
        } else {
            fontSize
        },
        lineHeight = if (lineHeight != TextUnit.Unspecified) {
            lineHeight * scale
        } else {
            lineHeight
        }
    )

    return Typography(
        displayLarge = displayLarge.scaleStyle(),
        displayMedium = displayMedium.scaleStyle(),
        displaySmall = displaySmall.scaleStyle(),
        headlineLarge = headlineLarge.scaleStyle(),
        headlineMedium = headlineMedium.scaleStyle(),
        headlineSmall = headlineSmall.scaleStyle(),
        titleLarge = titleLarge.scaleStyle(),
        titleMedium = titleMedium.scaleStyle(),
        titleSmall = titleSmall.scaleStyle(),
        bodyLarge = bodyLarge.scaleStyle(),
        bodyMedium = bodyMedium.scaleStyle(),
        bodySmall = bodySmall.scaleStyle(),
        labelLarge = labelLarge.scaleStyle(),
        labelMedium = labelMedium.scaleStyle(),
        labelSmall = labelSmall.scaleStyle()
    )
}

private fun TextStyle.withFont(
    family: FontFamily,
    weight: FontWeight = fontWeight ?: FontWeight.Normal
): TextStyle = copy(
    fontFamily = family,
    fontWeight = weight
)
