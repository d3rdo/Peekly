package io.github.denis201git.tgspyglass.ui.theme

enum class AppTheme {
    SYSTEM,
    LIGHT,
    DARK,
    AMOLED,
    SOLARIZED_LIGHT,
    SOLARIZED_DARK,
    GRUVBOX_LIGHT,
    GRUVBOX_DARK
}

enum class AccentPalette {
    SYSTEM,
    BLUE,
    TEAL,
    GREEN,
    YELLOW,
    ORANGE,
    RED,
    MAGENTA,
    VIOLET,
    GRAY,
    WHITE
}

enum class AppFont {
    SYSTEM,
    PT_MONO,
    DROID_SANS_MONO,
    INTER,
    GOOGLE_SANS,
    CUSTOM
}

enum class TextContrast(val blend: Float) {
    LOW(-0.28f),
    NORMAL(0f),
    HIGH(0.35f),
    MAXIMUM(0.65f)
}

enum class DividerShape {
    STRAIGHT,
    WAVY
}

enum class TextAlignmentOption {
    LEFT,
    RIGHT,
    CENTER,
    JUSTIFY
}

enum class TimeFormat {
    HOUR_24,
    HOUR_12
}
