package io.github.denis201git.tgspyglass.data

import io.github.denis201git.tgspyglass.model.Channel

/**
 * Channel list sorting shared by Room queries and pure unit tests:
 * custom sortOrder first, then name as a deterministic tie-breaker.
 */
fun sortChannels(channels: List<Channel>): List<Channel> =
    channels.sortedWith(
        compareBy<Channel> { it.sortOrder }
            .thenBy { it.name }
            .thenBy { it.telegramId }
    )

/**
 * Assigns 0..n-1 in the current alphabetical order. Used by the
 * 9 -> 10 database migration semantics and by tests.
 */
fun assignAlphabeticalChannelOrder(channels: List<Channel>): List<Channel> =
    channels
        .sortedWith(compareBy<Channel> { it.name }.thenBy { it.telegramId })
        .mapIndexed { index, channel -> channel.copy(sortOrder = index) }

/**
 * Re-indexes channels in their current sort order (0..n-1).
 */
fun normalizeChannelOrder(channels: List<Channel>): List<Channel> =
    sortChannels(channels).mapIndexed { index, channel ->
        channel.copy(sortOrder = index)
    }

/**
 * Next sortOrder for a newly added channel: appended to the end.
 * Large values (e.g. after many deletions) are supported; callers that
 * detect Int.MAX_VALUE compact the order first.
 */
fun nextChannelSortOrder(channels: List<Channel>): Int {
    val max = channels.maxOfOrNull { it.sortOrder } ?: -1
    return if (max >= Int.MAX_VALUE) Int.MAX_VALUE else max + 1
}

/**
 * Applies a user drag-and-drop order. Known ids are placed first in the
 * requested order, unknown ids are ignored and any omitted channels keep
 * their relative position at the end. Result is re-indexed 0..n-1.
 */
fun reorderChannelOrder(
    channels: List<Channel>,
    orderedIds: List<String>
): List<Channel> {
    val sorted = sortChannels(channels)
    val byId = sorted.associateBy { it.telegramId }
    val result = ArrayList<Channel>(sorted.size)
    val seen = HashSet<String>(sorted.size)

    for (id in orderedIds) {
        val channel = byId[id] ?: continue
        if (seen.add(id)) {
            result.add(channel)
        }
    }
    for (channel in sorted) {
        if (seen.add(channel.telegramId)) {
            result.add(channel)
        }
    }

    return result.mapIndexed { index, channel ->
        channel.copy(sortOrder = index)
    }
}
