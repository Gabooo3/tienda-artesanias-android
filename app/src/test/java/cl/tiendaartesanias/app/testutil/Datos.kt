package cl.tiendaartesanias.app.testutil

import cl.tiendaartesanias.app.core.database.entity.CarritoItemLocalEntity
import cl.tiendaartesanias.app.core.network.ApiResult
import cl.tiendaartesanias.app.core.network.dto.CarritoDto
import cl.tiendaartesanias.app.core.network.dto.PedidoDto
import cl.tiendaartesanias.app.core.network.dto.UsuarioDto

fun item(productoId: Long, precio: Double = 15000.0, cantidad: Int = 1, stock: Int = 5) = CarritoItemLocalEntity(
    productoId = productoId,
    nombre = "Producto $productoId",
    precioUnitario = precio,
    cantidad = cantidad,
    imagenUrl = null,
    stockDisponible = stock,
    actualizadoEn = 0L
)

fun usuarioDto(telefono: String? = "+56911112222", direccion: String? = "Calle Uno 123") = UsuarioDto(
    id = 7L,
    nombre = "Cliente Prueba",
    email = "cliente@test.cl",
    rol = "CLIENTE",
    telefono = telefono,
    direccion = direccion,
    creadoEn = null
)

fun pedidoDto(id: Long = 41L) = PedidoDto(
    id = id,
    codigo = "AL-20260101-0001",
    usuarioId = 7L,
    usuarioNombre = null,
    usuarioEmail = null,
    estado = "PENDIENTE",
    subtotal = 15000.0,
    costoEnvio = 3000.0,
    total = 18000.0,
    nombreContacto = "Cliente Prueba",
    telefonoContacto = "+56911112222",
    direccionEntrega = "Calle Uno 123",
    items = emptyList(),
    creadoEn = "2026-01-01T12:00:00Z",
    actualizadoEn = "2026-01-01T12:00:00Z"
)

fun carritoDto() = CarritoDto(id = 1L, items = emptyList(), cantidadTotal = 0, subtotal = 0.0)

fun errorApi(code: String, mensaje: String = "Mensaje del servidor", status: Int = 400) =
    ApiResult.Error(codigo = status, mensaje = mensaje, code = code)
