package com.lemartinster.iparrorratza.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import com.lemartinster.iparrorratza.sensor.EstadoBrujula

enum class Pestana(val titulo: String, val icono: String) {
    BRUJULA("Brújula", "🧭"),
    DEMORAS("Demoras", "🎯"),
    TABLILLA("Tablilla", "📋"),
}

@Composable
fun AppIparrorratza(
    estado: EstadoBrujula,
    ajustes: AjustesCorreccion,
    onAjustes: (AjustesCorreccion) -> Unit,
    demoras: SnapshotStateList<DemoraRegistrada>,
) {
    var pestana by rememberSaveable { mutableStateOf(Pestana.BRUJULA) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar {
                Pestana.entries.forEach { p ->
                    NavigationBarItem(
                        selected = p == pestana,
                        onClick = { pestana = p },
                        icon = { Text(p.icono) },
                        label = { Text(p.titulo) },
                    )
                }
            }
        },
    ) { padding ->
        val m = Modifier.padding(padding)
        when (pestana) {
            Pestana.BRUJULA -> CompassScreen(estado, ajustes, onAjustes, m)
            Pestana.DEMORAS -> DemorasScreen(estado, ajustes, onAjustes, demoras, m)
            Pestana.TABLILLA -> TablillaScreen(
                tablilla = ajustes.tablilla,
                onTablilla = { onAjustes(ajustes.copy(tablilla = it)) },
                raActual = estado.ultimoRaHorizontal,
                modifier = m,
            )
        }
    }
}
