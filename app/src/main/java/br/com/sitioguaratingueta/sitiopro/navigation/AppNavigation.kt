package br.com.sitioguaratingueta.sitiopro.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import br.com.sitioguaratingueta.sitiopro.feature.home.HomeScreen
import br.com.sitioguaratingueta.sitiopro.feature.login.LoginScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Destinations.LOGIN,
    ) {
        composable(Destinations.LOGIN) {
            LoginScreen(
                onContinue = {
                    navController.navigate(Destinations.HOME) {
                        popUpTo(Destinations.LOGIN) { inclusive = true }
                    }
                },
            )
        }
        composable(Destinations.HOME) {
            HomeScreen()
        }
    }
}

