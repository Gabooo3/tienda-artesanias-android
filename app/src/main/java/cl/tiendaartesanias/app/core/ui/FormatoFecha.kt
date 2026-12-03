package cl.tiendaartesanias.app.core.ui

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

private val entradaIso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
    timeZone = TimeZone.getTimeZone("UTC")
}

private val salidaChile = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale("es", "CL")).apply {
    timeZone = TimeZone.getTimeZone("America/Santiago")
}

fun formatoFecha(iso: String?): String {
    if (iso.isNullOrBlank() || iso.length < 19) return iso.orEmpty()
    return try {
        val fecha = entradaIso.parse(iso.substring(0, 19)) ?: return iso
        salidaChile.format(fecha)
    } catch (e: Exception) {
        iso
    }
}
