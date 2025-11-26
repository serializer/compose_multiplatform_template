package dev.serializer.template.cmp.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface Route {
    @Serializable
    data object Home : Route

    @Serializable
    data class Detail(val id: String) : Route

    @Serializable
    data object Settings : Route
}
