package cl.tiendaartesanias.app.core.network

import cl.tiendaartesanias.app.core.datastore.SessionDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val sessionDataStore: SessionDataStore) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { sessionDataStore.token.first() }
        val request = if (token.isNullOrBlank()) {
            chain.request()
        } else {
            chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        }
        val respuesta = chain.proceed(request)
        if (respuesta.code == 401 && !token.isNullOrBlank()) {
            runBlocking { sessionDataStore.limpiarSesion() }
        }
        return respuesta
    }
}
