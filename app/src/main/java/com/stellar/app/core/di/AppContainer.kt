package com.stellar.app.core.di

import android.content.Context
import com.stellar.app.BuildConfig

data class AppConfig(
    val defaultGeminiApiKey: String = BuildConfig.GEMINI_API_KEY
) {
    val hasDefaultGeminiApiKey: Boolean
        get() = defaultGeminiApiKey.isNotBlank()
}

/**
 * Root manual dependency injection contract for Stellar.
 *
 * Extension points for upcoming phases:
 * - `core/database`: Room database and local DAOs
 * - `core/network`: OkHttp, Retrofit, and JSON serialization clients
 * - `core/ai`: Gemini service and encrypted API key override store
 * - `core/backup`: Google Drive appDataFolder backup manager
 */
interface AppContainer {
    val appConfig: AppConfig
    val defaultGeminiApiKey: String
}

class DefaultAppContainer(
    context: Context,
    override val appConfig: AppConfig = AppConfig()
) : AppContainer {

    // Retained safely for upcoming Room, DataStore, and WorkManager providers.
    @Suppress("unused")
    private val appContext: Context = context.applicationContext

    override val defaultGeminiApiKey: String
        get() = appConfig.defaultGeminiApiKey
}
