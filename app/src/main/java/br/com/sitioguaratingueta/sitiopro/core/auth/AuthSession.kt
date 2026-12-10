package br.com.sitioguaratingueta.sitiopro.core.auth

import br.com.sitioguaratingueta.sitiopro.core.network.UserRole

data class AuthenticatedUser(
    val id: Long,
    val name: String,
    val login: String,
    val role: UserRole,
)
