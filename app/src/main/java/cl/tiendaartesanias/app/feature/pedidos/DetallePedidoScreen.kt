package cl.tiendaartesanias.app.feature.pedidos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.tiendaartesanias.app.core.database.entity.PedidoConItems
import cl.tiendaartesanias.app.core.di.rememberAppContainer
import cl.tiendaartesanias.app.core.ui.components.AvisoBanner
import cl.tiendaartesanias.app.core.ui.components.CargandoVista
import cl.tiendaartesanias.app.core.ui.components.ErrorVista
import cl.tiendaartesanias.app.core.ui.formatoFecha
import cl.tiendaartesanias.app.core.ui.formatoPrecio
import cl.tiendaartesanias.app.core.ui.textoEstadoPedido

private val pasosPedido = listOf("PENDIENTE", "EN_PREPARACION", "LISTO", "ENTREGADO")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetallePedidoScreen(
    pedidoId: Long,
    onVolver: () -> Unit
) {
    val container = rememberAppContainer()
    val viewModel: DetallePedidoViewModel = viewModel(
        factory = viewModelFactory {
            initializer { DetallePedidoViewModel(pedidoId, container.pedidosRepository) }
        }
    )
    val pedido by viewModel.pedido.collectAsStateWithLifecycle()
    val cargando by viewModel.cargando.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del pedido") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::actualizar, enabled = !cargando) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Actualizar")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (cargando) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            val actual = pedido
            val mensajeError = error
            when {
                actual != null -> {
                    if (mensajeError != null) AvisoBanner("No se pudo actualizar. Mostrando la última versión guardada.")
                    ContenidoPedido(actual)
                }
                cargando -> CargandoVista()
                else -> ErrorVista(
                    mensaje = mensajeError ?: "No encontramos el pedido",
                    onReintentar = viewModel::actualizar
                )
            }
        }
    }
}

@Composable
private fun ContenidoPedido(datos: PedidoConItems) {
    val p = datos.pedido
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(p.codigo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(formatoFecha(p.creadoEn), style = MaterialTheme.typography.bodyMedium)
            }
            EstadoPedidoChip(p.estado)
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Seguimiento", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                if (p.estado == "CANCELADO") {
                    Text(
                        text = "Este pedido fue cancelado.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge
                    )
                } else {
                    val actual = pasosPedido.indexOf(p.estado)
                    pasosPedido.forEachIndexed { i, paso ->
                        val hecho = i <= actual
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = if (hecho) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                                contentDescription = null,
                                tint = if (hecho) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = textoEstadoPedido(paso),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (i == actual) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Artesanías", style = MaterialTheme.typography.titleMedium)
                datos.items.forEach { item ->
                    Row {
                        Text(
                            text = "${item.cantidad} × ${item.nombre}",
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(formatoPrecio(item.subtotal))
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                FilaMonto("Subtotal", formatoPrecio(p.subtotal))
                FilaMonto("Envío", if (p.costoEnvio == 0.0) "Gratis" else formatoPrecio(p.costoEnvio))
                FilaMonto("Total", formatoPrecio(p.total), destacado = true)
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Entrega", style = MaterialTheme.typography.titleMedium)
                Text(p.nombreContacto)
                Text(p.telefonoContacto)
                Text(p.direccionEntrega)
            }
        }
    }
}

@Composable
private fun FilaMonto(etiqueta: String, valor: String, destacado: Boolean = false) {
    val estilo = if (destacado) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(etiqueta, style = estilo, modifier = Modifier.weight(1f))
        Text(valor, style = estilo, fontWeight = if (destacado) FontWeight.Bold else FontWeight.Normal)
    }
}
