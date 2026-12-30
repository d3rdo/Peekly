package io.github.denis201git.tgspyglass.data

import io.github.denis201git.tgspyglass.model.Channel
import io.github.denis201git.tgspyglass.model.Folder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FolderLogicTest {

    private fun channel(
        id: String,
        folderId: Long? = null,
        name: String = id
    ) = Channel(
        telegramId = id,
        name = name,
        lastMessage = "",
        messagesCount = 0,
        lastUpdate = "",
        folderId = folderId
    )

    private fun folder(
        id: Long,
        name: String,
        order: Int
    ) = Folder(id = id, name = name, sortOrder = order)

    @Test
    fun moveFolderUpAndDownNormalizesSortOrder() {
        val folders = listOf(
            folder(1, "Work", 5),
            folder(2, "News", 10),
            folder(3, "Friends", 20)
        )

        val movedUp = moveFolderOrder(folders, folderId = 2, moveUp = true)
        assertEquals(listOf(2L, 1L, 3L), movedUp.map { it.id })
        assertEquals(listOf(0, 1, 2), movedUp.map { it.sortOrder })

        val movedDown = moveFolderOrder(folders, folderId = 2, moveUp = false)
        assertEquals(listOf(1L, 3L, 2L), movedDown.map { it.id })
        assertEquals(listOf(0, 1, 2), movedDown.map { it.sortOrder })
    }

    @Test
    fun movingFirstUpOrLastDownDoesNotChangeOrderButNormalizes() {
        val folders = listOf(
            folder(1, "Work", 4),
            folder(2, "News", 9)
        )

        val firstUp = moveFolderOrder(folders, folderId = 1, moveUp = true)
        assertEquals(listOf(1L, 2L), firstUp.map { it.id })
        assertEquals(listOf(0, 1), firstUp.map { it.sortOrder })

        val lastDown = moveFolderOrder(folders, folderId = 2, moveUp = false)
        assertEquals(listOf(1L, 2L), lastDown.map { it.id })
        assertEquals(listOf(0, 1), lastDown.map { it.sortOrder })
    }

    @Test
    fun deletingFolderClearsOnlyItsChannelAssignments() {
        val channels = listOf(
            channel("inside", folderId = 10L),
            channel("other", folderId = 20L),
            channel("unfiled", folderId = null)
        )

        val updated = clearFolderAssignments(channels, folderId = 10L)
        assertEquals(null, updated[0].folderId)
        assertEquals(20L, updated[1].folderId)
        assertEquals(null, updated[2].folderId)
        assertEquals(listOf("inside", "other", "unfiled"), updated.map { it.telegramId })
    }

    @Test
    fun filteringChannelsUsesFolderButAllReturnsEverything() {
        val channels = listOf(
            channel("a", folderId = 1L),
            channel("b", folderId = 2L),
            channel("c", folderId = 1L),
            channel("d", folderId = null)
        )

        assertEquals(channels, filterChannelsByFolder(channels, folderId = null))
        assertEquals(
            listOf("a", "c"),
            filterChannelsByFolder(channels, folderId = 1L).map { it.telegramId }
        )
        assertEquals(
            emptyList<String>(),
            filterChannelsByFolder(channels, folderId = 99L).map { it.telegramId }
        )
    }

    @Test
    fun refreshUpdatePreservesExistingFolderId() {
        val existing = channel("durov", folderId = 7L, name = "Old")
        val refreshed = channel("durov", folderId = null, name = "New")

        val result = preserveChannelFolderOnUpdate(existing, refreshed)
        assertEquals(7L, result.folderId)
        assertEquals("New", result.name)
    }

    @Test
    fun importAssignsActiveFolderToNewChannel() {
        val imported = channel("new_channel", folderId = null)

        assertEquals(42L, applyImportFolder(imported, 42L).folderId)
        assertEquals(null, applyImportFolder(imported, null).folderId)
    }

    @Test
    fun allTabParticipatesInTabOrderAndCanBecomeMain() {
        val folders = listOf(
            folder(1, "Work", 0),
            folder(2, "News", 1)
        )

        assertEquals(
            listOf(null, 1L, 2L),
            buildFolderTabOrder(folders, allFolderOrder = 0)
        )
        assertEquals(
            listOf(1L, null, 2L),
            buildFolderTabOrder(folders, allFolderOrder = 1)
        )
        assertEquals(
            listOf(1L, 2L, null),
            buildFolderTabOrder(folders, allFolderOrder = 2)
        )
        // Out-of-range values are clamped to the valid positions.
        assertEquals(
            listOf(1L, 2L, null),
            buildFolderTabOrder(folders, allFolderOrder = 99)
        )
    }

    @Test
    fun movingTabsMovesAllAndUpdatesMainFolder() {
        val tabs = listOf<Long?>(1L, null, 2L)
        val movedFolderUp = moveFolderTabOrder(tabs, index = 2, moveUp = true)
        assertEquals(listOf<Long?>(1L, 2L, null), movedFolderUp)
        assertEquals(2, allFolderOrderFromTabs(movedFolderUp))
        assertEquals(listOf(1L, 2L), folderIdsFromTabs(movedFolderUp))

        val movedAllUp = moveFolderTabOrder(movedFolderUp, index = 2, moveUp = true)
        assertEquals(listOf<Long?>(1L, null, 2L), movedAllUp)
        assertEquals(1, allFolderOrderFromTabs(movedAllUp))

        val movedAllToFront = moveFolderTabOrder(movedAllUp, index = 1, moveUp = true)
        assertEquals(listOf<Long?>(null, 1L, 2L), movedAllToFront)
        assertEquals(0, allFolderOrderFromTabs(movedAllToFront))
        assertEquals(
            listOf<Long?>(null, 1L, 2L),
            moveFolderTabOrder(movedAllToFront, index = 0, moveUp = true)
        )
        assertEquals(
            listOf<Long?>(null, 1L, 2L),
            moveFolderTabOrder(movedAllToFront, index = 2, moveUp = false)
        )
    }

    @Test
    fun folderNamesAreTrimmedAndDuplicateCheckIgnoresCase() {
        val folders = listOf(folder(1, "News", 0))
        assertEquals("  Work  ".let(::normalizeFolderName), "Work")
        assertTrue(hasDuplicateFolderName(folders, "  news "))
        assertFalse(hasDuplicateFolderName(folders, "news", excludeId = 1L))
    }
}
