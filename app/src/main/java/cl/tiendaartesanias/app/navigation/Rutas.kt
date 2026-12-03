package cl.tiendaartesanias.app.navigation

object Rutas {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val HOME = "home"
    const val BUSCAR = "buscar"
    const val DETALLE = "detalle/{productoId}"
    const val FAVORITOS = "favoritos"
    const val CARRITO = "carrito"
    const val CHECKOUT = "checkout"
    const val CONFIRMACION = "confirmacion/{pedidoId}"
    const val MIS_PEDIDOS = "mis_pedidos"
    const val DETALLE_PEDIDO = "detalle_pedido/{pedidoId}"
    const val PERFIL = "perfil"
    const val AJUSTES = "ajustes"
    const val QR = "qr"

    fun detalle(id: Long) = "detalle/$id"
    fun confirmacion(id: Long) = "confirmacion/$id"
    fun detallePedido(id: Long) = "detalle_pedido/$id"
}
