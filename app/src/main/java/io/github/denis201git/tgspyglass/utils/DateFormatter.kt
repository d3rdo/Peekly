package io.github.denis201git.tgspyglass.utils

import io.github.denis201git.tgspyglass.ui.theme.TimeFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

private val formatterCache = java.util.concurrent.ConcurrentHashMap<Pair<String, Locale>, DateTimeFormatter>()

private fun cachedFormatter(pattern: String, locale: Locale): DateTimeFormatter =
    formatterCache.getOrPut(pattern to locale) {
        DateTimeFormatter.ofPattern(pattern, locale)
    }

private fun parseDate(date: String): ZonedDateTime? {
    if (date.isBlank()) return null
    return try {
        Instant.parse(date).atZone(ZoneId.systemDefault())
    } catch (_: Exception) {
        null
    }
}

private fun languageOf(locale: Locale): String = locale.language.lowercase()

private fun shortDatePattern(
    sameYear: Boolean,
    locale: Locale
): String = when (languageOf(locale)) {
    "ru" -> if (sameYear) "d MMM" else "d MMM yyyy"
    "ja" -> if (sameYear) "M月d日" else "yyyy年M月d日"
    else -> if (sameYear) "MMM d" else "MMM d, yyyy"
}

private fun numericDatePattern(locale: Locale): String = when (languageOf(locale)) {
    "ru" -> "dd.MM.yyyy"
    "ja" -> "yyyy/MM/dd"
    else -> "MM/dd/yyyy"
}

private fun formatShortDateInternal(
    dateTime: ZonedDateTime,
    currentYear: Int,
    locale: Locale
): String {
    val formattingLocale = when (languageOf(locale)) {
        "ru" -> Locale.forLanguageTag("ru")
        "ja" -> Locale.JAPANESE
        else -> Locale.ENGLISH
    }
    val pattern = shortDatePattern(
        sameYear = dateTime.year == currentYear,
        locale = formattingLocale
    )
    return cachedFormatter(pattern, formattingLocale).format(dateTime)
}

private fun formatTimeInternal(
    dateTime: ZonedDateTime,
    locale: Locale,
    timeFormat: TimeFormat
): String {
    val hour = dateTime.hour
    val minute = dateTime.minute.toString().padStart(2, '0')

    if (timeFormat == TimeFormat.HOUR_24) {
        return "${hour.toString().padStart(2, '0')}:$minute"
    }

    val hour12 = if (hour % 12 == 0) 12 else hour % 12
    return when (languageOf(locale)) {
        "ja" -> "${if (hour < 12) "午前" else "午後"}$hour12:$minute"
        else -> "$hour12:$minute ${if (hour < 12) "AM" else "PM"}"
    }
}

private fun joinDateTime(
    date: String,
    time: String,
    locale: Locale
): String = if (languageOf(locale) == "ja") {
    "$date $time"
} else {
    "$date, $time"
}

fun formatShortDate(
    date: String,
    locale: Locale = Locale.ENGLISH
): String {
    val dateTime = parseDate(date) ?: return date
    return formatShortDateInternal(
        dateTime = dateTime,
        currentYear = LocalDate.now().year,
        locale = locale
    )
}

fun formatNumericDate(
    date: String,
    locale: Locale = Locale.ENGLISH
): String {
    val dateTime = parseDate(date) ?: return date
    return cachedFormatter(numericDatePattern(locale), locale).format(dateTime)
}

/**
 * Compact relative date for update timestamps:
 * today -> time, yesterday -> Yesterday, older -> localized date.
 */
fun formatRelativeDate(
    date: String,
    yesterdayLabel: String = "Yesterday",
    locale: Locale = Locale.ENGLISH,
    timeFormat: TimeFormat = TimeFormat.HOUR_24
): String {
    val dateTime = parseDate(date) ?: return date
    val today = LocalDate.now(ZoneId.systemDefault())
    val daysAgo = ChronoUnit.DAYS.between(dateTime.toLocalDate(), today)

    return when (daysAgo) {
        0L -> formatTimeInternal(dateTime, locale, timeFormat)
        1L -> yesterdayLabel
        else -> formatShortDateInternal(dateTime, today.year, locale)
    }
}

/**
 * Localized date and time for the last channel publication.
 */
fun formatPostDateTime(
    date: String,
    locale: Locale = Locale.ENGLISH,
    timeFormat: TimeFormat = TimeFormat.HOUR_24
): String {
    val dateTime = parseDate(date) ?: return date
    val today = LocalDate.now(ZoneId.systemDefault())
    val dateText = formatShortDateInternal(dateTime, today.year, locale)
    val timeText = formatTimeInternal(dateTime, locale, timeFormat)
    return joinDateTime(dateText, timeText, locale)
}

/**
 * Message metadata:
 * today -> time, yesterday -> Yesterday + time, older -> localized date + time.
 */
fun formatMessageDate(
    date: String,
    yesterdayLabel: String = "Yesterday",
    locale: Locale = Locale.ENGLISH,
    timeFormat: TimeFormat = TimeFormat.HOUR_24
): String {
    val dateTime = parseDate(date) ?: return date
    val today = LocalDate.now(ZoneId.systemDefault())
    val daysAgo = ChronoUnit.DAYS.between(dateTime.toLocalDate(), today)
    val timeText = formatTimeInternal(dateTime, locale, timeFormat)

    return when (daysAgo) {
        0L -> timeText
        1L -> joinDateTime(yesterdayLabel, timeText, locale)
        else -> joinDateTime(
            formatShortDateInternal(dateTime, today.year, locale),
            timeText,
            locale
        )
    }
}

/**
 * Single-line metadata used by compact channel cards:
 * "<last post date/time> Updated: <relative update value>".
 */
fun formatCompactChannelMetadata(
    lastPostAt: String,
    refreshedAt: String,
    lastUpdatedLabel: String
): String {
    val parts = buildList {
        if (lastPostAt.isNotBlank()) {
            add(lastPostAt)
        }
        if (refreshedAt.isNotBlank()) {
            add("$lastUpdatedLabel: $refreshedAt")
        }
    }
    return parts.joinToString(" ")
}

fun currentIsoTimestamp(): String {
    return Instant.now().toString()
}

fun formatCurrentTime(
    locale: Locale = Locale.ENGLISH,
    timeFormat: TimeFormat = TimeFormat.HOUR_24
): String {
    return try {
        val dateTime = java.time.LocalDateTime.now()
            .atZone(ZoneId.systemDefault())
        formatTimeInternal(dateTime, locale, timeFormat)
    } catch (_: Exception) {
        ""
    }
}
