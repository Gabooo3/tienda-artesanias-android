package cl.tiendaartesanias.app.feature.catalogo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.tiendaartesanias.app.core.network.ApiResult
import cl.tiendaartesanias.app.core.network.CatalogoRepository
import cl.tiendaartesanias.app.core.network.dto.CategoriaDto
import cl.tiendaartesanias.app.core.network.dto.ProductoDto
import cl.tiendaartesanias.app.core.network.mensajeUsuario
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val categorias: List<CategoriaDto> = emptyList(),
    val categoriaId: Long? = null,
    val productos: List<ProductoDto> = emptyList(),
    val cargando: Boolean = true,
    val cargandoMas: Boolean = false,
    val error: String? = null,
    val aviso: String? = null,
    val pagina: Int = 0,
    val hayMas: Boolean = false
)

class HomeViewModel(private val catalogo: CatalogoRepository) : ViewModel() {

    private val _estado = MutableStateFlow(HomeUiState())
    val estado: StateFlow<HomeUiState> = _estado.asStateFlow()

    private var trabajo: Job? = null

    init {
        cargarCategorias()
        cargarProductos()
    }

    fun seleccionarCategoria(id: Long?) {
        if (id == _estado.value.categoriaId) return
        _estado.update { it.copy(categoriaId = id) }
        cargarProductos()
    }

    fun reintentar() {
        if (_estado.value.categorias.isEmpty()) cargarCategorias()
        cargarProductos()
    }

    fun cargarMas() {
        val actual = _estado.value
        if (actual.cargando || actual.cargandoMas || !actual.hayMas) return
        _estado.update { it.copy(cargandoMas = true) }
        viewModelScope.launch {
            val r = catalogo.productos(categoriaId = actual.categoriaId, page = actual.pagina + 1, size = TAMANO_PAGINA)
            _estado.update {
                when {
                    it.categoriaId != actual.categoriaId -> it.copy(cargandoMas = false)
                    r is ApiResult.Success -> it.copy(
                        cargandoMas = false,
                        productos = (it.productos + r.data.content).distinctBy { p -> p.id },
                        pagina = r.data.page,
                        hayMas = r.data.page + 1 < r.data.totalPages
                    )
                    else -> it.copy(cargandoMas = false)
                }
            }
        }
    }

    private fun cargarCategorias() {
        viewModelScope.launch {
            val r = catalogo.categorias()
            if (r is ApiResult.Success) _estado.update { it.copy(categorias = r.data) }
        }
    }

    private fun cargarProductos() {
        trabajo?.cancel()
        _estado.update { it.copy(cargando = true, error = null, aviso = null) }
        val categoriaId = _estado.value.categoriaId
        trabajo = viewModelScope.launch {
            when (val r = catalogo.productos(categoriaId = categoriaId, page = 0, size = TAMANO_PAGINA)) {
                is ApiResult.Success -> _estado.update {
                    it.copy(
                        cargando = false,
                        productos = r.data.content.distinctBy { p -> p.id },
                        pagina = r.data.page,
                        hayMas = r.data.page + 1 < r.data.totalPages
                    )
                }
                is ApiResult.NetworkError -> {
                    val guardados = catalogo.productosLocales().first()
                        .filter { categoriaId == null || it.categoriaId == categoriaId }
                        .map { it.aDto() }
                    _estado.update {
                        if (guardados.isEmpty()) it.copy(cargando = false, error = r.mensaje)
                        else it.copy(
                            cargando = false,
                            productos = guardados,
                            hayMas = false,
                            aviso = "Sin conexión. Mostrando el catálogo guardado."
                        )
                    }
                }
                is ApiResult.Error -> _estado.update { it.copy(cargando = false, error = r.mensajeUsuario()) }
            }
        }
    }

    companion object {
        const val TAMANO_PAGINA = 20
    }
}
