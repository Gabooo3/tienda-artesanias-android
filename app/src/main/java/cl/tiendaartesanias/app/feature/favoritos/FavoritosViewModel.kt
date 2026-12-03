package cl.tiendaartesanias.app.feature.favoritos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.tiendaartesanias.app.core.database.entity.FavoritoEntity
import cl.tiendaartesanias.app.core.network.ApiResult
import cl.tiendaartesanias.app.core.network.FavoritosRepository
import cl.tiendaartesanias.app.core.network.mensajeError
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritosViewModel(private val favoritos: FavoritosRepository) : ViewModel() {

    val items: StateFlow<List<FavoritoEntity>?> = favoritos.favoritos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _sincronizando = MutableStateFlow(false)
    val sincronizando: StateFlow<Boolean> = _sincronizando.asStateFlow()

    private val _aviso = MutableStateFlow<String?>(null)
    val aviso: StateFlow<String?> = _aviso.asStateFlow()

    private val _mensajes = Channel<String>(Channel.BUFFERED)
    val mensajes: Flow<String> = _mensajes.receiveAsFlow()

    init {
        sincronizar()
    }

    fun sincronizar() {
        if (_sincronizando.value) return
        _sincronizando.value = true
        viewModelScope.launch {
            val r = favoritos.sincronizar()
            _sincronizando.value = false
            _aviso.value = when (r) {
                is ApiResult.NetworkError -> "Sin conexión. Mostrando tus favoritos guardados."
                is ApiResult.Error -> r.mensajeError()
                else -> null
            }
        }
    }

    fun quitar(productoId: Long) {
        viewModelScope.launch {
            val r = favoritos.quitar(productoId)
            if (r !is ApiResult.Success) _mensajes.send(r.mensajeError() ?: "No se pudo quitar")
        }
    }
}
