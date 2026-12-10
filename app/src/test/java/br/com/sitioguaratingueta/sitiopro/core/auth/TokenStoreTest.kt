package br.com.sitioguaratingueta.sitiopro.core.auth

import br.com.sitioguaratingueta.sitiopro.core.network.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TokenStoreTest {
    @Test
    fun `refresh token persiste somente cifrado e pode ser recuperado`() {
        val preferences = MemoryPreferences()
        val store = TokenStore(TestCipher(), preferences)

        store.saveSession(
            accessToken = "access-token",
            refreshToken = "refresh-token",
            user = AuthenticatedUser(1, "Sânderson", "sanderson", UserRole.ADMIN),
        )

        assertNotEquals("refresh-token", preferences.rawValue)
        assertEquals("refresh-token", store.readRefreshToken())
        assertEquals("access-token", store.accessToken)
    }

    @Test
    fun `clear remove sessao em memoria e refresh persistido`() {
        val preferences = MemoryPreferences()
        val store = TokenStore(TestCipher(), preferences)
        store.saveSession(
            accessToken = "access-token",
            refreshToken = "refresh-token",
            user = AuthenticatedUser(1, "Operador", "operador", UserRole.OPERADOR),
        )

        store.clear()

        assertNull(store.accessToken)
        assertNull(store.authenticatedUser)
        assertNull(store.readRefreshToken())
    }

    private class TestCipher : TokenCipher {
        override fun encrypt(value: String): String = "ciphertext:${value.reversed()}"
        override fun decrypt(value: String): String? = value.removePrefix("ciphertext:").reversed()
    }

    private class MemoryPreferences : TokenPreferences {
        var rawValue: String? = null
            private set

        override fun saveEncryptedRefreshToken(value: String) {
            rawValue = value
        }

        override fun readEncryptedRefreshToken(): String? = rawValue

        override fun clearRefreshToken() {
            rawValue = null
        }
    }
}
