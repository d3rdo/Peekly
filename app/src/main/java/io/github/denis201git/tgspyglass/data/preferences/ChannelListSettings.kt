package io.github.denis201git.tgspyglass.data.preferences

const val KEY_COMPACT_CHANNEL_CARDS = "compact_channel_cards"
const val KEY_SHOW_CHANNEL_AVATARS = "show_channel_avatars"
const val KEY_FONT_SCALE_PERCENT = "font_scale_percent"
const val KEY_ALL_FOLDER_ORDER = "all_folder_order"

const val DEFAULT_COMPACT_CHANNEL_CARDS = true
const val DEFAULT_SHOW_CHANNEL_AVATARS = true
const val DEFAULT_FONT_SCALE_PERCENT = 100
const val MIN_FONT_SCALE_PERCENT = 75
const val MAX_FONT_SCALE_PERCENT = 150
const val DEFAULT_ALL_FOLDER_ORDER = 0

fun resolveBooleanPreference(
    value: Boolean?,
    defaultValue: Boolean
): Boolean = value ?: defaultValue

fun resolveFontScalePercent(value: Int?): Int =
    (value ?: DEFAULT_FONT_SCALE_PERCENT)
        .coerceIn(MIN_FONT_SCALE_PERCENT, MAX_FONT_SCALE_PERCENT)

fun resolveAllFolderOrder(value: Int?): Int =
    (value ?: DEFAULT_ALL_FOLDER_ORDER).coerceAtLeast(0)
