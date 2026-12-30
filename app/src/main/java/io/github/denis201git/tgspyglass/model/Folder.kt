package io.github.denis201git.tgspyglass.model

import androidx.compose.runtime.Immutable

@Immutable
data class Folder(
    val id: Long,
    val name: String,
    val sortOrder: Int
)
