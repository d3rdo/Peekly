package io.github.denis201git.tgspyglass.utils

import io.github.denis201git.tgspyglass.ui.theme.TimeFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.Locale

class DateFormatterTest {

    private val en = Locale.ENGLISH
    private val ru = Locale.forLanguageTag("ru")
    private val ja = Locale.JAPANESE

    private fun iso(value: LocalDateTime): String {
        return value.atZone(ZoneId.systemDefault()).toInstant().toString()
    }

    @Test
    fun shortDatesAreLocalizedForCurrentYear() {
        val currentYear = LocalDate.now().year
        val date = iso(LocalDateTime.of(currentYear, 12, 27, 19, 46))

        assertEquals("Dec 27", formatShortDate(date, en))
        assertEquals("27 дек.", formatShortDate(date, ru))
        assertEquals("12月27日", formatShortDate(date, ja))
    }

    @Test
    fun shortDatesIncludeYearForAnotherYear() {
        val previousYear = LocalDate.now().year - 1
        val date = iso(LocalDateTime.of(previousYear, 12, 27, 19, 46))

        assertEquals("Dec 27, $previousYear", formatShortDate(date, en))
        assertEquals("27 дек. $previousYear", formatShortDate(date, ru))
        assertEquals("${previousYear}年12月27日", formatShortDate(date, ja))
    }

    @Test
    fun numericDatesFollowLocaleOrder() {
        val date = iso(LocalDateTime.of(2026, 12, 27, 19, 46))

        assertEquals("12/27/2026", formatNumericDate(date, en))
        assertEquals("27.12.2026", formatNumericDate(date, ru))
        assertEquals("2026/12/27", formatNumericDate(date, ja))
    }

    @Test
    fun timeFormatsRespect24And12HourSetting() {
        val today = LocalDate.now()

        assertEquals(
            "19:46",
            formatMessageDate(iso(today.atTime(19, 46)), "Yesterday", en, TimeFormat.HOUR_24)
        )
        assertEquals(
            "7:46 PM",
            formatMessageDate(iso(today.atTime(19, 46)), "Yesterday", en, TimeFormat.HOUR_12)
        )
        assertEquals(
            "7:46 PM",
            formatMessageDate(iso(today.atTime(19, 46)), "Вчера", ru, TimeFormat.HOUR_12)
        )
        assertEquals(
            "19:46",
            formatMessageDate(iso(today.atTime(19, 46)), "昨日", ja, TimeFormat.HOUR_24)
        )
        assertEquals(
            "午後7:46",
            formatMessageDate(iso(today.atTime(19, 46)), "昨日", ja, TimeFormat.HOUR_12)
        )

        assertEquals(
            "00:05",
            formatMessageDate(iso(today.atTime(0, 5)), "Yesterday", en, TimeFormat.HOUR_24)
        )
        assertEquals(
            "12:05 AM",
            formatMessageDate(iso(today.atTime(0, 5)), "Yesterday", en, TimeFormat.HOUR_12)
        )
        assertEquals(
            "午前12:05",
            formatMessageDate(iso(today.atTime(0, 5)), "昨日", ja, TimeFormat.HOUR_12)
        )
        assertEquals(
            "12:05 PM",
            formatMessageDate(iso(today.atTime(12, 5)), "Yesterday", en, TimeFormat.HOUR_12)
        )
    }

    @Test
    fun messageDateTodayShowsOnlyTime() {
        val today = LocalDate.now()
        val todayAt = iso(today.atTime(19, 46))

        assertEquals("19:46", formatMessageDate(todayAt, "Yesterday", en, TimeFormat.HOUR_24))
        assertEquals("7:46 PM", formatMessageDate(todayAt, "Yesterday", en, TimeFormat.HOUR_12))
    }

