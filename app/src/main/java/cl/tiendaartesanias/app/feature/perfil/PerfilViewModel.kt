package cl.tiendaartesanias.app.feature.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.tiendaartesanias.app.core.network.ApiResult
import cl.tiendaartesanias.app.core.network.AuthRepository
import cl.tiendaartesanias.app.core.network.dto.UsuarioDto
import cl.tiendaartesanias.app.core.network.mensajeError
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PerfilUiState(
    val nombre: String = "",
    val email: String = "",
    val telefono: String = "",
    val direccion: String = "",
    val cargando: Boolean = true,
    val guardando: Boolean = false,
    val aviso: String? = null,
    val error: String? = null,
    val original: UsuarioDto? = null
) {
    val hayCambios: Boolean
        get() = original != null && (
            nombre.trim() != original.nombre ||
                telefono.trim() != original.telefono.orEmpty() ||
                direccion.trim() != original.direccion.orEmpty()
            )
}

class PerfilViewModel(private val auth: AuthRepository) : ViewModel() {

    private val _estado = MutableStateFlow(PerfilUiState())
    val estado: StateFlow<PerfilUiState> = _estado.asStateFlow()

    private val _mensajes = Channel<String>(Channel.BUFFERED)
    val mensajes: Flow<String> = _mensajes.receiveAsFlow()

    init {
        cargar()
    }

    fun cargar() {
        _estado.update { it.copy(cargando = true, aviso = null) }
        viewModelScope.launch {
            when (val r = auth.me()) {
                is ApiResult.Success -> _estado.update { aplicar(it, r.data).copy(cargando = false) }
                else -> {
                    val nombre = auth.nombreUsuario.first().orEmpty()
                    val email = auth.emailUsuario.first().orEmpty()
                    _estado.update {
                        it.copy(
                            cargando = false,
                            nombre = it.nombre.ifBlank { nombre },
                            email = it.email.ifBlank { email },
                            aviso = r.mensajeError()
                        )
                    }
                }
            }
        }
    }

    fun actualizar(cambio: (PerfilUiState) -> PerfilUiState) {
        _estado.update { cambio(it).copy(error = null) }
    }

    fun guardar() {
        val actual = _estado.value
        if (actual.guardando || !actual.hayCambios) return
        if (actual.nombre.isBlank()) {
            _estado.update { it.copy(error = "El nombre no puede quedar vacío") }
            return
        }
        _estado.update { it.copy(guardando = true, error = null) }
        viewModelScope.launch {
            val r = auth.actualizarPerfil(
                nombre = actual.nombre.trim(),
                telefono = actual.telefono.trim().ifBlank { null },
                direccion = actual.direccion.trim().ifBlank { null }
            )
            if (r is ApiResult.Success) {
                _estado.update { aplicar(it, r.data).copy(guardando = false) }
                _mensajes.send("Datos actualizados")
            } else {
                _estado.update { it.copy(guardando = false, error = r.mensajeError()) }
            }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch { auth.cerrarSesion() }
    }

    private fun aplicar(estado: PerfilUiState, u: UsuarioDto) = estado.copy(
        nombre = u.nombre,
        email = u.email,
        telefono = u.telefono.orEmpty(),
        direccion = u.direccion.orEmpty(),
        original = u,
        aviso = null
    )
}
