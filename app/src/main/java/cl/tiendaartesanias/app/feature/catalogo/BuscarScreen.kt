package cl.tiendaartesanias.app.feature.catalogo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.tiendaartesanias.app.core.di.rememberAppContainer
import cl.tiendaartesanias.app.core.ui.UiState
import cl.tiendaartesanias.app.core.ui.components.CargandoVista
import cl.tiendaartesanias.app.core.ui.components.ErrorVista
import cl.tiendaartesanias.app.core.ui.components.FiltroCategorias
import cl.tiendaartesanias.app.core.ui.components.GrillaProductos
import cl.tiendaartesanias.app.core.ui.components.VacioVista

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuscarScreen(
    onVolver: () -> Unit,
    onProducto: (Long) -> Unit
) {
    val container = rememberAppContainer()
    val viewModel: BuscarViewModel = viewModel(
        factory = viewModelFactory {
            initializer { BuscarViewModel(container.catalogoRepository) }
        }
    )
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val foco = remember { FocusRequester() }
    var menuOrden by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { foco.requestFocus() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Buscar") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = estado.filtros.texto,
                onValueChange = viewModel::cambiarTexto,
                placeholder = { Text("Chal, cerámica, plata...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (estado.filtros.texto.isNotEmpty()) {
                        IconButton(onClick = { viewModel.cambiarTexto("") }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Borrar")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .focusRequester(foco)
            )
            Spacer(Modifier.height(8.dp))
            FiltroCategorias(
                categorias = estado.categorias,
                seleccionada = estado.filtros.categoriaId,
                onSeleccionar = viewModel::cambiarCategoria
            )
            Row(modifier = Modifier.padding(horizontal = 12.dp)) {
                Box {
                    OutlinedButton(onClick = { menuOrden = true }) {
                        Icon(Icons.AutoMirrored.Outlined.Sort, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(estado.filtros.orden.etiqueta)
                    }
                    DropdownMenu(expanded = menuOrden, onDismissRequest = { menuOrden = false }) {
                        OrdenCatalogo.entries.forEach { orden ->
                            DropdownMenuItem(
                                text = { Text(orden.etiqueta) },
                                onClick = {
                                    menuOrden = false
                                    viewModel.cambiarOrden(orden)
                                }
                            )
                        }
                    }
                }
            }
            when (val resultado = estado.resultado) {
                is UiState.Cargando -> CargandoVista()
                is UiState.Vacio -> VacioVista(mensaje = "No encontramos artesanías con esos filtros")
                is UiState.Error -> ErrorVista(mensaje = resultado.mensaje, onReintentar = viewModel::reintentar)
                is UiState.Exito -> GrillaProductos(productos = resultado.data, onProducto = onProducto)
            }
        }
    }
}
