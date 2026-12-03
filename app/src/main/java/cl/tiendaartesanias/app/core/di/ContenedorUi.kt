package cl.tiendaartesanias.app.core.di

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import cl.tiendaartesanias.app.TiendaArtesaniasApp

@Composable
fun rememberAppContainer(): AppContainer {
    val context = LocalContext.current
    return remember(context) { (context.applicationContext as TiendaArtesaniasApp).container }
}
