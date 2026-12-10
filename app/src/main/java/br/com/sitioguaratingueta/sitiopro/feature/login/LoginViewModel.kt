package br.com.sitioguaratingueta.sitiopro.feature.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {
    private val mutableState = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = mutableState.asStateFlow()

    fun onLoginChange(login: String) {
        mutableState.update { it.copy(login = login, status = LoginStatus.Idle) }
    }

    fun onPasswordChange(password: String) {
        mutableState.update { it.copy(password = password, status = LoginStatus.Idle) }
    }

    fun togglePasswordVisibility() {
        mutableState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun submit() {
        val current = mutableState.value
        if (current.status is LoginStatus.Loading) return
        if (current.login.isBlank() || current.password.isBlank()) {
            mutableState.update { it.copy(status = LoginStatus.Error(LoginFailure.INVALID_REQUEST)) }
            return
        }

        mutableState.update { it.copy(status = LoginStatus.Loading) }
        viewModelScope.launch {
            when (val result = authRepository.login(current.login.trim(), current.password)) {
                is LoginResult.Success -> mutableState.update {
                    it.copy(password = "", status = LoginStatus.Success)
                }
                is LoginResult.Failure -> mutableState.update {
                    it.copy(
                        status = LoginStatus.Error(
                            failure = result.failure,
                            retryAfterSeconds = result.retryAfterSeconds,
                        ),
                    )
                }
            }
        }
    }
}

data class LoginUiState(
    val login: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val status: LoginStatus = LoginStatus.Idle,
)

sealed interface LoginStatus {
    data object Idle : LoginStatus
    data object Loading : LoginStatus
    data object Success : LoginStatus
    data class Error(
        val failure: LoginFailure,
        val retryAfterSeconds: Long? = null,
    ) : LoginStatus
}

class LoginViewModelFactory(
    private val authRepository: AuthRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(LoginViewModel::class.java))
        return LoginViewModel(authRepository) as T
    }
}
