package br.com.sitioguaratingueta.sitiopro.core.auth

class TokenStore(
    private val cipher: TokenCipher,
    private val preferences: TokenPreferences,
) {
    var accessToken: String? = null
        private set

    var authenticatedUser: AuthenticatedUser? = null
        private set

    fun saveSession(accessToken: String, refreshToken: String, user: AuthenticatedUser) {
        preferences.saveEncryptedRefreshToken(cipher.encrypt(refreshToken))
        this.accessToken = accessToken
        authenticatedUser = user
    }

    fun readRefreshToken(): String? = preferences.readEncryptedRefreshToken()?.let(cipher::decrypt)

    fun clear() {
        accessToken = null
        authenticatedUser = null
        preferences.clearRefreshToken()
    }
}

interface TokenCipher {
    fun encrypt(value: String): String
    fun decrypt(value: String): String?
}

interface TokenPreferences {
    fun saveEncryptedRefreshToken(value: String)
    fun readEncryptedRefreshToken(): String?
    fun clearRefreshToken()
}
