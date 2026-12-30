package io.github.denis201git.tgspyglass.data

import io.github.denis201git.tgspyglass.model.Channel
import io.github.denis201git.tgspyglass.model.Folder

fun normalizeFolderName(raw: String): String = raw.trim()

fun normalizeFolderOrder(folders: List<Folder>): List<Folder> {
    return folders
        .sortedWith(compareBy<Folder> { it.sortOrder }.thenBy { it.id })
        .mapIndexed { index, folder -> folder.copy(sortOrder = index) }
}

fun moveFolderOrder(
    folders: List<Folder>,
    folderId: Long,
    moveUp: Boolean
): List<Folder> {
    val normalized = normalizeFolderOrder(folders).toMutableList()
    val index = normalized.indexOfFirst { it.id == folderId }
    if (index < 0) return normalized

    val targetIndex = if (moveUp) index - 1 else index + 1
    if (targetIndex !in normalized.indices) return normalized

    val moved = normalized[index]
    normalized[index] = normalized[targetIndex]
    normalized[targetIndex] = moved
    return normalized.mapIndexed { position, folder ->
        folder.copy(sortOrder = position)
    }
}

fun hasDuplicateFolderName(
    folders: List<Folder>,
    name: String,
    excludeId: Long? = null
): Boolean {
    val normalized = normalizeFolderName(name)
    return folders.any {
        it.id != excludeId && it.name.equals(normalized, ignoreCase = true)
    }
}

fun filterChannelsByFolder(
    channels: List<Channel>,
    folderId: Long?
): List<Channel> {
    return if (folderId == null) {
        channels
    } else {
        channels.filter { it.folderId == folderId }
    }
}

fun clearFolderAssignments(
    channels: List<Channel>,
    folderId: Long
): List<Channel> {
    return channels.map { channel ->
        if (channel.folderId == folderId) {
            channel.copy(folderId = null)
        } else {
            channel
        }
    }
}

fun preserveChannelFolderOnUpdate(
    existing: Channel,
    updated: Channel
): Channel = updated.copy(
    folderId = existing.folderId,
    sortOrder = existing.sortOrder
)

fun applyImportFolder(
    channel: Channel,
    targetFolderId: Long?
): Channel = channel.copy(folderId = targetFolderId)

/**
 * Tab order shown on the main screen and in folder settings.
 * `null` represents the virtual "All" tab; folders keep their sortOrder.
 */
fun buildFolderTabOrder(
    folders: List<Folder>,
    allFolderOrder: Int
): List<Long?> {
    val sorted = normalizeFolderOrder(folders)
    val tabs = sorted.map<Folder, Long?> { it.id }.toMutableList()
    tabs.add(allFolderOrder.coerceIn(0, tabs.size), null)
    return tabs
}

fun moveFolderTabOrder(
    tabs: List<Long?>,
    index: Int,
    moveUp: Boolean
): List<Long?> {
    if (index !in tabs.indices) return tabs
    val target = if (moveUp) index - 1 else index + 1
    if (target !in tabs.indices) return tabs
    val result = tabs.toMutableList()
    val moved = result[index]
    result[index] = result[target]
    result[target] = moved
    return result
}

fun allFolderOrderFromTabs(tabs: List<Long?>): Int {
    val index = tabs.indexOf(null)
    return if (index < 0) 0 else index
}

fun folderIdsFromTabs(tabs: List<Long?>): List<Long> = tabs.filterNotNull()
