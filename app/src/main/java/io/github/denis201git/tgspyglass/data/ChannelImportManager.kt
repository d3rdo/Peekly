package io.github.denis201git.tgspyglass.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.denis201git.tgspyglass.model.Channel
import io.github.denis201git.tgspyglass.utils.currentIsoTimestamp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

data class ChannelImportSummary(
    val added: Int,
    val skipped: Int,
    val errors: Int
)

data class ChannelImportState(
    val items: List<ChannelInputItem>,
    val isBatch: Boolean,
    val isRunning: Boolean,
    val isFinished: Boolean = false,
    val isCancelled: Boolean = false,
    val currentQueueId: Long? = null,
    val targetFolderId: Long? = null
) {
    val summary: ChannelImportSummary
        get() = ChannelImportSummary(
            added = items.count { it.status == ChannelImportStatus.ADDED },
            skipped = items.count { it.status == ChannelImportStatus.SKIPPED },
            errors = items.count { it.status == ChannelImportStatus.ERROR }
        )

    val completedCount: Int
        get() = items.count {
            it.status == ChannelImportStatus.ADDED ||
                it.status == ChannelImportStatus.SKIPPED ||
                it.status == ChannelImportStatus.ERROR
        }

    val currentIndex: Int?
        get() = currentQueueId?.let { id ->
            items.indexOfFirst { it.queueId == id }.takeIf { it >= 0 }
        }

    val currentItem: ChannelInputItem?
        get() = currentIndex?.let { items.getOrNull(it) }

    val overallProgress: Float
        get() {
            if (items.isEmpty()) return 0f
            val currentFraction = currentItem?.progress?.fraction ?: 0f
            return ((completedCount + currentFraction) / items.size.toFloat())
                .coerceIn(0f, 1f)
        }
}

data class ChannelQueueEditResult(
    val added: Int = 0,
    val duplicates: Int = 0,
    val invalid: Int = 0,
    val limitReached: Boolean = false
)

object ChannelImportManager {

    var state by mutableStateOf<ChannelImportState?>(null)
        private set

    private var importJob: Job? = null
    private var nextQueueId = 1L

    fun start(
        parsed: ChannelInputParseResult,
        targetFolderId: Long? = null
    ): Boolean {
        if (state?.isRunning == true || ParserState.isBusy) {
            return false
        }

        val initialItems = parsed.items.map { item ->
            val reset = if (item.status == ChannelImportStatus.PENDING) {
                item.copy(reason = null, progress = null)
            } else {
                item.copy(progress = null)
            }
            reset.copy(queueId = nextQueueId++)
        }
        val isBatch = initialItems.count {
            it.status == ChannelImportStatus.PENDING
        } > 1

        ParserState.lock()
        state = ChannelImportState(
            items = initialItems,
            isBatch = isBatch,
            isRunning = true,
            targetFolderId = targetFolderId
        )

        importJob = AppScope.scope.launch {
            runImport()
        }

        return true
    }

