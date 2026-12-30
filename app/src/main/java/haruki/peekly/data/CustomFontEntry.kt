package haruki.peekly.data

import kotlinx.serialization.Serializable

@Serializable
data class CustomFontEntry(
    val id: String,
    val name: String,
    val fileName: String
)
