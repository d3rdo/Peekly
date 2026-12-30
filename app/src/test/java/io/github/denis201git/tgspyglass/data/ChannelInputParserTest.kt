package io.github.denis201git.tgspyglass.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChannelInputParserTest {

    @Test
    fun parsesWhitespaceCommasSemicolonsAndNewlines() {
        val result = parseChannelInput(
            input = "@one, t.me/two; https://t.me/three\nfour",
            existingChannelIds = emptyList()
        )

        assertEquals(4, result.items.size)
        assertEquals(
            listOf("one", "two", "three", "four"),
            result.items.map { it.username }
        )
        assertTrue(result.items.all { it.status == ChannelImportStatus.PENDING })
        assertTrue(result.items.all { it.url!!.startsWith("https://t.me/s/") })
        assertFalse(result.exceededLimit)
    }

    @Test
    fun removesCaseInsensitiveDuplicates() {
        val result = parseChannelInput(
            input = "@Durov @durov t.me/DUROV",
            existingChannelIds = emptyList()
        )

        assertEquals(1, result.items.size)
        assertEquals("Durov", result.items.single().username)
        assertEquals(1, result.pendingItems.size)
    }

    @Test
    fun marksAlreadyAddedChannelsAsSkipped() {
        val result = parseChannelInput(
            input = "@durov @telegram",
            existingChannelIds = listOf("Durov")
        )

        assertEquals(2, result.items.size)
        assertEquals(ChannelImportStatus.SKIPPED, result.items[0].status)
        assertEquals(ChannelImportReason.ALREADY_ADDED, result.items[0].reason)
        assertEquals(ChannelImportStatus.PENDING, result.items[1].status)
        assertEquals(1, result.skippedItems.size)
        assertEquals(1, result.pendingItems.size)
    }

    @Test
    fun separatesInvalidTokensFromValidChannels() {
        val result = parseChannelInput(
            input = "@good, bad!, token!, t.me/telegram",
            existingChannelIds = emptyList()
        )

        assertEquals(2, result.pendingItems.size)
        assertEquals(
            listOf("bad!", "token!"),
            result.invalidItems.map { it.raw }
        )
        assertEquals(
            listOf("good", "telegram"),
            result.pendingItems.map { it.username }
        )
    }

    @Test
    fun rejectsMoreThanThirtyUniqueValidChannels() {
        val thirty = (0 until 30).joinToString(" ") { "@channel$it" }
        val thirtyOne = (0 until 31).joinToString(" ") { "@channel$it" }

        assertFalse(
            parseChannelInput(thirty, emptyList()).exceededLimit
        )
        val result = parseChannelInput(thirtyOne, emptyList())
        assertTrue(result.exceededLimit)
        assertEquals(31, result.validUniqueCount)
    }

    @Test
    fun computesImportSummaryAndCompletedCount() {
        val state = ChannelImportState(
            items = listOf(
                ChannelInputItem(
                    raw = "@added",
                    username = "added",
                    status = ChannelImportStatus.ADDED
                ),
                ChannelInputItem(
                    raw = "@skipped",
                    username = "skipped",
                    status = ChannelImportStatus.SKIPPED,
                    reason = ChannelImportReason.ALREADY_ADDED
                ),
                ChannelInputItem(
                    raw = "@error",
                    username = "error",
                    status = ChannelImportStatus.ERROR,
                    reason = ChannelImportReason.NOT_FOUND
                ),
                ChannelInputItem(
                    raw = "@pending",
                    username = "pending",
                    status = ChannelImportStatus.PENDING
                ),
                ChannelInputItem(
                    raw = "@loading",
                    username = "loading",
                    status = ChannelImportStatus.LOADING
                )
            ),
            isBatch = true,
            isRunning = true
        )

        assertEquals(
            ChannelImportSummary(added = 1, skipped = 1, errors = 1),
            state.summary
        )
        assertEquals(3, state.completedCount)
    }

    @Test
    fun computesOverallProgressIncludingCurrentChannelFraction() {
        val state = ChannelImportState(
            items = listOf(
                ChannelInputItem(
                    raw = "@done",
                    username = "done",
                    status = ChannelImportStatus.ADDED,
                    queueId = 1L
                ),
                ChannelInputItem(
                    raw = "@loading",
                    username = "loading",
                    status = ChannelImportStatus.LOADING,
                    queueId = 2L,
                    progress = ChannelImportProgress(fraction = 0.5f)
                ),
                ChannelInputItem(
                    raw = "@pending",
                    username = "pending",
                    status = ChannelImportStatus.PENDING,
                    queueId = 3L
                )
            ),
            isBatch = true,
            isRunning = true,
            currentQueueId = 2L
        )

        assertEquals(1, state.currentIndex)
        assertEquals("loading", state.currentItem?.username)
        assertEquals(1, state.completedCount)
        assertEquals(0.5f, state.overallProgress, 0.0001f)
    }
}
