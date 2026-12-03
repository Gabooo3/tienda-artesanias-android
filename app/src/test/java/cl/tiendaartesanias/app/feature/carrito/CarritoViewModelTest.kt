package cl.tiendaartesanias.app.feature.carrito

import cl.tiendaartesanias.app.core.network.ApiResult
import cl.tiendaartesanias.app.core.network.CarritoRepository
import cl.tiendaartesanias.app.core.network.CodigosError
import cl.tiendaartesanias.app.testutil.MainDispatcherRule
import cl.tiendaartesanias.app.testutil.carritoDto
import cl.tiendaartesanias.app.testutil.errorApi
import cl.tiendaartesanias.app.testutil.item
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CarritoViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repo = mockk<CarritoRepository>()

    private fun crearVm(remoto: ApiResult<cl.tiendaartesanias.app.core.network.dto.CarritoDto> = ApiResult.Success(carritoDto())): CarritoViewModel {
        every { repo.carritoLocal() } returns flowOf(listOf(item(3L, cantidad = 2)))
        coEvery { repo.carritoRemoto() } returns remoto
        return CarritoViewModel(repo)
    }

    @Test
    fun subtotalYFaltaDeStock() {
        val items = listOf(item(1L, precio = 15000.0, cantidad = 2), item(2L, precio = 4500.0, cantidad = 1))

        assertEquals(34500.0, items.subtotal(), 0.0)
        assertTrue(item(1L, cantidad = 6, stock = 5).sinStockSuficiente())
        assertFalse(item(1L, cantidad = 5, stock = 5).sinStockSuficiente())
    }

    @Test
    fun sinConexionAvisaQueMuestraElCarritoGuardado() = runTest {
        val vm = crearVm(remoto = ApiResult.NetworkError("Sin conexión"))
        assertTrue(vm.sincronizando.value)

        advanceUntilIdle()

        assertFalse(vm.sincronizando.value)
        assertEquals("Sin conexión. Mostrando el último carrito guardado.", vm.aviso.value)
    }

    @Test
    fun sincronizacionCorrectaNoMuestraAviso() = runTest {
        val vm = crearVm()

        advanceUntilIdle()

        assertNull(vm.aviso.value)
    }

    @Test
    fun cantidadInvalidaOIgualNoLlamaAlServidor() = runTest {
        val vm = crearVm()
        advanceUntilIdle()

        vm.cambiarCantidad(item(3L, cantidad = 2), 0)
        vm.cambiarCantidad(item(3L, cantidad = 2), 2)
        advanceUntilIdle()

        coVerify(exactly = 0) { repo.actualizar(any(), any()) }
    }

    @Test
    fun noPermiteDosOperacionesSobreElMismoProducto() = runTest {
        val respuesta = CompletableDeferred<ApiResult<cl.tiendaartesanias.app.core.network.dto.CarritoDto>>()
        coEvery { repo.actualizar(3L, any()) } coAnswers { respuesta.await() }
        val vm = crearVm()
        advanceUntilIdle()

        vm.cambiarCantidad(item(3L, cantidad = 2), 3)
        advanceUntilIdle()
        assertTrue(3L in vm.ocupados.value)
        vm.cambiarCantidad(item(3L, cantidad = 2), 4)
        respuesta.complete(ApiResult.Success(carritoDto()))
        advanceUntilIdle()

        coVerify(exactly = 1) { repo.actualizar(3L, any()) }
        assertTrue(vm.ocupados.value.isEmpty())
    }

    @Test
    fun errorDeStockAvisaYResincroniza() = runTest {
        coEvery { repo.actualizar(3L, 9) } returns
            errorApi(CodigosError.STOCK_INSUFICIENTE, mensaje = "Stock insuficiente para Chal. Disponible: 5", status = 409)
        val vm = crearVm()
        advanceUntilIdle()

        vm.cambiarCantidad(item(3L, cantidad = 2), 9)
        advanceUntilIdle()

        assertEquals("Stock insuficiente para Chal. Disponible: 5", vm.mensajes.first())
        coVerify(exactly = 2) { repo.carritoRemoto() }
    }

    @Test
    fun errorAlVaciarSeInforma() = runTest {
        coEvery { repo.vaciar() } returns ApiResult.NetworkError("Sin conexión. Revisa tu internet.")
        val vm = crearVm()
        advanceUntilIdle()

        vm.vaciar()
        advanceUntilIdle()

        assertEquals("Sin conexión. Revisa tu internet.", vm.mensajes.first())
        assertFalse(vm.sincronizando.value)
    }
}
