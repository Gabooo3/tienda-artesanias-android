package cl.tiendaartesanias.app.feature.pedidos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.tiendaartesanias.app.core.database.entity.PedidoConItems
import cl.tiendaartesanias.app.core.network.ApiResult
import cl.tiendaartesanias.app.core.network.PedidosRepository
import cl.tiendaartesanias.app.core.network.mensajeError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DetallePedidoViewModel(
    private val pedidoId: Long,
    private val pedidos: PedidosRepository
) : ViewModel() {

    val pedido: StateFlow<PedidoConItems?> = pedidos.pedidoLocal(pedidoId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _cargando = MutableStateFlow(true)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        actualizar()
    }

    fun actualizar() {
        _cargando.value = true
        _error.value = null
        viewModelScope.launch {
            val r = pedidos.miPedido(pedidoId)
            _cargando.value = false
            if (r !is ApiResult.Success) _error.value = r.mensajeError()
        }
    }
}
