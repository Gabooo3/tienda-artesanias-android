package cl.tiendaartesanias.app.core.network

import cl.tiendaartesanias.app.core.network.dto.ActualizarCantidadRequest
import cl.tiendaartesanias.app.core.network.dto.ActualizarPerfilRequest
import cl.tiendaartesanias.app.core.network.dto.AgregarItemRequest
import cl.tiendaartesanias.app.core.network.dto.AuthResponse
import cl.tiendaartesanias.app.core.network.dto.CarritoDto
import cl.tiendaartesanias.app.core.network.dto.CategoriaDto
import cl.tiendaartesanias.app.core.network.dto.ConfirmarPedidoRequest
import cl.tiendaartesanias.app.core.network.dto.FavoritoDto
import cl.tiendaartesanias.app.core.network.dto.LoginRequest
import cl.tiendaartesanias.app.core.network.dto.PagePedidoDto
import cl.tiendaartesanias.app.core.network.dto.PageProductoDto
import cl.tiendaartesanias.app.core.network.dto.PedidoDto
import cl.tiendaartesanias.app.core.network.dto.ProductoDto
import cl.tiendaartesanias.app.core.network.dto.RegistroRequest
import cl.tiendaartesanias.app.core.network.dto.UsuarioDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @GET("api/health")
    suspend fun health(): cl.tiendaartesanias.app.core.network.dto.HealthDto

    @POST("api/auth/register")
    suspend fun registrar(@Body request: RegistroRequest): AuthResponse

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @GET("api/usuarios/me")
    suspend fun me(): UsuarioDto

    @PUT("api/usuarios/me")
    suspend fun actualizarMe(@Body request: ActualizarPerfilRequest): UsuarioDto

    @GET("api/categorias")
    suspend fun categorias(): List<CategoriaDto>

    @GET("api/productos")
    suspend fun productos(
        @Query("q") q: String? = null,
        @Query("categoria") categoriaId: Long? = null,
        @Query("orden") orden: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PageProductoDto

    @GET("api/productos/{id}")
    suspend fun producto(@Path("id") id: Long): ProductoDto

    @GET("api/favoritos")
    suspend fun favoritos(): List<FavoritoDto>

    @POST("api/favoritos/{productoId}")
    suspend fun agregarFavorito(@Path("productoId") productoId: Long): FavoritoDto

    @DELETE("api/favoritos/{productoId}")
    suspend fun quitarFavorito(@Path("productoId") productoId: Long)

    @GET("api/carrito")
    suspend fun carrito(): CarritoDto

    @POST("api/carrito/items")
    suspend fun agregarAlCarrito(@Body request: AgregarItemRequest): CarritoDto

    @PUT("api/carrito/items/{productoId}")
    suspend fun actualizarCantidad(
        @Path("productoId") productoId: Long,
        @Body request: ActualizarCantidadRequest
    ): CarritoDto

    @DELETE("api/carrito/items/{productoId}")
    suspend fun quitarDelCarrito(@Path("productoId") productoId: Long): CarritoDto

    @DELETE("api/carrito")
    suspend fun vaciarCarrito()

    @POST("api/pedidos")
    suspend fun confirmarPedido(@Body request: ConfirmarPedidoRequest): PedidoDto

    @GET("api/pedidos")
    suspend fun misPedidos(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PagePedidoDto

    @GET("api/pedidos/{id}")
    suspend fun miPedido(@Path("id") id: Long): PedidoDto
}
