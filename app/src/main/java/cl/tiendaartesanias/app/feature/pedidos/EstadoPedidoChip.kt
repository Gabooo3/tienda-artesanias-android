package cl.tiendaartesanias.app.feature.pedidos

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.tiendaartesanias.app.core.ui.textoEstadoPedido

@Composable
fun EstadoPedidoChip(estado: String, modifier: Modifier = Modifier) {
    val (fondo, texto) = when (estado) {
        "CANCELADO" -> MaterialTheme.colorScheme.error to MaterialTheme.colorScheme.onError
        "ENTREGADO" -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.onPrimary
        "PENDIENTE" -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        else -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    }
    Surface(color = fondo, contentColor = texto, shape = RoundedCornerShape(50), modifier = modifier) {
        Text(
            text = textoEstadoPedido(estado),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}
