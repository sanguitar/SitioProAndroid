package br.com.sitioguaratingueta.sitiopro.core.network

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val login: String,
    val password: String,
) {
    override fun toString(): String = "LoginRequest(login=$login, password=[REDACTED])"
}

@Serializable
data class LoginResponse(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String,
    val expiresIn: Long,
    val refreshExpiresIn: Long,
    val user: MobileUser,
) {
    override fun toString(): String =
        "LoginResponse(accessToken=[REDACTED], refreshToken=[REDACTED], " +
            "tokenType=$tokenType, expiresIn=$expiresIn, refreshExpiresIn=$refreshExpiresIn, user=$user)"
}

@Serializable
data class MobileUser(
    val id: Long,
    val name: String,
    val login: String,
    val role: UserRole,
)

@Serializable
enum class UserRole {
    ADMIN,
    OPERADOR,
}

@Serializable
data class ApiErrorResponse(
    val timestamp: String? = null,
    val status: Int? = null,
    val code: String? = null,
    val message: String? = null,
    val path: String? = null,
    val requestId: String? = null,
    val fieldErrors: List<ApiFieldError> = emptyList(),
    val error: String? = null,
)

@Serializable
data class ApiFieldError(
    val field: String? = null,
    val code: String? = null,
    val message: String? = null,
)
