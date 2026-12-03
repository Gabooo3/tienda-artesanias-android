package cl.tiendaartesanias.app.feature.checkout

import cl.tiendaartesanias.app.core.database.entity.CarritoItemLocalEntity
import cl.tiendaartesanias.app.core.network.ApiResult
import cl.tiendaartesanias.app.core.network.AuthRepository
import cl.tiendaartesanias.app.core.network.CarritoRepository
import cl.tiendaartesanias.app.core.network.CodigosError
import cl.tiendaartesanias.app.testutil.MainDispatcherRule
import cl.tiendaartesanias.app.testutil.carritoDto
import cl.tiendaartesanias.app.testutil.errorApi
import cl.tiendaartesanias.app.testutil.item
import cl.tiendaartesanias.app.testutil.pedidoDto
import cl.tiendaartesanias.app.testutil.usuarioDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CheckoutViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val auth = mockk<AuthRepository>()
    private val carrito = mockk<CarritoRepository>()
    private val itemsLocales = MutableStateFlow<List<CarritoItemLocalEntity>>(listOf(item(3L)))

    private fun TestScope.crearVm(
        me: ApiResult<cl.tiendaartesanias.app.core.network.dto.UsuarioDto> = ApiResult.Success(usuarioDto())
    ): CheckoutViewModel {
        every { auth.nombreUsuario } returns flowOf("Cliente Prueba")
        coEvery { auth.me() } returns me
        every { carrito.carritoLocal() } returns itemsLocales
        coEvery { carrito.carritoRemoto() } returns ApiResult.Success(carritoDto())
        val vm = CheckoutViewModel(auth, carrito)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.items.collect {} }
        advanceUntilIdle()
        return vm
    }

    @Test
    fun precargaLosDatosDelPerfil() = runTest {
        val vm = crearVm()

        assertEquals("Cliente Prueba", vm.estado.value.nombre)
        assertEquals("+56911112222", vm.estado.value.telefono)
        assertEquals("Calle Uno 123", vm.estado.value.direccion)
    }

    @Test
    fun sinPerfilQuedaElNombreDeLaSesion() = runTest {
        val vm = crearVm(me = ApiResult.NetworkError("Sin conexión"))

        assertEquals("Cliente Prueba", vm.estado.value.nombre)
        assertEquals("", vm.estado.value.telefono)
    }

    @Test
    fun telefonoCortoNoEnvia() = runTest {
        val vm = crearVm()
        vm.actualizar { it.copy(telefono = "1234") }

        vm.confirmar()
        advanceUntilIdle()

        assertEquals("Ingresa un teléfono válido", vm.estado.value.error)
        coVerify(exactly = 0) { carrito.confirmar(any(), any(), any()) }
    }

    @Test
    fun carritoLocalVacioNoEnvia() = runTest {
        val vm = crearVm()
        itemsLocales.value = emptyList()
        advanceUntilIdle()

        vm.confirmar()
        advanceUntilIdle()

        assertEquals("Tu carrito está vacío", vm.estado.value.error)
        coVerify(exactly = 0) { carrito.confirmar(any(), any(), any()) }
    }

    @Test
    fun confirmarExitosoGuardaElIdDelPedido() = runTest {
        coEvery { carrito.confirmar(any(), any(), any()) } returns ApiResult.Success(pedidoDto(41L))
        val vm = crearVm()
        vm.actualizar { it.copy(direccion = "  Pasaje Dos 456  ") }

        vm.confirmar()
        advanceUntilIdle()

        assertEquals(41L, vm.estado.value.pedidoId)
        assertFalse(vm.estado.value.enviando)
        coVerify { carrito.confirmar("Cliente Prueba", "+56911112222", "Pasaje Dos 456") }
    }

    @Test
    fun noEnviaDosVecesTrasConfirmar() = runTest {
        coEvery { carrito.confirmar(any(), any(), any()) } returns ApiResult.Success(pedidoDto())
        val vm = crearVm()

        vm.confirmar()
        advanceUntilIdle()
        vm.confirmar()
        advanceUntilIdle()

        coVerify(exactly = 1) { carrito.confirmar(any(), any(), any()) }
    }

    @Test
    fun stockInsuficienteRefrescaCarritoYMuestraDialogo() = runTest {
        coEvery { carrito.confirmar(any(), any(), any()) } returns
            errorApi(CodigosError.STOCK_INSUFICIENTE, mensaje = "Stock insuficiente para Chal. Disponible: 1", status = 409)
        val vm = crearVm()

        vm.confirmar()
        advanceUntilIdle()

        assertEquals("Stock insuficiente para Chal. Disponible: 1", vm.estado.value.problemaCarrito)
        assertNull(vm.estado.value.error)
        assertNull(vm.estado.value.pedidoId)
        coVerify(exactly = 2) { carrito.carritoRemoto() }

        vm.cerrarProblema()
        assertNull(vm.estado.value.problemaCarrito)
    }

    @Test
    fun errorDeRedQuedaComoErrorDelFormulario() = runTest {
        coEvery { carrito.confirmar(any(), any(), any()) } returns ApiResult.NetworkError("Sin conexión. Revisa tu internet.")
        val vm = crearVm()

        vm.confirmar()
        advanceUntilIdle()

        assertEquals("Sin conexión. Revisa tu internet.", vm.estado.value.error)
        assertNull(vm.estado.value.problemaCarrito)
        assertFalse(vm.estado.value.enviando)
    }

    @Test
    fun envioEstimado() {
        assertEquals(3000.0, CheckoutViewModel.envioEstimado(29999.0), 0.0)
        assertEquals(0.0, CheckoutViewModel.envioEstimado(30000.0), 0.0)
    }
}
