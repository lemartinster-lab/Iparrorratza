package com.lemartinster.iparrorratza.nav

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TablillaDesviosTest {

    private val eps = 1e-9

    /** Tablilla de ejemplo: Δ = 3·sen(Ra), típica forma semicircular. */
    private fun ejemplo(): TablillaDesvios {
        val v = DoubleArray(TablillaDesvios.PUNTOS) { i ->
            3.0 * Math.sin(Math.toRadians(i * 15.0))
        }
        return TablillaDesvios(v)
    }

    @Test
    fun tiene_24_casillas_cada_15_grados() {
        assertEquals(24, TablillaDesvios.PUNTOS)
        assertEquals(345.0, TablillaDesvios.rumboDeIndice(23), eps)
    }

    @Test
    fun valor_exacto_en_una_casilla() {
        val t = TablillaDesvios().con(3, 2.5) // 045°
        assertEquals(2.5, t.desvioPara(45.0), eps)
    }

    @Test
    fun interpola_entre_casillas() {
        val t = TablillaDesvios().con(2, 2.0).con(3, 4.0) // 030° → 2, 045° → 4
        assertEquals(3.0, t.desvioPara(37.5), eps)
        assertEquals(2.0 + 2.0 * (5.0 / 15.0), t.desvioPara(35.0), eps)
    }

    @Test
    fun interpola_pasando_por_el_norte() {
        val t = TablillaDesvios().con(23, -2.0).con(0, 1.0) // 345° → −2, 000° → +1
        assertEquals(-0.5, t.desvioPara(352.5), eps)
    }

    @Test
    fun casilla_mas_cercana() {
        assertEquals(0, TablillaDesvios.indiceCercano(7.0))
        assertEquals(1, TablillaDesvios.indiceCercano(8.0))
        assertEquals(0, TablillaDesvios.indiceCercano(355.0))
        assertEquals(12, TablillaDesvios.indiceCercano(181.0))
    }

    @Test
    fun ida_y_vuelta_rv_ra_con_tablilla() {
        val t = ejemplo()
        val dm = -3.5
        for (ra in 0 until 360 step 10) {
            val rv = Rumbos.verdaderoDesdeAguja(ra.toDouble(), dm, t.desvioPara(ra.toDouble()))
            val raCalculado = t.agujaDesdeVerdadero(rv, dm)
            val dif = Rumbos.normalizarCorreccion(raCalculado - ra)
            assertEquals("Ra $ra", 0.0, dif, 1e-4)
        }
    }

    @Test
    fun guardar_y_leer() {
        val t = ejemplo()
        assertEquals(t, TablillaDesvios.desdeTexto(t.aTexto()))
    }

    @Test
    fun texto_danado_devuelve_null() {
        assertNull(TablillaDesvios.desdeTexto(null))
        assertNull(TablillaDesvios.desdeTexto(""))
        assertNull(TablillaDesvios.desdeTexto("1;2;3"))
        assertNull(TablillaDesvios.desdeTexto(List(24) { "x" }.joinToString(";")))
    }

    @Test
    fun es_inmutable() {
        val a = TablillaDesvios()
        val b = a.con(5, 3.0)
        assertTrue(a.estaVacia)
        assertEquals(3.0, b[5], eps)
    }
}
