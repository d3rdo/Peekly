package io.github.denis201git.tgspyglass.model

import androidx.compose.runtime.Immutable

@Immutable
data class Channel(
    val telegramId: String,
    val name: String,
    val avatarUrl: String = "",
    val lastMessage: String,
    val messagesCount: Int,
    val lastUpdate: String,
    val lastRefreshTime: String = "",
    val folderId: Long? = null,
    val sortOrder: Int = 0
) {
    val username: String
        get() = if (telegramId.isBlank()) "" else "@$telegramId"
}
