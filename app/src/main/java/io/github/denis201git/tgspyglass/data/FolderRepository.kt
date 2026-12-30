package io.github.denis201git.tgspyglass.data

import androidx.room.withTransaction
import io.github.denis201git.tgspyglass.data.database.AppDatabaseProvider
import io.github.denis201git.tgspyglass.data.database.entity.FolderEntity
import io.github.denis201git.tgspyglass.model.Folder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class FolderOperationResult {
    SUCCESS,
    EMPTY_NAME,
    DUPLICATE,
    NOT_FOUND,
    FAILED
}

object FolderRepository {

    private val database
        get() = AppDatabaseProvider.get()

    fun observeFolders(): Flow<List<Folder>> {
        return database.folderDao()
            .observeAll()
            .map { entities -> entities.map { it.toModel() } }
    }

    suspend fun getFolders(): List<Folder> {
        return database.folderDao()
            .getAll()
            .map { it.toModel() }
    }

    suspend fun createFolder(name: String): FolderOperationResult {
        val database = AppDatabaseProvider.get()
        return database.withTransaction {
            val normalized = normalizeFolderName(name)
            if (normalized.isEmpty()) {
                return@withTransaction FolderOperationResult.EMPTY_NAME
            }

            val existing = database.folderDao().getAll().map { it.toModel() }
            if (hasDuplicateFolderName(existing, normalized)) {
                return@withTransaction FolderOperationResult.DUPLICATE
            }

            val nextOrder = (existing.maxOfOrNull { it.sortOrder } ?: -1) + 1
            database.folderDao().insert(
                FolderEntity(
                    name = normalized,
                    sortOrder = nextOrder
                )
            )
            FolderOperationResult.SUCCESS
        }
    }

    suspend fun renameFolder(
        id: Long,
        name: String
    ): FolderOperationResult {
        val database = AppDatabaseProvider.get()
        return database.withTransaction {
            val normalized = normalizeFolderName(name)
            if (normalized.isEmpty()) {
                return@withTransaction FolderOperationResult.EMPTY_NAME
            }

            val existing = database.folderDao().getAll().map { it.toModel() }
            if (existing.none { it.id == id }) {
                return@withTransaction FolderOperationResult.NOT_FOUND
            }
            if (hasDuplicateFolderName(existing, normalized, excludeId = id)) {
                return@withTransaction FolderOperationResult.DUPLICATE
            }

            database.folderDao().updateName(id, normalized)
            FolderOperationResult.SUCCESS
        }
    }

    suspend fun deleteFolder(id: Long): Boolean {
        val database = AppDatabaseProvider.get()
        return database.withTransaction {
            val folder = database.folderDao().getById(id)
                ?: return@withTransaction false

            // Channels are never deleted with a folder: they become unfiled.
            database.channelDao().clearFolder(id)
            database.folderDao().delete(folder)

            val normalized = normalizeFolderOrder(
                database.folderDao().getAll().map { it.toModel() }
            )
            normalized.forEach { item ->
                database.folderDao().updateSortOrder(item.id, item.sortOrder)
            }
            true
        }
    }

    /**
     * Persists the folder-only part of the combined tab order (All is stored
     * separately in preferences). Unknown ids are ignored, omitted folders keep
     * their relative position at the end. Re-indexes 0..n-1 in one transaction.
     */
    suspend fun updateFolderOrder(
        orderedFolderIds: List<Long>
    ): Boolean {
        val database = AppDatabaseProvider.get()
        return database.withTransaction {
            val existing = database.folderDao().getAll().map { it.toModel() }
            if (existing.isEmpty()) return@withTransaction false

            val byId = existing.associateBy { it.id }
            val ordered = orderedFolderIds.mapNotNull { byId[it] } +
                existing.filter { it.id !in orderedFolderIds }

            ordered.forEachIndexed { index, folder ->
                database.folderDao().updateSortOrder(folder.id, index)
            }
            true
        }
    }

    suspend fun moveFolder(
        id: Long,
        moveUp: Boolean
    ): Boolean {
        val database = AppDatabaseProvider.get()
        return database.withTransaction {
            val current = normalizeFolderOrder(
                database.folderDao().getAll().map { it.toModel() }
            )
            val reordered = moveFolderOrder(current, id, moveUp)
            val changed = reordered.map { it.id to it.sortOrder } !=
                current.map { it.id to it.sortOrder }

            reordered.forEach { item ->
                database.folderDao().updateSortOrder(item.id, item.sortOrder)
            }
            changed
        }
    }

    private fun FolderEntity.toModel(): Folder {
        return Folder(
            id = id,
            name = name,
            sortOrder = sortOrder
        )
    }
}
