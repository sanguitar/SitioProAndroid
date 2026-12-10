package br.com.sitioguaratingueta.sitiopro.feature.login

import br.com.sitioguaratingueta.sitiopro.core.auth.TokenCipher
import br.com.sitioguaratingueta.sitiopro.core.auth.TokenPreferences
import br.com.sitioguaratingueta.sitiopro.core.auth.TokenStore
import br.com.sitioguaratingueta.sitiopro.core.network.AuthApi
import br.com.sitioguaratingueta.sitiopro.core.network.LoginRequest
import br.com.sitioguaratingueta.sitiopro.core.network.LoginResponse
import br.com.sitioguaratingueta.sitiopro.core.network.UserRole
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class AuthRepositoryTest {
    private lateinit var server: MockWebServer
    private lateinit var tokenStore: TokenStore
    private lateinit var repository: AuthRepository
    private val json = Json { ignoreUnknownKeys = true }

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        tokenStore = TokenStore(ReverseCipher(), MemoryTokenPreferences())
        repository = repositoryFor(server, tokenStore)
    }

    @After
    fun tearDown() {
        runCatching { server.shutdown() }
    }

    @Test
    fun `login sucesso persiste tokens e retorna usuario admin`() = runBlocking {
        server.enqueue(successResponse(role = "ADMIN"))

        val result = repository.login("sanderson", "senha-local")

        assertTrue(result is LoginResult.Success)
        val success = result as LoginResult.Success
        assertEquals(UserRole.ADMIN, success.user.role)
        assertEquals("Sânderson", success.user.name)
        assertEquals("access-secret", tokenStore.accessToken)
        assertEquals("refresh-secret", tokenStore.readRefreshToken())
        assertEquals("/api/v1/auth/login", server.takeRequest().path)
    }

    @Test
    fun `credencial invalida retorna falha uniforme`() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(401)
                .setHeader("Content-Type", "application/json")
                .setBody("""{"status":401,"code":"UNAUTHORIZED","message":"Credenciais inválidas"}"""),
        )

        val result = repository.login("inexistente", "incorreta")

        assertTrue(result is LoginResult.Failure)
        assertEquals(LoginFailure.INVALID_CREDENTIALS, (result as LoginResult.Failure).failure)
        assertNull(tokenStore.accessToken)
    }

    @Test
    fun `rate limit preserva retry after`() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(429)
                .setHeader("Retry-After", "45")
                .setHeader("Content-Type", "application/json")
                .setBody("""{"status":429,"code":"RATE_LIMITED","message":"Aguarde"}"""),
        )

        val result = repository.login("sanderson", "senha")

        assertTrue(result is LoginResult.Failure)
        val failure = result as LoginResult.Failure
        assertEquals(LoginFailure.RATE_LIMITED, failure.failure)
        assertEquals(45L, failure.retryAfterSeconds)
    }

    @Test
    fun `erro de rede produz falha amigavel`() = runBlocking {
        server.shutdown()

        val result = repository.login("sanderson", "senha")

        assertTrue(result is LoginResult.Failure)
        assertEquals(LoginFailure.NETWORK_UNAVAILABLE, (result as LoginResult.Failure).failure)
    }

    @Test
    fun `parsing aceita perfil operador`() = runBlocking {
        server.enqueue(successResponse(role = "OPERADOR"))

        val result = repository.login("operador", "senha")

        assertTrue(result is LoginResult.Success)
        assertEquals(UserRole.OPERADOR, (result as LoginResult.Success).user.role)
    }

    @Test
    fun `dto nunca exibe senha ou tokens em representacao textual`() {
        val request = LoginRequest("sanderson", "password-secret")
        val response = json.decodeFromString<LoginResponse>(SUCCESS_BODY)

        assertFalse(request.toString().contains("password-secret"))
        assertFalse(response.toString().contains("access-secret"))
        assertFalse(response.toString().contains("refresh-secret"))
    }

    private fun repositoryFor(server: MockWebServer, tokenStore: TokenStore): AuthRepository {
        val api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(AuthApi::class.java)
        return AuthRepository(api, tokenStore, json)
    }

    private fun successResponse(role: String): MockResponse = MockResponse()
        .setResponseCode(200)
        .setHeader("Content-Type", "application/json")
        .setBody(SUCCESS_BODY.replace("ADMIN", role))

    private class ReverseCipher : TokenCipher {
        override fun encrypt(value: String): String = "encrypted:${value.reversed()}"
        override fun decrypt(value: String): String? = value.removePrefix("encrypted:").reversed()
    }

    private class MemoryTokenPreferences : TokenPreferences {
        private var value: String? = null
        override fun saveEncryptedRefreshToken(value: String) {
            this.value = value
        }
        override fun readEncryptedRefreshToken(): String? = value
        override fun clearRefreshToken() {
            value = null
        }
    }

    private companion object {
        val SUCCESS_BODY = """
            {
              "accessToken": "access-secret",
              "refreshToken": "refresh-secret",
              "tokenType": "Bearer",
              "expiresIn": 900,
              "refreshExpiresIn": 2592000,
              "user": {
                "id": 1,
                "name": "Sânderson",
                "login": "sanderson",
                "role": "ADMIN"
              }
            }
        """.trimIndent()
    }
}
