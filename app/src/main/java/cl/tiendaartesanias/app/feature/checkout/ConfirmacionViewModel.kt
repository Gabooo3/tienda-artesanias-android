package cl.tiendaartesanias.app.feature.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.tiendaartesanias.app.core.network.ApiResult
import cl.tiendaartesanias.app.core.network.PedidosRepository
import cl.tiendaartesanias.app.core.network.dto.PedidoDto
import cl.tiendaartesanias.app.core.network.mensajeError
import cl.tiendaartesanias.app.core.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ConfirmacionViewModel(
    private val pedidoId: Long,
    private val pedidos: PedidosRepository
) : ViewModel() {

    private val _pedido = MutableStateFlow<UiState<PedidoDto>>(UiState.Cargando)
    val pedido: StateFlow<UiState<PedidoDto>> = _pedido.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _pedido.value = UiState.Cargando
        viewModelScope.launch {
            val r = pedidos.miPedido(pedidoId)
            _pedido.value = if (r is ApiResult.Success) UiState.Exito(r.data)
            else UiState.Error(r.mensajeError() ?: "No se pudo cargar el pedido")
        }
    }
}
