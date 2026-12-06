package com.lemartinster.iparrorratza.sensor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.cos
import kotlin.math.sin

class OrientacionTest {

    /** Matriz por filas a partir de las tres columnas (ejes X, Y, Z del móvil en el mundo). */
    private fun matriz(x: DoubleArray, y: DoubleArray, z: DoubleArray): FloatArray =
        floatArrayOf(
            x[0].toFloat(), y[0].toFloat(), z[0].toFloat(),
            x[1].toFloat(), y[1].toFloat(), z[1].toFloat(),
            x[2].toFloat(), y[2].toFloat(), z[2].toFloat(),
        )

    @Test
    fun horizontal_mirando_al_norte() {
        val r = matriz(doubleArrayOf(1.0, 0.0, 0.0), doubleArrayOf(0.0, 1.0, 0.0), doubleArrayOf(0.0, 0.0, 1.0))
        assertEquals(0.0, Orientacion.azimutCanto(r), 1e-4)
        assertTrue(Orientacion.pantallaHaciaArriba(r))
    }

    @Test
    fun horizontal_mirando_al_este() {
        // Canto superior (Y) hacia el Este, X hacia el Sur.
        val r = matriz(doubleArrayOf(0.0, -1.0, 0.0), doubleArrayOf(1.0, 0.0, 0.0), doubleArrayOf(0.0, 0.0, 1.0))
        assertEquals(90.0, Orientacion.azimutCanto(r), 1e-4)
    }

    @Test
    fun vertical_camara_al_norte() {
        // De pie, pantalla hacia ti (Z al Sur), cámara hacia el Norte.
        val r = matriz(doubleArrayOf(1.0, 0.0, 0.0), doubleArrayOf(0.0, 0.0, 1.0), doubleArrayOf(0.0, -1.0, 0.0))
        assertEquals(0.0, Orientacion.azimutCamara(r), 1e-4)
        assertEquals(0.0, Orientacion.elevacionCamara(r), 1e-4)
        assertFalse(Orientacion.pantallaHaciaArriba(r))
    }

    @Test
    fun vertical_camara_al_suroeste_algo_inclinada() {
        // Cámara hacia 225° y 10° por encima del horizonte.
        val az = Math.toRadians(225.0)
        val el = Math.toRadians(10.0)
        val cam = doubleArrayOf(sin(az) * cos(el), cos(az) * cos(el), sin(el))
        val z = doubleArrayOf(-cam[0], -cam[1], -cam[2])
        // X horizontal y perpendicular a la cámara; Y = Z × X.
        val x = doubleArrayOf(cos(az), -sin(az), 0.0)
        val y = doubleArrayOf(
            z[1] * x[2] - z[2] * x[1],
            z[2] * x[0] - z[0] * x[2],
            z[0] * x[1] - z[1] * x[0],
        )
        val r = matriz(x, y, z)
        assertEquals(225.0, Orientacion.azimutCamara(r), 1e-3)
        assertEquals(10.0, Orientacion.elevacionCamara(r), 1e-3)
    }
}
