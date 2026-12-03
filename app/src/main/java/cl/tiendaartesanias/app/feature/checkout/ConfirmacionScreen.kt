package cl.tiendaartesanias.app.feature.checkout

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.tiendaartesanias.app.core.di.rememberAppContainer
import cl.tiendaartesanias.app.core.network.dto.PedidoDto
import cl.tiendaartesanias.app.core.ui.UiState
import cl.tiendaartesanias.app.core.ui.components.CargandoVista
import cl.tiendaartesanias.app.core.ui.components.ErrorVista
import cl.tiendaartesanias.app.core.ui.formatoPrecio
import cl.tiendaartesanias.app.core.ui.textoEstadoPedido

@Composable
fun ConfirmacionScreen(
    pedidoId: Long,
    onInicio: () -> Unit,
    onMisPedidos: () -> Unit
) {
    val container = rememberAppContainer()
    val viewModel: ConfirmacionViewModel = viewModel(
        factory = viewModelFactory {
            initializer { ConfirmacionViewModel(pedidoId, container.pedidosRepository) }
        }
    )
    val pedido by viewModel.pedido.collectAsStateWithLifecycle()

    BackHandler(onBack = onInicio)

    when (val estado = pedido) {
        is UiState.Cargando, is UiState.Vacio -> CargandoVista()
        is UiState.Error -> ErrorVista(mensaje = estado.mensaje, onReintentar = viewModel::cargar)
        is UiState.Exito -> ContenidoConfirmacion(estado.data, onInicio, onMisPedidos)
    }
}

@Composable
private fun ContenidoConfirmacion(
    pedido: PedidoDto,
    onInicio: () -> Unit,
    onMisPedidos: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Outlined.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(72.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text("¡Pedido recibido!", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "Gracias por comprar artesanía local. Te contactaremos al ${pedido.telefonoContacto} para coordinar la entrega.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Text("Código de pedido", style = MaterialTheme.typography.bodyMedium)
        Text(
            text = pedido.codigo,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        AssistChip(onClick = {}, label = { Text(textoEstadoPedido(pedido.estado)) })
        Spacer(Modifier.height(16.dp))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                pedido.items.forEach { item ->
                    Row {
                        Text(
                            text = "${item.cantidad} × ${item.nombre}",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(formatoPrecio(item.subtotal))
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                Fila("Subtotal", formatoPrecio(pedido.subtotal))
                Fila("Envío", if (pedido.costoEnvio == 0.0) "Gratis" else formatoPrecio(pedido.costoEnvio))
                Fila("Total", formatoPrecio(pedido.total), destacado = true)
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                Text("Entrega", style = MaterialTheme.typography.titleSmall)
                Text(pedido.nombreContacto)
                Text(pedido.direccionEntrega)
            }
        }
        Spacer(Modifier.height(24.dp))
        Button(onClick = onInicio, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text("Seguir mirando artesanías")
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onMisPedidos, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text("Ver mis pedidos")
        }
    }
}

@Composable
private fun Fila(etiqueta: String, valor: String, destacado: Boolean = false) {
    val estilo = if (destacado) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(etiqueta, style = estilo, modifier = Modifier.weight(1f))
        Text(valor, style = estilo, fontWeight = if (destacado) FontWeight.Bold else FontWeight.Normal)
    }
}
