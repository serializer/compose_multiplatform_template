package dev.serializer.template.cmp

import android.app.Application
import dev.serializer.template.cmp.data.local.appContext
import dev.serializer.template.cmp.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class CMPApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        appContext = this

        startKoin {
            androidLogger()
            androidContext(this@CMPApplication)
            modules(appModules())
        }
    }
}
