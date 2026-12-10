package br.com.sitioguaratingueta.sitiopro.feature.login

import br.com.sitioguaratingueta.sitiopro.core.auth.AuthenticatedUser
import br.com.sitioguaratingueta.sitiopro.core.auth.TokenStore
import br.com.sitioguaratingueta.sitiopro.core.network.ApiErrorResponse
import br.com.sitioguaratingueta.sitiopro.core.network.AuthApi
import br.com.sitioguaratingueta.sitiopro.core.network.LoginRequest
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.IOException
import java.net.SocketTimeoutException

class AuthRepository(
    private val authApi: AuthApi,
    private val tokenStore: TokenStore,
    private val json: Json,
) {
    suspend fun login(login: String, password: String): LoginResult = try {
        val response = authApi.login(LoginRequest(login = login, password = password))
        if (response.isSuccessful) {
            val body = response.body() ?: return LoginResult.Failure(LoginFailure.INVALID_RESPONSE)
            val user = AuthenticatedUser(
                id = body.user.id,
                name = body.user.name,
                login = body.user.login,
                role = body.user.role,
            )
            tokenStore.saveSession(
                accessToken = body.accessToken,
                refreshToken = body.refreshToken,
                user = user,
            )
            LoginResult.Success(user)
        } else {
            val apiError = response.errorBody()?.string()?.let(::decodeError)
            when (response.code()) {
                400 -> LoginResult.Failure(LoginFailure.INVALID_REQUEST, apiError?.message)
                401 -> LoginResult.Failure(LoginFailure.INVALID_CREDENTIALS)
                403 -> LoginResult.Failure(LoginFailure.FORBIDDEN)
                429 -> LoginResult.Failure(
                    failure = LoginFailure.RATE_LIMITED,
                    retryAfterSeconds = response.headers()["Retry-After"]?.toLongOrNull(),
                )
                else -> LoginResult.Failure(LoginFailure.SERVER_UNAVAILABLE)
            }
        }
    } catch (_: SocketTimeoutException) {
        LoginResult.Failure(LoginFailure.TIMEOUT)
    } catch (_: SerializationException) {
        LoginResult.Failure(LoginFailure.INVALID_RESPONSE)
    } catch (_: IOException) {
        LoginResult.Failure(LoginFailure.NETWORK_UNAVAILABLE)
    } catch (_: RuntimeException) {
        LoginResult.Failure(LoginFailure.INVALID_RESPONSE)
    }

    private fun decodeError(rawError: String): ApiErrorResponse? = runCatching {
        json.decodeFromString<ApiErrorResponse>(rawError)
    }.getOrNull()
}

sealed interface LoginResult {
    data class Success(val user: AuthenticatedUser) : LoginResult

    data class Failure(
        val failure: LoginFailure,
        val backendMessage: String? = null,
        val retryAfterSeconds: Long? = null,
    ) : LoginResult
}

enum class LoginFailure {
    INVALID_REQUEST,
    INVALID_CREDENTIALS,
    FORBIDDEN,
    RATE_LIMITED,
    NETWORK_UNAVAILABLE,
    TIMEOUT,
    SERVER_UNAVAILABLE,
    INVALID_RESPONSE,
}
