package com.lemartinster.iparrorratza.nav

import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Corrección de rumbos según el convenio de los exámenes náuticos españoles:
 *
 *   Ct = dm + Δ        (corrección total)
 *   Rv = Ra + Ct       (de aguja a verdadero)
 *   Ra = Rv − Ct       (de verdadero a aguja)
 *
 * Signos: valores al Este (E) positivos, al Oeste (W) negativos.
 * Todos los ángulos en grados decimales.
 */
object Rumbos {

    /** Lleva cualquier ángulo al intervalo [0, 360). */
    fun normalizar(grados: Double): Double {
        val r = grados % 360.0
        val n = if (r < 0) r + 360.0 else r
        // Evita devolver 360.0 por redondeo de coma flotante.
        return if (n >= 360.0) 0.0 else n
    }

    /** Lleva una corrección al intervalo (−180, 180]. */
    fun normalizarCorreccion(grados: Double): Double {
        val n = normalizar(grados)
        return if (n > 180.0) n - 360.0 else n
    }

    /** Corrección total: Ct = dm + Δ. */
    fun correccionTotal(dm: Double, desvio: Double): Double =
        normalizarCorreccion(dm + desvio)

    /** Rumbo verdadero a partir del rumbo de aguja: Rv = Ra + dm + Δ. */
    fun verdaderoDesdeAguja(ra: Double, dm: Double, desvio: Double): Double =
        normalizar(ra + dm + desvio)

    /** Rumbo de aguja a partir del verdadero: Ra = Rv − dm − Δ. */
    fun agujaDesdeVerdadero(rv: Double, dm: Double, desvio: Double): Double =
        normalizar(rv - dm - desvio)

    /** Rumbo magnético a partir del de aguja: Rm = Ra + Δ. */
    fun magneticoDesdeAguja(ra: Double, desvio: Double): Double =
        normalizar(ra + desvio)

    /**
     * Formatea una corrección (dm, Δ o Ct) al estilo de la carta: «4°10' W».
     * Cero se muestra como «0°00'».
     */
    fun formatearCorreccion(grados: Double): String {
        val totalMin = (abs(grados) * 60.0).roundToInt()
        val g = totalMin / 60
        val m = totalMin % 60
        val base = "%d°%02d'".format(g, m)
        return when {
            totalMin == 0 -> base
            grados > 0 -> "$base E"
            else -> "$base W"
        }
    }

    /** Formatea un rumbo circular con tres cifras: 5.4 → «005°». */
    fun formatearRumbo(grados: Double): String {
        val r = normalizar(grados).roundToInt() % 360
        return "%03d°".format(r)
    }

    /** Nombre del punto cardinal / intercardinal más cercano (16 puntos). */
    fun puntoCardinal(grados: Double): String {
        val puntos = arrayOf(
            "N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE",
            "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW",
        )
        val i = ((normalizar(grados) + 11.25) / 22.5).toInt() % 16
        return puntos[i]
    }
}
