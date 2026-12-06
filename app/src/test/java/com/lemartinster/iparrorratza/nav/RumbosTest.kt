package com.lemartinster.iparrorratza.nav

import org.junit.Assert.assertEquals
import org.junit.Test

class RumbosTest {

    private val eps = 1e-9

    @Test
    fun normaliza_negativos_y_vueltas() {
        assertEquals(350.0, Rumbos.normalizar(-10.0), eps)
        assertEquals(10.0, Rumbos.normalizar(370.0), eps)
        assertEquals(0.0, Rumbos.normalizar(360.0), eps)
        assertEquals(0.0, Rumbos.normalizar(-720.0), eps)
    }

    @Test
    fun correccion_total_suma_con_signo() {
        // dm 4° W, Δ 2° E → Ct 2° W
        assertEquals(-2.0, Rumbos.correccionTotal(-4.0, 2.0), eps)
        // dm 3° W, Δ 5° W → Ct 8° W
        assertEquals(-8.0, Rumbos.correccionTotal(-3.0, -5.0), eps)
    }

    @Test
    fun ejemplo_examen_aguja_a_verdadero() {
        // Ra = 045°, dm = 4° W, Δ = 2° E → Ct = 2° W → Rv = 043°
        assertEquals(43.0, Rumbos.verdaderoDesdeAguja(45.0, -4.0, 2.0), eps)
    }

    @Test
    fun ejemplo_examen_verdadero_a_aguja() {
        // Rv = 120°, dm = 5° W, Δ = 3° W → Ct = 8° W → Ra = 128°
        assertEquals(128.0, Rumbos.agujaDesdeVerdadero(120.0, -5.0, -3.0), eps)
    }

    @Test
    fun cruce_del_norte() {
        // Ra = 002°, Ct = 6° W → Rv = 356°
        assertEquals(356.0, Rumbos.verdaderoDesdeAguja(2.0, -4.0, -2.0), eps)
        // Rv = 358°, Ct = 5° W → Ra = 003°
        assertEquals(3.0, Rumbos.agujaDesdeVerdadero(358.0, -5.0, 0.0), eps)
    }

    @Test
    fun ida_y_vuelta_es_identidad() {
        for (ra in 0 until 360 step 7) {
            val rv = Rumbos.verdaderoDesdeAguja(ra.toDouble(), -4.25, 1.5)
            assertEquals(ra.toDouble(), Rumbos.agujaDesdeVerdadero(rv, -4.25, 1.5), 1e-6)
        }
    }

    @Test
    fun magnetico_desde_aguja() {
        assertEquals(47.0, Rumbos.magneticoDesdeAguja(45.0, 2.0), eps)
    }

    @Test
    fun formato_de_correcciones() {
        assertEquals("4°10' W", Rumbos.formatearCorreccion(-(4.0 + 10.0 / 60.0)))
        assertEquals("2°00' E", Rumbos.formatearCorreccion(2.0))
        assertEquals("0°00'", Rumbos.formatearCorreccion(0.0))
        // 59,99' redondea a 1°00'
        assertEquals("1°00' W", Rumbos.formatearCorreccion(-0.9999))
    }

    @Test
    fun formato_de_rumbos() {
        assertEquals("005°", Rumbos.formatearRumbo(5.4))
        assertEquals("000°", Rumbos.formatearRumbo(359.6))
        assertEquals("270°", Rumbos.formatearRumbo(-90.0))
    }

    @Test
    fun puntos_cardinales() {
        assertEquals("N", Rumbos.puntoCardinal(0.0))
        assertEquals("N", Rumbos.puntoCardinal(355.0))
        assertEquals("NE", Rumbos.puntoCardinal(45.0))
        assertEquals("SSW", Rumbos.puntoCardinal(200.0))
        assertEquals("W", Rumbos.puntoCardinal(270.0))
    }
}
