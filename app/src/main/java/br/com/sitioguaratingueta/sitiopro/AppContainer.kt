package br.com.sitioguaratingueta.sitiopro

import android.content.Context
import br.com.sitioguaratingueta.sitiopro.core.auth.AndroidKeystoreTokenCipher
import br.com.sitioguaratingueta.sitiopro.core.auth.SharedPreferencesTokenPreferences
import br.com.sitioguaratingueta.sitiopro.core.auth.TokenStore
import br.com.sitioguaratingueta.sitiopro.core.network.AuthApi
import br.com.sitioguaratingueta.sitiopro.feature.login.AuthRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    private val authApi = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(httpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(AuthApi::class.java)

    val tokenStore = TokenStore(
        cipher = AndroidKeystoreTokenCipher(),
        preferences = SharedPreferencesTokenPreferences(context),
    )

    val authRepository = AuthRepository(
        authApi = authApi,
        tokenStore = tokenStore,
        json = json,
    )
}

