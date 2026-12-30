package io.github.denis201git.tgspyglass.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChannelInfo(

    @SerialName("id")
    val id: String = "",

    @SerialName("name")
    val name: String = "",

    @SerialName("username")
    val username: String = "",

    @SerialName("avatar_url")
    val avatarUrl: String = ""

)