package dev.serializer.template.cmp

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import dev.serializer.template.cmp.data.preferences.PreferencesRepository
import dev.serializer.template.cmp.navigation.AppNavigation
import org.koin.compose.koinInject

@Composable
fun App() {
    val preferencesRepository: PreferencesRepository = koinInject()
    val isDarkMode by preferencesRepository.darkModeFlow.collectAsState(initial = false)

    MaterialTheme(
        colorScheme = if (isDarkMode) darkColorScheme() else lightColorScheme()
    ) {
        AppNavigation()
    }
}
