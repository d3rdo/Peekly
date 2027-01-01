package haruki.peekly.data

import haruki.peekly.model.Channel

/**
 * channel list sorting shared by room queries and pure unit tests:
 * custom sortorder first, then name as a deterministic tie-breaker.
 */
fun sortChannels(channels: List<Channel>): List<Channel> =
    channels.sortedWith(
        compareBy<Channel> { it.sortOrder }
            .thenBy { it.name }
            .thenBy { it.telegramId }
    )

/**
 * assigns 0..n-1 in the current alphabetical order. used by the
 * 9 -> 10 database migration semantics and by tests.
 */
fun assignAlphabeticalChannelOrder(channels: List<Channel>): List<Channel> =
    channels
        .sortedWith(compareBy<Channel> { it.name }.thenBy { it.telegramId })
        .mapIndexed { index, channel -> channel.copy(sortOrder = index) }

/**
 * re-indexes channels in their current sort order (0..n-1).
 */
fun normalizeChannelOrder(channels: List<Channel>): List<Channel> =
    sortChannels(channels).mapIndexed { index, channel ->
        channel.copy(sortOrder = index)
    }

/**
 * next sortorder for a newly added channel: appended to the end.
 * large values (e.g. after many deletions) are supported; callers that
 * detect int.max_value compact the order first.
 */
fun nextChannelSortOrder(channels: List<Channel>): Int {
    val max = channels.maxOfOrNull { it.sortOrder } ?: -1
    return if (max >= Int.MAX_VALUE) Int.MAX_VALUE else max + 1
}

/**
 * applies a user drag-and-drop order. known ids are placed first in the
 * requested order, unknown ids are ignored and any omitted channels keep
 * their relative position at the end. result is re-indexed 0..n-1.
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
