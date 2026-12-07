package com.lemartinster.iparrorratza.nav

import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

/**
 * Construye el enlace que abre Nabigatu en «Situación por demoras» con dos demoras
 * verdaderas ya puestas. Nabigatu decide con el tiempo entre ellas si son
 * simultáneas (2 minutos o menos) o no simultáneas (traslado de la 1.ª demora).
 *
 * Formato: https://nabigatu.vercel.app/?origen=iparrorratza&dv1=…&dv2=…&t=…&rv=…#situacion
 */
object EnlaceNabigatu {

    const val BASE = "https://nabigatu.vercel.app/"

    /** Lo mínimo de una demora tomada que necesita el enlace. */
    data class Demora(
        /** Demora verdadera en grados. */
        val zv: Double,
        /** Instante en que se fijó (milisegundos de época). */
        val instanteMs: Long,
        /** Rumbo verdadero del barco al tomarla. */
        val rv: Double,
    )

    /** Ordena las dos demoras por hora: la 1.ª del enlace es la más antigua. */
    fun construir(a: Demora, b: Demora): String {
        val (primera, segunda) = if (a.instanteMs <= b.instanteMs) a to b else b to a
        val segundos = (abs(segunda.instanteMs - primera.instanteMs) / 1000.0).roundToLong()
        return BASE +
            "?origen=iparrorratza" +
            "&dv1=${grados(primera.zv)}" +
            "&dv2=${grados(segunda.zv)}" +
            "&t=$segundos" +
            "&rv=${grados(primera.rv)}" +
            "#situacion"
    }

    /** Un decimal y punto decimal, sea cual sea el idioma del móvil (359,96 → «0.0»). */
    private fun grados(valor: Double): String {
        val redondeado = Rumbos.normalizar((valor * 10).roundToLong() / 10.0)
        return String.format(Locale.US, "%.1f", redondeado)
    }
}