    private suspend fun runImport() {
        val parserRepository = ParserRepository()

        try {
            while (true) {
                currentCoroutineContext().ensureActive()
                val next = state?.items?.firstOrNull {
                    it.status == ChannelImportStatus.PENDING
                } ?: break
                val queueId = next.queueId

                updateItem(queueId) {
                    it.copy(
                        status = ChannelImportStatus.LOADING,
                        reason = null,
                        progress = ChannelImportProgress(
                            fraction = 0f,
                            stage = ChannelImportStage.FETCHING
                        )
                    )
                }
                state = state?.copy(currentQueueId = queueId)

                val item = state?.items?.firstOrNull { it.queueId == queueId }
                    ?: continue
                val itemUrl = item.url
                if (itemUrl.isNullOrBlank()) {
                    updateItem(queueId) {
                        it.copy(
                            status = ChannelImportStatus.ERROR,
                            reason = ChannelImportReason.INVALID_INPUT,
                            progress = null
                        )
                    }
                    continue
                }

                var failure: ChannelImportReason? = null
                try {
                    val result = parseWithProgress(
                        parserRepository = parserRepository,
                        url = itemUrl,
                        queueId = queueId
                    )

                    when {
                        result.error.isNotBlank() -> {
                            failure = classifyError(result.error)
                        }

                        result.messages.isEmpty() -> {
                            failure = ChannelImportReason.EMPTY
                        }

                        else -> {
                            val canonicalId = result.channel.id.ifBlank {
                                item.username.orEmpty()
                            }
                            if (canonicalId.isBlank()) {
                                failure = ChannelImportReason.UNKNOWN
                            } else {
                                val alreadyExists = withContext(Dispatchers.IO) {
                                    ChannelRepository.getChannels().any {
                                        it.telegramId.equals(canonicalId, ignoreCase = true)
                                    }
                                }

                                if (alreadyExists) {
                                    updateItem(queueId) {
                                        it.copy(
                                            status = ChannelImportStatus.SKIPPED,
                                            reason = ChannelImportReason.ALREADY_ADDED,
                                            progress = null
                                        )
                                    }
                                } else {
                                    val lastMessage = result.messages.maxByOrNull {
                                        it.messageId
                                    }
                                    val channel = applyImportFolder(
                                        Channel(
                                            telegramId = canonicalId,
                                            name = result.channel.name.ifBlank { canonicalId },
                                            avatarUrl = result.channel.avatarUrl,
                                            lastMessage = lastMessage?.text.orEmpty(),
                                            messagesCount = result.messages.size,
                                            lastUpdate = lastMessage?.publishedAt.orEmpty(),
                                            lastRefreshTime = currentIsoTimestamp()
                                        ),
                                        state?.targetFolderId
                                    )

                                    updateItem(queueId) { current ->
                                        current.copy(
                                            progress = ChannelImportProgress(
                                                fraction = 0.96f,
                                                stage = ChannelImportStage.SAVING,
                                                page = current.progress?.page ?: 0,
                                                messageCount = result.messages.size
                                            )
                                        )
                                    }

                                    withContext(NonCancellable + Dispatchers.IO) {
                                        ChannelRepository.addChannelWithMessages(
                                            channel = channel,
                                            parserMessages = result.messages
                                        )
                                    }

                                    updateItem(queueId) {
                                        it.copy(
                                            status = ChannelImportStatus.ADDED,
                                            reason = null,
                                            progress = null
                                        )
                                    }
                                }
                            }
                        }
                    }
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    failure = classifyException(error)
                }

                if (failure != null) {
                    updateItem(queueId) {
                        it.copy(
                            status = ChannelImportStatus.ERROR,
                            reason = failure,
                            progress = null
                        )
                    }
                }
            }

            currentCoroutineContext().ensureActive()
            state = state?.copy(
                isRunning = false,
                isFinished = true,
                isCancelled = false,
                currentQueueId = null
            )
        } catch (error: CancellationException) {
            state = state?.let { current ->
                current.copy(
                    items = current.items.map { item ->
                        if (item.status == ChannelImportStatus.LOADING) {
                            item.copy(
                                status = ChannelImportStatus.PENDING,
                                progress = null
                            )
                        } else {
                            item
                        }
                    },
                    isRunning = false,
                    isFinished = true,
                    isCancelled = true,
                    currentQueueId = null
                )
            }
            throw error
        } finally {
            ParserState.unlock()
            importJob = null
        }
    }

    private suspend fun parseWithProgress(
        parserRepository: ParserRepository,
        url: String,
        queueId: Long
    ) = coroutineScope {
        val parseDeferred = async(Dispatchers.IO) {
            parserRepository.parseChannel(
                url = url,
                pageLimit = ParserRepository.INITIAL_PARSE_PAGES
            )
        }

        while (true) {
            val completed = withTimeoutOrNull(80) {
                parseDeferred.await()
                true
            } ?: false
            if (completed) break

            val progress = withContext(Dispatchers.IO) {
                runCatching { parserRepository.readProgress() }.getOrNull()
            } ?: continue

            updateItem(queueId) { item ->
                if (item.status == ChannelImportStatus.LOADING) {
                    item.copy(
                        progress = ChannelImportProgress(
                            fraction = progress.fraction.coerceIn(0f, 0.92f),
                            stage = ChannelImportStage.FETCHING,
                            page = progress.page,
                            messageCount = progress.messages
                        )
                    )
                } else {
                    item
                }
            }
            delay(80)
        }

        parseDeferred.await()
    }

