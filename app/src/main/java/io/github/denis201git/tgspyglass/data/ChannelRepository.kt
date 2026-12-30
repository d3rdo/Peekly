package io.github.denis201git.tgspyglass.data

import io.github.denis201git.tgspyglass.data.database.AppDatabaseProvider
import io.github.denis201git.tgspyglass.data.database.entity.ChannelEntity
import io.github.denis201git.tgspyglass.model.Channel
import io.github.denis201git.tgspyglass.model.ParserMessage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import androidx.room.withTransaction

object ChannelRepository {

    private val channelDao
        get() = AppDatabaseProvider
            .get()
            .channelDao()

    fun observeChannels(): Flow<List<Channel>> {
        return channelDao
            .observeAll()
            .map { entities ->
                entities.map { it.toModel() }
            }
    }

    fun observeChannelsInFolder(folderId: Long): Flow<List<Channel>> {
        return channelDao
            .observeByFolder(folderId)
            .map { entities ->
                entities.map { it.toModel() }
            }
    }

    suspend fun addChannelWithMessages(
        channel: Channel,
        parserMessages: List<ParserMessage>
    ) {
        val database = AppDatabaseProvider.get()

        database.withTransaction {

            val existing = channelDao.getByTelegramId(channel.telegramId)
            if (existing == null) {
                insertNewChannelAtEnd(channel)
            } else {
                val preserved = preserveChannelFolderOnUpdate(
                    existing = existing.toModel(),
                    updated = channel
                )
                channelDao.update(preserved.toEntity())
            }

            MessageRepository.syncMessagesInternal(
                channelTelegramId = channel.telegramId,
                parserMessages = parserMessages
            )
        }
    }

    suspend fun getChannels(): List<Channel> {
        return channelDao
            .getAll()
            .map { it.toModel() }
    }

    suspend fun getChannel(
        telegramId: String
    ): Channel? {

        return channelDao
            .getByTelegramId(telegramId)
            ?.toModel()
    }

    suspend fun addChannel(
        channel: Channel
    ) {
        val database = AppDatabaseProvider.get()
        database.withTransaction {
            insertNewChannelAtEnd(channel)
        }
    }

    suspend fun updateChannel(
        updatedChannel: Channel
    ) {
        val database = AppDatabaseProvider.get()
        database.withTransaction {
            val existing = channelDao.getByTelegramId(
                updatedChannel.telegramId
            )

            if (existing == null) {
                insertNewChannelAtEnd(updatedChannel)
            } else {
                val preserved = preserveChannelFolderOnUpdate(
                    existing = existing.toModel(),
                    updated = updatedChannel
                )
                channelDao.update(
                    preserved.toEntity()
                )
            }
        }
    }

    /**
     * Saves a user-defined channel order in a single transaction.
     * Every channel is re-indexed 0..n-1, which also normalizes gaps
     * and very large sortOrder values after deletions.
     */
    suspend fun reorderChannels(orderedIds: List<String>): Boolean {
        val database = AppDatabaseProvider.get()
        return database.withTransaction {
            val existing = channelDao.getAll().map { it.toModel() }
            if (existing.isEmpty()) {
                return@withTransaction false
            }

            val reordered = reorderChannelOrder(existing, orderedIds)
            val changed = reordered.map { it.telegramId to it.sortOrder } !=
                existing.map { it.telegramId to it.sortOrder }

            reordered.forEach { channel ->
                channelDao.updateSortOrder(
                    channel.telegramId,
                    channel.sortOrder
                )
            }
            changed
        }
    }

    suspend fun setChannelFolder(
        channelId: String,
        folderId: Long?
    ): Boolean {
        val database = AppDatabaseProvider.get()
        return database.withTransaction {
            channelDao.getByTelegramId(channelId)
                ?: return@withTransaction false
            if (folderId != null &&
                database.folderDao().getById(folderId) == null
            ) {
                return@withTransaction false
            }
            channelDao.setFolder(channelId, folderId)
            true
        }
    }

    suspend fun deleteChannel(
        channelTelegramId: String
    ) {
        val channel = channelDao.getByTelegramId(
            channelTelegramId
        ) ?: return

        channelDao.delete(channel)
    }

    private suspend fun insertNewChannelAtEnd(channel: Channel) {
        val existing = channelDao.getAll().map { it.toModel() }
        val nextOrder = if (existing.any { it.sortOrder == Int.MAX_VALUE }) {
            val normalized = normalizeChannelOrder(existing)
            normalized.forEach { item ->
                channelDao.updateSortOrder(item.telegramId, item.sortOrder)
            }
            normalized.size
        } else {
            nextChannelSortOrder(existing)
        }
        channelDao.insert(
            channel.toEntity().copy(sortOrder = nextOrder)
        )
    }

    private fun Channel.toEntity(): ChannelEntity {
        return ChannelEntity(
            telegramId = telegramId,
            name = name,
            avatarUrl = avatarUrl,
            lastMessage = lastMessage,
            messagesCount = messagesCount,
            lastUpdate = lastUpdate,
            lastRefreshTime = lastRefreshTime,
            folderId = folderId,
            sortOrder = sortOrder
        )
    }

    private fun ChannelEntity.toModel(): Channel {
        return Channel(
            telegramId = telegramId,
            name = name,
            avatarUrl = avatarUrl,
            lastMessage = lastMessage,
            messagesCount = messagesCount,
            lastUpdate = lastUpdate,
            lastRefreshTime = lastRefreshTime,
            folderId = folderId,
            sortOrder = sortOrder
        )
    }
}
