package cl.tiendaartesanias.app.feature.carrito

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.tiendaartesanias.app.core.database.entity.CarritoItemLocalEntity
import cl.tiendaartesanias.app.core.network.ApiResult
import cl.tiendaartesanias.app.core.network.CarritoRepository
import cl.tiendaartesanias.app.core.network.mensajeError
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

fun List<CarritoItemLocalEntity>.subtotal(): Double = sumOf { it.precioUnitario * it.cantidad }

fun CarritoItemLocalEntity.sinStockSuficiente(): Boolean = cantidad > stockDisponible

class CarritoViewModel(private val carrito: CarritoRepository) : ViewModel() {

    val items: StateFlow<List<CarritoItemLocalEntity>?> = carrito.carritoLocal()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _sincronizando = MutableStateFlow(false)
    val sincronizando: StateFlow<Boolean> = _sincronizando.asStateFlow()

    private val _aviso = MutableStateFlow<String?>(null)
    val aviso: StateFlow<String?> = _aviso.asStateFlow()

    private val _ocupados = MutableStateFlow<Set<Long>>(emptySet())
    val ocupados: StateFlow<Set<Long>> = _ocupados.asStateFlow()

    private val _mensajes = Channel<String>(Channel.BUFFERED)
    val mensajes: Flow<String> = _mensajes.receiveAsFlow()

    init {
        refrescar()
    }

    fun refrescar() {
        if (_sincronizando.value) return
        _sincronizando.value = true
        viewModelScope.launch {
            val r = carrito.carritoRemoto()
            _sincronizando.value = false
            _aviso.value = when (r) {
                is ApiResult.NetworkError -> "Sin conexión. Mostrando el último carrito guardado."
                is ApiResult.Error -> r.mensajeError()
                else -> null
            }
        }
    }

    fun cambiarCantidad(item: CarritoItemLocalEntity, nueva: Int) {
        if (nueva < 1 || nueva == item.cantidad) return
        operar(item.productoId) { carrito.actualizar(item.productoId, nueva) }
    }

    fun quitar(productoId: Long) {
        operar(productoId) { carrito.quitar(productoId) }
    }

    fun vaciar() {
        if (_sincronizando.value) return
        _sincronizando.value = true
        viewModelScope.launch {
            val r = carrito.vaciar()
            _sincronizando.value = false
            if (r !is ApiResult.Success) _mensajes.send(r.mensajeError() ?: "No se pudo vaciar el carrito")
        }
    }

    private fun operar(productoId: Long, accion: suspend () -> ApiResult<*>) {
        if (productoId in _ocupados.value) return
        _ocupados.update { it + productoId }
        viewModelScope.launch {
            val r = accion()
            _ocupados.update { it - productoId }
            if (r !is ApiResult.Success) {
                _mensajes.send(r.mensajeError() ?: "No se pudo actualizar el carrito")
                if (r is ApiResult.Error) carrito.carritoRemoto()
            }
        }
    }
}
