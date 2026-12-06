package com.lemartinster.iparrorratza.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lemartinster.iparrorratza.nav.Rumbos
import com.lemartinster.iparrorratza.nav.TablillaDesvios
import kotlin.math.abs
import kotlin.math.roundToInt

/** «0», «1.5», «-2.25»: forma editable de un desvío. */
private fun formatoEditable(valor: Double): String {
    val r = (valor * 100).roundToInt() / 100.0
    return if (r == r.toLong().toDouble()) r.toLong().toString() else r.toString()
}

@Composable
fun TablillaScreen(
    tablilla: TablillaDesvios,
    onTablilla: (TablillaDesvios) -> Unit,
    raActual: Double?,
    modifier: Modifier = Modifier,
) {
    // Texto de cada casilla, aparte del valor, para poder escribir «-» o «1,».
    val textos = remember {
        mutableStateListOf(*Array(TablillaDesvios.PUNTOS) { formatoEditable(tablilla[it]) })
    }
    // Si la tablilla cambia desde fuera (enfilación), se actualizan los textos.
    LaunchedEffect(tablilla) {
        for (i in 0 until TablillaDesvios.PUNTOS) {
            if (parsearGrados(textos[i]) != tablilla[i]) textos[i] = formatoEditable(tablilla[i])
        }
    }
    var confirmarBorrado by remember { mutableStateOf(false) }
    val casillaActual = raActual?.let { TablillaDesvios.indiceCercano(it) }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Tablilla de desvíos", style = MaterialTheme.typography.titleMedium, color = ColorSecundario)
                Text(
                    "Δ para cada rumbo de aguja, cada 15°. Este positivo, Oeste negativo. " +
                        "Entre casillas se interpola. Se guarda en el móvil al escribir.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ColorSecundario,
                )
                val maximo = tablilla.valores().maxOf { abs(it) }
                Text(
                    "Desvío máximo: ${Rumbos.formatearCorreccion(maximo).removeSuffix(" E")}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }

        items((0 until TablillaDesvios.PUNTOS).toList()) { i ->
            val esActual = i == casillaActual
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    Rumbos.formatearRumbo(TablillaDesvios.rumboDeIndice(i)),
                    style = estiloCifras(),
                    fontWeight = if (esActual) FontWeight.Bold else FontWeight.Normal,
                    color = if (esActual) ColorAcento else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.width(64.dp),
                )
                CampoGrados(
                    valor = textos[i],
                    onValor = { nuevo ->
                        textos[i] = nuevo
                        val v = parsearGrados(nuevo)
                        if (v != null && v != tablilla[i]) onTablilla(tablilla.con(i, v))
                    },
                    etiqueta = "Δ",
                    modifier = Modifier.weight(1f),
                )
                Text(
                    Rumbos.formatearCorreccion(tablilla[i]),
                    style = estiloCifras(),
                    color = ColorSecundario,
                    modifier = Modifier.width(88.dp).padding(start = 12.dp),
                )
            }
        }

        item {
            TextButton(
                onClick = { confirmarBorrado = true },
                modifier = Modifier.padding(vertical = 16.dp),
            ) { Text("Poner toda la tablilla a cero") }
        }
    }

    if (confirmarBorrado) {
        AlertDialog(
            onDismissRequest = { confirmarBorrado = false },
            title = { Text("¿Borrar la tablilla?") },
            text = { Text("Las 24 casillas volverán a 0°. No se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    onTablilla(TablillaDesvios())
                    confirmarBorrado = false
                }) { Text("Borrar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarBorrado = false }) { Text("Cancelar") }
            },
        )
    }
}
