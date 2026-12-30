package io.github.denis201git.tgspyglass.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "channels"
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
