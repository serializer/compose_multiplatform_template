package dev.serializer.template.cmp.data.preferences

import dev.serializer.template.cmp.data.local.appContext

actual fun dataStorePreferencesPath(): String {
    return appContext.filesDir.resolve("app_preferences.preferences_pb").absolutePath
}
