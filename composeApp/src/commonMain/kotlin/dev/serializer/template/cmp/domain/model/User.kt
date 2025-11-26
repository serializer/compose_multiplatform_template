package dev.serializer.template.cmp.domain.model

data class User(
    val id: Long = 0,
    val name: String,
    val email: String,
    val createdAt: Long = 0
)
