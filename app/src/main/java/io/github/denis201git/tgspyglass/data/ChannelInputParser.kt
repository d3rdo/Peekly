package io.github.denis201git.tgspyglass.data

import io.github.denis201git.tgspyglass.utils.formatTelegramLink

const val MAX_CHANNELS_PER_IMPORT = 30

enum class ChannelImportStatus {
    PENDING,
    LOADING,
    ADDED,
    SKIPPED,
    ERROR
}

enum class ChannelImportReason {
    INVALID_INPUT,
    ALREADY_ADDED,
    NOT_FOUND,
    NETWORK,
    EMPTY,
    UNKNOWN
}

enum class ChannelImportStage {
    FETCHING,
    SAVING
}

data class ChannelImportProgress(
    val fraction: Float = 0f,
    val stage: ChannelImportStage = ChannelImportStage.FETCHING,
    val page: Int = 0,
    val messageCount: Int = 0
)

data class ChannelInputItem(
    val raw: String,
    val username: String? = null,
    val url: String? = null,
    val status: ChannelImportStatus,
    val reason: ChannelImportReason? = null,
    val queueId: Long = 0L,
    val progress: ChannelImportProgress? = null
)

data class ChannelInputParseResult(
    val items: List<ChannelInputItem>,
    val validUniqueCount: Int,
    val exceededLimit: Boolean
) {
    val pendingItems: List<ChannelInputItem>
        get() = items.filter { it.status == ChannelImportStatus.PENDING }

    val invalidItems: List<ChannelInputItem>
        get() = items.filter {
            it.status == ChannelImportStatus.ERROR &&
                it.reason == ChannelImportReason.INVALID_INPUT
        }

    val skippedItems: List<ChannelInputItem>
        get() = items.filter { it.status == ChannelImportStatus.SKIPPED }
}

fun parseChannelInput(
    input: String,
    existingChannelIds: Collection<String>
): ChannelInputParseResult {
    val tokens = input
        .split(Regex("[\\s,;]+"))
        .map { it.trim() }
        .filter { it.isNotEmpty() }

    val existing = existingChannelIds.map { it.lowercase() }.toSet()
    val seenValid = mutableSetOf<String>()
    val seenInvalid = mutableSetOf<String>()
    val items = mutableListOf<ChannelInputItem>()

    tokens.forEach { token ->
        val url = formatTelegramLink(token)
        if (url == null) {
            if (seenInvalid.add(token.lowercase())) {
                items += ChannelInputItem(
                    raw = token,
                    status = ChannelImportStatus.ERROR,
                    reason = ChannelImportReason.INVALID_INPUT
                )
            }
            return@forEach
        }

        val username = url.substringAfterLast('/')
        val key = username.lowercase()
        if (!seenValid.add(key)) {
            return@forEach
        }

        val alreadyAdded = key in existing
        items += ChannelInputItem(
            raw = token,
            username = username,
            url = url,
            status = if (alreadyAdded) {
                ChannelImportStatus.SKIPPED
            } else {
                ChannelImportStatus.PENDING
            },
            reason = if (alreadyAdded) {
                ChannelImportReason.ALREADY_ADDED
            } else {
                null
            }
        )
    }

    val validUniqueCount = items.count {
        it.status != ChannelImportStatus.ERROR
    }

    return ChannelInputParseResult(
        items = items,
        validUniqueCount = validUniqueCount,
        exceededLimit = validUniqueCount > MAX_CHANNELS_PER_IMPORT
    )
}
