package cl.tiendaartesanias.app.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.tiendaartesanias.app.core.di.rememberAppContainer

@Composable
fun rememberModoSimplificado(): Boolean {
    val container = rememberAppContainer()
    val modo by container.sessionDataStore.modoSimplificado.collectAsStateWithLifecycle(initialValue = false)
    return modo
}
