package cl.tiendaartesanias.app.feature.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionesTest {

    @Test
    fun emailsValidosEInvalidos() {
        assertTrue(Validaciones.emailValido("ana@test.cl"))
        assertTrue(Validaciones.emailValido("  ana@test.cl  "))
        assertFalse(Validaciones.emailValido("ana@test"))
        assertFalse(Validaciones.emailValido("ana test@test.cl"))
        assertFalse(Validaciones.emailValido(""))
    }

    @Test
    fun errorLogin() {
        assertEquals("Ingresa un email válido", Validaciones.errorLogin("malo", "x"))
        assertEquals("Ingresa tu contraseña", Validaciones.errorLogin("ana@test.cl", " "))
        assertNull(Validaciones.errorLogin("ana@test.cl", "secreta123"))
    }

    @Test
    fun errorRegistro() {
        assertEquals("Ingresa tu nombre", Validaciones.errorRegistro("", "ana@test.cl", "secreta123"))
        assertEquals("Ingresa un email válido", Validaciones.errorRegistro("Ana", "malo", "secreta123"))
        assertEquals(
            "La contraseña debe tener al menos 8 caracteres",
            Validaciones.errorRegistro("Ana", "ana@test.cl", "1234567")
        )
        assertNull(Validaciones.errorRegistro("Ana", "ana@test.cl", "12345678"))
    }
}
