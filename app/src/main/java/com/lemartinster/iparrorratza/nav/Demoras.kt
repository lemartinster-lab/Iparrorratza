package com.lemartinster.iparrorratza.nav

import kotlin.math.roundToInt

/**
 * Demoras y marcaciones.
 *
 *  - Demora (Z): ángulo desde el norte hasta el objeto.
 *  - Marcación (M): ángulo desde la proa hasta el objeto, M = Zv − Rv.
 *
 * Al tomar una demora con la aguja, el desvío que se aplica es el que
 * corresponde al RUMBO DEL BARCO, no a la dirección del objeto.
 */
object Demoras {

    /** Zv = Za + dm + Δ (Δ del rumbo del barco). */
    fun verdadera(za: Double, dm: Double, desvioDelRumbo: Double): Double =
        Rumbos.normalizar(za + dm + desvioDelRumbo)

    /** Marcación circular desde la proa, en [0, 360). */
    fun marcacion(zv: Double, rv: Double): Double = Rumbos.normalizar(zv - rv)

    /** «proa», «popa», «Er 045°» o «Br 090°». */
    fun formatearMarcacion(m: Double): String {
        val g = Rumbos.normalizar(m).roundToInt() % 360
        return when {
            g == 0 -> "proa"
            g == 180 -> "popa"
            g < 180 -> "Er %03d°".format(g)
            else -> "Br %03d°".format(360 - g)
        }
    }

    /**
     * Corrección total observada con una enfilación: apuntas a dos marcas
     * enfiladas cuya demora verdadera conoces por la carta.  Ct = Zv − Za.
     */
    fun correccionPorEnfilacion(zvCarta: Double, za: Double): Double =
        Rumbos.normalizarCorreccion(zvCarta - za)

    /** Desvío observado con una enfilación: Δ = Ct − dm = Zv − Za − dm. */
    fun desvioPorEnfilacion(zvCarta: Double, za: Double, dm: Double): Double =
        Rumbos.normalizarCorreccion(zvCarta - za - dm)
}
