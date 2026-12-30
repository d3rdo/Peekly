package io.github.denis201git.tgspyglass.data

import io.github.denis201git.tgspyglass.data.preferences.DEFAULT_ALL_FOLDER_ORDER
import io.github.denis201git.tgspyglass.data.preferences.DEFAULT_COMPACT_CHANNEL_CARDS
import io.github.denis201git.tgspyglass.data.preferences.DEFAULT_FONT_SCALE_PERCENT
import io.github.denis201git.tgspyglass.data.preferences.DEFAULT_SHOW_CHANNEL_AVATARS
import io.github.denis201git.tgspyglass.data.preferences.KEY_ALL_FOLDER_ORDER
import io.github.denis201git.tgspyglass.data.preferences.KEY_COMPACT_CHANNEL_CARDS
import io.github.denis201git.tgspyglass.data.preferences.KEY_FONT_SCALE_PERCENT
import io.github.denis201git.tgspyglass.data.preferences.KEY_SHOW_CHANNEL_AVATARS
import io.github.denis201git.tgspyglass.data.preferences.resolveAllFolderOrder
import io.github.denis201git.tgspyglass.data.preferences.resolveBooleanPreference
import io.github.denis201git.tgspyglass.data.preferences.resolveFontScalePercent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChannelListSettingsTest {

    @Test
    fun compactViewDefaultsToEnabled() {
        assertTrue(DEFAULT_COMPACT_CHANNEL_CARDS)
        assertEquals("compact_channel_cards", KEY_COMPACT_CHANNEL_CARDS)
        assertTrue(resolveBooleanPreference(null, DEFAULT_COMPACT_CHANNEL_CARDS))
    }

    @Test
    fun channelAvatarsDefaultToEnabled() {
        assertTrue(DEFAULT_SHOW_CHANNEL_AVATARS)
        assertEquals("show_channel_avatars", KEY_SHOW_CHANNEL_AVATARS)
        assertTrue(resolveBooleanPreference(null, DEFAULT_SHOW_CHANNEL_AVATARS))
    }

    @Test
    fun storedFalseDisablesSettingAndStoredTrueEnablesIt() {
        assertFalse(resolveBooleanPreference(false, DEFAULT_COMPACT_CHANNEL_CARDS))
        assertTrue(resolveBooleanPreference(true, DEFAULT_COMPACT_CHANNEL_CARDS))
        assertFalse(resolveBooleanPreference(false, DEFAULT_SHOW_CHANNEL_AVATARS))
        assertTrue(resolveBooleanPreference(true, DEFAULT_SHOW_CHANNEL_AVATARS))
    }

    @Test
    fun fontScaleDefaultsTo100AndIsClamped() {
        assertEquals("font_scale_percent", KEY_FONT_SCALE_PERCENT)
        assertEquals(100, DEFAULT_FONT_SCALE_PERCENT)
        assertEquals(100, resolveFontScalePercent(null))
        assertEquals(85, resolveFontScalePercent(85))
        assertEquals(75, resolveFontScalePercent(20))
        assertEquals(150, resolveFontScalePercent(400))
    }

    @Test
    fun allFolderOrderDefaultsToFirstAndIsNonNegative() {
        assertEquals("all_folder_order", KEY_ALL_FOLDER_ORDER)
        assertEquals(0, DEFAULT_ALL_FOLDER_ORDER)
        assertEquals(0, resolveAllFolderOrder(null))
        assertEquals(2, resolveAllFolderOrder(2))
        assertEquals(0, resolveAllFolderOrder(-5))
    }
}
