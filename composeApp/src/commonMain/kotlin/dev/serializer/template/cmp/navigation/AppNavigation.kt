package dev.serializer.template.cmp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import dev.serializer.template.cmp.presentation.screens.DetailScreen
import dev.serializer.template.cmp.presentation.screens.HomeScreen
import dev.serializer.template.cmp.presentation.screens.SettingsScreen

@Composable
fun AppNavigation() {
    val backStack = remember { mutableStateListOf<Route>(Route.Home) }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { key ->
            when (key) {
                is Route.Home -> NavEntry(key) {
                    HomeScreen(
                        onNavigateToDetail = { id ->
                            backStack.add(Route.Detail(id))
                        },
                        onNavigateToSettings = {
                            backStack.add(Route.Settings)
                        }
                    )
                }

                is Route.Detail -> NavEntry(key) {
                    DetailScreen(
                        id = key.id,
                        onNavigateBack = {
                            backStack.removeLastOrNull()
                        }
                    )
                }

                is Route.Settings -> NavEntry(key) {
                    SettingsScreen(
                        onNavigateBack = {
                            backStack.removeLastOrNull()
                        }
                    )
                }
            }
        }
    )
}
