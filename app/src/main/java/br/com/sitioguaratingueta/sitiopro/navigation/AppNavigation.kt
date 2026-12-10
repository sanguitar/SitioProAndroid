package br.com.sitioguaratingueta.sitiopro.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import br.com.sitioguaratingueta.sitiopro.feature.home.HomeScreen
import br.com.sitioguaratingueta.sitiopro.feature.login.LoginScreen
import br.com.sitioguaratingueta.sitiopro.feature.login.LoginStatus
import br.com.sitioguaratingueta.sitiopro.feature.login.LoginViewModel
import br.com.sitioguaratingueta.sitiopro.feature.login.LoginViewModelFactory
import br.com.sitioguaratingueta.sitiopro.AppContainer

@Composable
fun AppNavigation(container: AppContainer) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Destinations.LOGIN,
    ) {
        composable(Destinations.LOGIN) {
            val factory = remember(container.authRepository) {
                LoginViewModelFactory(container.authRepository)
            }
            val loginViewModel: LoginViewModel = viewModel(factory = factory)
            val state by loginViewModel.state.collectAsState()

            LaunchedEffect(state.status) {
                if (state.status is LoginStatus.Success) {
                    navController.navigate(Destinations.HOME) {
                        popUpTo(Destinations.LOGIN) { inclusive = true }
                    }
                }
            }

            LoginScreen(
                state = state,
                onLoginChange = loginViewModel::onLoginChange,
                onPasswordChange = loginViewModel::onPasswordChange,
                onTogglePasswordVisibility = loginViewModel::togglePasswordVisibility,
                onSubmit = loginViewModel::submit,
            )
        }
        composable(Destinations.HOME) {
            HomeScreen()
        }
    }
}

