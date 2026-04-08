package com.example.agenda_movil.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val EsquemaOscuro = darkColorScheme(
    primary = RojoSangre,
    secondary = AzulBlumbago,
    background = Negro,
    surface = GrisMedio,
    onPrimary = Blanco,
    onSecondary = Blanco,
    onBackground = TextoClaro,
    onSurface = TextoClaro,
    error = RojoError,
    surfaceVariant = GrisOscuro,
    onSurfaceVariant = TextoClaro
)

private val EsquemaClaro = lightColorScheme(
    primary = AzulBlumbago,
    secondary = AzulClaro,
    background = Blanco,
    surface = BlancoGris,
    onPrimary = Blanco,
    onSecondary = Blanco,
    onBackground = TextoOscuro,
    onSurface = TextoOscuro,
    error = RojoError,
    surfaceVariant = BlancoGris,
    onSurfaceVariant = TextoOscuro
)

@Composable
fun AgendaMovilTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colores = if (darkTheme) EsquemaOscuro else EsquemaClaro

    MaterialTheme(
        colorScheme = colores,
        typography = Typography,
        content = content
    )
}