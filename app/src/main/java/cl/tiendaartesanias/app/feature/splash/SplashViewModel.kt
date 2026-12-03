package cl.tiendaartesanias.app.feature.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.tiendaartesanias.app.core.network.ApiResult
import cl.tiendaartesanias.app.core.network.ApiService
import cl.tiendaartesanias.app.core.network.AuthRepository
import cl.tiendaartesanias.app.core.network.mensajeError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface EstadoSplash {
    data object Cargando : EstadoSplash
    data object IrAHome : EstadoSplash
    data object IrALogin : EstadoSplash
    data class SinServidor(val mensaje: String) : EstadoSplash
}

class SplashViewModel(
    private val api: ApiService,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _estado = MutableStateFlow<EstadoSplash>(EstadoSplash.Cargando)
    val estado: StateFlow<EstadoSplash> = _estado.asStateFlow()

    init {
        verificar()
    }

    fun verificar() {
        _estado.value = EstadoSplash.Cargando
        viewModelScope.launch {
            val salud = ApiResult.safeCall { api.health() }
            val haySesion = authRepository.haySesion()
            _estado.value = when {
                haySesion -> EstadoSplash.IrAHome
                salud is ApiResult.Success -> EstadoSplash.IrALogin
                else -> EstadoSplash.SinServidor(
                    "No pudimos conectar con la tienda.\n" + (salud.mensajeError() ?: "")
                )
            }
        }
    }
}
