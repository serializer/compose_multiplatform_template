package dev.serializer.template.cmp.di

import dev.serializer.template.cmp.data.local.AppDatabase
import dev.serializer.template.cmp.data.local.getDatabaseBuilder
import dev.serializer.template.cmp.data.preferences.PreferencesRepository
import dev.serializer.template.cmp.data.preferences.createDataStore
import dev.serializer.template.cmp.data.remote.ApiService
import dev.serializer.template.cmp.data.remote.NetworkClient
import dev.serializer.template.cmp.data.remote.createHttpClient
import dev.serializer.template.cmp.data.repository.UserRepository
import dev.serializer.template.cmp.presentation.viewmodel.HomeViewModel
import dev.serializer.template.cmp.presentation.viewmodel.SettingsViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

object ApiConfig {
    const val BASE_URL = "https://jsonplaceholder.typicode.com"
}

val appModule = module {
    // Database
    single {
        getDatabaseBuilder()
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }
    single { get<AppDatabase>().userDao() }

    // DataStore
    single { createDataStore() }
    singleOf(::PreferencesRepository)

    // Network
    single { createHttpClient() }
    single { NetworkClient(httpClient = get(), baseUrl = ApiConfig.BASE_URL) }
    singleOf(::ApiService)

    // Repositories
    singleOf(::UserRepository)

    // ViewModels
    viewModelOf(::HomeViewModel)
    viewModelOf(::SettingsViewModel)
}

fun appModules() = listOf(appModule)
