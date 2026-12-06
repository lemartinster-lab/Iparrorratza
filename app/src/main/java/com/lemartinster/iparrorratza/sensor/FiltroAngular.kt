package com.lemartinster.iparrorratza.sensor

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Filtro paso bajo para ángulos (rumbos).
 *
 * Promediar grados directamente falla al cruzar el norte: entre 359° y 1°
 * la media ingenua da 180°. Por eso se filtran el seno y el coseno por
 * separado y se reconstruye el ángulo con atan2.
 *
 * @param alfa peso de la lectura nueva (0 < alfa ≤ 1). Más bajo = más suave
 *             y más lento; más alto = más rápido y más tembloroso.
 */
class FiltroAngular(private val alfa: Double = 0.15) {

    init {
        require(alfa > 0.0 && alfa <= 1.0) { "alfa debe estar en (0, 1]" }
    }

    private var s = 0.0
    private var c = 0.0
    private var iniciado = false

    /** Añade una lectura en grados y devuelve el valor filtrado en [0, 360). */
    fun actualizar(grados: Double): Double {
        val rad = Math.toRadians(grados)
        if (!iniciado) {
            s = sin(rad)
            c = cos(rad)
            iniciado = true
        } else {
            s += alfa * (sin(rad) - s)
            c += alfa * (cos(rad) - c)
        }
        val resultado = Math.toDegrees(atan2(s, c))
        return if (resultado < 0) resultado + 360.0 else resultado
    }

    fun reiniciar() {
        iniciado = false
    }
}
