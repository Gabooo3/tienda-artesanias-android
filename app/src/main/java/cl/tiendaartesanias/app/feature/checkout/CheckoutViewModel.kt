package cl.tiendaartesanias.app.feature.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.tiendaartesanias.app.core.database.entity.CarritoItemLocalEntity
import cl.tiendaartesanias.app.core.network.ApiResult
import cl.tiendaartesanias.app.core.network.AuthRepository
import cl.tiendaartesanias.app.core.network.CarritoRepository
import cl.tiendaartesanias.app.core.network.CodigosError
import cl.tiendaartesanias.app.core.network.mensajeError
import cl.tiendaartesanias.app.core.network.mensajeUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CheckoutUiState(
    val nombre: String = "",
    val telefono: String = "",
    val direccion: String = "",
    val enviando: Boolean = false,
    val error: String? = null,
    val problemaCarrito: String? = null,
    val pedidoId: Long? = null
)

class CheckoutViewModel(
    private val auth: AuthRepository,
    private val carrito: CarritoRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(CheckoutUiState())
    val estado: StateFlow<CheckoutUiState> = _estado.asStateFlow()

    val items: StateFlow<List<CarritoItemLocalEntity>> = carrito.carritoLocal()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch { carrito.carritoRemoto() }
        viewModelScope.launch { precargarDatos() }
    }

    fun actualizar(cambio: (CheckoutUiState) -> CheckoutUiState) {
        _estado.update { cambio(it).copy(error = null) }
    }

    fun cerrarProblema() {
        _estado.update { it.copy(problemaCarrito = null) }
    }

    fun confirmar() {
        val actual = _estado.value
        if (actual.enviando || actual.pedidoId != null) return
        val errorLocal = validar(actual)
        if (errorLocal != null) {
            _estado.update { it.copy(error = errorLocal) }
            return
        }
        _estado.update { it.copy(enviando = true, error = null) }
        viewModelScope.launch {
            val r = carrito.confirmar(actual.nombre.trim(), actual.telefono.trim(), actual.direccion.trim())
            when {
                r is ApiResult.Success -> _estado.update { it.copy(enviando = false, pedidoId = r.data.id) }
                r is ApiResult.Error && (r.code == CodigosError.STOCK_INSUFICIENTE || r.code == CodigosError.CARRITO_VACIO) -> {
                    carrito.carritoRemoto()
                    _estado.update { it.copy(enviando = false, problemaCarrito = r.mensajeUsuario()) }
                }
                else -> _estado.update { it.copy(enviando = false, error = r.mensajeError()) }
            }
        }
    }

    private suspend fun precargarDatos() {
        val nombreSesion = auth.nombreUsuario.first().orEmpty()
        _estado.update { if (it.nombre.isBlank()) it.copy(nombre = nombreSesion) else it }
        val r = auth.me()
        if (r is ApiResult.Success) {
            val u = r.data
            _estado.update {
                it.copy(
                    nombre = it.nombre.ifBlank { u.nombre },
                    telefono = it.telefono.ifBlank { u.telefono.orEmpty() },
                    direccion = it.direccion.ifBlank { u.direccion.orEmpty() }
                )
            }
        }
    }

    private fun validar(e: CheckoutUiState): String? = when {
        e.nombre.isBlank() -> "Ingresa el nombre de quien recibe"
        e.telefono.count { it.isDigit() } < 8 -> "Ingresa un teléfono válido"
        e.direccion.trim().length < 5 -> "Ingresa la dirección de entrega"
        items.value.isEmpty() -> "Tu carrito está vacío"
        else -> null
    }

    companion object {
        const val COSTO_ENVIO = 3000.0
        const val UMBRAL_ENVIO_GRATIS = 30000.0

        fun envioEstimado(subtotal: Double): Double =
            if (subtotal >= UMBRAL_ENVIO_GRATIS) 0.0 else COSTO_ENVIO
    }
}
