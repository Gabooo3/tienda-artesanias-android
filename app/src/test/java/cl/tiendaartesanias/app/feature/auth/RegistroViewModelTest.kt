package cl.tiendaartesanias.app.feature.auth

import cl.tiendaartesanias.app.core.network.ApiResult
import cl.tiendaartesanias.app.core.network.AuthRepository
import cl.tiendaartesanias.app.core.network.CodigosError
import cl.tiendaartesanias.app.testutil.MainDispatcherRule
import cl.tiendaartesanias.app.testutil.errorApi
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RegistroViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repo = mockk<AuthRepository>()

    @Test
    fun passwordCortaNoLlamaAlServidor() = runTest {
        val vm = RegistroViewModel(repo)
        vm.actualizar { it.copy(nombre = "Ana", email = "ana@test.cl", password = "1234") }

        vm.registrar()
        advanceUntilIdle()

        assertEquals("La contraseña debe tener al menos 8 caracteres", vm.estado.value.error)
        coVerify(exactly = 0) { repo.registrar(any(), any(), any(), any(), any()) }
    }

    @Test
    fun camposOpcionalesVaciosViajanComoNull() = runTest {
        coEvery { repo.registrar(any(), any(), any(), any(), any()) } returns ApiResult.Success(Unit)
        val vm = RegistroViewModel(repo)
        vm.actualizar { it.copy(nombre = " Ana ", email = "ana@test.cl", password = "secreta123", telefono = "  ", direccion = "") }

        vm.registrar()
        advanceUntilIdle()

        coVerify { repo.registrar("Ana", "ana@test.cl", "secreta123", null, null) }
        assertTrue(vm.estado.value.exito)
    }

    @Test
    fun emailDuplicadoMuestraMensajeDelServidor() = runTest {
        coEvery { repo.registrar(any(), any(), any(), any(), any()) } returns
            errorApi(CodigosError.EMAIL_DUPLICADO, mensaje = "El email ya está registrado", status = 409)
        val vm = RegistroViewModel(repo)
        vm.actualizar { it.copy(nombre = "Ana", email = "ana@test.cl", password = "secreta123") }

        vm.registrar()
        advanceUntilIdle()

        assertEquals("El email ya está registrado", vm.estado.value.error)
    }
}
