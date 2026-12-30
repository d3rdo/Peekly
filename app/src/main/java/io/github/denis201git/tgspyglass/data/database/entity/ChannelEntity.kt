package io.github.denis201git.tgspyglass.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "channels",
    indices = [
        Index(
            name = "index_channels_folderId_sortOrder_name_telegramId",
            value = ["folderId", "sortOrder", "name", "telegramId"]
        ),
        Index(
            name = "index_channels_sortOrder_name_telegramId",
            value = ["sortOrder", "name", "telegramId"]
        )
    ]
)
data class ChannelEntity(

    @PrimaryKey
    val telegramId: String,

    val name: String,

    val avatarUrl: String = "",

    val lastMessage: String,

    val messagesCount: Int,

    val lastUpdate: String,

    val lastRefreshTime: String,

    val folderId: Long? = null,

    @ColumnInfo(defaultValue = "0")
    val sortOrder: Int = 0
)
