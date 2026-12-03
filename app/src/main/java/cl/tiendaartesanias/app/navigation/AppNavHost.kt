package cl.tiendaartesanias.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import cl.tiendaartesanias.app.core.di.rememberAppContainer
import cl.tiendaartesanias.app.feature.auth.LoginScreen
import cl.tiendaartesanias.app.feature.auth.RegistroScreen
import cl.tiendaartesanias.app.feature.catalogo.BuscarScreen
import cl.tiendaartesanias.app.feature.catalogo.DetalleScreen
import cl.tiendaartesanias.app.feature.carrito.CarritoScreen
import cl.tiendaartesanias.app.feature.catalogo.HomeScreen
import cl.tiendaartesanias.app.feature.checkout.CheckoutScreen
import cl.tiendaartesanias.app.feature.checkout.ConfirmacionScreen
import cl.tiendaartesanias.app.feature.favoritos.FavoritosScreen
import cl.tiendaartesanias.app.feature.pedidos.DetallePedidoScreen
import cl.tiendaartesanias.app.feature.pedidos.MisPedidosScreen
import cl.tiendaartesanias.app.feature.perfil.AjustesScreen
import cl.tiendaartesanias.app.feature.perfil.PerfilScreen
import cl.tiendaartesanias.app.feature.qr.QrScreen
import cl.tiendaartesanias.app.feature.splash.SplashScreen

private val rutasPublicas = setOf(Rutas.SPLASH, Rutas.LOGIN, Rutas.REGISTRO)

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    inicio: String = Rutas.SPLASH
) {
    val container = rememberAppContainer()
    val entrada by navController.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route
    val token by container.sessionDataStore.token.collectAsStateWithLifecycle(initialValue = "")

    var teniaSesion by remember { mutableStateOf(false) }

    val irAlCatalogo: () -> Unit = {
        navController.navigate(Rutas.HOME) {
            popUpTo(Rutas.HOME) { inclusive = false }
            launchSingleTop = true
        }
    }

    LaunchedEffect(token) {
        if (!token.isNullOrBlank()) {
            teniaSesion = true
        } else if (token == null && teniaSesion) {
            teniaSesion = false
            val ruta = navController.currentDestination?.route
            if (ruta != null && ruta !in rutasPublicas) {
                navController.navigate(Rutas.LOGIN) {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            }
            destinosBarra.forEach { navController.clearBackStack(it.ruta) }
            container.database.favoritoDao().limpiar()
            container.database.carritoLocalDao().limpiar()
            container.database.pedidoDao().limpiar()
        }
    }

    Scaffold(
        bottomBar = {
            if (muestraBarra(rutaActual)) {
                BarraInferior(navController = navController, rutaActual = rutaActual)
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = inicio,
            modifier = Modifier.padding(padding)
        ) {
            composable(Rutas.SPLASH) {
                SplashScreen(
                    onIrAHome = {
                        navController.navigate(Rutas.HOME) { popUpTo(Rutas.SPLASH) { inclusive = true } }
                    },
                    onIrALogin = {
                        navController.navigate(Rutas.LOGIN) { popUpTo(Rutas.SPLASH) { inclusive = true } }
                    }
                )
            }
            composable(Rutas.LOGIN) {
                LoginScreen(
                    onIngresado = {
                        navController.navigate(Rutas.HOME) { popUpTo(Rutas.LOGIN) { inclusive = true } }
                    },
                    onIrARegistro = { navController.navigate(Rutas.REGISTRO) }
                )
            }
            composable(Rutas.REGISTRO) {
                RegistroScreen(
                    onRegistrado = {
                        navController.navigate(Rutas.HOME) { popUpTo(Rutas.LOGIN) { inclusive = true } }
                    },
                    onVolver = { navController.popBackStack() }
                )
            }
            composable(Rutas.HOME) {
                HomeScreen(
                    onBuscar = { navController.navigate(Rutas.BUSCAR) },
                    onEscanear = { navController.navigate(Rutas.QR) },
                    onProducto = { id -> navController.navigate(Rutas.detalle(id)) }
                )
            }
            composable(Rutas.BUSCAR) {
                BuscarScreen(
                    onVolver = { navController.popBackStack() },
                    onProducto = { id -> navController.navigate(Rutas.detalle(id)) }
                )
            }
            composable(
                route = Rutas.DETALLE,
                arguments = listOf(navArgument("productoId") { type = NavType.LongType }),
                deepLinks = listOf(
                    navDeepLink { uriPattern = "aleoyleo://producto/{productoId}" },
                    navDeepLink { uriPattern = "https://aleoyleo.cl/p/{productoId}" }
                )
            ) { entradaDetalle ->
                DetalleScreen(
                    productoId = entradaDetalle.arguments?.getLong("productoId") ?: 0L,
                    onVolver = { navController.popBackStack() }
                )
            }
            composable(Rutas.FAVORITOS) {
                FavoritosScreen(
                    onProducto = { id -> navController.navigate(Rutas.detalle(id)) },
                    onIrAlCatalogo = irAlCatalogo
                )
            }
            composable(Rutas.CARRITO) {
                CarritoScreen(
                    onProducto = { id -> navController.navigate(Rutas.detalle(id)) },
                    onCheckout = { navController.navigate(Rutas.CHECKOUT) },
                    onIrAlCatalogo = irAlCatalogo
                )
            }
            composable(Rutas.CHECKOUT) {
                CheckoutScreen(
                    onVolver = { navController.popBackStack() },
                    onConfirmado = { id ->
                        navController.navigate(Rutas.confirmacion(id)) {
                            popUpTo(Rutas.HOME) { inclusive = false }
                        }
                    }
                )
            }
            composable(
                route = Rutas.CONFIRMACION,
                arguments = listOf(navArgument("pedidoId") { type = NavType.LongType })
            ) { entradaConfirmacion ->
                ConfirmacionScreen(
                    pedidoId = entradaConfirmacion.arguments?.getLong("pedidoId") ?: 0L,
                    onInicio = irAlCatalogo,
                    onMisPedidos = {
                        navController.navigate(Rutas.MIS_PEDIDOS) {
                            popUpTo(Rutas.HOME) { inclusive = false }
                        }
                    }
                )
            }
            composable(Rutas.MIS_PEDIDOS) {
                MisPedidosScreen(
                    onPedido = { id -> navController.navigate(Rutas.detallePedido(id)) },
                    onIrAlCatalogo = irAlCatalogo
                )
            }
            composable(
                route = Rutas.DETALLE_PEDIDO,
                arguments = listOf(navArgument("pedidoId") { type = NavType.LongType })
            ) { entradaPedido ->
                DetallePedidoScreen(
                    pedidoId = entradaPedido.arguments?.getLong("pedidoId") ?: 0L,
                    onVolver = { navController.popBackStack() }
                )
            }
            composable(Rutas.PERFIL) {
                PerfilScreen(onAjustes = { navController.navigate(Rutas.AJUSTES) })
            }
            composable(Rutas.AJUSTES) {
                AjustesScreen(onVolver = { navController.popBackStack() })
            }
            composable(Rutas.QR) {
                QrScreen(
                    onVolver = { navController.popBackStack() },
                    onProducto = { id ->
                        navController.navigate(Rutas.detalle(id)) {
                            popUpTo(Rutas.QR) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