    /**
     * Adds channels typed while an import is running. Only pending items are
     * appended, preserving the sequential processing guarantee.
     */
    fun enqueue(
        rawInput: String,
        existingChannelIds: Set<String>
    ): ChannelQueueEditResult {
        val current = state ?: return ChannelQueueEditResult()
        if (!current.isRunning || current.isFinished) return ChannelQueueEditResult()

        val queuedUsernames = current.items.mapNotNull {
            it.username?.lowercase()
        }.toSet()
        val existing = existingChannelIds.map { it.lowercase() }.toSet() + queuedUsernames
        val parsed = parseChannelInput(rawInput, existing)

        val duplicates = parsed.skippedItems.size
        val invalid = parsed.invalidItems.size
        if (parsed.exceededLimit) {
            return ChannelQueueEditResult(
                duplicates = duplicates,
                invalid = invalid,
                limitReached = true
            )
        }
        val pending = parsed.pendingItems
        if (pending.isEmpty()) {
            return ChannelQueueEditResult(
                duplicates = duplicates,
                invalid = invalid
            )
        }

        val usedValidSlots = current.items.count {
            it.status != ChannelImportStatus.ERROR
        }
        val room = (MAX_CHANNELS_PER_IMPORT - usedValidSlots).coerceAtLeast(0)
        val accepted = pending.take(room)
        val limitReached = accepted.size < pending.size

        if (accepted.isNotEmpty()) {
            val additions = accepted.map {
                it.copy(
                    queueId = nextQueueId++,
                    progress = null
                )
            }
            state = current.copy(items = current.items + additions)
        }

        return ChannelQueueEditResult(
            added = accepted.size,
            duplicates = duplicates,
            invalid = invalid,
            limitReached = limitReached
        )
    }

    fun removePending(queueId: Long): Boolean {
        val current = state ?: return false
        if (!current.isRunning || current.isFinished) return false
        val target = current.items.firstOrNull { it.queueId == queueId } ?: return false
        if (target.status != ChannelImportStatus.PENDING) return false

        state = current.copy(
            items = current.items.filterNot { it.queueId == queueId }
        )
        return true
    }

    fun cancel() {
        importJob?.cancel()
    }

    fun clear() {
        if (state?.isRunning != true) {
            state = null
        }
    }

    private fun updateItem(
        queueId: Long,
        transform: (ChannelInputItem) -> ChannelInputItem
    ) {
        state = state?.let { current ->
            val index = current.items.indexOfFirst { it.queueId == queueId }
            if (index < 0) return@let current
            val updated = current.items.toMutableList()
            updated[index] = transform(updated[index])
            current.copy(items = updated)
        }
    }

    private fun classifyError(message: String): ChannelImportReason {
        val lower = message.lowercase()
        return when {
            "not found" in lower || "404" in lower -> ChannelImportReason.NOT_FOUND
            "timeout" in lower ||
                "deadline" in lower ||
                "connection" in lower ||
                "unreachable" in lower ||
                "http" in lower ||
                "dial" in lower -> ChannelImportReason.NETWORK
            else -> ChannelImportReason.UNKNOWN
        }
    }

    private fun classifyException(error: Exception): ChannelImportReason {
        val message = error.message.orEmpty().lowercase()
        return if (
            "timeout" in message ||
            "connection" in message ||
            "network" in message ||
            "unreachable" in message
        ) {
            ChannelImportReason.NETWORK
        } else {
            ChannelImportReason.UNKNOWN
        }
    }
}
