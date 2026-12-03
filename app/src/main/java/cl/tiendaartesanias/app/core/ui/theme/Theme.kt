package cl.tiendaartesanias.app.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

private val PaletaNormal = lightColorScheme(
    primary = VerdePrincipal,
    onPrimary = Blanco,
    primaryContainer = VerdeClaro,
    onPrimaryContainer = VerdeOscuro,
    secondary = CafeMedio,
    onSecondary = Blanco,
    secondaryContainer = CafeClaro,
    onSecondaryContainer = TextoOscuro,
    background = CremaFondo,
    onBackground = TextoOscuro,
    surface = Blanco,
    onSurface = TextoOscuro,
    error = ErrorRojo,
    onError = Blanco
)

private val PaletaAccesible = lightColorScheme(
    primary = VerdeAltoContraste,
    onPrimary = Blanco,
    primaryContainer = VerdePrincipal,
    onPrimaryContainer = Blanco,
    secondary = TextoOscuro,
    onSecondary = Blanco,
    secondaryContainer = CafeClaro,
    onSecondaryContainer = TextoOscuro,
    background = CremaAltoContraste,
    onBackground = TextoOscuro,
    surface = Blanco,
    onSurface = TextoOscuro,
    error = ErrorRojo,
    onError = Blanco
)

@Composable
fun TiendaArtesaniasTheme(
    modoSimplificado: Boolean = false,
    content: @Composable () -> Unit
) {
    val colores = if (modoSimplificado) PaletaAccesible else PaletaNormal
    val tipografia = if (modoSimplificado) TypographyAccesible else TypographyNormal

    val densidad = if (modoSimplificado) {
        Density(density = LocalDensity.current.density * 1.1f, fontScale = LocalDensity.current.fontScale * 1.1f)
    } else {
        LocalDensity.current
    }

    CompositionLocalProvider(LocalDensity provides densidad) {
        MaterialTheme(
            colorScheme = colores,
            typography = tipografia,
            content = content
        )
    }
}
