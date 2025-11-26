package dev.serializer.template.cmp

import androidx.compose.ui.window.ComposeUIViewController
import dev.serializer.template.cmp.di.appModules
import org.koin.core.context.startKoin

fun initKoin() {
    startKoin {
        modules(appModules())
    }
}

fun MainViewController() = ComposeUIViewController { App() }