    @Test
    fun messageDateYesterdayShowsLocalizedYesterdayAndTime() {
        val yesterday = LocalDate.now().minusDays(1).atTime(19, 46)
        val isoYesterday = iso(yesterday)

        assertEquals(
            "Yesterday, 19:46",
            formatMessageDate(isoYesterday, "Yesterday", en, TimeFormat.HOUR_24)
        )
        assertEquals(
            "Вчера, 19:46",
            formatMessageDate(isoYesterday, "Вчера", ru, TimeFormat.HOUR_24)
        )
        assertEquals(
            "昨日 19:46",
            formatMessageDate(isoYesterday, "昨日", ja, TimeFormat.HOUR_24)
        )
        assertEquals(
            "Yesterday, 7:46 PM",
            formatMessageDate(isoYesterday, "Yesterday", en, TimeFormat.HOUR_12)
        )
        assertEquals(
            "昨日 午後7:46",
            formatMessageDate(isoYesterday, "昨日", ja, TimeFormat.HOUR_12)
        )
    }

    @Test
    fun postDateTimeAlwaysShowsLocalizedDateAndTime() {
        val currentYear = LocalDate.now().year
        val date = iso(LocalDateTime.of(currentYear, 12, 27, 19, 46))

        assertEquals("Dec 27, 19:46", formatPostDateTime(date, en, TimeFormat.HOUR_24))
        assertEquals("Dec 27, 7:46 PM", formatPostDateTime(date, en, TimeFormat.HOUR_12))
        assertEquals("27 дек., 19:46", formatPostDateTime(date, ru, TimeFormat.HOUR_24))
        assertEquals("27 дек., 7:46 PM", formatPostDateTime(date, ru, TimeFormat.HOUR_12))
        assertEquals("12月27日 19:46", formatPostDateTime(date, ja, TimeFormat.HOUR_24))
        assertEquals("12月27日 午後7:46", formatPostDateTime(date, ja, TimeFormat.HOUR_12))

        val previousYear = currentYear - 1
        val olderDate = iso(LocalDateTime.of(previousYear, 12, 27, 19, 46))
        assertEquals(
            "Dec 27, $previousYear, 19:46",
            formatPostDateTime(olderDate, en, TimeFormat.HOUR_24)
        )
        assertEquals(
            "27 дек. $previousYear, 19:46",
            formatPostDateTime(olderDate, ru, TimeFormat.HOUR_24)
        )
        assertEquals(
            "${previousYear}年12月27日 19:46",
            formatPostDateTime(olderDate, ja, TimeFormat.HOUR_24)
        )
    }

    @Test
    fun messageDateOlderThanYesterdayShowsLocalizedDateAndTime() {
        val previousYear = LocalDate.now().year - 1
        val older = iso(LocalDateTime.of(previousYear, 12, 27, 19, 46))

        assertEquals(
            "Dec 27, $previousYear, 19:46",
            formatMessageDate(older, "Yesterday", en, TimeFormat.HOUR_24)
        )
        assertEquals(
            "Dec 27, $previousYear, 7:46 PM",
            formatMessageDate(older, "Yesterday", en, TimeFormat.HOUR_12)
        )
        assertEquals(
            "27 дек. $previousYear, 19:46",
            formatMessageDate(older, "Вчера", ru, TimeFormat.HOUR_24)
        )
        assertEquals(
            "${previousYear}年12月27日 19:46",
            formatMessageDate(older, "昨日", ja, TimeFormat.HOUR_24)
        )
        assertEquals(
            "${previousYear}年12月27日 午後7:46",
            formatMessageDate(older, "昨日", ja, TimeFormat.HOUR_12)
        )
    }

    @Test
    fun compactChannelMetadataCombinesLastPostAndLastUpdatedWithMiddleDot() {
        val today = LocalDate.now()
        val lastPost = iso(today.minusDays(2).atTime(18, 21))
        val refreshedToday = iso(today.atTime(18, 30))

        val lastPostText = formatPostDateTime(lastPost, en, TimeFormat.HOUR_24)
        val refreshedText = formatRelativeDate(
            refreshedToday,
            "Yesterday",
            en,
            TimeFormat.HOUR_24
        )
        assertEquals(
            "$lastPostText Updated: 18:30",
            formatCompactChannelMetadata(
                lastPostAt = lastPostText,
                refreshedAt = refreshedText,
                lastUpdatedLabel = "Updated"
            )
        )
    }

