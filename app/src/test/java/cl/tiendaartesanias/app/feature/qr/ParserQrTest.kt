package cl.tiendaartesanias.app.feature.qr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ParserQrTest {

    @Test
    fun aceptaLasUrlsDeLaTienda() {
        assertEquals(3L, ParserQr.productoId("https://aleoyleo.cl/p/3"))
        assertEquals(3L, ParserQr.productoId("http://www.aleoyleo.cl/p/3/"))
        assertEquals(12L, ParserQr.productoId("HTTPS://ALEOYLEO.CL/p/12?utm=qr"))
        assertEquals(8L, ParserQr.productoId("aleoyleo://producto/8"))
        assertEquals(5L, ParserQr.productoId("  https://aleoyleo.cl/p/5#detalle  "))
    }

    @Test
    fun rechazaTodoLoDemas() {
        assertNull(ParserQr.productoId(null))
        assertNull(ParserQr.productoId(""))
        assertNull(ParserQr.productoId("https://otrositio.cl/p/3"))
        assertNull(ParserQr.productoId("https://aleoyleo.cl.falso.com/p/3"))
        assertNull(ParserQr.productoId("https://aleoyleo.cl/p/abc"))
        assertNull(ParserQr.productoId("https://aleoyleo.cl/p/0"))
        assertNull(ParserQr.productoId("https://aleoyleo.cl/p/3/extra"))
        assertNull(ParserQr.productoId("https://aleoyleo.cl/p/1234567890123456789"))
    }
}
