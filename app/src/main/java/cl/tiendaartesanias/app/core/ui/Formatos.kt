package cl.tiendaartesanias.app.core.ui

import java.util.Locale

private val localeChile = Locale("es", "CL")

fun formatoPrecio(valor: Double): String = "$" + String.format(localeChile, "%,.0f", valor)

fun textoStock(stock: Int): String = when {
    stock <= 0 -> "Agotado"
    stock == 1 -> "Pieza única"
    else -> "$stock disponibles"
}
