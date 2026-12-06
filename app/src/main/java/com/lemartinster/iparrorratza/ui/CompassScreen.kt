package com.lemartinster.iparrorratza.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lemartinster.iparrorratza.nav.Rumbos
import com.lemartinster.iparrorratza.nav.TablillaDesvios
import com.lemartinster.iparrorratza.sensor.EstadoBrujula

/** Todo lo que el usuario ajusta para pasar de aguja a verdadero. */
data class AjustesCorreccion(
    /** dm calculada con el WMM, o null si no hay posición. */
    val dmAutomatica: Double? = null,
    val usarDmManual: Boolean = false,
    val dmManualTexto: String = "",
    val usarTablilla: Boolean = false,
    val tablilla: TablillaDesvios = TablillaDesvios(),
    val desvioManualTexto: String = "0",
) {
    /** dm en uso (E +, W −), o null si no se puede determinar. */
    val dm: Double?
        get() = if (usarDmManual || dmAutomatica == null) parsearGrados(dmManualTexto) else dmAutomatica

    /** Δ para un rumbo de aguja del barco: de la tablilla o el manual. */
    fun desvioPara(raBarco: Double?): Double =
        if (usarTablilla && raBarco != null) tablilla.desvioPara(raBarco)
        else parsearGrados(desvioManualTexto) ?: 0.0
}

@Composable
fun CompassScreen(
    estado: EstadoBrujula,
    ajustes: AjustesCorreccion,
    onAjustes: (AjustesCorreccion) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Iparrorratza", style = MaterialTheme.typography.titleMedium, color = ColorSecundario)
        Spacer(Modifier.height(8.dp))

        if (!estado.sensorDisponible) {
            Aviso("Este móvil no tiene sensor de orientación. La brújula no puede funcionar.")
        } else {
            if (estado.calibracion.necesitaCalibrar) {
                Aviso("Calibración baja: mueve el móvil dibujando un «8» en el aire, lejos de metales e imanes.")
            }

            val ra = estado.rumbo
            Text(
                text = ra?.let { Rumbos.formatearRumbo(it) } ?: "---°",
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold,
                style = estiloCifras(),
            )
            Text(
                text = ra?.let { "Ra · ${Rumbos.puntoCardinal(it)}" } ?: "Esperando al sensor…",
                style = MaterialTheme.typography.bodyLarge,
                color = ColorSecundario,
            )
            Spacer(Modifier.height(12.dp))

            RosaVientos(rumbo = ra ?: 0.0, modifier = Modifier.widthIn(max = 360.dp))

            Spacer(Modifier.height(16.dp))
            TarjetaCorreccion(ra, ajustes, onAjustes)

            Spacer(Modifier.height(8.dp))
            Text(
                "Sostén el móvil en horizontal, con la pantalla hacia arriba. " +
                    "A bordo el móvil se desvía cerca de motores, altavoces y estructuras metálicas: " +
                    "úsalo como apoyo, nunca en lugar de la aguja de bitácora.",
                style = MaterialTheme.typography.bodySmall,
                color = ColorSecundario,
            )
        }
    }
}

@Composable
private fun TarjetaCorreccion(
    ra: Double?,
    ajustes: AjustesCorreccion,
    onAjustes: (AjustesCorreccion) -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Corrección total", style = MaterialTheme.typography.titleSmall)

            Fila("Ra (aguja)", ra?.let { Rumbos.formatearRumbo(it) } ?: "---°")

            // --- Declinación magnética ---
            val dmAuto = ajustes.dmAutomatica
            Fila("dm (WMM)", dmAuto?.let { Rumbos.formatearCorreccion(it) } ?: "sin posición")
            val dmManualActiva = ajustes.usarDmManual || dmAuto == null
            Interruptor(
                texto = "dm manual",
                activo = dmManualActiva,
                habilitado = dmAuto != null,
                onCambio = { onAjustes(ajustes.copy(usarDmManual = it)) },
            )
            if (dmManualActiva) {
                CampoGrados(
                    valor = ajustes.dmManualTexto,
                    onValor = { onAjustes(ajustes.copy(dmManualTexto = it)) },
                    etiqueta = "dm en grados (E +, W −)",
                )
            }

            // --- Desvío ---
            Interruptor(
                texto = "Δ de la tablilla",
                activo = ajustes.usarTablilla,
                onCambio = { onAjustes(ajustes.copy(usarTablilla = it)) },
            )
            if (ajustes.usarTablilla) {
                Fila("Δ (tablilla)", Rumbos.formatearCorreccion(ajustes.desvioPara(ra)))
                if (ajustes.tablilla.estaVacia) {
                    Text(
                        "La tablilla está a cero: rellénala en la pestaña Tablilla.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ColorAcento,
                    )
                }
            } else {
                CampoGrados(
                    valor = ajustes.desvioManualTexto,
                    onValor = { onAjustes(ajustes.copy(desvioManualTexto = it)) },
                    etiqueta = "Desvío Δ en grados (E +, W −)",
                )
            }

            // --- Resultado ---
            val dm = ajustes.dm
            if (dm == null) {
                Text("Introduce la dm para calcular el rumbo verdadero.", color = ColorAcento)
            } else {
                val desvio = ajustes.desvioPara(ra)
                Fila("Ct = dm + Δ", Rumbos.formatearCorreccion(Rumbos.correccionTotal(dm, desvio)))
                if (ra != null) {
                    Fila("Rv = Ra + Ct", Rumbos.formatearRumbo(Rumbos.verdaderoDesdeAguja(ra, dm, desvio)), destacado = true)
                }
            }
        }
    }
}

@Composable
private fun Interruptor(
    texto: String,
    activo: Boolean,
    onCambio: (Boolean) -> Unit,
    habilitado: Boolean = true,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(texto, Modifier.weight(1f))
        Switch(checked = activo, onCheckedChange = onCambio, enabled = habilitado)
    }
}
