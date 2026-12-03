package cl.tiendaartesanias.app.feature.carrito

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.tiendaartesanias.app.core.database.entity.CarritoItemLocalEntity
import cl.tiendaartesanias.app.core.di.rememberAppContainer
import cl.tiendaartesanias.app.core.ui.components.AvisoBanner
import cl.tiendaartesanias.app.core.ui.components.CargandoVista
import cl.tiendaartesanias.app.core.ui.components.VacioVista
import cl.tiendaartesanias.app.core.ui.formatoPrecio
import cl.tiendaartesanias.app.core.ui.rememberModoSimplificado
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarritoScreen(
    onProducto: (Long) -> Unit,
    onCheckout: () -> Unit,
    onIrAlCatalogo: () -> Unit
) {
    val container = rememberAppContainer()
    val viewModel: CarritoViewModel = viewModel(
        factory = viewModelFactory {
            initializer { CarritoViewModel(container.carritoRepository) }
        }
    )
    val items by viewModel.items.collectAsStateWithLifecycle()
    val sincronizando by viewModel.sincronizando.collectAsStateWithLifecycle()
    val aviso by viewModel.aviso.collectAsStateWithLifecycle()
    val ocupados by viewModel.ocupados.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var confirmarVaciar by rememberSaveable { mutableStateOf(false) }
    val simplificado = rememberModoSimplificado()

    LaunchedEffect(viewModel) {
        viewModel.mensajes.collect { snackbar.showSnackbar(it) }
    }

    val lista = items

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Carrito") },
                actions = {
                    if (!lista.isNullOrEmpty()) {
                        IconButton(onClick = { confirmarVaciar = true }, enabled = !sincronizando) {
                            Icon(Icons.Outlined.DeleteSweep, contentDescription = "Vaciar carrito")
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (!lista.isNullOrEmpty()) {
                ResumenCarrito(
                    items = lista,
                    habilitado = !sincronizando && ocupados.isEmpty(),
                    onCheckout = onCheckout
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (sincronizando) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            aviso?.let { AvisoBanner(it) }
            when {
                lista == null -> CargandoVista()
                lista.isEmpty() && sincronizando -> CargandoVista()
                lista.isEmpty() -> VacioVista(
                    mensaje = "Tu carrito está vacío",
                    icono = Icons.Outlined.ShoppingCart,
                    textoAccion = "Ver catálogo",
                    onAccion = onIrAlCatalogo
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(lista, key = { it.productoId }) { item ->
                        FilaCarrito(
                            item = item,
                            ocupado = item.productoId in ocupados,
                            simplificado = simplificado,
                            onProducto = { onProducto(item.productoId) },
                            onCantidad = { viewModel.cambiarCantidad(item, it) },
                            onQuitar = { viewModel.quitar(item.productoId) }
                        )
                    }
                }
            }
        }
    }

    if (confirmarVaciar) {
        AlertDialog(
            onDismissRequest = { confirmarVaciar = false },
            title = { Text("Vaciar carrito") },
            text = { Text("¿Quieres quitar todas las artesanías del carrito?") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarVaciar = false
                    viewModel.vaciar()
                }) { Text("Vaciar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarVaciar = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun FilaCarrito(
    item: CarritoItemLocalEntity,
    ocupado: Boolean,
    simplificado: Boolean,
    onProducto: () -> Unit,
    onCantidad: (Int) -> Unit,
    onQuitar: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(10.dp)) {
            AsyncImage(
                model = item.imagenUrl,
                contentDescription = item.nombre,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .clickable(onClick = onProducto)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = item.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).clickable(onClick = onProducto)
                    )
                    if (!simplificado) {
                        IconButton(onClick = onQuitar, enabled = !ocupado) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Quitar ${item.nombre}")
                        }
                    }
                }
                Text(
                    text = formatoPrecio(item.precioUnitario) + " c/u",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (item.stockDisponible <= 0) {
                    Text(
                        text = "Ya no está disponible. Quítalo para continuar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                } else if (item.sinStockSuficiente()) {
                    Text(
                        text = "Solo quedan ${item.stockDisponible}. Ajusta la cantidad.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onCantidad(item.cantidad - 1) }, enabled = !ocupado && item.cantidad > 1) {
                        Icon(Icons.Outlined.Remove, contentDescription = "Quitar uno")
                    }
                    Text(text = item.cantidad.toString(), style = MaterialTheme.typography.titleMedium)
                    IconButton(
                        onClick = { onCantidad(item.cantidad + 1) },
                        enabled = !ocupado && item.cantidad < item.stockDisponible
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = "Agregar uno")
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = formatoPrecio(item.precioUnitario * item.cantidad),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (simplificado) {
                    OutlinedButton(onClick = onQuitar, enabled = !ocupado, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Outlined.Delete, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Quitar del carrito")
                    }
                }
            }
        }
    }
}

@Composable
private fun ResumenCarrito(
    items: List<CarritoItemLocalEntity>,
    habilitado: Boolean,
    onCheckout: () -> Unit
) {
    val hayProblemas = items.any { it.sinStockSuficiente() }
    Surface(tonalElevation = 3.dp) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Subtotal (${items.sumOf { it.cantidad }} artículos)",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = formatoPrecio(items.subtotal()),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onCheckout,
                enabled = habilitado && !hayProblemas,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text(if (hayProblemas) "Revisa el stock para continuar" else "Continuar con el pedido")
            }
        }
    }
}
