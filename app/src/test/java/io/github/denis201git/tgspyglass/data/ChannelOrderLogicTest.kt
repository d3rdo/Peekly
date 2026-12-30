package io.github.denis201git.tgspyglass.data

import io.github.denis201git.tgspyglass.model.Channel
import org.junit.Assert.assertEquals
import org.junit.Test

class ChannelOrderLogicTest {

    private fun channel(
        id: String,
        name: String = id,
        sortOrder: Int = 0,
        folderId: Long? = null,
        lastUpdate: String = "",
        lastRefreshTime: String = ""
    ) = Channel(
        telegramId = id,
        name = name,
        lastMessage = "",
        messagesCount = 0,
        lastUpdate = lastUpdate,
        lastRefreshTime = lastRefreshTime,
        folderId = folderId,
        sortOrder = sortOrder
    )

    @Test
    fun sortChannelsUsesSortOrderThenNameInsteadOfAlphabetOrLastUpdate() {
        val channels = listOf(
            channel("c", name = "Charlie", sortOrder = 2, lastUpdate = "2026-12-29T20:00:00Z"),
            channel("a", name = "Alpha", sortOrder = 0, lastUpdate = "2026-12-27T10:00:00Z"),
            channel("b", name = "Beta", sortOrder = 1, lastUpdate = "2026-12-28T10:00:00Z"),
            channel("b2", name = "Alpha", sortOrder = 1, lastUpdate = "2026-12-30T10:00:00Z")
        )

        val sorted = sortChannels(channels)
        assertEquals(listOf("a", "b2", "b", "c"), sorted.map { it.telegramId })
        assertEquals(listOf(0, 1, 1, 2), sorted.map { it.sortOrder })
    }

    @Test
    fun migrationAssignsAlphabeticalSortOrder() {
        val existing = listOf(
            channel("z", name = "Zeta", sortOrder = 0),
            channel("a", name = "Alpha", sortOrder = 0),
            channel("m", name = "Middle", sortOrder = 0),
            channel("a2", name = "Alpha", sortOrder = 0)
        )

        val migrated = assignAlphabeticalChannelOrder(existing)
        assertEquals(
            listOf("a", "a2", "m", "z"),
            migrated.map { it.telegramId }
        )
        assertEquals(listOf(0, 1, 2, 3), migrated.map { it.sortOrder })
    }

    @Test
    fun newChannelIsAppendedAtEndUsingMaxPlusOne() {
        assertEquals(0, nextChannelSortOrder(emptyList()))
        assertEquals(4, nextChannelSortOrder(listOf(
            channel("a", sortOrder = 0),
            channel("b", sortOrder = 3)
        )))
        // Gaps after deletions are allowed; append still uses max + 1.
        assertEquals(10, nextChannelSortOrder(listOf(
            channel("a", sortOrder = 2),
            channel("b", sortOrder = 9)
        )))
        // Large existing values still get max + 1.
        assertEquals(50_001, nextChannelSortOrder(listOf(
            channel("a", sortOrder = 50_000)
        )))
    }

    @Test
    fun refreshUpdatePreservesSortOrderAndFolderId() {
        val existing = channel(
            "durov",
            name = "Old",
            sortOrder = 7,
            folderId = 42L,
            lastUpdate = "old"
        )
        val refreshed = channel(
            "durov",
            name = "New",
            sortOrder = 0,
            folderId = null,
            lastUpdate = "new"
        )

        val result = preserveChannelFolderOnUpdate(existing, refreshed)
        assertEquals(42L, result.folderId)
        assertEquals(7, result.sortOrder)
        assertEquals("New", result.name)
        assertEquals("new", result.lastUpdate)
    }

    @Test
    fun reorderSavesRequestedOrderAndReindexesFromZero() {
        val channels = listOf(
            channel("a", name = "Alpha", sortOrder = 100),
            channel("b", name = "Beta", sortOrder = 250),
            channel("c", name = "Charlie", sortOrder = 900)
        )

        val reordered = reorderChannelOrder(
            channels,
            orderedIds = listOf("c", "a", "b")
        )
        assertEquals(listOf("c", "a", "b"), reordered.map { it.telegramId })
        assertEquals(listOf(0, 1, 2), reordered.map { it.sortOrder })
    }

    @Test
    fun reorderHandlesUnknownDuplicatesAndOmittedIds() {
        val channels = listOf(
            channel("a", sortOrder = 0),
            channel("b", sortOrder = 1),
            channel("c", sortOrder = 2)
        )

        val reordered = reorderChannelOrder(
            channels,
            orderedIds = listOf("missing", "b", "b")
        )
        assertEquals(listOf("b", "a", "c"), reordered.map { it.telegramId })
        assertEquals(listOf(0, 1, 2), reordered.map { it.sortOrder })
    }

    @Test
    fun folderFilterKeepsRelativeCustomOrder() {
        val channels = sortChannels(listOf(
            channel("unfiled", name = "A", sortOrder = 0, folderId = null),
            channel("work2", name = "B", sortOrder = 1, folderId = 10L),
            channel("other", name = "C", sortOrder = 2, folderId = 20L),
            channel("work1", name = "Z", sortOrder = 3, folderId = 10L)
        ))

        val work = filterChannelsByFolder(channels, 10L)
        assertEquals(listOf("work2", "work1"), work.map { it.telegramId })
        assertEquals(listOf(1, 3), work.map { it.sortOrder })
        assertEquals(
            listOf("unfiled", "work2", "other", "work1"),
            filterChannelsByFolder(channels, null).map { it.telegramId }
        )
    }

    @Test
    fun normalizeCompactsLargeValuesAndGaps() {
        val channels = listOf(
            channel("a", sortOrder = 50_000),
            channel("b", sortOrder = 900_000)
        )
        val normalized = normalizeChannelOrder(channels)
        assertEquals(listOf("a", "b"), normalized.map { it.telegramId })
        assertEquals(listOf(0, 1), normalized.map { it.sortOrder })
    }
}
