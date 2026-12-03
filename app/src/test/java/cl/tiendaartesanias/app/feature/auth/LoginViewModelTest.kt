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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repo = mockk<AuthRepository>()

    @Test
    fun emailInvalidoNoLlamaAlServidor() = runTest {
        val vm = LoginViewModel(repo)
        vm.cambiarEmail("no-es-email")
        vm.cambiarPassword("secreta123")

        vm.ingresar()
        advanceUntilIdle()

        assertEquals("Ingresa un email válido", vm.estado.value.error)
        coVerify(exactly = 0) { repo.login(any(), any()) }
    }

    @Test
    fun loginCorrectoMarcaExito() = runTest {
        coEvery { repo.login("ana@test.cl", "secreta123") } returns ApiResult.Success(Unit)
        val vm = LoginViewModel(repo)
        vm.cambiarEmail("  ana@test.cl ")
        vm.cambiarPassword("secreta123")

        vm.ingresar()
        assertTrue(vm.estado.value.cargando)
        advanceUntilIdle()

        assertFalse(vm.estado.value.cargando)
        assertTrue(vm.estado.value.exito)
        assertNull(vm.estado.value.error)
    }

    @Test
    fun credencialesInvalidasMuestraMensajeAmigable() = runTest {
        coEvery { repo.login(any(), any()) } returns errorApi(CodigosError.CREDENCIALES_INVALIDAS, status = 401)
        val vm = LoginViewModel(repo)
        vm.cambiarEmail("ana@test.cl")
        vm.cambiarPassword("mala")

        vm.ingresar()
        advanceUntilIdle()

        assertEquals("Email o contraseña incorrectos", vm.estado.value.error)
        assertFalse(vm.estado.value.exito)
    }

    @Test
    fun sinConexionMuestraMensajeDeRed() = runTest {
        coEvery { repo.login(any(), any()) } returns ApiResult.NetworkError("Sin conexión. Revisa tu internet.")
        val vm = LoginViewModel(repo)
        vm.cambiarEmail("ana@test.cl")
        vm.cambiarPassword("secreta123")

        vm.ingresar()
        advanceUntilIdle()

        assertEquals("Sin conexión. Revisa tu internet.", vm.estado.value.error)
    }

    @Test
    fun dobleToqueSoloHaceUnaLlamada() = runTest {
        coEvery { repo.login(any(), any()) } returns ApiResult.Success(Unit)
        val vm = LoginViewModel(repo)
        vm.cambiarEmail("ana@test.cl")
        vm.cambiarPassword("secreta123")

        vm.ingresar()
        vm.ingresar()
        advanceUntilIdle()

        coVerify(exactly = 1) { repo.login(any(), any()) }
    }

    @Test
    fun escribirLimpiaElError() = runTest {
        val vm = LoginViewModel(repo)
        vm.ingresar()
        assertEquals("Ingresa un email válido", vm.estado.value.error)

        vm.cambiarEmail("a")

        assertNull(vm.estado.value.error)
    }
}
