package br.com.sitioguaratingueta.sitiopro.core.auth

import android.content.Context
import androidx.core.content.edit

class SharedPreferencesTokenPreferences(context: Context) : TokenPreferences {
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    override fun saveEncryptedRefreshToken(value: String) {
        preferences.edit { putString(KEY_REFRESH_TOKEN, value) }
    }

    override fun readEncryptedRefreshToken(): String? = preferences.getString(KEY_REFRESH_TOKEN, null)

    override fun clearRefreshToken() {
        preferences.edit { remove(KEY_REFRESH_TOKEN) }
    }

    private companion object {
        const val FILE_NAME = "sitiopro_secure_tokens"
        const val KEY_REFRESH_TOKEN = "refresh_token_encrypted"
    }
}
