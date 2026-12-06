package com.lemartinster.iparrorratza.data

import android.content.Context
import com.lemartinster.iparrorratza.nav.TablillaDesvios

/** Guarda en el móvil la tablilla de desvíos y si se usa o no. */
class TablillaRepositorio(context: Context) {

    private val prefs = context.getSharedPreferences("iparrorratza", Context.MODE_PRIVATE)

    fun cargarTablilla(): TablillaDesvios =
        TablillaDesvios.desdeTexto(prefs.getString(CLAVE_TABLILLA, null)) ?: TablillaDesvios()

    fun guardarTablilla(tablilla: TablillaDesvios) {
        prefs.edit().putString(CLAVE_TABLILLA, tablilla.aTexto()).apply()
    }

    fun cargarUsarTablilla(): Boolean = prefs.getBoolean(CLAVE_USAR, false)

    fun guardarUsarTablilla(usar: Boolean) {
        prefs.edit().putBoolean(CLAVE_USAR, usar).apply()
    }

    private companion object {
        const val CLAVE_TABLILLA = "tablilla_desvios"
        const val CLAVE_USAR = "usar_tablilla"
    }
}
