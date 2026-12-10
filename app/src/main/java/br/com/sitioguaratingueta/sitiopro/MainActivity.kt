package br.com.sitioguaratingueta.sitiopro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.com.sitioguaratingueta.sitiopro.core.ui.theme.SitioProTheme
import br.com.sitioguaratingueta.sitiopro.navigation.AppNavigation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SitioProTheme {
                AppNavigation(container = (application as SitioProApplication).container)
            }
        }
    }
}

