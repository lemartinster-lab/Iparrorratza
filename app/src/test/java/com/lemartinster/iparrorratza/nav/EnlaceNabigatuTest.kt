package com.lemartinster.iparrorratza.nav

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class EnlaceNabigatuTest {

    private val base = 1_800_000_000_000L

    @Test
    fun enlace_con_las_demoras_en_orden() {
        val a = EnlaceNabigatu.Demora(zv = 97.43, instanteMs = base, rv = 40.0)
        val b = EnlaceNabigatu.Demora(zv = 45.0, instanteMs = base + 30_000, rv = 41.0)
        assertEquals(
            "https://nabigatu.vercel.app/?origen=iparrorratza&dv1=97.4&dv2=45.0&t=30&rv=40.0#situacion",
            EnlaceNabigatu.construir(a, b),
        )
    }

    @Test
    fun la_mas_antigua_va_primero_aunque_se_pasen_al_reves() {
        val antigua = EnlaceNabigatu.Demora(zv = 120.0, instanteMs = base, rv = 215.5)
        val nueva = EnlaceNabigatu.Demora(zv = 75.0, instanteMs = base + 1_830_000, rv = 216.0)
        assertEquals(
            "https://nabigatu.vercel.app/?origen=iparrorratza&dv1=120.0&dv2=75.0&t=1830&rv=215.5#situacion",
            EnlaceNabigatu.construir(nueva, antigua),
        )
    }

    @Test
    fun usa_punto_decimal_aunque_el_movil_este_en_espanol() {
        val anterior = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("es-ES"))
            val a = EnlaceNabigatu.Demora(zv = 10.25, instanteMs = base, rv = 359.99)
            val b = EnlaceNabigatu.Demora(zv = 300.0, instanteMs = base + 500, rv = 0.0)
            assertEquals(
                "https://nabigatu.vercel.app/?origen=iparrorratza&dv1=10.3&dv2=300.0&t=1&rv=0.0#situacion",
                EnlaceNabigatu.construir(a, b),
            )
        } finally {
            Locale.setDefault(anterior)
        }
    }
}
