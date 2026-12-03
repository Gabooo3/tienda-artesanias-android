package cl.tiendaartesanias.app.core.network.dto

import com.google.gson.annotations.SerializedName

data class HealthDto(
    val status: String,
    val app: String,
    val timestamp: String
)

data class CategoriaDto(
    val id: Long,
    val nombre: String,
    val slug: String,
    val imagenUrl: String?,
    val activa: Boolean?
)

data class ProductoDto(
    val id: Long,
    val nombre: String,
    val descripcion: String?,
    val materiales: String?,
    val precio: Double,
    val stock: Int,
    val categoriaId: Long,
    val categoriaNombre: String?,
    val imagenUrl: String?,
    val activo: Boolean?,
    val creadoEn: String?
)

data class PageProductoDto(
    val content: List<ProductoDto>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int
)

data class RegistroRequest(
    val nombre: String,
    val email: String,
    val password: String,
    val telefono: String?,
    val direccion: String?
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class UsuarioDto(
    val id: Long,
    val nombre: String,
    val email: String,
    val rol: String,
    val telefono: String?,
    val direccion: String?,
    val creadoEn: String?
)

data class AuthResponse(
    val token: String,
    val tipo: String,
    val usuario: UsuarioDto
)

data class CarritoItemDto(
    val productoId: Long,
    val productoNombre: String,
    val imagenUrl: String?,
    val precioUnitario: Double,
    val stockDisponible: Int,
    val cantidad: Int,
    val subtotal: Double
)

data class CarritoDto(
    val id: Long,
    val items: List<CarritoItemDto>,
    val cantidadTotal: Int,
    val subtotal: Double
)

data class AgregarItemRequest(
    val productoId: Long,
    val cantidad: Int
)

data class ActualizarCantidadRequest(
    val cantidad: Int
)

data class ConfirmarPedidoRequest(
    val nombreContacto: String,
    val telefonoContacto: String,
    val direccionEntrega: String
)

data class PedidoItemDto(
    val productoId: Long,
    val nombre: String,
    val precioUnitario: Double,
    val cantidad: Int,
    val subtotal: Double
)

data class PedidoDto(
    val id: Long,
    val codigo: String,
    val usuarioId: Long,
    val usuarioNombre: String?,
    val usuarioEmail: String?,
    val estado: String,
    val subtotal: Double,
    val costoEnvio: Double,
    val total: Double,
    val nombreContacto: String,
    val telefonoContacto: String,
    val direccionEntrega: String,
    val items: List<PedidoItemDto>,
    val creadoEn: String,
    val actualizadoEn: String
)

data class PagePedidoDto(
    val content: List<PedidoDto>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int
)

data class ApiErrorDto(
    val timestamp: String?,
    val status: Int?,
    val code: String?,
    val message: String?,
    val path: String?,
    val detalles: List<String>?
)

data class FavoritoDto(
    val productoId: Long,
    val nombre: String,
    val precio: Double,
    val imagenUrl: String?,
    val categoriaNombre: String?,
    val stock: Int,
    val agregadoEn: String?
)

data class ActualizarPerfilRequest(
    val nombre: String,
    val telefono: String?,
    val direccion: String?
)
