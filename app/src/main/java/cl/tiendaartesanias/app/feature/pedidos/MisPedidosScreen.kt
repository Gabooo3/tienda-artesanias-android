package cl.tiendaartesanias.app.feature.pedidos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.tiendaartesanias.app.core.database.entity.PedidoConItems
import cl.tiendaartesanias.app.core.di.rememberAppContainer
import cl.tiendaartesanias.app.core.ui.components.AvisoBanner
import cl.tiendaartesanias.app.core.ui.components.CargandoVista
import cl.tiendaartesanias.app.core.ui.components.VacioVista
import cl.tiendaartesanias.app.core.ui.formatoFecha
import cl.tiendaartesanias.app.core.ui.formatoPrecio

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisPedidosScreen(
    onPedido: (Long) -> Unit,
    onIrAlCatalogo: () -> Unit
) {
    val container = rememberAppContainer()
    val viewModel: MisPedidosViewModel = viewModel(
        factory = viewModelFactory {
            initializer { MisPedidosViewModel(container.pedidosRepository) }
        }
    )
    val items by viewModel.items.collectAsStateWithLifecycle()
    val sincronizando by viewModel.sincronizando.collectAsStateWithLifecycle()
    val aviso by viewModel.aviso.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis pedidos") },
                actions = {
                    IconButton(onClick = viewModel::sincronizar, enabled = !sincronizando) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Actualizar")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (sincronizando) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            aviso?.let { AvisoBanner(it) }
            val lista = items
            when {
                lista == null -> CargandoVista()
                lista.isEmpty() && sincronizando -> CargandoVista()
                lista.isEmpty() -> VacioVista(
                    mensaje = "Aún no tienes pedidos",
                    icono = Icons.AutoMirrored.Outlined.ReceiptLong,
                    textoAccion = "Ver catálogo",
                    onAccion = onIrAlCatalogo
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(lista, key = { it.pedido.id }) { pedido ->
                        FilaPedido(pedido = pedido, onClick = { onPedido(pedido.pedido.id) })
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilaPedido(pedido: PedidoConItems, onClick: () -> Unit) {
    val p = pedido.pedido
    val articulos = pedido.items.sumOf { it.cantidad }
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = p.codigo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                EstadoPedidoChip(p.estado)
            }
            Text(text = formatoFecha(p.creadoEn), style = MaterialTheme.typography.bodyMedium)
            Row {
                Text(
                    text = if (articulos == 1) "1 artículo" else "$articulos artículos",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = formatoPrecio(p.total),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
