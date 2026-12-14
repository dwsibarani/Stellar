package com.stellar.app.core.di

import android.content.Context
import com.stellar.app.BuildConfig
import com.stellar.app.core.database.StellarDatabase
import com.stellar.app.feature.finance.data.FinanceRepository
import com.stellar.app.feature.finance.data.RoomFinanceRepository
import com.stellar.app.feature.finance.data.RoomFinanceTransactionRunner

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
 * - `core/network`: OkHttp, Retrofit, and JSON serialization clients
 * - `core/ai`: Gemini service and encrypted API key override store
 * - `core/backup`: Google Drive appDataFolder backup manager
 */
interface AppContainer {
    val appConfig: AppConfig
    val defaultGeminiApiKey: String
    val stellarDatabase: StellarDatabase
    val financeRepository: FinanceRepository
}

class DefaultAppContainer(
    context: Context,
    override val appConfig: AppConfig = AppConfig()
) : AppContainer {

    private val appContext: Context = context.applicationContext

    override val defaultGeminiApiKey: String
        get() = appConfig.defaultGeminiApiKey

    override val stellarDatabase: StellarDatabase by lazy {
        StellarDatabase.create(appContext)
    }

    override val financeRepository: FinanceRepository by lazy {
        RoomFinanceRepository(
            walletDao = stellarDatabase.walletDao(),
            paydayCycleDao = stellarDatabase.paydayCycleDao(),
            sinkingGoalDao = stellarDatabase.sinkingGoalDao(),
            transactionDao = stellarDatabase.transactionDao(),
            transactionRunner = RoomFinanceTransactionRunner(stellarDatabase)
        )
    }
}
