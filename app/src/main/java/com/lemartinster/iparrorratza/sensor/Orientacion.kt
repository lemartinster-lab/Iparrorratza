package com.lemartinster.iparrorratza.sensor

import com.lemartinster.iparrorratza.nav.Rumbos
import kotlin.math.asin
import kotlin.math.atan2

/**
 * Cálculos de orientación a partir de la matriz de rotación de Android
 * (3×3, por filas). La matriz convierte ejes del móvil en ejes del mundo
 * (Este, Norte, Arriba); su columna j es el eje j del móvil visto en el mundo.
 *
 * Ejes del móvil: X a la derecha de la pantalla, Y hacia el canto superior,
 * Z saliendo de la pantalla hacia ti. La cámara trasera mira hacia −Z.
 */
object Orientacion {

    /** Rumbo hacia el que apunta el canto superior (móvil en horizontal). */
    fun azimutCanto(r: FloatArray): Double =
        Rumbos.normalizar(Math.toDegrees(atan2(r[1].toDouble(), r[4].toDouble())))

    /** Demora hacia la que mira la cámara trasera (móvil en vertical). */
    fun azimutCamara(r: FloatArray): Double =
        Rumbos.normalizar(Math.toDegrees(atan2(-r[2].toDouble(), -r[5].toDouble())))

    /** Elevación del eje de la cámara sobre el horizonte, en grados. */
    fun elevacionCamara(r: FloatArray): Double =
        Math.toDegrees(asin((-r[8].toDouble()).coerceIn(-1.0, 1.0)))

    /** Verdadero si la pantalla mira claramente hacia arriba (móvil en horizontal). */
    fun pantallaHaciaArriba(r: FloatArray): Boolean = r[8] > 0.8f
}
