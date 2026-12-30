package haruki.peekly.model

import androidx.compose.runtime.Immutable

@Immutable
data class Folder(
    val id: Long,
    val name: String,
    val sortOrder: Int
)
