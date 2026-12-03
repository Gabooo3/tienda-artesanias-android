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

class MisPedidosViewModel(private val pedidos: PedidosRepository) : ViewModel() {

    val items: StateFlow<List<PedidoConItems>?> = pedidos.pedidosLocales()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _sincronizando = MutableStateFlow(false)
    val sincronizando: StateFlow<Boolean> = _sincronizando.asStateFlow()

    private val _aviso = MutableStateFlow<String?>(null)
    val aviso: StateFlow<String?> = _aviso.asStateFlow()

    init {
        sincronizar()
    }

    fun sincronizar() {
        if (_sincronizando.value) return
        _sincronizando.value = true
        viewModelScope.launch {
            val r = pedidos.misPedidos(page = 0, size = TAMANO)
            _sincronizando.value = false
            _aviso.value = when (r) {
                is ApiResult.NetworkError -> "Sin conexión. Mostrando tus pedidos guardados."
                is ApiResult.Error -> r.mensajeError()
                else -> null
            }
        }
    }

    companion object {
        const val TAMANO = 50
    }
}
