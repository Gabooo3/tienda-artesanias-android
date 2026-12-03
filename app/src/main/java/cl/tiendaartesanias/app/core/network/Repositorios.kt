package cl.tiendaartesanias.app.core.network

import cl.tiendaartesanias.app.core.database.dao.CarritoLocalDao
import cl.tiendaartesanias.app.core.database.dao.FavoritoDao
import cl.tiendaartesanias.app.core.database.dao.PedidoDao
import cl.tiendaartesanias.app.core.database.dao.ProductoDao
import cl.tiendaartesanias.app.core.database.entity.CarritoItemLocalEntity
import cl.tiendaartesanias.app.core.database.entity.FavoritoEntity
import cl.tiendaartesanias.app.core.database.entity.PedidoConItems
import cl.tiendaartesanias.app.core.database.entity.PedidoEntity
import cl.tiendaartesanias.app.core.database.entity.PedidoItemEntity
import cl.tiendaartesanias.app.core.database.entity.ProductoCacheEntity
import cl.tiendaartesanias.app.core.datastore.SessionDataStore
import cl.tiendaartesanias.app.core.network.dto.ActualizarCantidadRequest
import cl.tiendaartesanias.app.core.network.dto.ActualizarPerfilRequest
import cl.tiendaartesanias.app.core.network.dto.AgregarItemRequest
import cl.tiendaartesanias.app.core.network.dto.CarritoDto
import cl.tiendaartesanias.app.core.network.dto.CategoriaDto
import cl.tiendaartesanias.app.core.network.dto.ConfirmarPedidoRequest
import cl.tiendaartesanias.app.core.network.dto.FavoritoDto
import cl.tiendaartesanias.app.core.network.dto.LoginRequest
import cl.tiendaartesanias.app.core.network.dto.PagePedidoDto
import cl.tiendaartesanias.app.core.network.dto.PageProductoDto
import cl.tiendaartesanias.app.core.network.dto.PedidoDto
import cl.tiendaartesanias.app.core.network.dto.PedidoItemDto
import cl.tiendaartesanias.app.core.network.dto.ProductoDto
import cl.tiendaartesanias.app.core.network.dto.RegistroRequest
import cl.tiendaartesanias.app.core.network.dto.UsuarioDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class AuthRepository(
    private val api: ApiService,
    private val session: SessionDataStore
) {
    val token: Flow<String?> = session.token
    val nombreUsuario: Flow<String?> = session.usuarioNombre
    val emailUsuario: Flow<String?> = session.usuarioEmail

    suspend fun login(email: String, password: String): ApiResult<Unit> =
        ApiResult.safeCall {
            val r = api.login(LoginRequest(email, password))
            session.guardarSesion(r.token, r.usuario.id, r.usuario.nombre, r.usuario.email, r.usuario.rol)
        }

    suspend fun registrar(nombre: String, email: String, password: String, telefono: String?, direccion: String?): ApiResult<Unit> =
        ApiResult.safeCall {
            val r = api.registrar(RegistroRequest(nombre, email, password, telefono, direccion))
            session.guardarSesion(r.token, r.usuario.id, r.usuario.nombre, r.usuario.email, r.usuario.rol)
        }

    suspend fun cerrarSesion() = session.limpiarSesion()

    suspend fun haySesion(): Boolean = !session.token.first().isNullOrBlank()

    suspend fun me(): ApiResult<cl.tiendaartesanias.app.core.network.dto.UsuarioDto> =
        ApiResult.safeCall { api.me() }

    suspend fun actualizarPerfil(nombre: String, telefono: String?, direccion: String?): ApiResult<UsuarioDto> =
        ApiResult.safeCall {
            val u = api.actualizarMe(ActualizarPerfilRequest(nombre, telefono, direccion))
            val token = session.token.first()
            if (!token.isNullOrBlank()) session.guardarSesion(token, u.id, u.nombre, u.email, u.rol)
            u
        }
}

class CatalogoRepository(
    private val api: ApiService,
    private val productoDao: ProductoDao
) {
    fun productosLocales(): Flow<List<ProductoCacheEntity>> = productoDao.observarTodos()
    fun productoLocal(id: Long): Flow<ProductoCacheEntity?> = productoDao.observarPorId(id)

    suspend fun categorias(): ApiResult<List<CategoriaDto>> = ApiResult.safeCall { api.categorias() }

    suspend fun productos(
        q: String? = null,
        categoriaId: Long? = null,
        orden: String? = null,
        page: Int = 0,
        size: Int = 20
    ): ApiResult<PageProductoDto> = ApiResult.safeCall {
        val r = api.productos(q, categoriaId, orden, page, size)
        productoDao.upsertTodos(r.content.map { it.toCache() })
        r
    }

    suspend fun producto(id: Long): ApiResult<ProductoDto> = ApiResult.safeCall { api.producto(id) }

    private fun ProductoDto.toCache() = ProductoCacheEntity(
        id = id,
        nombre = nombre,
        descripcion = descripcion,
        materiales = materiales,
        precio = precio,
        stock = stock,
        categoriaId = categoriaId,
        categoriaNombre = categoriaNombre,
        imagenUrl = imagenUrl,
        actualizadoEn = System.currentTimeMillis()
    )
}

