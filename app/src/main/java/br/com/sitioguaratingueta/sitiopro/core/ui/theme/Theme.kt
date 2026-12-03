package br.com.sitioguaratingueta.sitiopro.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = ForestGreen,
    secondary = FieldGreen,
    tertiary = HarvestGold,
    background = Sand,
    surface = Sand,
    onBackground = Graphite,
    onSurface = Graphite,
)

private val DarkColors = darkColorScheme(
    primary = LightGreen,
    secondary = HarvestGold,
    tertiary = Earth,
    background = Graphite,
    surface = ForestGreen,
)

@Composable
fun SitioProTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = SitioProTypography,
        content = content,
    )
}

