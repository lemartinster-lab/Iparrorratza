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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lemartinster.iparrorratza.nav.Rumbos
import com.lemartinster.iparrorratza.sensor.EstadoBrujula

/** Lo que la pantalla necesita saber además del sensor. */
data class AjustesCorreccion(
    /** dm calculada con el WMM, o null si no hay posición. */
    val dmAutomatica: Double?,
    val usarDmManual: Boolean,
    val dmManualTexto: String,
    val desvioTexto: String,
) {
    /** dm en uso (E +, W −), o null si no se puede determinar. */
    val dm: Double?
        get() = if (usarDmManual || dmAutomatica == null) parsearGrados(dmManualTexto) else dmAutomatica

    val desvio: Double get() = parsearGrados(desvioTexto) ?: 0.0
}

/** Acepta «-4.5», «-4,5» o «4.5»; devuelve null si no es un número. */
fun parsearGrados(texto: String): Double? =
    texto.trim().replace(',', '.').toDoubleOrNull()

@Composable
fun CompassScreen(
    estado: EstadoBrujula,
    ajustes: AjustesCorreccion,
    onUsarDmManual: (Boolean) -> Unit,
    onDmManual: (String) -> Unit,
    onDesvio: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Iparrorratza", style = MaterialTheme.typography.titleMedium, color = Color(0xFF9AA0A6))
        Spacer(Modifier.height(8.dp))

        if (!estado.sensorDisponible) {
            Aviso("Este móvil no tiene sensor de orientación. La brújula no puede funcionar.")
        } else {
            ContenidoBrujula(estado, ajustes, onUsarDmManual, onDmManual, onDesvio)
        }
    }
}

@Composable
private fun ContenidoBrujula(
    estado: EstadoBrujula,
    ajustes: AjustesCorreccion,
    onUsarDmManual: (Boolean) -> Unit,
    onDmManual: (String) -> Unit,
    onDesvio: (String) -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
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
            color = Color(0xFF9AA0A6),
        )
        Spacer(Modifier.height(12.dp))

        RosaVientos(rumbo = ra ?: 0.0, modifier = Modifier.widthIn(max = 360.dp))

        Spacer(Modifier.height(16.dp))
        TarjetaCorreccion(ra, ajustes, onUsarDmManual, onDmManual, onDesvio)

        Spacer(Modifier.height(8.dp))
        Text(
            "Sostén el móvil en horizontal, con la pantalla hacia arriba. " +
                "A bordo el móvil se desvía cerca de motores, altavoces y estructuras metálicas: " +
                "úsalo como apoyo, nunca en lugar de la aguja de bitácora.",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF9AA0A6),
        )
    }
}

@Composable
private fun TarjetaCorreccion(
    ra: Double?,
    ajustes: AjustesCorreccion,
    onUsarDmManual: (Boolean) -> Unit,
    onDmManual: (String) -> Unit,
    onDesvio: (String) -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Corrección total", style = MaterialTheme.typography.titleSmall)

            Fila("Ra (aguja)", ra?.let { Rumbos.formatearRumbo(it) } ?: "---°")

            val dmAuto = ajustes.dmAutomatica
            Fila(
                "dm (WMM)",
                dmAuto?.let { Rumbos.formatearCorreccion(it) } ?: "sin posición",
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("dm manual", Modifier.weight(1f))
                Switch(checked = ajustes.usarDmManual || dmAuto == null, onCheckedChange = onUsarDmManual, enabled = dmAuto != null)
            }
            if (ajustes.usarDmManual || dmAuto == null) {
                OutlinedTextField(
                    value = ajustes.dmManualTexto,
                    onValueChange = onDmManual,
                    label = { Text("dm en grados (E +, W −)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            OutlinedTextField(
                value = ajustes.desvioTexto,
                onValueChange = onDesvio,
                label = { Text("Desvío Δ en grados (E +, W −)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )

            val dm = ajustes.dm
            if (dm == null) {
                Text("Introduce la dm para calcular el rumbo verdadero.", color = Color(0xFFF5B700))
            } else {
                val ct = Rumbos.correccionTotal(dm, ajustes.desvio)
                Fila("Ct = dm + Δ", Rumbos.formatearCorreccion(ct))
                if (ra != null) {
                    Fila("Rv = Ra + Ct", Rumbos.formatearRumbo(Rumbos.verdaderoDesdeAguja(ra, dm, ajustes.desvio)), destacado = true)
                }
            }
        }
    }
}

@Composable
private fun Fila(etiqueta: String, valor: String, destacado: Boolean = false) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(etiqueta, Modifier.weight(1f))
        Text(
            valor,
            style = estiloCifras(),
            fontWeight = if (destacado) FontWeight.Bold else FontWeight.Normal,
            fontSize = if (destacado) 22.sp else 16.sp,
        )
    }
}

@Composable
private fun Aviso(texto: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF4A3A00)),
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
    ) {
        Text(texto, Modifier.padding(12.dp), color = Color(0xFFFFE08A))
    }
}

/** Cifras de ancho fijo (tabulares) sin usar una fuente monoespaciada. */
@Composable
private fun estiloCifras() = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
