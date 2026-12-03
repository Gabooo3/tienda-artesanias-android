package cl.tiendaartesanias.app.feature.catalogo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.tiendaartesanias.app.core.network.ApiResult
import cl.tiendaartesanias.app.core.network.CatalogoRepository
import cl.tiendaartesanias.app.core.network.dto.CategoriaDto
import cl.tiendaartesanias.app.core.network.dto.ProductoDto
import cl.tiendaartesanias.app.core.network.mensajeError
import cl.tiendaartesanias.app.core.ui.UiState
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class OrdenCatalogo(val api: String, val etiqueta: String) {
    RECIENTES("RECIENTES", "Más recientes"),
    PRECIO_ASC("PRECIO_ASC", "Menor precio"),
    PRECIO_DESC("PRECIO_DESC", "Mayor precio"),
    NOMBRE_ASC("NOMBRE_ASC", "Nombre A-Z")
}

data class FiltrosBusqueda(
    val texto: String = "",
    val categoriaId: Long? = null,
    val orden: OrdenCatalogo = OrdenCatalogo.RECIENTES
)

data class BuscarUiState(
    val filtros: FiltrosBusqueda = FiltrosBusqueda(),
    val categorias: List<CategoriaDto> = emptyList(),
    val resultado: UiState<List<ProductoDto>> = UiState.Cargando
)

@OptIn(FlowPreview::class)
class BuscarViewModel(private val catalogo: CatalogoRepository) : ViewModel() {

    private val _estado = MutableStateFlow(BuscarUiState())
    val estado: StateFlow<BuscarUiState> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            val r = catalogo.categorias()
            if (r is ApiResult.Success) _estado.update { it.copy(categorias = r.data) }
        }
        viewModelScope.launch {
            _estado.map { it.filtros }
                .distinctUntilChanged()
                .debounce(350)
                .collectLatest { buscar(it) }
        }
    }

    fun cambiarTexto(texto: String) {
        _estado.update { it.copy(filtros = it.filtros.copy(texto = texto)) }
    }

    fun cambiarCategoria(id: Long?) {
        _estado.update { it.copy(filtros = it.filtros.copy(categoriaId = id)) }
    }

    fun cambiarOrden(orden: OrdenCatalogo) {
        _estado.update { it.copy(filtros = it.filtros.copy(orden = orden)) }
    }

    fun reintentar() {
        viewModelScope.launch { buscar(_estado.value.filtros) }
    }

    private suspend fun buscar(filtros: FiltrosBusqueda) {
        _estado.update { it.copy(resultado = UiState.Cargando) }
        val r = catalogo.productos(
            q = filtros.texto.trim().ifBlank { null },
            categoriaId = filtros.categoriaId,
            orden = filtros.orden.api,
            page = 0,
            size = 40
        )
        val resultado: UiState<List<ProductoDto>> = when (r) {
            is ApiResult.Success ->
                if (r.data.content.isEmpty()) UiState.Vacio
                else UiState.Exito(r.data.content.distinctBy { it.id })
            else -> UiState.Error(r.mensajeError() ?: "No se pudo buscar")
        }
        _estado.update { it.copy(resultado = resultado) }
    }
}
