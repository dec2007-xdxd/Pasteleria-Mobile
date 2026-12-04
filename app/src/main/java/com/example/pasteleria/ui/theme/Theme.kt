
package com.example.pasteleria.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val PasteleriaColorScheme = lightColorScheme(

    primary = RosaIntenso,
    onPrimary = Blanco,

    primaryContainer = RosaClaro,
    onPrimaryContainer = MalvaOscuro,

    secondary = RosaPastel,
    onSecondary = MalvaOscuro,

    secondaryContainer = RosaClaro,
    onSecondaryContainer = MalvaOscuro,

    background = FondoCrema,
    onBackground = MalvaOscuro,

    surface = Blanco,
    onSurface = MalvaOscuro,

    surfaceVariant = RosaClaro,
    onSurfaceVariant = MalvaOscuro,

    outline = RosaIntenso,

    error = Error,
    onError = Blanco
)

private val PasteleriaDarkColorScheme = darkColorScheme(

    primary = RosaBrillante,
    onPrimary = RosaOscuro,

    primaryContainer = RosaOscuro,
    onPrimaryContainer = TextoClaro,

    secondary = RosaPastel,
    onSecondary = FondoOscuro,

    secondaryContainer = SuperficieOscura,
    onSecondaryContainer = TextoClaro,

    background = FondoOscuro,
    onBackground = TextoClaro,

    surface = SuperficieOscura,
    onSurface = TextoClaro,

    surfaceVariant = RosaOscuro,
    onSurfaceVariant = TextoClaro,

    outline = RosaPastel
)

@Composable
fun PasteleriaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {

    val colores = if (darkTheme) {
        PasteleriaDarkColorScheme
    } else {
        PasteleriaColorScheme
    }

    MaterialTheme(
        colorScheme = colores,
        typography = Typography,
        content = content
    )
}
