package com.lemartinster.iparrorratza.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.lemartinster.iparrorratza.nav.Demoras
import com.lemartinster.iparrorratza.nav.EnlaceNabigatu
import com.lemartinster.iparrorratza.nav.Rumbos
import com.lemartinster.iparrorratza.nav.TablillaDesvios
import com.lemartinster.iparrorratza.sensor.EstadoBrujula
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.abs

/** Una demora tomada y ya corregida. */
data class DemoraRegistrada(
    /** Instante en que se fijó (milisegundos); sirve también de identificador. */
    val instanteMs: Long,
    val hora: String,
    val za: Double,
    val raBarco: Double,
    val desvio: Double,
    val ct: Double,
    val zv: Double,
    /** Rumbo verdadero del barco al tomarla. */
    val rv: Double,
    /** Marcación desde la proa (M = Zv − Rv). */
    val marcacion: Double,
)

private val formatoHora = DateTimeFormatter.ofPattern("HH:mm:ss")

/** Más allá de esta inclinación la demora deja de ser fiable. */
private const val ELEVACION_MAXIMA = 35.0

@Composable
fun DemorasScreen(
    estado: EstadoBrujula,
    ajustes: AjustesCorreccion,
    onAjustes: (AjustesCorreccion) -> Unit,
    demoras: SnapshotStateList<DemoraRegistrada>,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var hayPermisoCamara by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    val pedirCamara = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        hayPermisoCamara = it
    }

    var raBarcoTexto by rememberSaveable { mutableStateOf("") }
    var zvCartaTexto by rememberSaveable { mutableStateOf("") }
    /** Última demora de aguja fijada (para la enfilación). */
    var zaFijada by rememberSaveable { mutableStateOf<Double?>(null) }
    /** Demoras marcadas para mandar a Nabigatu (como mucho dos). */
    val seleccion = remember { mutableStateListOf<Long>() }
    val abrirEnlace = LocalUriHandler.current

    val za = estado.demoraCamara
    val inclinado = abs(estado.elevacionCamara) > ELEVACION_MAXIMA
    val raBarco = parsearGrados(raBarcoTexto)?.let { Rumbos.normalizar(it) }
    val dm = ajustes.dm
    val desvio = ajustes.desvioPara(raBarco)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Demoras", style = MaterialTheme.typography.titleMedium, color = ColorSecundario)

        // --- Visor ---
        Box(
            Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black),
        ) {
            if (hayPermisoCamara) {
                VisorCamara(Modifier.fillMaxSize())
            } else {
                Column(
                    Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        "La cámara sirve para apuntar al faro o la marca. No se graba ni se guarda nada.",
                        color = ColorSecundario,
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { pedirCamara.launch(Manifest.permission.CAMERA) }) {
                        Text("Permitir cámara")
                    }
                }
            }
            Text(
                text = za?.let { "Za ${Rumbos.formatearRumbo(it)}" } ?: "Za ---°",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                style = estiloCifras(),
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp)
                    .background(Color(0x99000000), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            )
        }

        if (estado.calibracion.necesitaCalibrar) {
            Aviso("Calibración baja: dibuja un «8» en el aire con el móvil antes de tomar demoras.")
        }
        if (inclinado) {
            Aviso("Pon el móvil vertical, con la cámara apuntando al horizonte.")
        }

        // --- Rumbo del barco ---
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Rumbo del barco", style = MaterialTheme.typography.titleSmall)
                Text(
                    "El desvío depende del rumbo del barco, no de la dirección del faro.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ColorSecundario,
                )
                CampoGrados(raBarcoTexto, { raBarcoTexto = it }, "Ra del barco (bitácora)")
                estado.ultimoRaHorizontal?.let { ultimo ->
                    TextButton(onClick = { raBarcoTexto = Rumbos.formatearRumbo(ultimo).dropLast(1) }) {
                        Text("Usar el último Ra en horizontal (${Rumbos.formatearRumbo(ultimo)})")
                    }
                }
                Fila(if (ajustes.usarTablilla) "Δ (tablilla)" else "Δ (manual)", Rumbos.formatearCorreccion(desvio))
                if (dm != null) {
                    Fila("Ct = dm + Δ", Rumbos.formatearCorreccion(Rumbos.correccionTotal(dm, desvio)))
                } else {
                    Text("Falta la dm: introdúcela en la pestaña Brújula.", color = ColorAcento)
                }
            }
        }

        Button(
            onClick = fijar@{
                val zaAhora = za ?: return@fijar
                val dmAhora = dm ?: return@fijar
                val ra = raBarco ?: return@fijar
                val zv = Demoras.verdadera(zaAhora, dmAhora, desvio)
                val rv = Rumbos.verdaderoDesdeAguja(ra, dmAhora, desvio)
                zaFijada = zaAhora
                demoras.add(
                    0,
                    DemoraRegistrada(
                        instanteMs = System.currentTimeMillis(),
                        hora = LocalTime.now().format(formatoHora),
                        za = zaAhora,
                        raBarco = ra,
                        desvio = desvio,
                        ct = Rumbos.correccionTotal(dmAhora, desvio),
                        zv = zv,
                        rv = rv,
                        marcacion = Demoras.marcacion(zv, rv),
                    ),
                )
            },
            enabled = za != null && dm != null && raBarco != null && !inclinado,
            modifier = Modifier.fillMaxWidth().height(56.dp),
        ) {
            Text("Fijar demora", fontSize = 18.sp)
        }
        if (raBarco == null) {
            Text("Indica el Ra del barco para poder fijar demoras.", color = ColorSecundario, style = MaterialTheme.typography.bodySmall)
        }

        // --- Desvío por enfilación ---
        TarjetaEnfilacion(
            zaFijada = zaFijada,
            raBarco = raBarco,
            dm = dm,
            zvCartaTexto = zvCartaTexto,
            onZvCarta = { zvCartaTexto = it },
            ajustes = ajustes,
            onAjustes = onAjustes,
        )

        // --- Lista ---
        if (demoras.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Demoras tomadas", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                TextButton(onClick = {
                    demoras.clear()
                    seleccion.clear()
                }) { Text("Borrar lista") }
            }

            // --- Enviar a Nabigatu ---
            val elegidas = demoras.filter { it.instanteMs in seleccion }
            Button(
                onClick = {
                    val (a, b) = elegidas
                    abrirEnlace.openUri(EnlaceNabigatu.construir(a.paraEnlace(), b.paraEnlace()))
                },
                enabled = elegidas.size == 2,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Situarme en Nabigatu") }
            Text(
                if (elegidas.size == 2) {
                    "Se abrirá Nabigatu con las dos demoras verdaderas; allí eliges los faros."
                } else {
                    "Marca dos demoras de la lista (${elegidas.size} de 2)."
                },
                style = MaterialTheme.typography.bodySmall,
                color = ColorSecundario,
            )

            demoras.forEach { d ->
                TarjetaDemora(
                    d = d,
                    marcada = d.instanteMs in seleccion,
                    onMarcar = { marcar ->
                        if (marcar) {
                            // Si ya hay dos, se suelta la primera que se marcó.
                            if (seleccion.size >= 2) seleccion.removeAt(0)
                            seleccion.add(d.instanteMs)
                        } else {
                            seleccion.remove(d.instanteMs)
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun TarjetaEnfilacion(
    zaFijada: Double?,
    raBarco: Double?,
    dm: Double?,
    zvCartaTexto: String,
    onZvCarta: (String) -> Unit,
    ajustes: AjustesCorreccion,
    onAjustes: (AjustesCorreccion) -> Unit,
) {
    var guardado by remember { mutableStateOf<String?>(null) }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Desvío por enfilación", style = MaterialTheme.typography.titleSmall)
            Text(
                "Apunta a dos marcas enfiladas, pulsa «Fijar demora» y escribe la demora verdadera " +
                    "de la enfilación según la carta. Gobierna al rumbo de una casilla de la tablilla " +
                    "para que el dato sea exacto.",
                style = MaterialTheme.typography.bodySmall,
                color = ColorSecundario,
            )
            CampoGrados(zvCartaTexto, { onZvCarta(it); guardado = null }, "Zv de la enfilación (carta)")

            val zvCarta = parsearGrados(zvCartaTexto)?.let { Rumbos.normalizar(it) }
            Fila("Za fijada", zaFijada?.let { Rumbos.formatearRumbo(it) } ?: "---°")

            if (zaFijada != null && zvCarta != null) {
                val ct = Demoras.correccionPorEnfilacion(zvCarta, zaFijada)
                Fila("Ct = Zv − Za", Rumbos.formatearCorreccion(ct))
                if (dm != null) {
                    val delta = Demoras.desvioPorEnfilacion(zvCarta, zaFijada, dm)
                    Fila("Δ = Ct − dm", Rumbos.formatearCorreccion(delta), destacado = true)

                    if (raBarco != null) {
                        val indice = TablillaDesvios.indiceCercano(raBarco)
                        val casilla = Rumbos.formatearRumbo(TablillaDesvios.rumboDeIndice(indice))
                        OutlinedButton(
                            onClick = {
                                onAjustes(ajustes.copy(tablilla = ajustes.tablilla.con(indice, delta)))
                                guardado = "Guardado: Δ ${Rumbos.formatearCorreccion(delta)} en la casilla $casilla."
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Guardar Δ en la tablilla (casilla $casilla)")
                        }
                    } else {
                        Text("Indica el Ra del barco para saber en qué casilla guardarlo.", color = ColorSecundario)
                    }
                }
            }
            guardado?.let { Text(it, color = ColorAcento) }
        }
    }
}

private fun DemoraRegistrada.paraEnlace() =
    EnlaceNabigatu.Demora(zv = zv, instanteMs = instanteMs, rv = rv)

@Composable
private fun TarjetaDemora(d: DemoraRegistrada, marcada: Boolean, onMarcar: (Boolean) -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = marcada, onCheckedChange = onMarcar)
                Text(d.hora, style = estiloCifras(), color = ColorSecundario, modifier = Modifier.weight(1f))
                Text(
                    "Zv ${Rumbos.formatearRumbo(d.zv)}",
                    style = estiloCifras(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                )
            }
            Text(
                "Za ${Rumbos.formatearRumbo(d.za)} · Ct ${Rumbos.formatearCorreccion(d.ct)} · " +
                    "Ra barco ${Rumbos.formatearRumbo(d.raBarco)} · M ${Demoras.formatearMarcacion(d.marcacion)}",
                style = MaterialTheme.typography.bodySmall,
                color = ColorSecundario,
            )
        }
    }
}
