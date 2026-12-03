package cl.tiendaartesanias.app.core.network

object CodigosError {
    const val VALIDACION = "VALIDACION"
    const val CREDENCIALES_INVALIDAS = "CREDENCIALES_INVALIDAS"
    const val EMAIL_DUPLICADO = "EMAIL_DUPLICADO"
    const val UNAUTHORIZED = "UNAUTHORIZED"
    const val FORBIDDEN = "FORBIDDEN"
    const val PRODUCTO_NO_ENCONTRADO = "PRODUCTO_NO_ENCONTRADO"
    const val PEDIDO_NO_ENCONTRADO = "PEDIDO_NO_ENCONTRADO"
    const val NO_ENCONTRADO = "NO_ENCONTRADO"
    const val STOCK_INSUFICIENTE = "STOCK_INSUFICIENTE"
    const val CARRITO_VACIO = "CARRITO_VACIO"
    const val TRANSICION_INVALIDA = "TRANSICION_INVALIDA"
    const val PARAMETRO_INVALIDO = "PARAMETRO_INVALIDO"
    const val ARGUMENTO_INVALIDO = "ARGUMENTO_INVALIDO"
    const val CONFLICTO = "CONFLICTO"
    const val ERROR_INTERNO = "ERROR_INTERNO"
}

fun ApiResult.Error.mensajeUsuario(): String = when (code) {
    CodigosError.VALIDACION -> if (detalles.isEmpty()) mensaje else detalles.joinToString("\n")
    CodigosError.CREDENCIALES_INVALIDAS -> "Email o contraseña incorrectos"
    CodigosError.UNAUTHORIZED -> "Tu sesión expiró. Ingresa nuevamente"
    CodigosError.FORBIDDEN -> "No tienes permiso para esta acción"
    CodigosError.CARRITO_VACIO -> "Tu carrito está vacío"
    CodigosError.CONFLICTO -> "Hubo un cambio al mismo tiempo. Intenta de nuevo"
    CodigosError.ERROR_INTERNO -> "Tuvimos un problema. Intenta más tarde"
    else -> mensaje
}

fun ApiResult<*>.mensajeError(): String? = when (this) {
    is ApiResult.Success<*> -> null
    is ApiResult.Error -> mensajeUsuario()
    is ApiResult.NetworkError -> mensaje
}
