package io.github.denis201git.tgspyglass.utils

import io.github.denis201git.tgspyglass.data.ChannelImportSummary
import io.github.denis201git.tgspyglass.ui.localization.EnglishStrings
import io.github.denis201git.tgspyglass.ui.localization.JapaneseStrings
import io.github.denis201git.tgspyglass.ui.localization.RussianStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ImportSummaryFormatterTest {

    private val summary = ChannelImportSummary(added = 3, skipped = 0, errors = 0)

    @Test
    fun englishSummaryUsesCommaSeparator() {
        val text = formatImportSummary(summary, EnglishStrings)
        assertEquals("Added: 3, Skipped: 0, Errors: 0", text)
        assertFalse(text.contains("·"))
        assertFalse(text.contains("・"))
    }

    @Test
    fun russianSummaryUsesCommaSeparator() {
        val text = formatImportSummary(summary, RussianStrings)
        assertEquals("Добавлено: 3, Пропущено: 0, Ошибки: 0", text)
        assertFalse(text.contains("·"))
    }

    @Test
    fun japaneseSummaryUsesCommaSeparator() {
        val text = formatImportSummary(summary, JapaneseStrings)
        assertEquals("追加: 3, スキップ: 0, エラー: 0", text)
        assertFalse(text.contains("・"))
    }
}
