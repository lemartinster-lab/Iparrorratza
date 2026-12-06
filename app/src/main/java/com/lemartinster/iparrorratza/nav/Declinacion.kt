package com.lemartinster.iparrorratza.nav

import android.hardware.GeomagneticField

/**
 * Declinación magnética (dm) mediante el World Magnetic Model (WMM) que
 * incorpora Android en [GeomagneticField].
 *
 * El modelo necesita posición, altitud y fecha, porque la dm cambia con el
 * lugar y con el tiempo (variación secular). Devuelve grados con el convenio
 * náutico: Este positivo, Oeste negativo.
 */
object Declinacion {

    fun calcular(
        latitud: Double,
        longitud: Double,
        altitudMetros: Double = 0.0,
        instanteMs: Long = System.currentTimeMillis(),
    ): Double {
        val campo = GeomagneticField(
            latitud.toFloat(),
            longitud.toFloat(),
            altitudMetros.toFloat(),
            instanteMs,
        )
        return campo.declination.toDouble()
    }
}
