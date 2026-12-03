package cl.tiendaartesanias.app.core.network

import cl.tiendaartesanias.app.core.network.dto.ApiErrorDto
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(
        val codigo: Int,
        val mensaje: String,
        val code: String? = null,
        val detalles: List<String> = emptyList()
    ) : ApiResult<Nothing>()
    data class NetworkError(val mensaje: String) : ApiResult<Nothing>()

    companion object {
        private val gson = Gson()

        suspend fun <T> safeCall(bloque: suspend () -> T): ApiResult<T> {
            return try {
                Success(bloque())
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                desdeHttp(e)
            } catch (e: IOException) {
                NetworkError("Sin conexión. Revisa tu internet.")
            } catch (e: Exception) {
                Error(0, e.message ?: "Error desconocido")
            }
        }

        private fun desdeHttp(e: HttpException): Error {
            val cuerpo = try {
                e.response()?.errorBody()?.string()
            } catch (ex: Exception) {
                null
            }
            val dto = try {
                gson.fromJson(cuerpo, ApiErrorDto::class.java)
            } catch (ex: Exception) {
                null
            }
            return Error(
                codigo = e.code(),
                mensaje = dto?.message ?: "Error HTTP ${e.code()}",
                code = dto?.code,
                detalles = dto?.detalles ?: emptyList()
            )
        }
    }
}