    @Test
    fun compactChannelMetadataUsesLocalizedYesterdayAndOlderDates() {
        val today = LocalDate.now()
        val lastPostText = formatPostDateTime(
            iso(today.minusDays(5).atTime(18, 21)),
            ru,
            TimeFormat.HOUR_24
        )
        val yesterday = iso(today.minusDays(1).atTime(19, 46))

        assertEquals(
            "$lastPostText Обновлено: Вчера",
            formatCompactChannelMetadata(
                lastPostAt = lastPostText,
                refreshedAt = formatRelativeDate(yesterday, "Вчера", ru, TimeFormat.HOUR_24),
                lastUpdatedLabel = "Обновлено"
            )
        )

        val older = iso(LocalDateTime.of(today.year - 1, 12, 27, 10, 0))
        val japaneseOlder = formatRelativeDate(older, "昨日", ja, TimeFormat.HOUR_24)
        assertEquals(
            "12月27日 18:21 更新: $japaneseOlder",
            formatCompactChannelMetadata(
                lastPostAt = formatPostDateTime(
                    iso(LocalDateTime.of(today.year, 12, 27, 18, 21)),
                    ja,
                    TimeFormat.HOUR_24
                ),
                refreshedAt = japaneseOlder,
                lastUpdatedLabel = "更新"
            )
        )
    }

    @Test
    fun compactChannelMetadataHandlesMissingParts() {
        assertEquals(
            "Updated: 18:30",
            formatCompactChannelMetadata("", "18:30", "Updated")
        )
        assertEquals(
            "Dec 29, 18:21",
            formatCompactChannelMetadata("Dec 29, 18:21", "", "Updated")
        )
        assertEquals("", formatCompactChannelMetadata("", "", "Updated"))
    }

    @Test
    fun relativeDateForLastUpdatedUsesTimeYesterdayThenDateOnly() {
        val today = LocalDate.now()
        val todayMorning = iso(today.atTime(9, 5))

        assertEquals("09:05", formatRelativeDate(todayMorning, "Yesterday", en, TimeFormat.HOUR_24))
        assertEquals("9:05 AM", formatRelativeDate(todayMorning, "Yesterday", en, TimeFormat.HOUR_12))
        assertEquals("午前9:05", formatRelativeDate(todayMorning, "昨日", ja, TimeFormat.HOUR_12))

        val yesterday = iso(today.minusDays(1).atTime(19, 46))
        assertEquals("Yesterday", formatRelativeDate(yesterday, "Yesterday", en, TimeFormat.HOUR_12))
        assertEquals("Вчера", formatRelativeDate(yesterday, "Вчера", ru, TimeFormat.HOUR_12))
        assertEquals("昨日", formatRelativeDate(yesterday, "昨日", ja, TimeFormat.HOUR_12))
        assertFalse(formatRelativeDate(yesterday, "Yesterday", en).contains("19:46"))

        val previousYear = today.year - 1
        val older = iso(LocalDateTime.of(previousYear, 12, 27, 19, 46))
        val olderEn = formatRelativeDate(older, "Yesterday", en, TimeFormat.HOUR_24)
        val olderRu = formatRelativeDate(older, "Вчера", ru, TimeFormat.HOUR_24)
        val olderJa = formatRelativeDate(older, "昨日", ja, TimeFormat.HOUR_24)
        assertEquals("Dec 27, $previousYear", olderEn)
        assertEquals("27 дек. $previousYear", olderRu)
        assertEquals("${previousYear}年12月27日", olderJa)
        assertFalse(olderEn.contains("19:46"))
        assertFalse(olderRu.contains("19:46"))
        assertFalse(olderJa.contains("19:46"))
    }
}
