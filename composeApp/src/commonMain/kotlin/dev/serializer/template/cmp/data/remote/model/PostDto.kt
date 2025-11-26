package dev.serializer.template.cmp.data.remote.model

import kotlinx.serialization.Serializable

@Serializable
data class PostDto(
    val id: Int = 0,
    val userId: Int,
    val title: String,
    val body: String
)
