package com.renansilva235.controlador_habitos.security

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TokenStorageTest {

    private lateinit var context: Context
    private lateinit var tokenStorage: TokenStorage

    @Before
    fun setUp() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        tokenStorage = TokenStorage(context)
        tokenStorage.clear()
    }

    @Test
    fun getTokens_withNothingSaved_shouldReturnNull() {
        assertNull(tokenStorage.getAccessToken())
        assertNull(tokenStorage.getRefreshToken())
    }

    @Test
    fun saveTokens_shouldReturnSameTokens() {
        tokenStorage.saveTokens("access-token", "refresh-token")

        assertEquals("access-token", tokenStorage.getAccessToken())
        assertEquals("refresh-token", tokenStorage.getRefreshToken())
    }

    @Test
    fun saveTokens_twice_shouldKeepOnlyTheLastOnes() {
        tokenStorage.saveTokens("access-1", "refresh-1")
        tokenStorage.saveTokens("access-2", "refresh-2")

        assertEquals("access-2", tokenStorage.getAccessToken())
        assertEquals("refresh-2", tokenStorage.getRefreshToken())
    }

    @Test
    fun clear_shouldRemoveTokens() {
        tokenStorage.saveTokens("access-token", "refresh-token")

        tokenStorage.clear()

        assertNull(tokenStorage.getAccessToken())
        assertNull(tokenStorage.getRefreshToken())
    }

    @Test
    fun saveTokens_shouldNotStoreTokensAsPlainText() {
        tokenStorage.saveTokens("access-token", "refresh-token")

        val rawValues = context
            .getSharedPreferences("secure_tokens", Context.MODE_PRIVATE)
            .all
            .values
            .map { it.toString() }

        assertFalse(rawValues.any { it.contains("access-token") })
        assertFalse(rawValues.any { it.contains("refresh-token") })
    }

    @Test
    fun getTokens_afterCreatingNewInstance_shouldStillReturnTokens() {
        tokenStorage.saveTokens("access-token", "refresh-token")

        val newInstance = TokenStorage(context)

        assertEquals("access-token", newInstance.getAccessToken())
        assertEquals("refresh-token", newInstance.getRefreshToken())
    }
}