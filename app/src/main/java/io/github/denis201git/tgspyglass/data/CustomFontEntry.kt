package io.github.denis201git.tgspyglass.data

import kotlinx.serialization.Serializable

@Serializable
data class CustomFontEntry(
    val id: String,
    val name: String,
    val fileName: String
)
