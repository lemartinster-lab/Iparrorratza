package com.lemartinster.iparrorratza.nav

import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * Tablilla de desvíos: el desvío Δ de la aguja para cada rumbo de aguja,
 * cada [PASO] grados (24 casillas: 000°, 015°, … 345°).
 *
 * Es inmutable: cada cambio devuelve una tablilla nueva.
 * Signos: Δ al Este positivo, al Oeste negativo.
 */
class TablillaDesvios(valores: DoubleArray = DoubleArray(PUNTOS)) {

    private val d: DoubleArray = valores.copyOf()

    init {
        require(d.size == PUNTOS) { "La tablilla necesita $PUNTOS valores" }
    }

    operator fun get(indice: Int): Double = d[indice]

    fun valores(): List<Double> = d.toList()

    /** Copia con la casilla [indice] cambiada a [desvio]. */
    fun con(indice: Int, desvio: Double): TablillaDesvios {
        val copia = d.copyOf()
        copia[indice] = desvio
        return TablillaDesvios(copia)
    }

    /**
     * Desvío para un rumbo de aguja cualquiera, por interpolación lineal
     * entre las dos casillas vecinas (pasando por el norte si hace falta).
     */
    fun desvioPara(ra: Double): Double {
        val x = Rumbos.normalizar(ra) / PASO
        val base = floor(x)
        val i0 = base.toInt() % PUNTOS
        val i1 = (i0 + 1) % PUNTOS
        val f = x - base
        return d[i0] + (d[i1] - d[i0]) * f
    }

    /**
     * Rumbo de aguja a partir del verdadero. Como la tablilla está indexada
     * por Ra, que es justo lo que buscamos, se resuelve por aproximaciones
     * sucesivas (igual que en los ejercicios de examen).
     */
    fun agujaDesdeVerdadero(rv: Double, dm: Double): Double {
        var ra = Rumbos.normalizar(rv - dm)
        repeat(10) { ra = Rumbos.normalizar(rv - dm - desvioPara(ra)) }
        return ra
    }

    /** Serialización simple para guardar en el móvil: «0.0;1.5;-2.0;…». */
    fun aTexto(): String = d.joinToString(";")

    val estaVacia: Boolean get() = d.all { it == 0.0 }

    override fun equals(other: Any?): Boolean =
        other is TablillaDesvios && d.contentEquals(other.d)

    override fun hashCode(): Int = d.contentHashCode()

    companion object {
        const val PASO = 15
        const val PUNTOS = 360 / PASO

        /** Casilla más cercana a un rumbo de aguja. */
        fun indiceCercano(ra: Double): Int =
            (Rumbos.normalizar(ra) / PASO).roundToInt() % PUNTOS

        fun rumboDeIndice(indice: Int): Double = (indice * PASO).toDouble()

        /** Lee el texto guardado; devuelve null si está dañado. */
        fun desdeTexto(texto: String?): TablillaDesvios? {
            if (texto.isNullOrBlank()) return null
            val partes = texto.split(';').map { it.toDoubleOrNull() ?: return null }
            if (partes.size != PUNTOS) return null
            return TablillaDesvios(partes.toDoubleArray())
        }
    }
}
