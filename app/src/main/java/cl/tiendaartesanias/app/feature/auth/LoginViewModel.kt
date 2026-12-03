package cl.tiendaartesanias.app.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.tiendaartesanias.app.core.network.ApiResult
import cl.tiendaartesanias.app.core.network.AuthRepository
import cl.tiendaartesanias.app.core.network.mensajeError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val cargando: Boolean = false,
    val error: String? = null,
    val exito: Boolean = false
)

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _estado = MutableStateFlow(LoginUiState())
    val estado: StateFlow<LoginUiState> = _estado.asStateFlow()

    fun cambiarEmail(valor: String) {
        _estado.update { it.copy(email = valor, error = null) }
    }

    fun cambiarPassword(valor: String) {
        _estado.update { it.copy(password = valor, error = null) }
    }

    fun ingresar() {
        val actual = _estado.value
        if (actual.cargando) return
        val errorLocal = Validaciones.errorLogin(actual.email, actual.password)
        if (errorLocal != null) {
            _estado.update { it.copy(error = errorLocal) }
            return
        }
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            val resultado = authRepository.login(actual.email.trim(), actual.password)
            _estado.update {
                if (resultado is ApiResult.Success) it.copy(cargando = false, exito = true)
                else it.copy(cargando = false, error = resultado.mensajeError())
            }
        }
    }
}
