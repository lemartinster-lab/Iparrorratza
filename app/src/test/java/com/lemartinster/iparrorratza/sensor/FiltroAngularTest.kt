package com.lemartinster.iparrorratza.sensor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FiltroAngularTest {

    @Test
    fun primera_lectura_se_devuelve_tal_cual() {
        val f = FiltroAngular()
        assertEquals(123.0, f.actualizar(123.0), 1e-9)
    }

    @Test
    fun no_salta_a_180_al_cruzar_el_norte() {
        val f = FiltroAngular(alfa = 0.5)
        f.actualizar(359.0)
        val r = f.actualizar(1.0)
        // Debe quedar cerca del norte (≈ 0°), nunca cerca de 180°.
        assertTrue("resultado $r", r < 2.0 || r > 358.0)
    }

    @Test
    fun converge_a_una_lectura_estable() {
        val f = FiltroAngular(alfa = 0.2)
        f.actualizar(0.0)
        var r = 0.0
        repeat(100) { r = f.actualizar(90.0) }
        assertEquals(90.0, r, 0.01)
    }

    @Test(expected = IllegalArgumentException::class)
    fun alfa_invalido() {
        FiltroAngular(alfa = 0.0)
    }
}
