package cl.tiendaartesanias.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController

data class DestinoBarra(val ruta: String, val etiqueta: String, val icono: ImageVector)

val destinosBarra = listOf(
    DestinoBarra(Rutas.HOME, "Inicio", Icons.Outlined.Home),
    DestinoBarra(Rutas.FAVORITOS, "Favoritos", Icons.Outlined.FavoriteBorder),
    DestinoBarra(Rutas.CARRITO, "Carrito", Icons.Outlined.ShoppingCart),
    DestinoBarra(Rutas.MIS_PEDIDOS, "Pedidos", Icons.AutoMirrored.Outlined.ReceiptLong),
    DestinoBarra(Rutas.PERFIL, "Perfil", Icons.Outlined.Person)
)

fun muestraBarra(ruta: String?): Boolean = destinosBarra.any { it.ruta == ruta }

@Composable
fun BarraInferior(navController: NavHostController, rutaActual: String?) {
    NavigationBar {
        destinosBarra.forEach { destino ->
            NavigationBarItem(
                selected = rutaActual == destino.ruta,
                onClick = {
                    navController.navigate(destino.ruta) {
                        popUpTo(Rutas.HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(destino.icono, contentDescription = destino.etiqueta) },
                label = { Text(destino.etiqueta) }
            )
        }
    }
}
