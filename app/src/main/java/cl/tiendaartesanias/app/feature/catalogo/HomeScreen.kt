package cl.tiendaartesanias.app.feature.catalogo

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.tiendaartesanias.app.core.di.rememberAppContainer
import cl.tiendaartesanias.app.core.ui.components.AvisoBanner
import cl.tiendaartesanias.app.core.ui.components.CargandoVista
import cl.tiendaartesanias.app.core.ui.components.ErrorVista
import cl.tiendaartesanias.app.core.ui.components.FiltroCategorias
import cl.tiendaartesanias.app.core.ui.components.GrillaProductos
import cl.tiendaartesanias.app.core.ui.components.VacioVista
import cl.tiendaartesanias.app.core.ui.rememberModoSimplificado

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onBuscar: () -> Unit,
    onEscanear: () -> Unit,
    onProducto: (Long) -> Unit
) {
    val container = rememberAppContainer()
    val viewModel: HomeViewModel = viewModel(
        factory = viewModelFactory {
            initializer { HomeViewModel(container.catalogoRepository) }
        }
    )
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val simplificado = rememberModoSimplificado()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ale y Leo") },
                actions = {
                    IconButton(onClick = onBuscar) {
                        Icon(Icons.Outlined.Search, contentDescription = "Buscar")
                    }
                    IconButton(onClick = onEscanear) {
                        Icon(Icons.Outlined.QrCodeScanner, contentDescription = "Escanear QR")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            FiltroCategorias(
                categorias = estado.categorias,
                seleccionada = estado.categoriaId,
                onSeleccionar = viewModel::seleccionarCategoria
            )
            Spacer(Modifier.height(8.dp))
            val aviso = estado.aviso
            if (aviso != null) AvisoBanner(aviso)
            val error = estado.error
            when {
                estado.cargando -> CargandoVista()
                error != null -> ErrorVista(mensaje = error, onReintentar = viewModel::reintentar)
                estado.productos.isEmpty() -> VacioVista(mensaje = "No hay artesanías en esta categoría")
                else -> GrillaProductos(
                    productos = estado.productos,
                    onProducto = onProducto,
                    cargandoMas = estado.cargandoMas,
                    onFinal = viewModel::cargarMas,
                    columnas = if (simplificado) 1 else 2
                )
            }
        }
    }
}
