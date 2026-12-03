package cl.tiendaartesanias.app.feature.qr

object ParserQr {

    private val patron = Regex(
        "^(?:https?://(?:www\\.)?aleoyleo\\.cl/p/|aleoyleo://producto/)(\\d{1,18})/?(?:[?#].*)?$",
        RegexOption.IGNORE_CASE
    )

    fun productoId(texto: String?): Long? {
        if (texto.isNullOrBlank()) return null
        val coincidencia = patron.matchEntire(texto.trim()) ?: return null
        return coincidencia.groupValues[1].toLongOrNull()?.takeIf { it > 0 }
    }
}
