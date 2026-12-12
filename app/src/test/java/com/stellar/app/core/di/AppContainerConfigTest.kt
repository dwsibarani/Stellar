package com.stellar.app.core.di

import com.stellar.app.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppContainerConfigTest {

    @Test
    fun buildConfigGeminiApiKey_isNeverNull() {
        assertNotNull(BuildConfig.GEMINI_API_KEY)
    }

    @Test
    fun defaultAppConfig_usesBuildConfigGeminiApiKey() {
        val config = AppConfig()

        assertEquals(BuildConfig.GEMINI_API_KEY, config.defaultGeminiApiKey)
    }

    @Test
    fun hasDefaultGeminiApiKey_reflectsBlankAndNonBlankKeys() {
        assertFalse(AppConfig(defaultGeminiApiKey = "").hasDefaultGeminiApiKey)
        assertFalse(AppConfig(defaultGeminiApiKey = "   ").hasDefaultGeminiApiKey)
        assertTrue(AppConfig(defaultGeminiApiKey = "test-key").hasDefaultGeminiApiKey)
    }
}
