package cl.tiendaartesanias.app.feature.checkout

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.tiendaartesanias.app.core.database.entity.CarritoItemLocalEntity
import cl.tiendaartesanias.app.core.di.rememberAppContainer
import cl.tiendaartesanias.app.core.ui.formatoPrecio
import cl.tiendaartesanias.app.feature.carrito.subtotal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    onVolver: () -> Unit,
    onConfirmado: (Long) -> Unit
) {
    val container = rememberAppContainer()
    val viewModel: CheckoutViewModel = viewModel(
        factory = viewModelFactory {
            initializer { CheckoutViewModel(container.authRepository, container.carritoRepository) }
        }
    )
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val items by viewModel.items.collectAsStateWithLifecycle()

    LaunchedEffect(estado.pedidoId) {
        estado.pedidoId?.let(onConfirmado)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Confirmar pedido") },
                navigationIcon = {
                    IconButton(onClick = onVolver, enabled = !estado.enviando) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text("Datos de entrega", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = estado.nombre,
                onValueChange = { v -> viewModel.actualizar { it.copy(nombre = v) } },
                label = { Text("Nombre de quien recibe") },
                singleLine = true,
                enabled = !estado.enviando,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = estado.telefono,
                onValueChange = { v -> viewModel.actualizar { it.copy(telefono = v) } },
                label = { Text("Teléfono") },
                placeholder = { Text("+56 9 1234 5678") },
                singleLine = true,
                enabled = !estado.enviando,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = estado.direccion,
                onValueChange = { v -> viewModel.actualizar { it.copy(direccion = v) } },
                label = { Text("Dirección de entrega") },
                minLines = 2,
                enabled = !estado.enviando,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(20.dp))
            ResumenPedido(items)
            estado.error?.let {
                Spacer(Modifier.height(12.dp))
                Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = viewModel::confirmar,
                enabled = !estado.enviando && items.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                if (estado.enviando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Confirmar pedido")
                }
            }
        }
    }

    estado.problemaCarrito?.let { mensaje ->
        AlertDialog(
            onDismissRequest = viewModel::cerrarProblema,
            title = { Text("Revisa tu carrito") },
            text = { Text(mensaje) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.cerrarProblema()
                    onVolver()
                }) { Text("Ir al carrito") }
            }
        )
    }
}

@Composable
private fun ResumenPedido(items: List<CarritoItemLocalEntity>) {
    val subtotal = items.subtotal()
    val envio = CheckoutViewModel.envioEstimado(subtotal)
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Resumen", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            items.forEach { item ->
                Row(modifier = Modifier.padding(vertical = 2.dp)) {
                    Text(
                        text = "${item.cantidad} × ${item.nombre}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(formatoPrecio(item.precioUnitario * item.cantidad))
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            FilaMonto("Subtotal", formatoPrecio(subtotal))
            FilaMonto("Envío", if (envio == 0.0) "Gratis" else formatoPrecio(envio))
            if (envio > 0.0) {
                Text(
                    text = "Envío gratis desde ${formatoPrecio(CheckoutViewModel.UMBRAL_ENVIO_GRATIS)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Spacer(Modifier.height(4.dp))
            FilaMonto("Total", formatoPrecio(subtotal + envio), destacado = true)
        }
    }
}

@Composable
private fun FilaMonto(etiqueta: String, valor: String, destacado: Boolean = false) {
    val estilo = if (destacado) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(etiqueta, style = estilo, modifier = Modifier.weight(1f))
        Text(valor, style = estilo, fontWeight = if (destacado) FontWeight.Bold else FontWeight.Normal)
    }
}