class FavoritosRepository(
    private val api: ApiService,
    private val favoritoDao: FavoritoDao
) {
    fun favoritos(): Flow<List<FavoritoEntity>> = favoritoDao.observarTodos()
    fun ids(): Flow<List<Long>> = favoritoDao.observarIds()

    suspend fun sincronizar(): ApiResult<Unit> = ApiResult.safeCall {
        val remotos = api.favoritos()
        val idsRemotos = remotos.map { it.productoId }.toSet()
        favoritoDao.observarIds().first()
            .filter { it !in idsRemotos }
            .forEach { favoritoDao.eliminarPorId(it) }
        val ahora = System.currentTimeMillis()
        remotos.forEachIndexed { i, f -> favoritoDao.insertar(f.toEntity(ahora - i)) }
    }

    suspend fun toggle(productoId: Long): ApiResult<Boolean> = ApiResult.safeCall {
        if (favoritoDao.existe(productoId)) {
            api.quitarFavorito(productoId)
            favoritoDao.eliminarPorId(productoId)
            false
        } else {
            favoritoDao.insertar(api.agregarFavorito(productoId).toEntity(System.currentTimeMillis()))
            true
        }
    }

    suspend fun quitar(productoId: Long): ApiResult<Unit> = ApiResult.safeCall {
        api.quitarFavorito(productoId)
        favoritoDao.eliminarPorId(productoId)
    }

    private fun FavoritoDto.toEntity(orden: Long) = FavoritoEntity(
        productoId = productoId,
        nombre = nombre,
        precio = precio,
        imagenUrl = imagenUrl,
        categoriaNombre = categoriaNombre,
        agregadoEn = orden
    )
}

class CarritoRepository(
    private val api: ApiService,
    private val carritoDao: CarritoLocalDao
) {
    fun carritoLocal(): Flow<List<CarritoItemLocalEntity>> = carritoDao.observarTodos()

    suspend fun carritoRemoto(): ApiResult<CarritoDto> = ApiResult.safeCall {
        val c = api.carrito()
        syncLocal(c)
        c
    }

    suspend fun agregar(productoId: Long, cantidad: Int): ApiResult<CarritoDto> = ApiResult.safeCall {
        val c = api.agregarAlCarrito(AgregarItemRequest(productoId, cantidad))
        syncLocal(c)
        c
    }

    suspend fun actualizar(productoId: Long, cantidad: Int): ApiResult<CarritoDto> = ApiResult.safeCall {
        val c = api.actualizarCantidad(productoId, ActualizarCantidadRequest(cantidad))
        syncLocal(c)
        c
    }

    suspend fun quitar(productoId: Long): ApiResult<CarritoDto> = ApiResult.safeCall {
        val c = api.quitarDelCarrito(productoId)
        syncLocal(c)
        c
    }

    suspend fun vaciar(): ApiResult<Unit> = ApiResult.safeCall {
        api.vaciarCarrito()
        carritoDao.limpiar()
    }

    suspend fun confirmar(nombre: String, telefono: String, direccion: String): ApiResult<PedidoDto> =
        ApiResult.safeCall {
            val p = api.confirmarPedido(ConfirmarPedidoRequest(nombre, telefono, direccion))
            carritoDao.limpiar()
            p
        }

    private suspend fun syncLocal(c: CarritoDto) {
        val idsRemotos = c.items.map { it.productoId }.toSet()
        carritoDao.observarTodos().first()
            .filter { it.productoId !in idsRemotos }
            .forEach { carritoDao.eliminarPorId(it.productoId) }
        val ahora = System.currentTimeMillis()
        c.items.forEach {
            val previo = carritoDao.porProducto(it.productoId)
            carritoDao.upsert(
                CarritoItemLocalEntity(
                    productoId = it.productoId,
                    nombre = it.productoNombre,
                    precioUnitario = it.precioUnitario,
                    cantidad = it.cantidad,
                    imagenUrl = it.imagenUrl,
                    stockDisponible = it.stockDisponible,
                    actualizadoEn = previo?.actualizadoEn ?: ahora
                )
            )
        }
    }
}

class PedidosRepository(
    private val api: ApiService,
    private val pedidoDao: PedidoDao
) {
    fun pedidosLocales(): Flow<List<PedidoConItems>> = pedidoDao.observarTodos()
    fun pedidoLocal(id: Long): Flow<PedidoConItems?> = pedidoDao.observarPorId(id)

    suspend fun misPedidos(page: Int = 0, size: Int = 20): ApiResult<PagePedidoDto> =
        ApiResult.safeCall {
            val r = api.misPedidos(page, size)
            guardarLocal(r.content)
            r
        }

    suspend fun miPedido(id: Long): ApiResult<PedidoDto> = ApiResult.safeCall {
        val p = api.miPedido(id)
        guardarLocal(listOf(p))
        p
    }

    private suspend fun guardarLocal(pedidos: List<PedidoDto>) {
        pedidoDao.upsertPedidos(pedidos.map { it.toEntity() })
        pedidoDao.upsertItems(pedidos.flatMap { p -> p.items.map { it.toEntity(p.id) } })
    }

    private fun PedidoDto.toEntity() = PedidoEntity(
        id = id,
        codigo = codigo,
        estado = estado,
        subtotal = subtotal,
        costoEnvio = costoEnvio,
        total = total,
        nombreContacto = nombreContacto,
        telefonoContacto = telefonoContacto,
        direccionEntrega = direccionEntrega,
        creadoEn = creadoEn,
        actualizadoEn = actualizadoEn
    )

    private fun PedidoItemDto.toEntity(pedidoId: Long) = PedidoItemEntity(
        pedidoId = pedidoId,
        productoId = productoId,
        nombre = nombre,
        precioUnitario = precioUnitario,
        cantidad = cantidad,
        subtotal = subtotal
    )
}
