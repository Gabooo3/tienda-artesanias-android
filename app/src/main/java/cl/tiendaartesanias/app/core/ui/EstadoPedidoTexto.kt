package cl.tiendaartesanias.app.core.ui

fun textoEstadoPedido(estado: String): String = when (estado) {
    "PENDIENTE" -> "Pendiente"
    "EN_PREPARACION" -> "En preparación"
    "LISTO" -> "Listo para entrega"
    "ENTREGADO" -> "Entregado"
    "CANCELADO" -> "Cancelado"
    else -> estado
}
