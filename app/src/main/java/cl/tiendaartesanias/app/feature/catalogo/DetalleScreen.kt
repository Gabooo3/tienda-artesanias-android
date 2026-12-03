package cl.tiendaartesanias.app.feature.catalogo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.tiendaartesanias.app.core.di.rememberAppContainer
import cl.tiendaartesanias.app.core.network.dto.ProductoDto
import cl.tiendaartesanias.app.core.ui.UiState
import cl.tiendaartesanias.app.core.ui.components.CargandoVista
import cl.tiendaartesanias.app.core.ui.components.ErrorVista
import cl.tiendaartesanias.app.core.ui.formatoPrecio
import cl.tiendaartesanias.app.core.ui.textoStock
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleScreen(
    productoId: Long,
    onVolver: () -> Unit
) {
    val container = rememberAppContainer()
    val viewModel: DetalleViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                DetalleViewModel(
                    productoId,
                    container.catalogoRepository,
                    container.carritoRepository,
                    container.favoritosRepository
                )
            }
        }
    )
    val producto by viewModel.producto.collectAsStateWithLifecycle()
    val cantidad by viewModel.cantidad.collectAsStateWithLifecycle()
    val agregando by viewModel.agregando.collectAsStateWithLifecycle()
    val esFavorito by viewModel.esFavorito.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.mensajes.collect { snackbar.showSnackbar(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (producto is UiState.Exito) {
                        IconButton(onClick = viewModel::alternarFavorito) {
                            Icon(
                                imageVector = if (esFavorito) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (esFavorito) "Quitar de favoritos" else "Agregar a favoritos",
                                tint = if (esFavorito) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        when (val estado = producto) {
            is UiState.Cargando -> CargandoVista(Modifier.padding(padding))
            is UiState.Vacio -> CargandoVista(Modifier.padding(padding))
            is UiState.Error -> ErrorVista(
                mensaje = estado.mensaje,
                modifier = Modifier.padding(padding),
                onReintentar = viewModel::cargar
            )
            is UiState.Exito -> ContenidoDetalle(
                producto = estado.data,
                cantidad = cantidad,
                agregando = agregando,
                onCantidad = viewModel::cambiarCantidad,
                onAgregar = viewModel::agregarAlCarrito,
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
private fun ContenidoDetalle(
    producto: ProductoDto,
    cantidad: Int,
    agregando: Boolean,
    onCantidad: (Int) -> Unit,
    onAgregar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AsyncImage(
            model = producto.imagenUrl,
            contentDescription = producto.nombre,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .background(MaterialTheme.colorScheme.secondaryContainer)
        )
        Column(modifier = Modifier.padding(16.dp)) {
            producto.categoriaNombre?.let {
                Text(text = it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
            }
            Text(text = producto.nombre, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                text = formatoPrecio(producto.precio),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = textoStock(producto.stock),
                style = MaterialTheme.typography.bodyMedium,
                color = if (producto.stock <= 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
            )
            producto.descripcion?.let {
                Spacer(Modifier.height(16.dp))
                Text(text = it, style = MaterialTheme.typography.bodyLarge)
            }
            producto.materiales?.let {
                Spacer(Modifier.height(16.dp))
                Text(text = "Materiales y técnica", style = MaterialTheme.typography.titleMedium)
                Text(text = it, style = MaterialTheme.typography.bodyLarge)
            }
            Spacer(Modifier.height(24.dp))
            if (producto.stock > 1) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedIconButton(onClick = { onCantidad(cantidad - 1) }, enabled = cantidad > 1) {
                        Icon(Icons.Outlined.Remove, contentDescription = "Quitar uno")
                    }
                    Text(text = cantidad.toString(), style = MaterialTheme.typography.titleLarge)
                    OutlinedIconButton(onClick = { onCantidad(cantidad + 1) }, enabled = cantidad < producto.stock) {
                        Icon(Icons.Outlined.Add, contentDescription = "Agregar uno")
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
            Button(
                onClick = onAgregar,
                enabled = producto.stock > 0 && !agregando,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                if (agregando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(if (producto.stock > 0) "Agregar al carrito" else "Agotado")
                }
            }
        }
    }
}
