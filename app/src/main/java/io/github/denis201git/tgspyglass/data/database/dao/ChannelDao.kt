package io.github.denis201git.tgspyglass.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import io.github.denis201git.tgspyglass.data.database.entity.ChannelEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChannelDao {

    @Query("""
    SELECT *
    FROM channels
    ORDER BY sortOrder ASC, name ASC, telegramId ASC
""")
    suspend fun getAll(): List<ChannelEntity>

    @Query("""
        SELECT *
        FROM channels
        ORDER BY sortOrder ASC, name ASC, telegramId ASC
    """)
    fun observeAll(): Flow<List<ChannelEntity>>

    @Query("""
        SELECT *
        FROM channels
        WHERE folderId = :folderId
        ORDER BY sortOrder ASC, name ASC, telegramId ASC
    """)
    fun observeByFolder(
        folderId: Long
    ): Flow<List<ChannelEntity>>

    @Query("""
        SELECT *
        FROM channels
        WHERE telegramId = :telegramId
        LIMIT 1
    """)
    suspend fun getByTelegramId(
        telegramId: String
    ): ChannelEntity?

    @Insert(
        onConflict = OnConflictStrategy.ABORT
    )
    suspend fun insert(
        channel: ChannelEntity
    )

    @Update
    suspend fun update(
        channel: ChannelEntity
    )

    @Delete
    suspend fun delete(
        channel: ChannelEntity
    )

    @Query("""
        UPDATE channels
        SET sortOrder = :sortOrder
        WHERE telegramId = :telegramId
    """)
    suspend fun updateSortOrder(
        telegramId: String,
        sortOrder: Int
    )

    @Query("""
        UPDATE channels
        SET folderId = :folderId
        WHERE telegramId = :telegramId
    """)
    suspend fun setFolder(
        telegramId: String,
        folderId: Long?
    )

    @Query("""
        UPDATE channels
        SET folderId = NULL
        WHERE folderId = :folderId
    """)
    suspend fun clearFolder(
        folderId: Long
    )
}
