package cl.tiendaartesanias.app.feature.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.tiendaartesanias.app.core.datastore.SessionDataStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AjustesViewModel(private val session: SessionDataStore) : ViewModel() {

    val modoSimplificado: StateFlow<Boolean> = session.modoSimplificado
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun cambiarModoSimplificado(activo: Boolean) {
        viewModelScope.launch { session.setModoSimplificado(activo) }
    }
}
