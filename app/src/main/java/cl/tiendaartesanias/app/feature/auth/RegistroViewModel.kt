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

data class RegistroUiState(
    val nombre: String = "",
    val email: String = "",
    val password: String = "",
    val telefono: String = "",
    val direccion: String = "",
    val cargando: Boolean = false,
    val error: String? = null,
    val exito: Boolean = false
)

class RegistroViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _estado = MutableStateFlow(RegistroUiState())
    val estado: StateFlow<RegistroUiState> = _estado.asStateFlow()

    fun actualizar(cambio: (RegistroUiState) -> RegistroUiState) {
        _estado.update { cambio(it).copy(error = null) }
    }

    fun registrar() {
        val actual = _estado.value
        if (actual.cargando) return
        val errorLocal = Validaciones.errorRegistro(actual.nombre, actual.email, actual.password)
        if (errorLocal != null) {
            _estado.update { it.copy(error = errorLocal) }
            return
        }
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            val resultado = authRepository.registrar(
                nombre = actual.nombre.trim(),
                email = actual.email.trim(),
                password = actual.password,
                telefono = actual.telefono.trim().ifBlank { null },
                direccion = actual.direccion.trim().ifBlank { null }
            )
            _estado.update {
                if (resultado is ApiResult.Success) it.copy(cargando = false, exito = true)
                else it.copy(cargando = false, error = resultado.mensajeError())
            }
        }
    }
}
