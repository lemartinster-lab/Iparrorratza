package com.lemartinster.iparrorratza.nav

import org.junit.Assert.assertEquals
import org.junit.Test

class DemorasTest {

    private val eps = 1e-9

    @Test
    fun demora_verdadera_con_desvio_del_rumbo() {
        // Za = 100°, dm = 4° W, Δ (del rumbo del barco) = 1° E → Zv = 097°
        assertEquals(97.0, Demoras.verdadera(100.0, -4.0, 1.0), eps)
    }

    @Test
    fun marcacion_desde_la_proa() {
        // Zv = 097°, Rv = 040° → M = 057° (estribor)
        assertEquals(57.0, Demoras.marcacion(97.0, 40.0), eps)
        // Zv = 010°, Rv = 300° → M = 070°
        assertEquals(70.0, Demoras.marcacion(10.0, 300.0), eps)
        // Zv = 300°, Rv = 010° → M = 290° (babor 70°)
        assertEquals(290.0, Demoras.marcacion(300.0, 10.0), eps)
    }

    @Test
    fun formato_de_marcaciones() {
        assertEquals("proa", Demoras.formatearMarcacion(0.0))
        assertEquals("popa", Demoras.formatearMarcacion(180.0))
        assertEquals("Er 057°", Demoras.formatearMarcacion(57.0))
        assertEquals("Br 070°", Demoras.formatearMarcacion(290.0))
    }

    @Test
    fun enfilacion_da_ct_y_desvio() {
        // Enfilación con Zv = 120° en la carta; la aguja lee Za = 125°.
        // Ct = −5° (5° W). Con dm = 3,5° W → Δ = −1,5° (1,5° W).
        assertEquals(-5.0, Demoras.correccionPorEnfilacion(120.0, 125.0), eps)
        assertEquals(-1.5, Demoras.desvioPorEnfilacion(120.0, 125.0, -3.5), eps)
    }

    @Test
    fun enfilacion_cruzando_el_norte() {
        // Zv = 002°, Za = 358° → Ct = +4° (E), no −356°
        assertEquals(4.0, Demoras.correccionPorEnfilacion(2.0, 358.0), eps)
    }
}
