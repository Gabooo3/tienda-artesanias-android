package cl.tiendaartesanias.app.feature.catalogo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.tiendaartesanias.app.core.network.ApiResult
import cl.tiendaartesanias.app.core.network.CarritoRepository
import cl.tiendaartesanias.app.core.network.CatalogoRepository
import cl.tiendaartesanias.app.core.network.FavoritosRepository
import cl.tiendaartesanias.app.core.network.dto.ProductoDto
import cl.tiendaartesanias.app.core.network.mensajeError
import cl.tiendaartesanias.app.core.network.mensajeUsuario
import cl.tiendaartesanias.app.core.ui.UiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DetalleViewModel(
    private val productoId: Long,
    private val catalogo: CatalogoRepository,
    private val carrito: CarritoRepository,
    private val favoritos: FavoritosRepository
) : ViewModel() {

    private val _producto = MutableStateFlow<UiState<ProductoDto>>(UiState.Cargando)
    val producto: StateFlow<UiState<ProductoDto>> = _producto.asStateFlow()

    private val _cantidad = MutableStateFlow(1)
    val cantidad: StateFlow<Int> = _cantidad.asStateFlow()

    private val _agregando = MutableStateFlow(false)
    val agregando: StateFlow<Boolean> = _agregando.asStateFlow()

    private val _mensajes = Channel<String>(Channel.BUFFERED)
    val mensajes: Flow<String> = _mensajes.receiveAsFlow()

    val esFavorito: StateFlow<Boolean> = favoritos.ids()
        .map { productoId in it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private var cambiandoFavorito = false

    init {
        cargar()
    }

    fun cargar() {
        _producto.value = UiState.Cargando
        viewModelScope.launch {
            _producto.value = when (val r = catalogo.producto(productoId)) {
                is ApiResult.Success -> UiState.Exito(r.data)
                is ApiResult.NetworkError -> {
                    val local = catalogo.productoLocal(productoId).first()
                    if (local != null) UiState.Exito(local.aDto()) else UiState.Error(r.mensaje)
                }
                is ApiResult.Error -> UiState.Error(r.mensajeUsuario())
            }
        }
    }

    fun cambiarCantidad(nueva: Int) {
        val actual = _producto.value
        val stock = if (actual is UiState.Exito) actual.data.stock else 1
        _cantidad.value = nueva.coerceIn(1, stock.coerceAtLeast(1))
    }

    fun agregarAlCarrito() {
        if (_agregando.value) return
        _agregando.value = true
        viewModelScope.launch {
            val r = carrito.agregar(productoId, _cantidad.value)
            _agregando.value = false
            _mensajes.send(
                if (r is ApiResult.Success) "Agregado al carrito"
                else r.mensajeError() ?: "No se pudo agregar"
            )
        }
    }

    fun alternarFavorito() {
        if (cambiandoFavorito) return
        cambiandoFavorito = true
        viewModelScope.launch {
            val r = favoritos.toggle(productoId)
            cambiandoFavorito = false
            _mensajes.send(
                when {
                    r is ApiResult.Success && r.data -> "Agregado a favoritos"
                    r is ApiResult.Success -> "Quitado de favoritos"
                    else -> r.mensajeError() ?: "No se pudo actualizar favoritos"
                }
            )
        }
    }
}
