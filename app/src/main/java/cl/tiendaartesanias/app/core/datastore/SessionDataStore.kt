package cl.tiendaartesanias.app.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "tienda_artesanias_prefs")

class SessionDataStore(private val context: Context) {

    private object Keys {
        val TOKEN = stringPreferencesKey("token")
        val USUARIO_ID = longPreferencesKey("usuario_id")
        val USUARIO_NOMBRE = stringPreferencesKey("usuario_nombre")
        val USUARIO_EMAIL = stringPreferencesKey("usuario_email")
        val USUARIO_ROL = stringPreferencesKey("usuario_rol")
        val MODO_SIMPLIFICADO = booleanPreferencesKey("modo_simplificado")
    }

    val token: Flow<String?> = context.dataStore.data.map { it[Keys.TOKEN] }
    val usuarioId: Flow<Long?> = context.dataStore.data.map { it[Keys.USUARIO_ID] }
    val usuarioNombre: Flow<String?> = context.dataStore.data.map { it[Keys.USUARIO_NOMBRE] }
    val usuarioEmail: Flow<String?> = context.dataStore.data.map { it[Keys.USUARIO_EMAIL] }
    val usuarioRol: Flow<String?> = context.dataStore.data.map { it[Keys.USUARIO_ROL] }
    val modoSimplificado: Flow<Boolean> = context.dataStore.data.map { it[Keys.MODO_SIMPLIFICADO] ?: false }

    suspend fun guardarSesion(token: String, usuarioId: Long, nombre: String, email: String, rol: String) {
        context.dataStore.edit {
            it[Keys.TOKEN] = token
            it[Keys.USUARIO_ID] = usuarioId
            it[Keys.USUARIO_NOMBRE] = nombre
            it[Keys.USUARIO_EMAIL] = email
            it[Keys.USUARIO_ROL] = rol
        }
    }

    suspend fun limpiarSesion() {
        context.dataStore.edit {
            it.remove(Keys.TOKEN)
            it.remove(Keys.USUARIO_ID)
            it.remove(Keys.USUARIO_NOMBRE)
            it.remove(Keys.USUARIO_EMAIL)
            it.remove(Keys.USUARIO_ROL)
        }
    }

    suspend fun setModoSimplificado(activo: Boolean) {
        context.dataStore.edit { it[Keys.MODO_SIMPLIFICADO] = activo }
    }
}
